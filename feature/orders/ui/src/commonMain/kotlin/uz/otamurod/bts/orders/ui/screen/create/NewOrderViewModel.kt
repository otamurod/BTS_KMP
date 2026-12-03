package uz.otamurod.bts.orders.ui.screen.create

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.interactor.GeocodingInteractorApi
import uz.otamurod.bts.core.domain.interactor.InternetConnectionInteractorApi
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.GeocodedAddress
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.core.ui.map.OrderMapStop
import uz.otamurod.bts.orders.domain.interactor.CreateOrderInteractorApi
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.ui.model.AddressError
import uz.otamurod.bts.orders.ui.model.NewOrderAddress
import uz.otamurod.bts.orders.ui.model.NewOrderError
import uz.otamurod.bts.orders.ui.model.NewOrderState

class NewOrderViewModel(
    private val location: LocationInteractorApi,
    private val geocoding: GeocodingInteractorApi,
    private val driving: DrivingRouteInteractorApi,
    private val orders: CreateOrderInteractorApi,
    private val connection: InternetConnectionInteractorApi,
) : ViewModel() {
    var state by mutableStateOf(NewOrderState())
        private set

    private var locationJob: Job? = null
    private var routeJob: Job? = null
    private var submitJob: Job? = null
    private val lookups = mutableMapOf<OrderMapStop, Job>()

    init {
        viewModelScope.launch {
            connection.observe().collect { online ->
                onConnectionChanged(isOffline = !online)
            }
        }
    }

    fun startLocation() {
        if (locationJob?.isActive == true) {
            return
        }

        locationJob = viewModelScope.launch {
            val fix = location.observe().first { status ->
                state = state.copy(location = status)
                status is LocationStatus.Available
            } as LocationStatus.Available

            /*
             * Manual pickup edits take precedence over a fix that arrives later.
             */
            if (state.awaitingPickupFix) {
                usePoint(OrderMapStop.PICKUP, fix.coordinates)
            }
        }
    }

    fun stopLocation() {
        locationJob?.cancel()
        locationJob = null
    }

    fun openSettings() = location.openSettings(state.location)

    fun edit(stop: OrderMapStop, text: String) {
        if (state.saving) {
            return
        }

        stopAutofill(stop)

        setAddress(
            stop,
            address(stop).copy(
                text = text,
                pin = address(stop).pin.takeUnless {
                    text.isBlank()
                },
                address = null,
                reversePoint = null,
                loading = false,
                error = null,
            ),
        )

        lookups.remove(stop)?.cancel()
        refreshRoute()

        if (text.isBlank()) {
            return
        }

        val near = address(stop).pin
            ?: state.pickup.pin
            ?: state.delivery.pin
            ?: DEFAULT_SEARCH_CENTER

        lookup(stop = stop, point = null) {
            geocoding.search(text.trim(), near)
        }
    }

    fun usePoint(stop: OrderMapStop, point: Coordinates) {
        if (state.saving) {
            return
        }

        stopAutofill(stop)
        setAddress(
            stop = stop,
            address = NewOrderAddress(pin = point, reversePoint = point),
        )

        refreshRoute()

        lookup(stop, point) {
            geocoding.reverse(point)
        }
    }

    fun retry(stop: OrderMapStop) {
        if (state.isOffline) return

        val field = address(stop)

        field.reversePoint?.let {
            usePoint(stop, it)
        } ?: edit(stop, field.text)
    }

    fun confirm() {
        if (state.saving || state.saved || (state.isOffline && state.route == null)) {
            return
        }

        val pickup = state.pickup.address
        val delivery = state.delivery.address

        if (pickup == null || delivery == null) {
            if (pickup == null) {
                markUnresolved(OrderMapStop.PICKUP)
            }
            if (delivery == null) {
                markUnresolved(OrderMapStop.DELIVERY)
            }

            return
        }

        if (pickup.coordinates == delivery.coordinates) {
            state = state.copy(submitError = NewOrderError.SAME_STOP)
            return
        }

        routeJob?.cancel()
        /*
         * Set saving before launching so repeated taps cannot enqueue another insert.
         */
        state = state.copy(saving = true, submitError = null)

        submitJob = viewModelScope.launch {
            val route = state.route ?: requestRoute(pickup, delivery)
            ensureActive()

            if (route == null) {
                state = state.copy(
                    saving = false,
                    submitError = NewOrderError.ROUTE,
                )

                return@launch
            }

            state = state.copy(route = route)
            try {
                orders.create(pickup, delivery, route.distanceMeters)
                state = NewOrderState(isOffline = state.isOffline, awaitingPickupFix = false, saved = true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state = state.copy(
                    route = route,
                    saving = false,
                    submitError = NewOrderError.SAVE,
                )
            }
        }
    }

    private fun onConnectionChanged(isOffline: Boolean) {
        if (state.isOffline == isOffline) return

        state = state.copy(isOffline = isOffline)

        if (!isOffline) {
            if (state.route == null && !state.saving && state.pickup.address != null &&
                state.delivery.address != null
            ) {
                refreshRoute()
            }
            OrderMapStop.entries.forEach { stop ->
                val field = address(stop)
                if (field.address == null && (field.reversePoint != null || field.text.isNotBlank())) {
                    retry(stop)
                }
            }
            return
        }

        // A submit may still be fetching its route. A local insert can finish offline.
        if (state.saving && state.route == null) {
            submitJob?.cancel()
            state = state.copy(saving = false)
        }
        routeJob?.cancel()
        if (state.submitError == NewOrderError.ROUTE) {
            state = state.copy(submitError = null)
        }
        lookups.values.forEach { it.cancel() }
        lookups.clear()
        OrderMapStop.entries.forEach { stop ->
            val field = address(stop)
            if (field.loading || field.error == AddressError.UNRESOLVED) {
                setAddress(stop, field.copy(loading = false, error = null))
            }
        }
    }

    /**
     * Runs the latest lookup for one [stop]. A [point] identifies a GPS fix or dragged pin.
     * The null-point path debounces text searches.
     */
    private fun lookup(
        stop: OrderMapStop,
        point: Coordinates?,
        search: suspend () -> GeocodedAddress?,
    ) {
        lookups.remove(stop)?.cancel()
        if (state.isOffline) return

        setAddress(stop, address(stop).copy(loading = true, error = null))

        lookups[stop] = viewModelScope.launch {
            if (point == null) {
                delay(350.milliseconds)
            }

            val result = mapRequest(search)
            ensureActive()

            if (result == null || result.formattedAddress.isBlank() || result.street.isBlank()) {
                setAddress(
                    stop = stop,
                    address = address(stop).copy(
                        loading = false,
                        error = AddressError.UNRESOLVED,
                    ),
                )

                return@launch
            }

            /*
             * Reverse lookup supplies the address label while the original pin sets the route endpoint.
             */
            val coordinates = point ?: result.coordinates

            setAddress(
                stop = stop,
                address = NewOrderAddress(
                    text = if (point == null) {
                        address(stop).text
                    } else {
                        result.formattedAddress
                    },
                    pin = coordinates,
                    address = OrderStop(
                        street = result.street,
                        locality = result.locality,
                        coordinates = coordinates,
                    ),
                    reversePoint = point,
                ),
            )

            refreshRoute()
        }
    }

    private fun refreshRoute() {
        routeJob?.cancel()
        state = state.copy(route = null, submitError = null)
        if (state.isOffline) return

        val pickup = state.pickup.address ?: return
        val delivery = state.delivery.address ?: return

        if (pickup.coordinates == delivery.coordinates) {
            return
        }

        routeJob = viewModelScope.launch {
            val route = requestRoute(pickup, delivery)
            ensureActive()
            state = state.copy(
                route = route,
                submitError = if (route == null) NewOrderError.ROUTE else null,
            )
        }
    }

    private suspend fun requestRoute(pickup: OrderStop, delivery: OrderStop) = mapRequest {
        driving.findRoute(pickup.coordinates, delivery.coordinates)
    }?.takeIf {
        it.distanceMeters > 0 && it.geometry.size >= 2
    }

    private suspend fun <T> mapRequest(request: suspend () -> T): T? = withTimeoutOrNull(15.seconds) {
        try {
            request()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }

    private fun stopAutofill(stop: OrderMapStop) {
        if (stop == OrderMapStop.PICKUP && state.awaitingPickupFix) {
            state = state.copy(awaitingPickupFix = false)
        }
    }

    private fun markUnresolved(stop: OrderMapStop) {
        val field = address(stop)

        if (!field.loading) {
            val error = if (field.text.isBlank() &&
                field.reversePoint == null
            ) {
                AddressError.REQUIRED
            } else {
                AddressError.UNRESOLVED
            }

            setAddress(stop, field.copy(error = error))
        }
    }

    private fun address(stop: OrderMapStop) = when (stop) {
        OrderMapStop.PICKUP -> state.pickup
        OrderMapStop.DELIVERY -> state.delivery
    }

    private fun setAddress(stop: OrderMapStop, address: NewOrderAddress) {
        state = when (stop) {
            OrderMapStop.PICKUP -> state.copy(pickup = address)
            OrderMapStop.DELIVERY -> state.copy(delivery = address)
        }
    }

    private companion object {
        val DEFAULT_SEARCH_CENTER = Coordinates(41.2995, 69.2401)
    }
}

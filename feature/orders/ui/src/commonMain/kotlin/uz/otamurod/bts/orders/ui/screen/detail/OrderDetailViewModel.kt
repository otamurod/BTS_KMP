package uz.otamurod.bts.orders.ui.screen.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.interactor.InternetConnectionInteractorApi
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.ui.model.OrderDetailState
import uz.otamurod.bts.orders.ui.utils.RouteProgress
import uz.otamurod.bts.orders.ui.utils.RouteRefreshPolicy

class OrderDetailViewModel(
    private val interactor: OrdersInteractorApi,
    private val locationInteractor: LocationInteractorApi,
    private val drivingRouteInteractor: DrivingRouteInteractorApi,
    private val connection: InternetConnectionInteractorApi,
) : ViewModel() {
    var state by mutableStateOf<OrderDetailState>(OrderDetailState.Loading)
        private set

    internal var locationStatus by mutableStateOf<LocationStatus>(LocationStatus.WaitingForFix)
        private set

    internal var route by mutableStateOf(emptyList<Coordinates>())
        private set

    internal var completedSegments by mutableStateOf(0)
        private set

    internal var waypoints by mutableStateOf(emptyList<Coordinates>())
        private set

    internal var routeFailed by mutableStateOf(false)
        private set

    internal var isOffline by mutableStateOf(false)
        private set

    private val deviceFix = MutableStateFlow<Coordinates?>(null)
    private var routeProgress: RouteProgress? = null
    private var traveledPrefix = emptyList<Coordinates>()
    private val offRouteTrace = mutableListOf<Coordinates>()
    private var lastProgressFix: Coordinates? = null
    private var nextStopIndex = 0
    private var awaitingLiveOrigin = false
    private var needsReroute = false
    private var stopsChanged = false
    private var arrived = false
    private var orderId: String? = null
    private var observationJob: Job? = null
    private var foregroundJob: Job? = null
    private var routingJob: Job? = null
    private var isForeground = false
    private var mapEnabled = false

    fun observe(id: String) {
        if (orderId == id && observationJob?.isActive == true) {
            return
        }
        if (orderId != id) {
            route = emptyList()
            completedSegments = 0
            routeProgress = null
            traveledPrefix = emptyList()
            offRouteTrace.clear()
            lastProgressFix = null
            nextStopIndex = 0
            awaitingLiveOrigin = false
            needsReroute = false
            stopsChanged = false
            arrived = false
            waypoints = emptyList()
            routeFailed = false
        }
        orderId = id
        retry()
    }

    fun retry() {
        val id = orderId ?: return

        observationJob?.cancel()
        show(OrderDetailState.Loading)

        observationJob = viewModelScope.launch {
            interactor.observeOrder(id).catch {
                show(OrderDetailState.Failed)
            }.collect { order ->
                val orderDetailState = if (order == null) {
                    OrderDetailState.Missing
                } else {
                    OrderDetailState.Ready(order)
                }

                show(orderDetailState)
            }
        }
    }

    internal fun startForeground(mapEnabled: Boolean) {
        isForeground = true
        this.mapEnabled = mapEnabled
        startMapWork()
    }

    internal fun stopForeground() {
        isForeground = false
        stopMapWork()
    }

    internal fun openLocationSettings() {
        locationInteractor.openSettings(locationStatus)
    }

    internal fun retryRoute() {
        val order = (state as? OrderDetailState.Ready)?.order ?: return

        if (isForeground && mapEnabled) {
            startRouting(order, force = true)
        }
    }

    internal fun addWaypoint(point: Coordinates) {
        val order = (state as? OrderDetailState.Ready)?.order ?: return
        if (!isForeground || !mapEnabled || point == order.pickup.coordinates ||
            point == order.delivery.coordinates || point in waypoints
        ) {
            return
        }

        waypoints = waypoints + point
        stopsChanged = true
        arrived = false
        startRouting(order)
    }

    private fun show(newState: OrderDetailState) {
        if (state == newState) {
            return
        }

        val previousOrder = (state as? OrderDetailState.Ready)?.order
        val nextOrder = (newState as? OrderDetailState.Ready)?.order
        state = newState

        val endpointsChanged = previousOrder?.pickup?.coordinates != nextOrder?.pickup?.coordinates ||
            previousOrder?.delivery?.coordinates != nextOrder?.delivery?.coordinates
        if (previousOrder != null && nextOrder != null && endpointsChanged) {
            nextStopIndex = 0
            stopsChanged = true
            arrived = false
        }
        if (previousOrder?.id != nextOrder?.id || endpointsChanged) {
            stopMapWork()
            startMapWork()
        }
    }

    private fun startMapWork() {
        val order = (state as? OrderDetailState.Ready)?.order ?: return

        if (!isForeground || foregroundJob?.isActive == true) {
            return
        }

        foregroundJob = viewModelScope.launch {
            if (mapEnabled) {
                launch {
                    connection.observe().collect { online ->
                        isOffline = !online
                        if (online) {
                            startRouting(order, force = routeFailed)
                        } else {
                            routingJob?.cancel()
                        }
                    }
                }
            }

            locationInteractor.observe().collect { status ->
                locationStatus = if (status == LocationStatus.PermissionRequired) {
                    // The list screen requests location permission on first entry.
                    LocationStatus.PermissionDenied
                } else {
                    status
                }

                val fix = (status as? LocationStatus.Available)?.coordinates
                if (mapEnabled && fix != null) updateProgress(order, fix)
                deviceFix.value = fix
            }
        }
    }

    private fun stopMapWork() {
        foregroundJob?.cancel()
        foregroundJob = null
        routingJob?.cancel()
        routingJob = null
        deviceFix.value = null
        locationStatus = LocationStatus.WaitingForFix
    }

    /**
     * Keeps the displayed route while requesting a path from the live fix through pending stops.
     * A result replaces the route only if its request still applies.
     */
    private fun startRouting(order: Order, force: Boolean = false) {
        if (isOffline) return

        routingJob?.cancel()
        routingJob = viewModelScope.launch {
            var forceRequest = force
            deviceFix.collect { fix ->
                val shouldRequest = routeProgress == null || stopsChanged || forceRequest ||
                    (fix != null && (awaitingLiveOrigin || needsReroute))
                if (arrived || !shouldRequest) return@collect

                val pendingStops = stops(order).drop(nextStopIndex)
                /*
                 * Keep the road already covered so a reroute only replaces the path ahead.
                 */
                val history = (completedRoute() + offRouteTrace).withoutAdjacentDuplicates()
                val origin = fix ?: history.lastOrNull() ?: order.pickup.coordinates
                val remaining = pendingStops.dropWhile { it == origin }
                val wasOffRoute = needsReroute

                val candidate = findRoute(origin, order, remaining)
                ensureActive()
                if (!arrived && (!wasOffRoute || needsReroute || stopsChanged || forceRequest)) {
                    if (candidate == null) {
                        routeFailed = true
                    } else {
                        installRoute(order, candidate, history, fix)
                        stopsChanged = false
                        routeFailed = false
                    }
                }
                forceRequest = false
                delay(ROUTE_REFRESH_INTERVAL)
            }
        }
    }

    private fun updateProgress(order: Order, fix: Coordinates) {
        if (arrived) return

        val stops = stops(order)
        val firstStop = stops.getOrNull(nextStopIndex)
        // Confirm the mandatory stop from the device fix, even while a request is in flight.
        if (firstStop != null && fix.distanceTo(firstStop) <= STOP_ARRIVAL_METERS) {
            nextStopIndex++
        }

        val previousFix = lastProgressFix
        if (!RouteRefreshPolicy.shouldRefresh(previousFix, fix)) return
        lastProgressFix = fix

        if (!awaitingLiveOrigin) {
            routeProgress?.let { progress ->
                val nextStop = stops.getOrNull(nextStopIndex)
                needsReroute = !progress.advance(fix, previousFix?.distanceTo(fix) ?: 0.0, nextStop)
                if (needsReroute) {
                    offRouteTrace.add(fix)
                } else {
                    offRouteTrace.clear()
                    if (!stopsChanged) routeFailed = false
                    showProgress(progress)
                }
            }
        }
        if (nextStopIndex == stops.size && fix.distanceTo(order.delivery.coordinates) <= STOP_ARRIVAL_METERS) {
            arrived = true
            route = (completedRoute() + offRouteTrace + fix).withoutAdjacentDuplicates()
            completedSegments = route.lastIndex
            routeProgress = null
            offRouteTrace.clear()
            routeFailed = false
            routingJob?.cancel()
        }
    }

    private fun installRoute(
        order: Order,
        candidate: List<Coordinates>,
        history: List<Coordinates>,
        requestedFix: Coordinates?,
    ) {
        /*
         * Retain fixes recorded after the request in case the replacement route still misses them.
         */
        val traceEnd = offRouteTrace.indexOfLast { it == requestedFix }
        val recentTrace = offRouteTrace.drop(traceEnd + 1)
        val progress = RouteProgress(candidate)
        routeProgress = progress
        traveledPrefix = if (history.lastOrNull() == candidate.first()) history.dropLast(1) else history
        awaitingLiveOrigin = requestedFix == null
        needsReroute = false
        offRouteTrace.clear()
        if (requestedFix != null) {
            deviceFix.value?.let { latestFix ->
                needsReroute = !progress.advance(
                    latestFix,
                    requestedFix.distanceTo(latestFix),
                    stops(order).getOrNull(nextStopIndex),
                )
                if (needsReroute) offRouteTrace.addAll((recentTrace + latestFix).withoutAdjacentDuplicates())
            }
        }
        showProgress(progress)
    }

    private fun showProgress(progress: RouteProgress) {
        val traveled = traveledPrefix + progress.completed()
        /*
         * Both pieces share the split point. Keep it once so segment coloring stays aligned.
         */
        route = traveled + progress.remaining().drop(1)
        completedSegments = traveled.lastIndex
    }

    private fun completedRoute(): List<Coordinates> =
        if (completedSegments > 0) route.take(completedSegments + 1) else emptyList()

    private fun List<Coordinates>.withoutAdjacentDuplicates(): List<Coordinates> =
        filterIndexed { index, point -> index == 0 || point != this[index - 1] }

    private fun stops(order: Order): List<Coordinates> = listOf(order.pickup.coordinates) + waypoints

    private suspend fun findRoute(origin: Coordinates, order: Order, stops: List<Coordinates>): List<Coordinates>? =
        withTimeoutOrNull(ROUTE_TIMEOUT) {
            try {
                drivingRouteInteractor.findRoute(origin, order.delivery.coordinates, stops)
                    ?.geometry?.takeIf { it.size >= 2 }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }

    private companion object {
        val ROUTE_REFRESH_INTERVAL = 4.seconds
        val ROUTE_TIMEOUT = 15.seconds
        const val STOP_ARRIVAL_METERS = 40.0
    }
}

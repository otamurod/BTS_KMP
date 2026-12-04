package uz.otamurod.bts.orders.ui.screen.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.ui.model.OrdersState

class OrdersViewModel(
    private val interactor: OrdersInteractorApi,
    private val locationInteractor: LocationInteractorApi,
) : ViewModel() {
    var state by mutableStateOf<OrdersState>(OrdersState.Loading)
        private set
    var searchQuery by mutableStateOf("")
        private set
    var isSearchVisible by mutableStateOf(false)
        private set
    var locationStatus by mutableStateOf<LocationStatus>(LocationStatus.PermissionRequired)
        private set

    private val deviceCoordinates = MutableStateFlow<Coordinates?>(null)
    private var sourceOrders = emptyList<Order>()
    private var observationJob: Job? = null
    private var locationJob: Job? = null
    private var searchJob: Job? = null
    private var appliedSearchQuery = ""
    private var isForeground = false

    init {
        retry()
    }

    fun retry() {
        observationJob?.cancel()
        state = OrdersState.Loading

        observationJob = viewModelScope.launch {
            interactor.observeOrdersRanked(deviceCoordinates).catch {
                state = OrdersState.Failed
            }.collect {
                sourceOrders = it
                updateVisibleOrders()
            }
        }
    }

    fun showSearch(visible: Boolean) {
        isSearchVisible = visible

        if (!visible) {
            updateSearchQuery("")
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        searchJob?.cancel()

        if (query.isBlank()) {
            appliedSearchQuery = ""
            updateVisibleOrders()
        } else {
            searchJob = viewModelScope.launch {
                delay(SEARCH_DEBOUNCE_MILLIS)
                appliedSearchQuery = query
                updateVisibleOrders()
            }
        }
    }

    fun updateDeviceCoordinates(coordinates: Coordinates?) {
        deviceCoordinates.value = coordinates
    }

    internal fun startForeground() {
        isForeground = true
        startLocation()
    }

    internal fun stopForeground() {
        isForeground = false
        stopLocation()
    }

    private fun startLocation() {
        if (!isForeground) {
            return
        }

        if (locationJob?.isActive == true && locationStatus != LocationStatus.PermissionRequired &&
            locationStatus != LocationStatus.PermissionDenied && locationStatus != LocationStatus.ServicesDisabled
        ) {
            return
        }

        locationJob?.cancel()

        locationJob = viewModelScope.launch {
            locationInteractor.observe().catch {
                locationStatus = LocationStatus.WaitingForFix
            }.collect { status ->
                locationStatus = status

                when (status) {
                    is LocationStatus.Available -> updateDeviceCoordinates(status.coordinates)
                    LocationStatus.PermissionRequired,
                    LocationStatus.PermissionDenied,
                    LocationStatus.ServicesDisabled,
                    -> updateDeviceCoordinates(null)

                    LocationStatus.WaitingForFix -> Unit
                }
            }
        }
    }

    private fun stopLocation() {
        locationJob?.cancel()
        locationJob = null
    }

    internal fun onPermissionResult(granted: Boolean) {
        if (granted) {
            startLocation()
        } else {
            stopLocation()
            updateDeviceCoordinates(null)
            locationStatus = LocationStatus.PermissionDenied
        }
    }

    fun openLocationSettings() {
        locationInteractor.openSettings(locationStatus)
    }

    private fun updateVisibleOrders() {
        val query = appliedSearchQuery.trim()

        state = OrdersState.Ready(
            orders = sourceOrders.filter {
                it.number.contains(query, ignoreCase = true)
            },
            totalCount = sourceOrders.size,
        )
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 300L
    }
}

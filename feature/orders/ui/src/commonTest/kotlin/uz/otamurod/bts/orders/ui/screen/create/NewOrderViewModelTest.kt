package uz.otamurod.bts.orders.ui.screen.create

import androidx.lifecycle.viewModelScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.interactor.GeocodingInteractorApi
import uz.otamurod.bts.core.domain.interactor.InternetConnectionInteractorApi
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute
import uz.otamurod.bts.core.domain.model.GeocodedAddress
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.core.ui.map.OrderMapStop
import uz.otamurod.bts.orders.domain.interactor.CreateOrderInteractorApi
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.ui.model.AddressError
import uz.otamurod.bts.orders.ui.model.NewOrderError

@OptIn(ExperimentalCoroutinesApi::class)
class NewOrderViewModelTest {
    @Test
    fun draggedPickupWinsAgainstOldSearchAndLateGps() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val location = FakeLocation()
        val model = NewOrderViewModel(location, FakeGeocoding(), FakeDriving(), FakeOrders(), onlineConnection)
        try {
            model.startLocation()
            model.edit(OrderMapStop.PICKUP, "old search")
            advanceTimeBy(500)
            model.usePoint(OrderMapStop.PICKUP, dragPoint)
            location.status.value = LocationStatus.Available(oldPoint)
            advanceUntilIdle()

            assertEquals(dragPoint, model.state.pickup.pin)
            assertEquals(dragPoint, model.state.pickup.address?.coordinates)
            assertEquals("Dragged street", model.state.pickup.text)
            assertFalse(model.state.awaitingPickupFix)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun firstFixAutofillsPickupAndConfirmWritesExactlyOneOrder() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val location = FakeLocation()
        val orders = FakeOrders()
        val model = NewOrderViewModel(location, FakeGeocoding(), FakeDriving(), orders, onlineConnection)

        try {
            model.confirm()
            assertEquals(AddressError.REQUIRED, model.state.pickup.error)
            assertEquals(AddressError.REQUIRED, model.state.delivery.error)
            model.startLocation()
            location.status.value = LocationStatus.Available(dragPoint)
            runCurrent()
            model.edit(OrderMapStop.DELIVERY, "Dropoff")
            advanceUntilIdle()
            assertEquals(1850, model.state.route?.distanceMeters)

            model.confirm()
            model.confirm()
            advanceUntilIdle()
            assertEquals(1, orders.inserts)
            assertEquals(dragPoint, orders.pickup?.coordinates)
            assertEquals(dropoffPoint, orders.delivery?.coordinates)
            assertTrue(model.state.saved)
            assertNull(model.state.pickup.address)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun permissionRecoveryAndRouteRetryKeepTheManualDraft() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val location = FakeLocation()
        val driving = FakeDriving()
        val orders = FakeOrders()
        val model = NewOrderViewModel(location, FakeGeocoding(), driving, orders, onlineConnection)
        try {
            location.status.value = LocationStatus.PermissionDenied
            model.startLocation()
            runCurrent()
            model.openSettings()
            assertEquals(LocationStatus.PermissionDenied, location.openedSettingsFor)

            model.usePoint(OrderMapStop.PICKUP, dragPoint)
            model.edit(OrderMapStop.DELIVERY, "Dropoff")
            model.stopLocation()
            location.status.value = LocationStatus.Available(oldPoint)
            model.startLocation()
            driving.available = false
            advanceUntilIdle()
            assertEquals(LocationStatus.Available(oldPoint), model.state.location)
            assertEquals(dragPoint, model.state.pickup.address?.coordinates)

            model.confirm()
            advanceUntilIdle()
            assertEquals(NewOrderError.ROUTE, model.state.submitError)
            assertEquals("Dropoff", model.state.delivery.text)
            assertEquals(0, orders.inserts)

            driving.available = true
            model.confirm()
            advanceUntilIdle()
            assertEquals(1, orders.inserts)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun resumesOnlyLatestAddressLookupsAndSavesPreparedOrderOffline() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val online = MutableStateFlow(true)
        val geocoding = FakeGeocoding()
        val driving = FakeDriving()
        val orders = FakeOrders()
        val model = NewOrderViewModel(FakeLocation(), geocoding, driving, orders) { online }

        try {
            model.edit(OrderMapStop.DELIVERY, "old search")
            advanceTimeBy(400)
            assertTrue(model.state.delivery.loading)
            assertEquals(listOf("old search"), geocoding.queries)

            online.value = false
            runCurrent()
            model.edit(OrderMapStop.DELIVERY, "First offline edit")
            model.edit(OrderMapStop.DELIVERY, "Latest offline edit")
            model.usePoint(OrderMapStop.PICKUP, dragPoint)
            model.confirm()
            advanceUntilIdle()

            assertTrue(model.state.isOffline)
            assertFalse(model.state.delivery.loading)
            assertEquals("Latest offline edit", model.state.delivery.text)
            assertEquals(dragPoint, model.state.pickup.pin)
            assertNull(model.state.delivery.address)
            assertEquals(listOf("old search"), geocoding.queries)
            assertEquals(0, geocoding.reverseCalls)
            assertEquals(0, driving.calls)
            assertEquals(0, orders.inserts)

            online.value = true
            advanceUntilIdle()
            assertEquals(listOf("old search", "Latest offline edit"), geocoding.queries)
            assertEquals(1, geocoding.reverseCalls)
            assertEquals(1850, model.state.route?.distanceMeters)
            assertEquals(1, driving.calls)

            online.value = false
            runCurrent()
            assertEquals(1850, model.state.route?.distanceMeters)
            model.confirm()
            advanceUntilIdle()
            assertEquals(1, orders.inserts)
            assertEquals(1, driving.calls)
            assertTrue(model.state.saved)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun reconnectBuildsPreviewWithoutResubmittingInterruptedOrder() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val online = MutableStateFlow(true)
        val driving = FakeDriving().apply { available = false }
        val orders = FakeOrders()
        val model = NewOrderViewModel(FakeLocation(), FakeGeocoding(), driving, orders) { online }

        try {
            model.usePoint(OrderMapStop.PICKUP, dragPoint)
            model.edit(OrderMapStop.DELIVERY, "Dropoff")
            advanceUntilIdle()
            assertEquals(NewOrderError.ROUTE, model.state.submitError)

            driving.available = true
            driving.requestDelay = 1000L
            model.confirm()
            runCurrent()
            assertTrue(model.state.saving)

            online.value = false
            runCurrent()
            assertFalse(model.state.saving)
            assertNull(model.state.submitError)

            online.value = true
            advanceUntilIdle()
            assertEquals(1850, model.state.route?.distanceMeters)
            assertEquals(0, orders.inserts)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private class FakeLocation : LocationInteractorApi {
        val status = MutableStateFlow<LocationStatus>(LocationStatus.WaitingForFix)
        override fun observe() = status
        var openedSettingsFor: LocationStatus? = null
        override fun openSettings(status: LocationStatus) {
            openedSettingsFor = status
        }
    }

    private class FakeGeocoding : GeocodingInteractorApi {
        val queries = mutableListOf<String>()
        var reverseCalls = 0

        override suspend fun search(query: String, near: Coordinates): GeocodedAddress {
            queries += query
            return if (query == "old search") {
                withContext(NonCancellable) { delay(1000) }
                GeocodedAddress(oldPoint, query, "Tashkent", query)
            } else {
                GeocodedAddress(dropoffPoint, query, "Tashkent", query)
            }
        }

        override suspend fun reverse(point: Coordinates): GeocodedAddress {
            reverseCalls++
            return GeocodedAddress(oldPoint, "Dragged street", "Tashkent", "Dragged street")
        }
    }

    private class FakeDriving : DrivingRouteInteractorApi {
        var available = true
        var requestDelay = 0L
        var calls = 0

        override suspend fun findRoute(
            origin: Coordinates,
            destination: Coordinates,
            waypoints: List<Coordinates>,
        ): DrivingRoute? {
            calls++
            delay(requestDelay)
            return if (available) DrivingRoute(listOf(origin, destination), 1850) else null
        }
    }

    private class FakeOrders : CreateOrderInteractorApi {
        var inserts = 0
        var pickup: OrderStop? = null
        var delivery: OrderStop? = null

        override suspend fun create(pickup: OrderStop, delivery: OrderStop, distanceMeters: Int) {
            delay(100)
            inserts++
            this.pickup = pickup
            this.delivery = delivery
            assertEquals(1850, distanceMeters)
        }
    }

    private companion object {
        val onlineConnection = InternetConnectionInteractorApi { flowOf(true) }
        val oldPoint = Coordinates(41.29, 69.24)
        val dragPoint = Coordinates(41.28, 69.23)
        val dropoffPoint = Coordinates(41.31, 69.26)
    }
}

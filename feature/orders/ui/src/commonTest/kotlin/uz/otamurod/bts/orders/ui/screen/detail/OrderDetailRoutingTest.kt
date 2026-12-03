package uz.otamurod.bts.orders.ui.screen.detail

import androidx.lifecycle.viewModelScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

@OptIn(ExperimentalCoroutinesApi::class)
class OrderDetailRoutingTest {
    @Test
    fun routesThroughPickupAndPreservesTraveledRoadOnFailureAndReroute() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val order = SampleDataProvider().provide().first()
        val pickup = order.pickup.coordinates
        val delivery = order.delivery.coordinates
        val waypoint = Coordinates(41.314, 69.300)
        val start = pickup.copy(latitude = pickup.latitude - 0.002)
        val halfway = pickup.copy(latitude = pickup.latitude - 0.001)
        val deviation = pickup.copy(longitude = pickup.longitude - 0.003)
        val location = FakeLocation()
        val router = TestRouter()
        val model = OrderDetailViewModel(TestOrders(order), location, router) { flowOf(true) }

        try {
            model.observe(order.id)
            model.startForeground(mapEnabled = true)
            runCurrent()
            assertEquals(listOf(pickup, delivery), model.route)

            location.status.value = LocationStatus.Available(start)
            advanceTimeBy(4000)
            runCurrent()
            assertEquals(listOf(start, pickup, delivery), model.route)
            assertEquals(0, model.completedSegments)

            location.status.value = LocationStatus.Available(halfway)
            runCurrent()
            assertEquals(1, model.completedSegments)
            assertTrue(model.route[1].distanceTo(halfway) < 1.0)
            assertEquals(listOf(pickup, delivery), model.route.drop(2))

            location.status.value = LocationStatus.Available(pickup)
            runCurrent()
            assertEquals(listOf(start, pickup, delivery), model.route)
            assertEquals(1, model.completedSegments)

            router.available = false
            location.status.value = LocationStatus.Available(deviation)
            advanceTimeBy(4000)
            runCurrent()
            assertTrue(model.routeFailed)
            assertEquals(listOf(start, pickup, delivery), model.route)
            assertEquals(1, model.completedSegments)

            router.available = true
            model.retryRoute()
            runCurrent()
            assertEquals(listOf(start, pickup, deviation, delivery), model.route)
            assertEquals(2, model.completedSegments)
            assertEquals(deviation, router.origin)

            model.addWaypoint(waypoint)
            runCurrent()
            assertEquals(listOf(waypoint), model.waypoints)
            assertEquals(listOf(start, pickup, deviation, waypoint, delivery), model.route)
            assertEquals(2, model.completedSegments)

            location.status.value = LocationStatus.Available(waypoint)
            runCurrent()
            location.status.value = LocationStatus.Available(delivery)
            runCurrent()
            assertEquals(listOf(start, pickup, deviation, waypoint, delivery), model.route)
            assertEquals(model.route.lastIndex, model.completedSegments)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun keepsRoadAndProgressOfflineAndRoutesThroughNewStopOnReconnect() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val order = SampleDataProvider().provide().first()
        val pickup = order.pickup.coordinates
        val delivery = order.delivery.coordinates
        val start = pickup.copy(latitude = pickup.latitude - 0.002)
        val halfway = pickup.copy(latitude = pickup.latitude - 0.001)
        val waypoint = Coordinates(41.314, 69.300)
        val location = FakeLocation()
        val router = TestRouter()
        val online = MutableStateFlow(false)
        val model = OrderDetailViewModel(TestOrders(order), location, router) { online }

        try {
            location.status.value = LocationStatus.Available(start)
            model.observe(order.id)
            model.startForeground(mapEnabled = true)
            runCurrent()
            assertTrue(model.isOffline)
            assertTrue(model.route.isEmpty())
            assertEquals(0, router.calls)

            online.value = true
            runCurrent()
            assertEquals(listOf(start, pickup, delivery), model.route)
            assertEquals(1, router.calls)

            online.value = false
            runCurrent()
            location.status.value = LocationStatus.Available(halfway)
            runCurrent()
            model.addWaypoint(waypoint)
            model.retryRoute()
            runCurrent()
            assertEquals(listOf(waypoint), model.waypoints)
            assertEquals(1, model.completedSegments)
            assertEquals(listOf(pickup, delivery), model.route.drop(2))
            assertEquals(1, router.calls)

            online.value = true
            runCurrent()
            assertEquals(listOf(start, halfway, pickup, waypoint, delivery), model.route)
            assertEquals(1, model.completedSegments)
            assertEquals(halfway, router.origin)
            assertEquals(2, router.calls)
        } finally {
            model.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private class TestRouter : DrivingRouteInteractorApi {
        var available = true
        var origin: Coordinates? = null
        var calls = 0

        override suspend fun findRoute(
            origin: Coordinates,
            destination: Coordinates,
            waypoints: List<Coordinates>,
        ): DrivingRoute? {
            calls++
            this.origin = origin
            return if (available) DrivingRoute(listOf(origin) + waypoints + destination, 1000) else null
        }
    }

    private class FakeLocation : LocationInteractorApi {
        val status = MutableStateFlow<LocationStatus>(LocationStatus.WaitingForFix)
        override fun observe(): Flow<LocationStatus> = status
        override fun openSettings(status: LocationStatus) = Unit
    }

    private class TestOrders(private val order: Order) : OrdersInteractorApi {
        override fun observeOrders() = flowOf(listOf(order))
        override fun observeOrdersRanked(deviceCoordinates: Flow<Coordinates?>) = observeOrders()
        override fun observeOrder(id: String) = flowOf(order.takeIf { it.id == id })
        override suspend fun insert(order: Order) = Unit
    }
}

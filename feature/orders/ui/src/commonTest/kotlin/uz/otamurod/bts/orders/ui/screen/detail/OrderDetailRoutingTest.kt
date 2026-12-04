package uz.otamurod.bts.orders.ui.screen.detail

import androidx.lifecycle.viewModelScope
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.interactor.InternetConnectionInteractorApi
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

@OptIn(ExperimentalCoroutinesApi::class)
class OrderDetailRoutingTest {
    private lateinit var dispatcher: TestDispatcher
    private lateinit var viewModel: OrderDetailViewModel
    private lateinit var location: MutableStateFlow<LocationStatus>
    private lateinit var online: MutableStateFlow<Boolean>
    private lateinit var locationInteractor: LocationInteractorApi
    private lateinit var router: DrivingRouteInteractorApi
    private lateinit var orders: OrdersInteractorApi
    private lateinit var connection: InternetConnectionInteractorApi
    private var routeAvailable = true

    @BeforeTest
    fun setup() {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        location = MutableStateFlow(LocationStatus.WaitingForFix)
        online = MutableStateFlow(true)
        routeAvailable = true
        locationInteractor = mock()
        router = mock()
        orders = mock()
        connection = mock()
        every { locationInteractor.observe() } returns location
        every { connection.observe() } returns online
        every { orders.observeOrder(order.id) } returns flowOf(order)
        everySuspend {
            router.findRoute(any(), any(), any())
        } calls { (origin: Coordinates, destination: Coordinates, waypoints: List<Coordinates>) ->
            DrivingRoute(listOf(origin) + waypoints + destination, 1000).takeIf { routeAvailable }
        }

        initViewModel()
    }

    @AfterTest
    fun cleanup() {
        viewModel.viewModelScope.cancel()
        dispatcher.scheduler.runCurrent()
        Dispatchers.resetMain()
    }

    private fun initViewModel() {
        viewModel = OrderDetailViewModel(
            interactor = orders,
            locationInteractor = locationInteractor,
            drivingRouteInteractor = router,
            connection = connection,
        )
    }

    @Test
    fun `should preserve the travelled route when rerouting through pickup`() = runTest(dispatcher) {
        val expected = listOf(pickup, delivery)
        val expectedRoute = listOf(start, pickup, delivery)
        val expectedCompletedSegments = 0
        val expectedCompletedSegments2 = 1
        val expectedHalfway = 1.0
        val expectedDrop = listOf(pickup, delivery)
        val expectedRoute2 = listOf(start, pickup, delivery)
        val expectedCompletedSegments3 = 1
        val expectedRouteFailed = true
        val expectedRoute3 = listOf(start, pickup, delivery)
        val expectedCompletedSegments4 = 1
        val expectedRoute4 = listOf(start, pickup, deviation, delivery)
        val expectedCompletedSegments5 = 2
        val expectedWaypoints = listOf(waypoint)
        val expectedRoute5 = listOf(start, pickup, deviation, waypoint, delivery)
        val expectedCompletedSegments6 = 2
        val expectedRoute6 = listOf(start, pickup, deviation, waypoint, delivery)
        val expectedCompletedSegments7 = expectedRoute6.lastIndex

        viewModel.observe(order.id)
        viewModel.startForeground(mapEnabled = true)
        runCurrent()
        val actual = viewModel.route

        actual shouldBe expected

        location.value = LocationStatus.Available(start)
        advanceTimeBy(4.seconds)
        runCurrent()
        val actualRoute = viewModel.route
        val actualCompletedSegments = viewModel.completedSegments

        actualRoute shouldBe expectedRoute
        actualCompletedSegments shouldBe expectedCompletedSegments

        location.value = LocationStatus.Available(halfway)
        runCurrent()
        val actualCompletedSegments2 = viewModel.completedSegments
        val actualHalfway = viewModel.route[1].distanceTo(halfway)
        val actualDrop = viewModel.route.drop(2)

        actualCompletedSegments2 shouldBe expectedCompletedSegments2
        actualHalfway shouldBeLessThan expectedHalfway
        actualDrop shouldBe expectedDrop

        location.value = LocationStatus.Available(pickup)
        runCurrent()
        val actualRoute2 = viewModel.route
        val actualCompletedSegments3 = viewModel.completedSegments

        actualRoute2 shouldBe expectedRoute2
        actualCompletedSegments3 shouldBe expectedCompletedSegments3

        routeAvailable = false
        location.value = LocationStatus.Available(deviation)
        advanceTimeBy(4.seconds)
        runCurrent()
        val actualRouteFailed = viewModel.routeFailed
        val actualRoute3 = viewModel.route
        val actualCompletedSegments4 = viewModel.completedSegments

        actualRouteFailed shouldBe expectedRouteFailed
        actualRoute3 shouldBe expectedRoute3
        actualCompletedSegments4 shouldBe expectedCompletedSegments4
        verifySuspend(VerifyMode.exactly(1)) {
            router.findRoute(deviation, delivery, emptyList())
        }

        routeAvailable = true
        viewModel.retryRoute()
        runCurrent()
        val actualRoute4 = viewModel.route
        val actualCompletedSegments5 = viewModel.completedSegments

        actualRoute4 shouldBe expectedRoute4
        actualCompletedSegments5 shouldBe expectedCompletedSegments5
        verifySuspend(VerifyMode.exactly(1)) {
            router.findRoute(deviation, delivery, emptyList())
        }

        viewModel.addWaypoint(waypoint)
        runCurrent()
        val actualWaypoints = viewModel.waypoints
        val actualRoute5 = viewModel.route
        val actualCompletedSegments6 = viewModel.completedSegments

        actualWaypoints shouldBe expectedWaypoints
        actualRoute5 shouldBe expectedRoute5
        actualCompletedSegments6 shouldBe expectedCompletedSegments6

        location.value = LocationStatus.Available(waypoint)
        runCurrent()
        location.value = LocationStatus.Available(delivery)
        runCurrent()
        val actualRoute6 = viewModel.route
        val actualCompletedSegments7 = viewModel.completedSegments

        actualRoute6 shouldBe expectedRoute6
        actualCompletedSegments7 shouldBe expectedCompletedSegments7
    }

    @Test
    fun `should preserve progress and new stops when connectivity returns`() = runTest(dispatcher) {
        val expected = true
        val expectedRoute = emptyList<Coordinates>()
        val expectedRoute2 = listOf(start, pickup, delivery)
        val expectedWaypoints = listOf(waypoint)
        val expectedCompletedSegments = 1
        val expectedDrop = listOf(pickup, delivery)
        val expectedRoute3 = listOf(start, halfway, pickup, waypoint, delivery)
        val expectedCompletedSegments2 = 1

        online.value = false
        location.value = LocationStatus.Available(start)
        viewModel.observe(order.id)
        viewModel.startForeground(mapEnabled = true)
        runCurrent()
        val actual = viewModel.isOffline
        val actualRoute = viewModel.route

        actual shouldBe expected
        actualRoute shouldBe expectedRoute
        verifySuspend(VerifyMode.exactly(0)) {
            router.findRoute(any(), any(), any())
        }

        online.value = true
        runCurrent()
        val actualRoute2 = viewModel.route

        actualRoute2 shouldBe expectedRoute2
        verifySuspend(VerifyMode.exactly(1)) {
            router.findRoute(start, delivery, listOf(pickup))
        }

        online.value = false
        runCurrent()
        location.value = LocationStatus.Available(halfway)
        runCurrent()
        viewModel.addWaypoint(waypoint)
        viewModel.retryRoute()
        runCurrent()
        val actualWaypoints = viewModel.waypoints
        val actualCompletedSegments = viewModel.completedSegments
        val actualDrop = viewModel.route.drop(2)

        actualWaypoints shouldBe expectedWaypoints
        actualCompletedSegments shouldBe expectedCompletedSegments
        actualDrop shouldBe expectedDrop
        verifySuspend(VerifyMode.exactly(0)) {
            router.findRoute(any(), any(), any())
        }

        online.value = true
        runCurrent()
        val actualRoute3 = viewModel.route
        val actualCompletedSegments2 = viewModel.completedSegments

        actualRoute3 shouldBe expectedRoute3
        actualCompletedSegments2 shouldBe expectedCompletedSegments2
        verifySuspend(VerifyMode.exactly(1)) {
            router.findRoute(
                origin = halfway,
                destination = delivery,
                waypoints = listOf(pickup, waypoint),
            )
        }
        verifySuspend(VerifyMode.exactly(0)) {
            router.findRoute(any(), any(), any())
        }
    }

    private companion object {
        val order = SampleDataProvider().provide().first()
        val pickup = order.pickup.coordinates
        val delivery = order.delivery.coordinates
        val waypoint = Coordinates(41.314, 69.300)
        val start = pickup.copy(latitude = pickup.latitude - 0.002)
        val halfway = pickup.copy(latitude = pickup.latitude - 0.001)
        val deviation = pickup.copy(longitude = pickup.longitude - 0.003)
    }
}

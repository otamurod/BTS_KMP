package uz.otamurod.bts.orders.ui.screen.create

import androidx.lifecycle.viewModelScope
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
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
    private lateinit var dispatcher: TestDispatcher
    private lateinit var viewModel: NewOrderViewModel
    private lateinit var location: LocationInteractorApi
    private lateinit var geocoding: GeocodingInteractorApi
    private lateinit var driving: DrivingRouteInteractorApi
    private lateinit var orders: CreateOrderInteractorApi
    private lateinit var connection: InternetConnectionInteractorApi
    private lateinit var locationStatus: MutableStateFlow<LocationStatus>
    private lateinit var online: MutableStateFlow<Boolean>
    private var routeAvailable = true
    private var routeDelay = 0L

    @BeforeTest
    fun setup() {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        locationStatus = MutableStateFlow(LocationStatus.WaitingForFix)
        online = MutableStateFlow(true)
        routeAvailable = true
        routeDelay = 0L
        location = mock()
        geocoding = mock()
        driving = mock()
        orders = mock()
        connection = mock()
        every { location.observe() } returns locationStatus
        every { location.openSettings(any()) } returns Unit
        every { connection.observe() } returns online
        everySuspend { geocoding.search(any(), any()) } calls { (query: String) ->
            if (query == "old search") {
                withContext(NonCancellable) { delay(1000) }
                GeocodedAddress(oldPoint, query, "Tashkent", query)
            } else {
                GeocodedAddress(dropoffPoint, query, "Tashkent", query)
            }
        }
        everySuspend { geocoding.reverse(any()) } returns draggedAddress
        everySuspend { driving.findRoute(any(), any(), any()) } calls { args ->
            val origin: Coordinates = args.arg(0)
            val destination: Coordinates = args.arg(1)
            delay(routeDelay.milliseconds)
            DrivingRoute(listOf(origin, destination), 1850).takeIf { routeAvailable }
        }
        everySuspend { orders.create(any(), any(), 1850) } calls { delay(100.milliseconds) }
        initViewModel()
    }

    @AfterTest
    fun cleanup() {
        viewModel.viewModelScope.cancel()
        dispatcher.scheduler.runCurrent()
        Dispatchers.resetMain()
    }

    private fun initViewModel() {
        viewModel = NewOrderViewModel(
            location = location,
            geocoding = geocoding,
            driving = driving,
            orders = orders,
            connection = connection,
        )
    }

    @Test
    fun `should keep the dragged pickup when older results arrive`() = runTest(dispatcher) {
        val expected = dragPoint
        val expectedCoordinates = dragPoint
        val expectedText = "Dragged street"
        val expectedAwaitingPickupFix = false

        viewModel.startLocation()
        viewModel.edit(OrderMapStop.PICKUP, "old search")
        advanceTimeBy(500.milliseconds)
        viewModel.usePoint(OrderMapStop.PICKUP, dragPoint)
        locationStatus.value = LocationStatus.Available(oldPoint)
        advanceUntilIdle()
        val actual = viewModel.state.pickup.pin
        val actualCoordinates = viewModel.state.pickup.address?.coordinates
        val actualText = viewModel.state.pickup.text
        val actualAwaitingPickupFix = viewModel.state.awaitingPickupFix

        actual shouldBe expected
        actualCoordinates shouldBe expectedCoordinates
        actualText shouldBe expectedText
        actualAwaitingPickupFix shouldBe expectedAwaitingPickupFix
    }

    @Test
    fun `should fill pickup from GPS and save once when confirmed repeatedly`() = runTest(dispatcher) {
        val expected = AddressError.REQUIRED
        val expectedError = AddressError.REQUIRED
        val expectedDistanceMeters = 1850
        val expectedSaved = true
        val expectedAddress = null

        viewModel.confirm()
        val actual = viewModel.state.pickup.error
        val actualError = viewModel.state.delivery.error

        actual shouldBe expected
        actualError shouldBe expectedError

        viewModel.startLocation()
        locationStatus.value = LocationStatus.Available(dragPoint)
        runCurrent()
        viewModel.edit(OrderMapStop.DELIVERY, "Dropoff")
        advanceUntilIdle()
        val actualDistanceMeters = viewModel.state.route?.distanceMeters

        actualDistanceMeters shouldBe expectedDistanceMeters

        viewModel.confirm()
        viewModel.confirm()
        advanceUntilIdle()
        val actualSaved = viewModel.state.saved
        val actualAddress = viewModel.state.pickup.address

        actualSaved shouldBe expectedSaved
        actualAddress shouldBe expectedAddress
        verifySuspend(VerifyMode.exactly(1)) {
            orders.create(
                pickup = pickupStop,
                delivery = deliveryStop,
                distanceMeters = 1850,
            )
        }
        verifySuspend(VerifyMode.exactly(0)) {
            orders.create(any(), any(), any())
        }
    }

    @Test
    fun `should preserve the draft when permission recovers and routing retries`() = runTest(dispatcher) {
        val expected = LocationStatus.Available(oldPoint)
        val expectedCoordinates = dragPoint
        val expectedSubmitError = NewOrderError.ROUTE
        val expectedText = "Dropoff"

        locationStatus.value = LocationStatus.PermissionDenied
        viewModel.startLocation()
        runCurrent()
        viewModel.openSettings()
        viewModel.usePoint(OrderMapStop.PICKUP, dragPoint)
        viewModel.edit(OrderMapStop.DELIVERY, "Dropoff")
        viewModel.stopLocation()
        locationStatus.value = LocationStatus.Available(oldPoint)
        viewModel.startLocation()
        routeAvailable = false
        advanceUntilIdle()
        val actual = viewModel.state.location
        val actualCoordinates = viewModel.state.pickup.address?.coordinates

        actual shouldBe expected
        actualCoordinates shouldBe expectedCoordinates
        verify(VerifyMode.exactly(1)) {
            location.openSettings(LocationStatus.PermissionDenied)
        }

        viewModel.confirm()
        advanceUntilIdle()
        val actualSubmitError = viewModel.state.submitError
        val actualText = viewModel.state.delivery.text

        actualSubmitError shouldBe expectedSubmitError
        actualText shouldBe expectedText
        verifySuspend(VerifyMode.exactly(0)) {
            orders.create(any(), any(), any())
        }

        routeAvailable = true
        viewModel.confirm()
        advanceUntilIdle()
        verifySuspend(VerifyMode.exactly(1)) {
            orders.create(any(), any(), 1850)
        }
    }

    @Test
    fun `should use the latest addresses when reconnecting before an offline save`() = runTest(dispatcher) {
        val expected = true
        val expectedIsOffline = true
        val expectedLoading = false
        val expectedText = "Latest offline edit"
        val expectedPin = dragPoint
        val expectedAddress = null
        val expectedDistanceMeters = 1850
        val expectedDistanceMeters2 = 1850
        val expectedSaved = true

        viewModel.edit(OrderMapStop.DELIVERY, "old search")
        advanceTimeBy(400.milliseconds)
        val actual = viewModel.state.delivery.loading

        actual shouldBe expected
        verifySuspend(VerifyMode.exactly(1)) {
            geocoding.search("old search", any())
        }

        online.value = false
        runCurrent()
        viewModel.edit(OrderMapStop.DELIVERY, "First offline edit")
        viewModel.edit(OrderMapStop.DELIVERY, "Latest offline edit")
        viewModel.usePoint(OrderMapStop.PICKUP, dragPoint)
        viewModel.confirm()
        advanceUntilIdle()
        val actualIsOffline = viewModel.state.isOffline
        val actualLoading = viewModel.state.delivery.loading
        val actualText = viewModel.state.delivery.text
        val actualPin = viewModel.state.pickup.pin
        val actualAddress = viewModel.state.delivery.address

        actualIsOffline shouldBe expectedIsOffline
        actualLoading shouldBe expectedLoading
        actualText shouldBe expectedText
        actualPin shouldBe expectedPin
        actualAddress shouldBe expectedAddress
        verifySuspend(VerifyMode.exactly(0)) {
            geocoding.search(any(), any())
        }
        verifySuspend(VerifyMode.exactly(0)) {
            geocoding.reverse(any())
        }
        verifySuspend(VerifyMode.exactly(0)) {
            driving.findRoute(any(), any(), any())
        }
        verifySuspend(VerifyMode.exactly(0)) {
            orders.create(any(), any(), any())
        }

        online.value = true
        advanceUntilIdle()
        verifySuspend(VerifyMode.exactly(1)) {
            geocoding.search("Latest offline edit", any())
        }
        verifySuspend(VerifyMode.exactly(1)) {
            geocoding.reverse(dragPoint)
        }

        val actualDistanceMeters = viewModel.state.route?.distanceMeters

        actualDistanceMeters shouldBe expectedDistanceMeters
        verifySuspend(VerifyMode.exactly(1)) {
            driving.findRoute(dragPoint, dropoffPoint, emptyList())
        }

        online.value = false
        runCurrent()
        val actualDistanceMeters2 = viewModel.state.route?.distanceMeters

        actualDistanceMeters2 shouldBe expectedDistanceMeters2

        viewModel.confirm()
        advanceUntilIdle()
        val actualSaved = viewModel.state.saved

        actualSaved shouldBe expectedSaved
        verifySuspend(VerifyMode.exactly(1)) {
            orders.create(any(), any(), 1850)
        }
        verifySuspend(VerifyMode.exactly(0)) {
            driving.findRoute(any(), any(), any())
        }
    }

    @Test
    fun `should rebuild the preview without resubmitting when connectivity returns`() = runTest(dispatcher) {
        val expected = NewOrderError.ROUTE
        val expectedSaving = true
        val expectedSaving2 = false
        val expectedSubmitError = null
        val expectedDistanceMeters = 1850

        routeAvailable = false
        viewModel.usePoint(OrderMapStop.PICKUP, dragPoint)
        viewModel.edit(OrderMapStop.DELIVERY, "Dropoff")
        advanceUntilIdle()
        val actual = viewModel.state.submitError

        actual shouldBe expected

        routeAvailable = true
        routeDelay = 1000L
        viewModel.confirm()
        runCurrent()
        val actualSaving = viewModel.state.saving

        actualSaving shouldBe expectedSaving

        online.value = false
        runCurrent()
        val actualSaving2 = viewModel.state.saving
        val actualSubmitError = viewModel.state.submitError

        actualSaving2 shouldBe expectedSaving2
        actualSubmitError shouldBe expectedSubmitError

        online.value = true
        advanceUntilIdle()
        val actualDistanceMeters = viewModel.state.route?.distanceMeters

        actualDistanceMeters shouldBe expectedDistanceMeters
        verifySuspend(VerifyMode.exactly(0)) {
            orders.create(any(), any(), any())
        }
    }

    private companion object {
        val oldPoint = Coordinates(41.29, 69.24)
        val dragPoint = Coordinates(41.28, 69.23)
        val dropoffPoint = Coordinates(41.31, 69.26)
        val pickupStop = OrderStop(
            street = "Dragged street",
            locality = "Tashkent",
            coordinates = dragPoint,
        )
        val deliveryStop = OrderStop(
            street = "Dropoff",
            locality = "Tashkent",
            coordinates = dropoffPoint,
        )
        val draggedAddress = GeocodedAddress(
            coordinates = oldPoint,
            street = "Dragged street",
            locality = "Tashkent",
            formattedAddress = "Dragged street",
        )
    }
}

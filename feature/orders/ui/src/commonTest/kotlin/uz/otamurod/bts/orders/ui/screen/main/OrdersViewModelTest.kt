package uz.otamurod.bts.orders.ui.screen.main

import androidx.lifecycle.viewModelScope
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider
import uz.otamurod.bts.orders.ui.model.OrdersState

@Suppress("UnusedFlow")
@OptIn(ExperimentalCoroutinesApi::class)
class OrdersViewModelTest {
    private lateinit var dispatcher: TestDispatcher
    private lateinit var viewModel: OrdersViewModel
    private lateinit var location: LocationInteractorApi
    private lateinit var interactor: OrdersInteractorApi
    private lateinit var status: MutableStateFlow<LocationStatus>
    private var lastFix: Coordinates? = null

    @BeforeTest
    fun setup() {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        status = MutableStateFlow(LocationStatus.Available(coordinates))
        lastFix = null
        location = mock()
        interactor = mock()
        every { location.observe() } returns status
        every { interactor.observeOrdersRanked(any()) } calls { (coordinates: Flow<Coordinates?>) ->
            flow {
                coordinates.collect {
                    lastFix = it
                    emit(orders)
                }
            }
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
        viewModel = OrdersViewModel(interactor, location)
    }

    @Test
    fun `should stop collecting location when the list backgrounds`() = runTest(dispatcher) {
        val expected = 0

        viewModel.startForeground()
        runCurrent()
        viewModel.stopForeground()
        runCurrent()
        val actual = status.subscriptionCount.value

        actual shouldBe expected
    }

    @Test
    fun `should collect location once when the list returns to the foreground`() = runTest(dispatcher) {
        val expected = 1

        viewModel.startForeground()
        runCurrent()
        viewModel.stopForeground()
        runCurrent()
        viewModel.startForeground()
        runCurrent()
        viewModel.onPermissionResult(true)
        runCurrent()
        val actual = status.subscriptionCount.value

        actual shouldBe expected
        verify(VerifyMode.exactly(2)) { location.observe() }
    }

    @Test
    fun `should ignore a late grant when the list is stopped`() = runTest(dispatcher) {
        val expected = 0

        viewModel.startForeground()
        runCurrent()
        viewModel.stopForeground()
        viewModel.onPermissionResult(true)
        runCurrent()
        val actual = status.subscriptionCount.value

        actual shouldBe expected
        verify(VerifyMode.exactly(1)) { location.observe() }
    }

    @Test
    fun `should discard the previous fix when permission is revoked`() = runTest(dispatcher) {
        val expected = coordinates
        val expectedLastFix = null
        val expectedLocationStatus = LocationStatus.PermissionDenied
        val expectedValue = 0

        viewModel.startForeground()
        runCurrent()
        val actual = lastFix

        actual shouldBe expected

        viewModel.onPermissionResult(false)
        runCurrent()
        val actualLastFix = lastFix

        actualLastFix shouldBe expectedLastFix

        val actualLocationStatus = viewModel.locationStatus
        val actualValue = status.subscriptionCount.value

        actualLocationStatus shouldBe expectedLocationStatus
        actualValue shouldBe expectedValue
    }

    @Test
    fun `should apply the latest query when the debounce expires`() = runTest(dispatcher) {
        val expected = OrdersState.Ready(orders, orders.size)
        val matchingOrders = orders.filter { it.number == "F15002" }
        val expectedState = OrdersState.Ready(matchingOrders, orders.size)

        viewModel.updateSearchQuery("F15001")
        advanceTimeBy(200.milliseconds)
        viewModel.updateSearchQuery("  f15002  ")
        advanceTimeBy(299.milliseconds)
        runCurrent()
        val actual = viewModel.state

        actual shouldBe expected

        advanceTimeBy(1.milliseconds)
        runCurrent()
        val actualState = viewModel.state

        actualState shouldBe expectedState
    }

    private companion object {
        val coordinates = Coordinates(41.30, 69.25)
        val orders = SampleDataProvider().provide().take(2)
    }
}

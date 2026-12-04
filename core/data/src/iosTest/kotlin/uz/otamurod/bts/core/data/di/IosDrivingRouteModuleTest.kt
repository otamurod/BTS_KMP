package uz.otamurod.bts.core.data.di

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import uz.otamurod.bts.core.data.routing.IosDrivingRoute
import uz.otamurod.bts.core.data.routing.IosDrivingRouteProvider
import uz.otamurod.bts.core.data.routing.IosRoutePoint
import uz.otamurod.bts.core.data.routing.IosRouteRequest
import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute

@OptIn(ExperimentalCoroutinesApi::class)
class IosDrivingRouteModuleTest {
    private lateinit var dispatcher: TestDispatcher
    private lateinit var provider: IosDrivingRouteProvider
    private lateinit var request: IosRouteRequest
    private lateinit var koinApplication: KoinApplication
    private lateinit var router: DrivingRouteInteractorApi
    private lateinit var callback: (IosDrivingRoute?) -> Unit

    @BeforeTest
    fun setup() {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        provider = mock()
        request = mock()
        every { request.cancel() } returns Unit
        every { provider.requestRoute(any(), any()) } calls { args ->
            callback = args.arg(1)
            request
        }

        initInteractor()
    }

    @AfterTest
    fun cleanup() {
        koinApplication.close()
        dispatcher.scheduler.runCurrent()
        Dispatchers.resetMain()
    }

    private fun initInteractor() {
        koinApplication = koinApplication {
            modules(
                coreDataModule,
                iosDrivingRouteModule(provider),
            )
        }

        router = koinApplication.koin.get()
    }

    @Test
    fun `should map route geometry and distance when the provider completes`() = runTest(dispatcher) {
        val expected = expectedRoute

        val result = async {
            router.findRoute(
                origin = pickup,
                destination = delivery,
                waypoints = listOf(waypoint),
            )
        }
        runCurrent()
        callback(nativeRoute)
        val actual = result.await()

        actual shouldBe expected
        verify(VerifyMode.exactly(1)) {
            provider.requestRoute(
                points = listOf(
                    nativePickup,
                    nativeWaypoint,
                    nativeDelivery,
                ),
                onResult = any(),
            )
        }
    }

    @Test
    fun `should cancel the native request when the interactor is cancelled`() = runTest(dispatcher) {
        val expected = true

        val result = async {
            router.findRoute(
                origin = pickup,
                destination = delivery,
                waypoints = listOf(waypoint),
            )
        }
        runCurrent()
        result.cancelAndJoin()
        callback(nativeRoute)
        val actual = result.isCancelled

        actual shouldBe expected
        verify(VerifyMode.exactly(1)) {
            request.cancel()
        }
    }

    private companion object {
        val pickup = Coordinates(41.3111, 69.2797)
        val delivery = Coordinates(41.305, 69.281)
        val waypoint = Coordinates(41.310, 69.280)
        val nativeWaypoint = IosRoutePoint(
            latitude = waypoint.latitude,
            longitude = waypoint.longitude,
        )
        val nativePickup = IosRoutePoint(
            latitude = pickup.latitude,
            longitude = pickup.longitude,
        )
        val nativeDelivery = IosRoutePoint(
            latitude = delivery.latitude,
            longitude = delivery.longitude,
        )
        val expectedRoute = DrivingRoute(
            geometry = listOf(pickup, waypoint, delivery),
            distanceMeters = 1100,
        )
        val nativeRoute = IosDrivingRoute(
            geometry = listOf(nativePickup, nativeWaypoint, nativeDelivery),
            distanceMeters = 1100,
        )
    }
}

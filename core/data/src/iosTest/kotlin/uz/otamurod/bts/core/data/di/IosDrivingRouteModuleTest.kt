package uz.otamurod.bts.core.data.di

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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
    private val pickup = Coordinates(41.3111, 69.2797)
    private val delivery = Coordinates(41.305, 69.281)
    private val waypoint = Coordinates(41.310, 69.280)
    private val nativeWaypoint = IosRoutePoint(waypoint.latitude, waypoint.longitude)
    private val nativePickup = IosRoutePoint(pickup.latitude, pickup.longitude)
    private val nativeDelivery = IosRoutePoint(delivery.latitude, delivery.longitude)
    private val nativeRoute = IosDrivingRoute(
        geometry = listOf(nativePickup, nativeWaypoint, nativeDelivery),
        distanceMeters = 1100,
    )

    @Test
    fun mapsRouteGeometryAndDistanceThroughKoin() = runTest {
        withRouting { router, provider ->
            val result = async { router.findRoute(pickup, delivery, listOf(waypoint)) }
            runCurrent()

            assertEquals(listOf(nativePickup, nativeWaypoint, nativeDelivery), provider.routePoints)
            provider.complete(nativeRoute)

            assertEquals(DrivingRoute(listOf(pickup, waypoint, delivery), 1100), result.await())
        }
    }

    @Test
    fun cancellingTheInteractorCancelsTheNativeRequest() = runTest {
        withRouting { router, provider ->
            val result = async { router.findRoute(pickup, delivery, listOf(waypoint)) }
            runCurrent()

            result.cancelAndJoin()
            assertEquals(1, provider.cancellations)

            provider.complete(nativeRoute)
            assertTrue(result.isCancelled)
        }
    }

    private suspend fun TestScope.withRouting(
        test: suspend (DrivingRouteInteractorApi, TestDrivingRouteProvider) -> Unit,
    ) {
        val provider = TestDrivingRouteProvider()
        val application = koinApplication {
            modules(coreDataModule, iosDrivingRouteModule(provider))
        }
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            test(application.koin.get(), provider)
        } finally {
            Dispatchers.resetMain()
            application.close()
        }
    }

    private class TestDrivingRouteProvider : IosDrivingRouteProvider {
        lateinit var routePoints: List<IosRoutePoint>
            private set
        var cancellations = 0
            private set
        private lateinit var onResult: (IosDrivingRoute?) -> Unit

        override fun requestRoute(
            points: List<IosRoutePoint>,
            onResult: (IosDrivingRoute?) -> Unit,
        ): IosRouteRequest {
            routePoints = points
            this.onResult = onResult
            return IosRouteRequest { cancellations++ }
        }

        fun complete(route: IosDrivingRoute) {
            onResult(route)
        }
    }
}

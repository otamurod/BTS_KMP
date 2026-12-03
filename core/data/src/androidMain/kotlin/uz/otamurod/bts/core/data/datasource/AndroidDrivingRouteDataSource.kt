package uz.otamurod.bts.core.data.datasource

import com.yandex.mapkit.RequestPoint
import com.yandex.mapkit.RequestPointType
import com.yandex.mapkit.directions.DirectionsFactory
import com.yandex.mapkit.directions.driving.DrivingOptions
import com.yandex.mapkit.directions.driving.DrivingRouterType
import com.yandex.mapkit.directions.driving.DrivingSession
import com.yandex.mapkit.directions.driving.VehicleOptions
import com.yandex.mapkit.geometry.Point
import com.yandex.runtime.Error
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute
import com.yandex.mapkit.directions.driving.DrivingRoute as NativeDrivingRoute

internal class AndroidDrivingRouteDataSource : DrivingRouteDataSourceApi {
    private val router by lazy {
        DirectionsFactory.getInstance().createDrivingRouter(DrivingRouterType.COMBINED)
    }

    override suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates>,
    ): DrivingRoute? = withContext(Dispatchers.Main.immediate) {
        var request: RouteRequest? = null

        try {
            suspendCancellableCoroutine { continuation ->
                request = RouteRequest(continuation).also {
                    it.session = router.requestRoutes(
                        (listOf(origin) + waypoints + destination).map { it.toRequestPoint() },
                        DrivingOptions().setRoutesCount(1),
                        VehicleOptions(),
                        it,
                    )
                }
            }
        } finally {
            request?.cancel()
        }
    }

    // Keep the listener alive for the whole request. MapKit holds it weakly.
    private class RouteRequest(
        private val continuation: CancellableContinuation<DrivingRoute?>,
    ) : DrivingSession.DrivingRouteListener {
        lateinit var session: DrivingSession

        override fun onDrivingRoutes(routes: MutableList<NativeDrivingRoute>) {
            if (!continuation.isActive) {
                return
            }

            val result = routes.firstOrNull()?.let { route ->
                DrivingRoute(
                    geometry = route.geometry.points.map {
                        Coordinates(it.latitude, it.longitude)
                    },
                    distanceMeters = route
                        .metadata
                        .weight
                        .distance
                        .value
                        .roundToInt(),
                )
            }

            continuation.resume(result)
        }

        override fun onDrivingRoutesError(p0: Error) {
            if (continuation.isActive) {
                continuation.resume(null)
            }
        }

        fun cancel() {
            session.cancel()
        }
    }

    private fun Coordinates.toRequestPoint(): RequestPoint = RequestPoint(
        Point(latitude, longitude),
        RequestPointType.WAYPOINT,
        null,
        null,
        null,
    )
}

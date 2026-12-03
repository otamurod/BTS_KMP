package uz.otamurod.bts.core.data.datasource

import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import uz.otamurod.bts.core.data.routing.IosDrivingRouteProvider
import uz.otamurod.bts.core.data.routing.IosRoutePoint
import uz.otamurod.bts.core.data.routing.IosRouteRequest
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute

internal class IosDrivingRouteDataSource(
    private val provider: IosDrivingRouteProvider,
) : DrivingRouteDataSourceApi {
    override suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates>,
    ): DrivingRoute? = withContext(Dispatchers.Main.immediate) {
        var request: IosRouteRequest? = null

        try {
            suspendCancellableCoroutine { continuation ->
                request = provider.requestRoute(
                    points = (listOf(origin) + waypoints + destination).map(Coordinates::toIosRoutePoint),
                ) { route ->
                    if (continuation.isActive) {
                        continuation.resume(
                            route?.let {
                                DrivingRoute(
                                    geometry = it.geometry.map { point ->
                                        Coordinates(point.latitude, point.longitude)
                                    },
                                    distanceMeters = it.distanceMeters,
                                )
                            },
                        )
                    }
                }
            }
        } finally {
            request?.cancel()
        }
    }
}

private fun Coordinates.toIosRoutePoint() = IosRoutePoint(latitude, longitude)

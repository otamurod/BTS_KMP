package uz.otamurod.bts.core.data.datasource

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute

internal fun interface DrivingRouteDataSourceApi {
    suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates>,
    ): DrivingRoute?
}

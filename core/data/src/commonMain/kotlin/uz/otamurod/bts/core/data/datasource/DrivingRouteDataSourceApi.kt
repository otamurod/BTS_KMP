package uz.otamurod.bts.core.data.datasource

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute

/**
 * Requests driving routes from the platform map SDK.
 */
internal fun interface DrivingRouteDataSourceApi {
    /**
     * Finds a route from [origin] to [destination] via ordered [waypoints], or returns null if unavailable.
     */
    suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates>,
    ): DrivingRoute?
}

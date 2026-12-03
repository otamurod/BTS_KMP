package uz.otamurod.bts.core.domain.repository

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute

/**
 * Provides driving routes for the lifetime of the calling coroutine.
 */
interface DrivingRouteRepositoryApi {
    /**
     * Finds a route from [origin] to [destination] via ordered [waypoints], or returns null if unavailable.
     */
    suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates>,
    ): DrivingRoute?
}

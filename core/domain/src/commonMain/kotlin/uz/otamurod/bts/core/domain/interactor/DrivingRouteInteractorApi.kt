package uz.otamurod.bts.core.domain.interactor

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute

/**
 * Requests driving routes. Cancelling the caller cancels the request.
 */
interface DrivingRouteInteractorApi {
    /**
     * Finds a route from [origin] to [destination] via ordered [waypoints], or returns null if unavailable.
     */
    suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates> = emptyList(),
    ): DrivingRoute?
}

package uz.otamurod.bts.core.domain.interactor

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute

/** Requests a road route. Cancelling the caller cancels the native request. */
interface DrivingRouteInteractorApi {
    suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates> = emptyList(),
    ): DrivingRoute?
}

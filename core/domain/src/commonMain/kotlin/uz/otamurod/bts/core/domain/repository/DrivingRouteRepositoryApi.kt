package uz.otamurod.bts.core.domain.repository

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute

/** Supplies a road route and ties the request to the caller's coroutine. */
interface DrivingRouteRepositoryApi {
    suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates>,
    ): DrivingRoute?
}

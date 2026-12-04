package uz.otamurod.bts.core.data.interactor

import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute
import uz.otamurod.bts.core.domain.repository.DrivingRouteRepositoryApi

internal class DrivingRouteInteractor(
    private val repository: DrivingRouteRepositoryApi,
) : DrivingRouteInteractorApi {
    override suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates>,
    ): DrivingRoute? = repository.findRoute(origin, destination, waypoints)
}

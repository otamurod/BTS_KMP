package uz.otamurod.bts.core.data.repository

import uz.otamurod.bts.core.data.datasource.DrivingRouteDataSourceApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.DrivingRoute
import uz.otamurod.bts.core.domain.repository.DrivingRouteRepositoryApi

internal class DrivingRouteRepository(
    private val dataSource: DrivingRouteDataSourceApi,
) : DrivingRouteRepositoryApi {
    override suspend fun findRoute(
        origin: Coordinates,
        destination: Coordinates,
        waypoints: List<Coordinates>,
    ): DrivingRoute? = dataSource.findRoute(origin, destination, waypoints)
}

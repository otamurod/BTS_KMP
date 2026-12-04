package uz.otamurod.bts.core.data.repository

import uz.otamurod.bts.core.data.datasource.GeocodingDataSourceApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.repository.GeocodingRepositoryApi

internal class GeocodingRepository(
    private val dataSource: GeocodingDataSourceApi,
) : GeocodingRepositoryApi {
    override suspend fun search(query: String, near: Coordinates) = dataSource.search(query, near)

    override suspend fun reverse(point: Coordinates) = dataSource.reverse(point)
}

package uz.otamurod.bts.core.data.interactor

import uz.otamurod.bts.core.domain.interactor.GeocodingInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.repository.GeocodingRepositoryApi

internal class GeocodingInteractor(
    private val repository: GeocodingRepositoryApi,
) : GeocodingInteractorApi {
    override suspend fun search(
        query: String,
        near: Coordinates,
    ) = repository.search(query, near)

    override suspend fun reverse(point: Coordinates) = repository.reverse(point)
}

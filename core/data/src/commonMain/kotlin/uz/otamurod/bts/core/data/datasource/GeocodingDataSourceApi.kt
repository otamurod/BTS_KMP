package uz.otamurod.bts.core.data.datasource

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.GeocodedAddress

/**
 * Looks up addresses through the platform map SDK.
 */
internal interface GeocodingDataSourceApi {
    /**
     * Finds an address matching [query], biased toward [near], or returns null if unresolved.
     */
    suspend fun search(query: String, near: Coordinates): GeocodedAddress?

    /**
     * Finds an address for [point], or returns null if unresolved.
     */
    suspend fun reverse(point: Coordinates): GeocodedAddress?
}

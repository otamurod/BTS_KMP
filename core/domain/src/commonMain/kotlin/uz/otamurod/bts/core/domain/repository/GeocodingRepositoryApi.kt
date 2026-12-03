package uz.otamurod.bts.core.domain.repository

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.GeocodedAddress

/**
 * Supplies address lookups for the shared order flow.
 */
interface GeocodingRepositoryApi {
    /**
     * Finds an address matching [query], biased toward [near], or returns null if unresolved.
     */
    suspend fun search(query: String, near: Coordinates): GeocodedAddress?

    /**
     * Finds an address for [point], or returns null if unresolved.
     */
    suspend fun reverse(point: Coordinates): GeocodedAddress?
}

package uz.otamurod.bts.core.domain.interactor

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.GeocodedAddress

/**
 * Resolves addresses from text or coordinates.
 */
interface GeocodingInteractorApi {
    /**
     * Finds an address matching [query], biased toward [near], or returns null if unresolved.
     */
    suspend fun search(query: String, near: Coordinates): GeocodedAddress?

    /**
     * Finds an address for [point], or returns null if unresolved.
     */
    suspend fun reverse(point: Coordinates): GeocodedAddress?
}

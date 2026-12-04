package uz.otamurod.bts.core.data.geocoding

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.GeocodedAddress

/** Main-thread geocoding service supplied by the native iOS host. */
interface IosGeocodingProvider {
    fun search(query: String, near: Coordinates, onResult: (GeocodedAddress?) -> Unit): IosGeocodingRequest
    fun reverse(point: Coordinates, onResult: (GeocodedAddress?) -> Unit): IosGeocodingRequest
}

fun interface IosGeocodingRequest {
    fun cancel()
}

package uz.otamurod.bts.core.data.datasource

import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import uz.otamurod.bts.core.data.geocoding.IosGeocodingProvider
import uz.otamurod.bts.core.data.geocoding.IosGeocodingRequest
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.GeocodedAddress

internal class IosGeocodingDataSource(
    private val provider: IosGeocodingProvider,
) : GeocodingDataSourceApi {
    override suspend fun search(query: String, near: Coordinates) = request {
        provider.search(query, near, it)
    }

    override suspend fun reverse(point: Coordinates) = request {
        provider.reverse(point, it)
    }

    private suspend fun request(
        submit: ((GeocodedAddress?) -> Unit) -> IosGeocodingRequest,
    ): GeocodedAddress? = withContext(Dispatchers.Main.immediate) {
        var request: IosGeocodingRequest? = null

        try {
            suspendCancellableCoroutine { continuation ->
                request = submit {
                    if (continuation.isActive) {
                        continuation.resume(it)
                    }
                }
            }
        } finally {
            request?.cancel()
        }
    }
}

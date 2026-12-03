package uz.otamurod.bts.core.data.datasource

import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.search.Address.Component
import com.yandex.mapkit.search.Response
import com.yandex.mapkit.search.SearchFactory
import com.yandex.mapkit.search.SearchManagerType
import com.yandex.mapkit.search.SearchOptions
import com.yandex.mapkit.search.SearchType
import com.yandex.mapkit.search.Session
import com.yandex.mapkit.search.ToponymObjectMetadata
import com.yandex.runtime.Error
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.GeocodedAddress

internal class AndroidGeocodingDataSource : GeocodingDataSourceApi {
    private val manager by lazy {
        SearchFactory
            .getInstance()
            .createSearchManager(SearchManagerType.COMBINED)
    }

    override suspend fun search(
        query: String,
        near: Coordinates,
    ): GeocodedAddress? = request { options, listener ->
        manager.submit(
            query,
            Geometry.fromPoint(Point(near.latitude, near.longitude)),
            options,
            listener,
        )
    }

    override suspend fun reverse(point: Coordinates): GeocodedAddress? = request { options, listener ->
        manager.submit(
            Point(point.latitude, point.longitude),
            17,
            options,
            listener,
        )
    }

    private suspend fun request(
        submit: (SearchOptions, Session.SearchListener) -> Session,
    ): GeocodedAddress? = withContext(Dispatchers.Main.immediate) {
        var request: GeocodingRequest? = null

        try {
            suspendCancellableCoroutine { continuation ->
                val options = SearchOptions().setSearchTypes(SearchType.GEO.value)

                request = GeocodingRequest(continuation).also {
                    it.session = submit(options, it)
                }
            }
        } finally {
            request?.session?.cancel()
        }
    }

    // Keep the search listener alive until MapKit responds or the caller cancels.
    private inner class GeocodingRequest(
        private val continuation: CancellableContinuation<GeocodedAddress?>,
    ) : Session.SearchListener {
        var session: Session? = null

        override fun onSearchResponse(response: Response) {
            if (continuation.isActive) {
                continuation.resume(response.firstAddress())
            }
        }

        override fun onSearchError(error: Error) {
            if (continuation.isActive) {
                continuation.resume(null)
            }
        }
    }

    private fun Response.firstAddress(): GeocodedAddress? = collection.children.firstNotNullOfOrNull { item ->
        val obj = item.obj ?: return@firstNotNullOfOrNull null
        val point = obj.geometry.firstNotNullOfOrNull { it.point } ?: return@firstNotNullOfOrNull null
        val address = obj.metadataContainer
            .getItem(ToponymObjectMetadata::class.java)
            ?.address
            ?: return@firstNotNullOfOrNull null

        GeocodedAddress(
            coordinates = Coordinates(point.latitude, point.longitude),
            street = obj.name ?: address.formattedAddress,
            locality = address.components.firstOrNull {
                Component.Kind.LOCALITY in it.kinds
            }?.name.orEmpty(),
            formattedAddress = address.formattedAddress,
        )
    }
}

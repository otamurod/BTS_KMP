package uz.otamurod.bts.core.data.routing

/** Swift host's driving-route service. Calls and callbacks run on the main thread. */
interface IosDrivingRouteProvider {
    fun requestRoute(
        points: List<IosRoutePoint>,
        onResult: (IosDrivingRoute?) -> Unit,
    ): IosRouteRequest
}

/** A native request that can be cancelled on the main thread. */
fun interface IosRouteRequest {
    fun cancel()
}

/** Coordinates exchanged with the Swift routing service. */
data class IosRoutePoint(
    val latitude: Double,
    val longitude: Double,
)

/** Routing geometry in travel order with its total distance in meters. */
data class IosDrivingRoute(
    val geometry: List<IosRoutePoint>,
    val distanceMeters: Int,
)

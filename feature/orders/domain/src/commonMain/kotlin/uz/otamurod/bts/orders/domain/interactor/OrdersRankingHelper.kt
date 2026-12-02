package uz.otamurod.bts.orders.domain.interactor

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.orders.domain.model.Order

/** Ranks orders by distance to pickup, falling back to the newest first when location is unavailable. */
object OrdersRankingHelper {
    fun rank(
        orders: List<Order>,
        deviceCoordinates: Coordinates?,
    ): List<Order> {
        if (deviceCoordinates == null) {
            return orders.sortedWith(
                compareByDescending<Order> { it.createdAtMillis }.thenBy { it.id },
            )
        }

        return orders.sortedWith(
            compareBy<Order> { order ->
                distanceMeters(from = deviceCoordinates, to = order.pickup.coordinates)
            }.thenByDescending { it.createdAtMillis }.thenBy { it.id },
        )
    }

    private fun distanceMeters(from: Coordinates, to: Coordinates): Double {
        // Haversine computes the great-circle distance on Earth's surface from latitude and longitude.
        val latitudeDelta = (to.latitude - from.latitude).toRadians()
        val longitudeDelta = (to.longitude - from.longitude).toRadians()
        val arc = sin(latitudeDelta / 2).pow(2) +
            cos(from.latitude.toRadians()) * cos(to.latitude.toRadians()) * sin(longitudeDelta / 2).pow(2)
        return 2 * EARTH_RADIUS_METERS * asin(sqrt(arc.coerceIn(0.0, 1.0)))
    }

    private fun Double.toRadians(): Double = this * kotlin.math.PI / 180.0

    private const val EARTH_RADIUS_METERS = 6_371_000
}

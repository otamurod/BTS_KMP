package uz.otamurod.bts.orders.domain.interactor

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
                deviceCoordinates.distanceTo(order.pickup.coordinates)
            }.thenByDescending { it.createdAtMillis }.thenBy { it.id },
        )
    }
}

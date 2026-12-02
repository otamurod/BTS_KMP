package uz.otamurod.bts.orders.data.mapper

import uz.otamurod.bts.database.OrderEntity
import uz.otamurod.bts.database.StopEntity
import uz.otamurod.bts.orders.domain.model.Coordinates
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.model.OrderStop

internal object OrderDbMapper {
    class BusinessModel(private val row: OrderEntity) {
        fun invoke() = Order(
            id = row.id,
            number = row.number,
            createdAtMillis = row.createdAtMillis,
            pickup = stop(row.pickup),
            delivery = stop(row.delivery),
            distanceMeters = row.distanceMeters,
        )

        private fun stop(value: StopEntity) = OrderStop(
            street = value.street,
            locality = value.locality,
            coordinates = Coordinates(
                latitude = value.latitude,
                longitude = value.longitude,
            ),
        )
    }

    class Entity(private val order: Order) {
        fun invoke() = OrderEntity(
            id = order.id,
            number = order.number,
            createdAtMillis = order.createdAtMillis,
            pickup = stop(order.pickup),
            delivery = stop(order.delivery),
            distanceMeters = order.distanceMeters,
        )

        private fun stop(value: OrderStop) = StopEntity(
            street = value.street,
            locality = value.locality,
            latitude = value.coordinates.latitude,
            longitude = value.coordinates.longitude,
        )
    }
}

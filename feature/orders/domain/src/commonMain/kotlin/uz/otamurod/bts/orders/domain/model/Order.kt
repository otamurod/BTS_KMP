package uz.otamurod.bts.orders.domain.model

import uz.otamurod.bts.core.domain.model.Coordinates

data class Order(
    val id: String,
    val number: String,
    val createdAtMillis: Long,
    val pickup: OrderStop,
    val delivery: OrderStop,
    val distanceMeters: Int,
)

data class OrderStop(
    val street: String,
    val locality: String,
    val coordinates: Coordinates,
)

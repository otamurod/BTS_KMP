package uz.otamurod.bts.orders.domain.interactor

import uz.otamurod.bts.orders.domain.model.OrderStop

/**
 * Validates and saves new orders.
 */
interface CreateOrderInteractorApi {
    /**
     * Creates an order from distinct [pickup] and [delivery] stops and a positive [distanceMeters] in meters.
     */
    suspend fun create(
        pickup: OrderStop,
        delivery: OrderStop,
        distanceMeters: Int,
    )
}

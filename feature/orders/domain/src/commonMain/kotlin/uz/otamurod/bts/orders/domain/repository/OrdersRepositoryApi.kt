package uz.otamurod.bts.orders.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.model.OrderStop

/**
 * Stores and observes orders in the local data store.
 */
interface OrdersRepositoryApi {
    /**
     * Emits the stored order list and subsequent changes.
     */
    fun observeOrders(): Flow<List<Order>>

    /**
     * Emits changes to the order with local [id], or null when it is missing.
     */
    fun observeOrder(id: String): Flow<Order?>

    /**
     * Stores an [order] with its supplied ID and number.
     */
    suspend fun insert(order: Order)

    /**
     * Saves [pickup], [delivery], and [distanceMeters] with a new ID and order number.
     */
    suspend fun create(
        pickup: OrderStop,
        delivery: OrderStop,
        distanceMeters: Int,
    )
}

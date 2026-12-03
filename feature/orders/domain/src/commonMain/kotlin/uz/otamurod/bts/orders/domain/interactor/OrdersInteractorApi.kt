package uz.otamurod.bts.orders.domain.interactor

import kotlinx.coroutines.flow.Flow
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.orders.domain.model.Order

/**
 * Reads and saves orders for the app.
 */
interface OrdersInteractorApi {
    /**
     * Emits the stored order list and subsequent changes.
     */
    fun observeOrders(): Flow<List<Order>>

    /**
     * Ranks orders by distance from [deviceCoordinates] to pickup.
     * A null location puts the newest orders first.
     */
    fun observeOrdersRanked(deviceCoordinates: Flow<Coordinates?>): Flow<List<Order>>

    /**
     * Emits changes to the order with local [id], or null when it is missing.
     */
    fun observeOrder(id: String): Flow<Order?>

    /**
     * Stores an [order] with its supplied ID and number.
     */
    suspend fun insert(order: Order)
}

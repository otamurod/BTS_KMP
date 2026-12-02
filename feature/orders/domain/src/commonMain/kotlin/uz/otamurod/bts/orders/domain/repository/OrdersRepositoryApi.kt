package uz.otamurod.bts.orders.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.otamurod.bts.orders.domain.model.Order

interface OrdersRepositoryApi {
    fun observeOrders(): Flow<List<Order>>
    fun observeOrder(id: String): Flow<Order?>
    suspend fun insert(order: Order)
}

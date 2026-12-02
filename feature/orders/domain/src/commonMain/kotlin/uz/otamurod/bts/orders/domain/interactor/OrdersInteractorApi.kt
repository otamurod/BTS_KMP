package uz.otamurod.bts.orders.domain.interactor

import kotlinx.coroutines.flow.Flow
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.orders.domain.model.Order

interface OrdersInteractorApi {
    fun observeOrders(): Flow<List<Order>>
    fun observeOrdersRanked(deviceCoordinates: Flow<Coordinates?>): Flow<List<Order>>
    fun observeOrder(id: String): Flow<Order?>
    suspend fun insert(order: Order)
}

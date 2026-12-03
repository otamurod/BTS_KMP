package uz.otamurod.bts.orders.data.repository

import uz.otamurod.bts.orders.data.datasource.OrderDbDataSource
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.domain.repository.OrdersRepositoryApi

internal class OrdersRepository(
    private val dbDataSource: OrderDbDataSource,
) : OrdersRepositoryApi {
    override fun observeOrders() = dbDataSource.observeOrders()

    override fun observeOrder(id: String) = dbDataSource.observeOrder(id)

    override suspend fun insert(order: Order) = dbDataSource.insert(order)

    override suspend fun create(
        pickup: OrderStop,
        delivery: OrderStop,
        distanceMeters: Int,
    ) = dbDataSource.create(pickup, delivery, distanceMeters)
}

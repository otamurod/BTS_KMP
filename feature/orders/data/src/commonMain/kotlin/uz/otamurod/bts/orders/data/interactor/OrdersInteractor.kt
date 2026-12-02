package uz.otamurod.bts.orders.data.interactor

import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.repository.OrdersRepositoryApi

internal class OrdersInteractor(
    private val repository: OrdersRepositoryApi,
) : OrdersInteractorApi {

    override fun observeOrders() = repository.observeOrders()

    override fun observeOrder(id: String) = repository.observeOrder(id)

    override suspend fun insert(order: Order) = repository.insert(order)
}

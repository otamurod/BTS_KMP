package uz.otamurod.bts.orders.data.interactor

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.domain.interactor.OrdersRankingHelper
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.repository.OrdersRepositoryApi

internal class OrdersInteractor(
    private val repository: OrdersRepositoryApi,
) : OrdersInteractorApi {

    override fun observeOrders() = repository.observeOrders()

    override fun observeOrdersRanked(deviceCoordinates: Flow<Coordinates?>): Flow<List<Order>> = combine(
        flow = repository.observeOrders(),
        flow2 = deviceCoordinates,
        transform = OrdersRankingHelper::rank,
    )

    override fun observeOrder(id: String) = repository.observeOrder(id)

    override suspend fun insert(order: Order) = repository.insert(order)
}

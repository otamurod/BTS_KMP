package uz.otamurod.bts.orders.data.interactor

import uz.otamurod.bts.orders.domain.interactor.CreateOrderInteractorApi
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.domain.repository.OrdersRepositoryApi

internal class CreateOrderInteractor(
    private val repository: OrdersRepositoryApi,
) : CreateOrderInteractorApi {
    override suspend fun create(
        pickup: OrderStop,
        delivery: OrderStop,
        distanceMeters: Int,
    ) {
        require(pickup.street.isNotBlank() && delivery.street.isNotBlank())
        require(pickup.coordinates != delivery.coordinates && distanceMeters > 0)

        repository.create(pickup, delivery, distanceMeters)
    }
}

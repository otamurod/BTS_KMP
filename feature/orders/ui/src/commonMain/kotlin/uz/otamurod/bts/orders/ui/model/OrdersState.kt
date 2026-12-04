package uz.otamurod.bts.orders.ui.model

import uz.otamurod.bts.orders.domain.model.Order

sealed interface OrdersState {
    data object Loading : OrdersState
    data object Failed : OrdersState
    data class Ready(
        val orders: List<Order>,
        val totalCount: Int,
    ) : OrdersState
}

package uz.otamurod.bts.orders.ui.model

import uz.otamurod.bts.orders.domain.model.Order

sealed interface OrderDetailState {
    data object Loading : OrderDetailState
    data object Failed : OrderDetailState
    data object Missing : OrderDetailState
    data class Ready(val order: Order) : OrderDetailState
}

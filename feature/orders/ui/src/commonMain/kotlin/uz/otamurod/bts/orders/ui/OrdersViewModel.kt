package uz.otamurod.bts.orders.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.ui.model.OrdersState

class OrdersViewModel(
    interactor: OrdersInteractorApi,
) : ViewModel() {
    var state by mutableStateOf<OrdersState>(OrdersState.Loading)
        private set

    init {
        viewModelScope.launch {
            interactor.observeOrders().catch {
                state = OrdersState.Failed
            }.collect {
                state = OrdersState.Ready(it)
            }
        }
    }
}

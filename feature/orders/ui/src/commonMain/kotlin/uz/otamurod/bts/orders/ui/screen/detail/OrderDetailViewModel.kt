package uz.otamurod.bts.orders.ui.screen.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi
import uz.otamurod.bts.orders.ui.model.OrderDetailState

class OrderDetailViewModel(
    private val interactor: OrdersInteractorApi,
) : ViewModel() {
    var state by mutableStateOf<OrderDetailState>(OrderDetailState.Loading)
        private set

    private var orderId: String? = null
    private var observationJob: Job? = null

    fun observe(id: String) {
        if (orderId == id && observationJob?.isActive == true) {
            return
        }
        orderId = id
        retry()
    }

    fun retry() {
        val id = orderId ?: return

        observationJob?.cancel()
        state = OrderDetailState.Loading

        observationJob = viewModelScope.launch {
            interactor.observeOrder(id).catch {
                state = OrderDetailState.Failed
            }.collect { order ->
                state = if (order == null) {
                    OrderDetailState.Missing
                } else {
                    OrderDetailState.Ready(order)
                }
            }
        }
    }
}

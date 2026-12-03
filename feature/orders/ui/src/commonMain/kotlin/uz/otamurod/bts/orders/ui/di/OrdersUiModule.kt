package uz.otamurod.bts.orders.ui.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import uz.otamurod.bts.orders.ui.screen.create.NewOrderViewModel
import uz.otamurod.bts.orders.ui.screen.detail.OrderDetailViewModel
import uz.otamurod.bts.orders.ui.screen.main.OrdersViewModel

val ordersUiModule = module {
    viewModelOf(::OrdersViewModel)
    viewModelOf(::OrderDetailViewModel)
    viewModelOf(::NewOrderViewModel)
}

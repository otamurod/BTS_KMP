package uz.otamurod.bts.orders.ui.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import uz.otamurod.bts.orders.ui.OrdersViewModel

val ordersUiModule = module {
    viewModelOf(::OrdersViewModel)
}

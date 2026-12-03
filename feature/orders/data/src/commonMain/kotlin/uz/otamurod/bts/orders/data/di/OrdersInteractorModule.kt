package uz.otamurod.bts.orders.data.di

import org.koin.dsl.module
import uz.otamurod.bts.orders.data.interactor.CreateOrderInteractor
import uz.otamurod.bts.orders.data.interactor.OrdersInteractor
import uz.otamurod.bts.orders.domain.interactor.CreateOrderInteractorApi
import uz.otamurod.bts.orders.domain.interactor.OrdersInteractorApi

val ordersInteractorModule = module {
    single<OrdersInteractorApi> { OrdersInteractor(get()) }
    single<CreateOrderInteractorApi> { CreateOrderInteractor(get()) }
}

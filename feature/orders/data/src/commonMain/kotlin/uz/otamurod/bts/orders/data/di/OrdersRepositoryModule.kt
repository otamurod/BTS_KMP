package uz.otamurod.bts.orders.data.di

import org.koin.dsl.module
import uz.otamurod.bts.orders.data.repository.OrdersRepository
import uz.otamurod.bts.orders.domain.repository.OrdersRepositoryApi

val ordersRepositoryModule = module {
    single<OrdersRepositoryApi> { OrdersRepository(get()) }
}

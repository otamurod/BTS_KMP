package uz.otamurod.bts.orders.data.di

import org.koin.dsl.module

val ordersDataModule = module {
    includes(
        ordersDataSourceModule,
        ordersRepositoryModule,
        ordersInteractorModule,
    )
}

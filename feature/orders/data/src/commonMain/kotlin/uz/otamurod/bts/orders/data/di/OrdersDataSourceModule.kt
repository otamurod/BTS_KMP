package uz.otamurod.bts.orders.data.di

import org.koin.dsl.module
import uz.otamurod.bts.database.OrdersDatabase
import uz.otamurod.bts.orders.data.datasource.OrderDbDataSource
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

val ordersDataSourceModule = module {
    single { SampleDataProvider() }
    single {
        OrderDbDataSource(
            dao = get<OrdersDatabase>().ordersDao(),
            sampleDataProvider = get(),
        )
    }
}

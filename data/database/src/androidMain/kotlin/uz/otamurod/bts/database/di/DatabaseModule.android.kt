package uz.otamurod.bts.database.di

import android.content.Context
import org.koin.core.module.Module
import org.koin.dsl.module
import uz.otamurod.bts.database.OrdersDatabase
import uz.otamurod.bts.database.getDatabaseBuilder

actual val databaseModule: Module = module {
    includes(ordersDaoModule)

    single<OrdersDatabase> {
        buildOrdersDatabase(getDatabaseBuilder(get<Context>()))
    }
}

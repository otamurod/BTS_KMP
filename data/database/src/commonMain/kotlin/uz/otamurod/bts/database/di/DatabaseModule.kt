package uz.otamurod.bts.database.di

import androidx.room.RoomDatabase.Builder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module
import uz.otamurod.bts.database.OrdersDao
import uz.otamurod.bts.database.OrdersDatabase

expect val databaseModule: Module

val ordersDaoModule = module {
    single<OrdersDao> {
        get<OrdersDatabase>().ordersDao()
    }
}

internal fun buildOrdersDatabase(
    builder: Builder<OrdersDatabase>,
): OrdersDatabase = builder
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()

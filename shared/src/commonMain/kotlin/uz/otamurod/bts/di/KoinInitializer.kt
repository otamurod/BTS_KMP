package uz.otamurod.bts.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import uz.otamurod.bts.core.data.di.coreDataModule
import uz.otamurod.bts.database.di.databaseModule
import uz.otamurod.bts.orders.data.di.ordersDataModule
import uz.otamurod.bts.orders.ui.di.ordersUiModule

fun initKoin(
    appDeclaration: KoinAppDeclaration = {},
) = startKoin {
    appDeclaration()

    modules(
        databaseModule,
        coreDataModule,
        mapKitConfigModule,
        ordersDataModule,
        ordersUiModule,
    )
}

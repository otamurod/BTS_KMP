package uz.otamurod.bts.core.data.di

import org.koin.dsl.module
import uz.otamurod.bts.core.data.datasource.DrivingRouteDataSourceApi
import uz.otamurod.bts.core.data.datasource.IosDrivingRouteDataSource
import uz.otamurod.bts.core.data.routing.IosDrivingRouteProvider

/** Registers the iOS driving data source with the provider supplied by the Swift host. */
fun iosDrivingRouteModule(provider: IosDrivingRouteProvider) = module {
    single<DrivingRouteDataSourceApi> { IosDrivingRouteDataSource(provider) }
}

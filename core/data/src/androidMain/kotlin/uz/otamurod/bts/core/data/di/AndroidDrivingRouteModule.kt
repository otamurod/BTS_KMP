package uz.otamurod.bts.core.data.di

import org.koin.dsl.module
import uz.otamurod.bts.core.data.datasource.AndroidDrivingRouteDataSource
import uz.otamurod.bts.core.data.datasource.DrivingRouteDataSourceApi

/** Registers the Android data source for driving routes. */
val androidDrivingRouteModule = module {
    single<DrivingRouteDataSourceApi> { AndroidDrivingRouteDataSource() }
}

package uz.otamurod.bts.core.data.di

import org.koin.dsl.module
import uz.otamurod.bts.core.data.datasource.GeocodingDataSourceApi
import uz.otamurod.bts.core.data.datasource.IosGeocodingDataSource
import uz.otamurod.bts.core.data.geocoding.IosGeocodingProvider

fun iosGeocodingModule(provider: IosGeocodingProvider) = module {
    single<GeocodingDataSourceApi> { IosGeocodingDataSource(provider) }
}

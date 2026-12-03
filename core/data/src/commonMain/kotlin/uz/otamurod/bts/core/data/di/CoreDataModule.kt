package uz.otamurod.bts.core.data.di

import org.koin.dsl.module
import uz.otamurod.bts.core.data.interactor.DrivingRouteInteractor
import uz.otamurod.bts.core.data.interactor.GeocodingInteractor
import uz.otamurod.bts.core.data.repository.DrivingRouteRepository
import uz.otamurod.bts.core.data.repository.GeocodingRepository
import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.interactor.GeocodingInteractorApi
import uz.otamurod.bts.core.domain.repository.DrivingRouteRepositoryApi
import uz.otamurod.bts.core.domain.repository.GeocodingRepositoryApi

/** Registers shared data implementations and platform services. */
val coreDataModule = module {
    includes(locationModule, internetConnectionModule)
    single<DrivingRouteRepositoryApi> { DrivingRouteRepository(get()) }
    single<DrivingRouteInteractorApi> { DrivingRouteInteractor(get()) }
    single<GeocodingRepositoryApi> { GeocodingRepository(get()) }
    single<GeocodingInteractorApi> { GeocodingInteractor(get()) }
}

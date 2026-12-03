package uz.otamurod.bts.core.data.di

import org.koin.dsl.module
import uz.otamurod.bts.core.data.interactor.DrivingRouteInteractor
import uz.otamurod.bts.core.data.repository.DrivingRouteRepository
import uz.otamurod.bts.core.domain.interactor.DrivingRouteInteractorApi
import uz.otamurod.bts.core.domain.repository.DrivingRouteRepositoryApi

/** Registers shared data implementations and the platform location service. */
val coreDataModule = module {
    includes(locationModule)
    single<DrivingRouteRepositoryApi> { DrivingRouteRepository(get()) }
    single<DrivingRouteInteractorApi> { DrivingRouteInteractor(get()) }
}

package uz.otamurod.bts.core.infrastructure.di

import org.koin.core.module.Module
import org.koin.dsl.module
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.infrastructure.location.AndroidLocationInteractor

actual val locationModule: Module = module {
    single<LocationInteractorApi> { AndroidLocationInteractor(get()) }
}

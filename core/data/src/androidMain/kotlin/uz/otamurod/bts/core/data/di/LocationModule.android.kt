package uz.otamurod.bts.core.data.di

import org.koin.core.module.Module
import org.koin.dsl.module
import uz.otamurod.bts.core.data.location.AndroidLocationInteractor
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi

internal actual val locationModule: Module = module {
    single<LocationInteractorApi> { AndroidLocationInteractor(get()) }
}

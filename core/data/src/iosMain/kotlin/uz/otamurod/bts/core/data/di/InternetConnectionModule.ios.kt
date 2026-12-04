package uz.otamurod.bts.core.data.di

import org.koin.core.module.Module
import org.koin.dsl.module
import uz.otamurod.bts.core.data.connectivity.IosInternetConnectionInteractor
import uz.otamurod.bts.core.domain.interactor.InternetConnectionInteractorApi

internal actual val internetConnectionModule: Module = module {
    single<InternetConnectionInteractorApi> { IosInternetConnectionInteractor() }
}

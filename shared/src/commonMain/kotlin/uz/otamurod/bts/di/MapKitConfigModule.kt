package uz.otamurod.bts.di

import org.koin.dsl.module
import uz.otamurod.bts.config.BuildKonfig
import uz.otamurod.bts.config.MapKitConfig

internal val mapKitConfigModule = module {
    single { MapKitConfig(apiKey = BuildKonfig.YANDEX_MAPKIT_API_KEY) }
}

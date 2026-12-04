package uz.otamurod.bts

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import uz.otamurod.bts.config.MapKitConfig
import uz.otamurod.bts.core.data.di.iosDrivingRouteModule
import uz.otamurod.bts.core.data.di.iosGeocodingModule
import uz.otamurod.bts.core.data.geocoding.IosGeocodingProvider
import uz.otamurod.bts.core.data.routing.IosDrivingRouteProvider
import uz.otamurod.bts.core.ui.map.IosOrderMapFactory
import uz.otamurod.bts.core.ui.map.ProvideIosOrderMapFactory
import uz.otamurod.bts.di.initKoin

private var didInitialize = false

/** Creates the Compose host with iOS MapKit supplied by the Swift application. */
@Suppress("ktlint:standard:function-naming", "unused")
fun MainViewController(
    drivingRouteProvider: IosDrivingRouteProvider,
    geocodingProvider: IosGeocodingProvider,
    mapFactory: IosOrderMapFactory,
    initializeMapKit: (String) -> Unit,
): UIViewController {
    if (!didInitialize) {
        val application = initKoin {
            modules(
                iosDrivingRouteModule(drivingRouteProvider),
                iosGeocodingModule(geocodingProvider),
            )
        }

        val config = application.koin.get<MapKitConfig>()

        if (config.isEnabled) {
            initializeMapKit(config.apiKey)
        }

        didInitialize = true
    }

    return ComposeUIViewController {
        ProvideIosOrderMapFactory(mapFactory) {
            App()
        }
    }
}

package uz.otamurod.bts

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.yandex.mapkit.MapKitFactory
import org.koin.android.ext.koin.androidContext
import org.koin.mp.KoinPlatform
import uz.otamurod.bts.config.MapKitConfig
import uz.otamurod.bts.core.data.di.androidDrivingRouteModule
import uz.otamurod.bts.di.initKoin

/** Initializes Android services from the application context. */
fun initAndroidApp(context: Context) {
    val application = initKoin {
        androidContext(context)
        modules(androidDrivingRouteModule)
    }
    val config = application.koin.get<MapKitConfig>()

    if (config.isEnabled) {
        MapKitFactory.setApiKey(config.apiKey)
        MapKitFactory.initialize(context)
    }
}

/** Runs the global MapKit instance with the Android host lifecycle. */
fun bindAndroidMapKit(lifecycle: Lifecycle) {
    if (!KoinPlatform.getKoin().get<MapKitConfig>().isEnabled) {
        return
    }

    lifecycle.addObserver(object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            MapKitFactory.getInstance().onStart()
        }

        override fun onStop(owner: LifecycleOwner) {
            MapKitFactory.getInstance().onStop()
        }
    })
}

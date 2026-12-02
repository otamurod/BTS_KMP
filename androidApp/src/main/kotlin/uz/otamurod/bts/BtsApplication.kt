package uz.otamurod.bts

import android.app.Application
import org.koin.android.ext.koin.androidContext
import uz.otamurod.bts.di.initKoin

class BtsApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidContext(this@BtsApplication)
        }
    }
}

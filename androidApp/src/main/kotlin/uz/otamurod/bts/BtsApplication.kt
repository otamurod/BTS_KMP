package uz.otamurod.bts

import android.app.Application

class BtsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initAndroidApp(this)
    }
}

package com.giraso.fiscalis

import android.app.Application
import com.giraso.fiscalis.data.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FiscApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@FiscApplication)
            modules(appModule)
        }
    }
}

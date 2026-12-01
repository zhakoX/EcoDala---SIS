package com.ecodala

import android.app.Application
import com.ecodala.di.appModule
import com.ecodala.di.networkModule
import com.ecodala.di.firebaseModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class EcoDalaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@EcoDalaApplication)
            modules(networkModule, firebaseModule, appModule)
        }
    }
}

package com.ecodala

import android.app.Application
import com.ecodala.core.data.remote.networkModule
import com.ecodala.core.settings.AppSettingsStore
import com.ecodala.di.firebaseModule
import com.ecodala.di.appModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class EcoDalaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        com.ecodala.core.notifications.EcoMessagingService.createChannel(this)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        AppSettingsStore.initialize(this, scope)
        startKoin {
            androidContext(this@EcoDalaApplication)
            modules(networkModule, firebaseModule, appModule)
        }
    }
}

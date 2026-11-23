package com.ecodala.core.logging

import android.util.Log
import com.ecodala.BuildConfig

object AppLogger {
    private var installed = false

    fun installCrashLogging() {
        if (!BuildConfig.ECODALA_LOGGING_ENABLED || installed) return
        installed = true
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("EcoDala", "Uncaught exception on ${thread.name}", throwable)
            previousHandler?.uncaughtException(thread, throwable)
        }
    }
}

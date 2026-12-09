package com.ecodala.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

class EcoAnalytics(private val analytics: FirebaseAnalytics?) {
    fun screen(route: String) {
        analytics?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, route.substringBefore('/'))
        })
    }

    fun accountEvent(name: String) {
        analytics?.logEvent(name, Bundle().apply {
            putString(FirebaseAnalytics.Param.METHOD, "email")
        })
    }
}

package com.ecodala.di

import com.ecodala.core.data.repository.FirebaseAuthRepository
import com.ecodala.core.domain.repository.AuthRepository
import com.ecodala.core.analytics.EcoAnalytics
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
    single { com.ecodala.core.data.repository.RankingsRepository(get()) }
    single { com.google.firebase.messaging.FirebaseMessaging.getInstance() }
    single { com.ecodala.core.notifications.PushRegistration(get(), get(), get()) }
    single { com.google.firebase.firestore.FirebaseFirestore.getInstance() }
    single { com.ecodala.core.data.repository.SubmissionRepository(get(), get()) }
    single { FirebaseAnalytics.getInstance(androidContext()) }
    single {
        val configured = FirebaseApp.getApps(androidContext()).isNotEmpty()
        EcoAnalytics(if (configured) get<FirebaseAnalytics>() else null)
    }
    single<AuthRepository> {
        val configured = FirebaseApp.getApps(androidContext()).isNotEmpty()
        FirebaseAuthRepository(if (configured) get<FirebaseAuth>() else null, get(), if (configured) get() else null)
    }
}

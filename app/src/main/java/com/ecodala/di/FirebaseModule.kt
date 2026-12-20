package com.ecodala.di

import com.ecodala.core.analytics.EcoAnalytics
import com.ecodala.core.data.repository.FirebaseAuthRepository
import com.ecodala.core.data.repository.FirestoreRankingsRepository
import com.ecodala.core.data.repository.FirestoreSubmissionRepository
import com.ecodala.core.data.repository.NotificationInbox
import com.ecodala.core.domain.repository.AuthRepository
import com.ecodala.core.domain.repository.NotificationRepository
import com.ecodala.core.domain.repository.RankingsRepository
import com.ecodala.core.domain.repository.SettingsRepository
import com.ecodala.core.domain.repository.SubmissionRepository
import com.ecodala.core.notifications.PushRegistration
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseMessaging.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { PushRegistration(get(), get(), get(), get<SettingsRepository>()) }
    single { NotificationInbox(androidContext(), get()) }
    single<NotificationRepository> { get<NotificationInbox>() }
    single { FirebaseAnalytics.getInstance(androidContext()) }
    single {
        val configured = FirebaseApp.getApps(androidContext()).isNotEmpty()
        EcoAnalytics(if (configured) get<FirebaseAnalytics>() else null)
    }
    single<AuthRepository> {
        val configured = FirebaseApp.getApps(androidContext()).isNotEmpty()
        FirebaseAuthRepository(
            if (configured) get<FirebaseAuth>() else null,
            get(),
            if (configured) get() else null
        )
    }
    single<SubmissionRepository> { FirestoreSubmissionRepository(get(), get()) }
    single<RankingsRepository>(createdAtStart = true) { FirestoreRankingsRepository(get(), get()) }
}

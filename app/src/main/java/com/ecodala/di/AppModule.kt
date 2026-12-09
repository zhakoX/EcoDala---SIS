package com.ecodala.di

import com.ecodala.core.data.repository.FirestorePointsRepository
import com.ecodala.core.domain.repository.PointsEconomyRepository
import com.ecodala.feature.achievements.presentation.AchievementsViewModel
import com.ecodala.feature.auth.presentation.AuthViewModel
import com.ecodala.feature.auth.presentation.ForgotPasswordViewModel
import com.ecodala.feature.challenges.presentation.ChallengesViewModel
import com.ecodala.feature.home.presentation.HomeViewModel
import com.ecodala.feature.leaderboard.presentation.LeaderboardViewModel
import com.ecodala.feature.map.presentation.MapViewModel
import com.ecodala.feature.map.presentation.RecyclingPointDetailsViewModel
import com.ecodala.feature.profile.presentation.NotificationsViewModel
import com.ecodala.feature.profile.presentation.ProfileViewModel
import com.ecodala.feature.profile.presentation.RecyclingHistoryViewModel
import com.ecodala.feature.profile.presentation.SettingsViewModel
import com.ecodala.feature.profile.presentation.SupportViewModel
import com.ecodala.feature.scanner.presentation.AiWasteScannerViewModel
import com.ecodala.feature.splash.presentation.SplashViewModel
import com.ecodala.feature.submit.presentation.SubmitWasteViewModel
import com.ecodala.feature.tree.presentation.VirtualTreeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

import com.ecodala.core.domain.repository.RecyclingPointsRepository
import com.ecodala.core.data.repository.OverpassRecyclingPointsRepository

val appModule = module {
    single<RecyclingPointsRepository> { OverpassRecyclingPointsRepository(get()) }
    single { com.ecodala.core.data.repository.FacilityNotesRepository(get(), get(), get()) }
    viewModel { com.ecodala.feature.map.presentation.ReportDetailsViewModel(get(), get()) }
    single { com.ecodala.core.data.repository.FacilitiesRepository(get()) }
    single<PointsEconomyRepository> { FirestorePointsRepository(get()) }
    viewModel { AchievementsViewModel(get(), get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { ForgotPasswordViewModel(get()) }
    viewModel { ChallengesViewModel(get()) }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { LeaderboardViewModel(get()) }
    viewModel { com.ecodala.feature.map.presentation.FacilityDetailsViewModel(get(), get(), get()) }
    single { com.ecodala.core.data.repository.StreetRouteRepository(get()) }
    viewModel { MapViewModel(get(), get(), get(), get()) }
    viewModel { RecyclingPointDetailsViewModel(get(), get()) }
    single { com.ecodala.core.notifications.NotificationInbox(get<android.content.Context>(), get()) }
    viewModel { NotificationsViewModel(get()) }
    viewModel { ProfileViewModel(get(), get()) }
    viewModel { RecyclingHistoryViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { SupportViewModel() }
    viewModel { AiWasteScannerViewModel() }
    viewModel { SplashViewModel() }
    viewModel { SubmitWasteViewModel(get()) }
    viewModel { VirtualTreeViewModel(get()) }
}

package com.ecodala.di

import com.ecodala.core.data.repository.DataStoreFacilityNotesRepository
import com.ecodala.core.data.repository.DataStoreSettingsRepository
import com.ecodala.core.data.repository.FirestorePointsRepository
import com.ecodala.core.data.repository.MapSource
import com.ecodala.core.data.repository.OsrmStreetRouteRepository
import com.ecodala.core.data.repository.OverpassFacilitiesRepository
import com.ecodala.core.data.repository.OverpassRecyclingPointsRepository
import com.ecodala.core.data.repository.PointDatabase
import com.ecodala.core.domain.repository.FacilitiesRepository
import com.ecodala.core.domain.repository.FacilityNotesRepository
import com.ecodala.core.domain.repository.PointsEconomyRepository
import com.ecodala.core.domain.repository.RecyclingPointsRepository
import com.ecodala.core.domain.repository.SettingsRepository
import com.ecodala.core.domain.repository.StreetRouteRepository
import com.ecodala.core.domain.usecase.*
import com.ecodala.feature.achievements.presentation.AchievementsViewModel
import com.ecodala.feature.auth.presentation.AuthViewModel
import com.ecodala.feature.auth.presentation.ForgotPasswordViewModel
import com.ecodala.feature.challenges.presentation.ChallengesViewModel
import com.ecodala.feature.home.presentation.HomeViewModel
import com.ecodala.feature.leaderboard.presentation.LeaderboardViewModel
import com.ecodala.feature.map.presentation.*
import com.ecodala.feature.profile.presentation.*
import com.ecodala.feature.scanner.presentation.AiWasteScannerViewModel
import com.ecodala.feature.splash.presentation.SplashViewModel
import com.ecodala.feature.submit.presentation.SubmitWasteViewModel
import com.ecodala.feature.tree.presentation.VirtualTreeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<PointDatabase> {
        androidx.room.Room.databaseBuilder(androidContext(), PointDatabase::class.java, "points.db")
            .addMigrations(com.ecodala.core.data.repository.mapMigration)
            .build()
    }
    single { get<PointDatabase>().points() }
    single { MapSource(get(), get(), get()) }
    single<RecyclingPointsRepository> { OverpassRecyclingPointsRepository(get()) }
    single<FacilitiesRepository> { OverpassFacilitiesRepository(get()) }
    single<FacilityNotesRepository> { DataStoreFacilityNotesRepository(androidContext(), get(), get()) }
    single<SettingsRepository> { DataStoreSettingsRepository() }
    single<StreetRouteRepository> { OsrmStreetRouteRepository(get()) }
    single<PointsEconomyRepository> { FirestorePointsRepository(get()) }

    factory { LoginUseCase(get()) }
    factory { RegisterUseCase(get()) }
    factory { SocialLoginUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { ResetPasswordUseCase(get()) }
    factory { ResendVerificationUseCase(get()) }
    factory { UpdateProfileUseCase(get()) }
    factory { GetPointsWalletUseCase() }
    factory { GetMonthlyImpactUseCase() }
    factory { GetStreakSummaryUseCase() }
    factory { GetAchievementProgressUseCase() }

    viewModel { AchievementsViewModel(get(), get()) }
    viewModel { AuthViewModel(get(), get(), get(), get(), get()) }
    viewModel { ForgotPasswordViewModel(get()) }
    factory { com.ecodala.core.domain.usecase.ObserveChallenges(get()) }
    factory { com.ecodala.core.domain.usecase.ObserveTree(get()) }
    viewModel { ChallengesViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { LeaderboardViewModel(get()) }
    viewModel { FacilityDetailsViewModel(get(), get(), get()) }
    viewModel { ReportDetailsViewModel(get(), get()) }
    viewModel { MapViewModel(get(), get(), get(), get()) }
    viewModel { RecyclingPointDetailsViewModel(get(), get()) }
    viewModel { NotificationsViewModel(get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { RecyclingHistoryViewModel(get()) }
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { SupportViewModel() }
    viewModel { AiWasteScannerViewModel() }
    viewModel { SplashViewModel(get()) }
    viewModel { SubmitWasteViewModel(get(), get()) }
    viewModel { VirtualTreeViewModel(get()) }
}

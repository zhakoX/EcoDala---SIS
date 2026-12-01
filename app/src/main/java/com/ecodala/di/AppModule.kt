package com.ecodala.di

import com.ecodala.core.settings.AppSettingsStore
import com.ecodala.data.local.EcoLocalCache
import com.ecodala.data.local.LocalProfileStore
import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.data.repository.OverpassRecyclingPointsRepository
import com.ecodala.data.repository.AuthRepositoryImpl
import com.ecodala.domain.repository.AuthRepository
import com.ecodala.domain.repository.PointsEconomyRepository
import com.ecodala.domain.repository.RecyclingPointsRepository
import com.ecodala.domain.usecase.GetAchievementProgressUseCase
import com.ecodala.domain.usecase.GetMonthlyImpactUseCase
import com.ecodala.domain.usecase.GetPointsWalletUseCase
import com.ecodala.domain.usecase.GetStreakSummaryUseCase
import com.ecodala.presentation.achievements.AchievementsViewModel
import com.ecodala.presentation.challenges.ChallengesViewModel
import com.ecodala.presentation.auth.SignUpViewModel
import com.ecodala.presentation.home.HomeViewModel
import com.ecodala.presentation.leaderboard.LeaderboardViewModel
import com.ecodala.presentation.map.MapViewModel
import com.ecodala.presentation.map.RecyclingPointDetailsViewModel
import com.ecodala.presentation.profile.ProfileViewModel
import com.ecodala.presentation.profile.RecyclingHistoryViewModel
import com.ecodala.presentation.profile.SettingsViewModel
import com.ecodala.presentation.profile.SupportViewModel
import com.ecodala.presentation.submit.SubmitWasteViewModel
import com.ecodala.presentation.tree.VirtualTreeViewModel
import com.ecodala.presentation.waste_photo.WastePhotoViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { AppSettingsStore }
    single { EcoLocalCache }
    single { LocalProfileStore }
    single { LocalEcoRepository(cache = get(), profileStore = get()) }
    single<PointsEconomyRepository> { get<LocalEcoRepository>() }
    single<RecyclingPointsRepository> { OverpassRecyclingPointsRepository(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }

    factory { GetAchievementProgressUseCase(get()) }
    factory { GetMonthlyImpactUseCase(get()) }
    factory { GetPointsWalletUseCase(get()) }
    factory { GetStreakSummaryUseCase(get()) }

    viewModel { AchievementsViewModel(get(), get()) }
    viewModel { ChallengesViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { LeaderboardViewModel(get(), get()) }
    viewModel {
        MapViewModel(
            savedStateHandle = get(),
            repository = get(),
            recyclingPointsRepository = get(),
        )
    }
    viewModel { (pointId: String) -> RecyclingPointDetailsViewModel(pointId, get()) }
    viewModel { SignUpViewModel(get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get(), get()) }
    viewModel { RecyclingHistoryViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { SupportViewModel() }
    viewModel { SubmitWasteViewModel(get(), get()) }
    viewModel { VirtualTreeViewModel(get()) }
    viewModel { WastePhotoViewModel() }
}

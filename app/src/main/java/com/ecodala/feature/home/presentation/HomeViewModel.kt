package com.ecodala.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.EcoRatingCalculator
import com.ecodala.core.domain.repository.AuthRepository
import com.ecodala.core.domain.repository.SettingsRepository
import com.ecodala.core.domain.usecase.GetAchievementProgressUseCase
import com.ecodala.core.domain.usecase.GetMonthlyImpactUseCase
import com.ecodala.core.domain.usecase.GetPointsWalletUseCase
import com.ecodala.core.domain.usecase.GetStreakSummaryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val userName: String = "",
    val ecoPoints: Int = 0,
    val globalRank: Int = 0,
    val level: Int = EcoRatingCalculator.calculate(0).level,
    val ratingTitle: String = EcoRatingCalculator.calculate(0).title,
    val pointsToNextLevel: Int = EcoRatingCalculator.calculate(0).pointsToNextLevel,
    val treeProgressPercent: Int = 0,
    val thisMonthPoints: Int = 0,
    val thisMonthKg: Double = 0.0,
    val thisMonthSubmissions: Int = 0,
    val challengePoints: Int = 0,
    val achievementBonusPoints: Int = 0,
    val streakDays: Int = 0,
    val nextStreakRewardPoints: Int = 0,
    val achievements: List<HomeAchievementUi> = emptyList(),
    val selectedLanguageTag: String = "en",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class HomeAchievementUi(val title: String, val subtitle: String, val iconName: String)

class HomeViewModel(
    private val auth: AuthRepository,
    private val getPointsWalletUseCase: GetPointsWalletUseCase,
    private val getMonthlyImpactUseCase: GetMonthlyImpactUseCase,
    private val getStreakSummaryUseCase: GetStreakSummaryUseCase,
    private val getAchievementProgressUseCase: GetAchievementProgressUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(selectedLanguageTag = settings.appLanguageTag) }
            }
        }
        loadPointsEconomy()
    }

    fun setAppLanguage(languageTag: String) {
        settingsRepository.update { it.copy(appLanguageTag = languageTag) }
    }

    fun loadPointsEconomy() {
        viewModelScope.launch {
            val user = auth.currentUser()
            if (user == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Sign in to load your account.") }
                return@launch
            }
            _uiState.update { it.copy(userName = user.fullName, globalRank = user.globalRank, isLoading = true, errorMessage = null) }
            val walletResult = getPointsWalletUseCase(user.id)
            val impactResult = getMonthlyImpactUseCase(user.id)
            val streakResult = getStreakSummaryUseCase(user.id)
            val achievementsResult = getAchievementProgressUseCase(user.id)
            val wallet = walletResult.getOrNull()
            val impact = impactResult.getOrNull()
            val streak = streakResult.getOrNull()
            val achievements = achievementsResult.getOrNull()
            _uiState.update { state ->
                val fallback = EcoRatingCalculator.calculate(state.ecoPoints)
                state.copy(
                    ecoPoints = wallet?.totalPoints ?: state.ecoPoints,
                    level = wallet?.level ?: fallback.level,
                    ratingTitle = wallet?.ratingTitle ?: fallback.title,
                    pointsToNextLevel = wallet?.pointsToNextLevel ?: fallback.pointsToNextLevel,
                    treeProgressPercent = wallet?.progressToNextLevelPercent ?: fallback.progressPercent,
                    thisMonthPoints = wallet?.thisMonthPoints ?: state.thisMonthPoints,
                    challengePoints = wallet?.challengePoints ?: state.challengePoints,
                    achievementBonusPoints = wallet?.achievementBonusPoints ?: state.achievementBonusPoints,
                    thisMonthKg = impact?.recycledKg ?: state.thisMonthKg,
                    thisMonthSubmissions = impact?.submissions ?: state.thisMonthSubmissions,
                    streakDays = streak?.currentDays ?: state.streakDays,
                    nextStreakRewardPoints = streak?.nextRewardPoints ?: state.nextStreakRewardPoints,
                    achievements = achievements?.filter { it.isUnlocked }?.take(3)?.map {
                        HomeAchievementUi(it.title, "+${it.bonusPoints} pts - ${it.unlockedAt.orEmpty()}", it.iconName)
                    } ?: state.achievements,
                    isLoading = false,
                    errorMessage = listOf(walletResult, impactResult, streakResult, achievementsResult)
                        .firstNotNullOfOrNull { it.exceptionOrNull()?.let { error -> error.message ?: "Error" } }
                )
            }
        }
    }
}

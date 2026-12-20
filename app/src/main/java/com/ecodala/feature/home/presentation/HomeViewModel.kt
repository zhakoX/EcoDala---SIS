package com.ecodala.feature.home.presentation

import kotlinx.coroutines.flow.catch
import com.ecodala.core.domain.model.RecyclingProgress
import com.ecodala.core.domain.repository.PointsEconomyRepository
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
    val longestStreakDays: Int = 0,
    val achievements: List<HomeAchievementUi> = emptyList(),
    val selectedLanguageTag: String = "en",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class HomeAchievementUi(val title: String, val subtitle: String, val iconName: String)

class HomeViewModel(
    private val economy: PointsEconomyRepository,
    private val auth: AuthRepository,
    private val getPointsWalletUseCase: GetPointsWalletUseCase,
    private val getMonthlyImpactUseCase: GetMonthlyImpactUseCase,
    private val getStreakSummaryUseCase: GetStreakSummaryUseCase,
    private val getAchievementProgressUseCase: GetAchievementProgressUseCase,
    private val settingsRepository: SettingsRepository,
    private val rankings: com.ecodala.core.domain.repository.RankingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var observer: kotlinx.coroutines.Job? = null

    init {
        viewModelScope.launch {
            rankings.observe().collect { table ->
                _uiState.update { it.copy(globalRank = table.me?.rank ?: 0) }
            }
        }
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(selectedLanguageTag = settings.appLanguageTag) }
            }
        }
        loadPointsEconomy()
    }

    fun refreshUser() {
        val user = auth.currentUser() ?: return
        _uiState.update { it.copy(userName = user.fullName) }
    }

    fun setAppLanguage(languageTag: String) {
        settingsRepository.update { it.copy(appLanguageTag = languageTag) }
    }

    fun loadPointsEconomy() {
        observer?.cancel()
        observer = viewModelScope.launch {
            economy.observe()
                .catch { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Error") }
                }
                .collect { refreshSummary(it) }
        }
    }

    private fun refreshSummary(progress: RecyclingProgress) {
        val user = auth.currentUser()
        if (user == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Sign in to load your account.") }
            return
        }
        _uiState.update { it.copy(userName = user.fullName, isLoading = true, errorMessage = null) }
        val impact = getMonthlyImpactUseCase(progress)
        val wallet = getPointsWalletUseCase(progress, impact)
        val streak = getStreakSummaryUseCase(progress)
        val achievements = getAchievementProgressUseCase(progress)
        _uiState.update { state ->
            state.copy(
                ecoPoints = wallet.totalPoints,
                level = wallet.level,
                ratingTitle = wallet.ratingTitle,
                pointsToNextLevel = wallet.pointsToNextLevel,
                treeProgressPercent = wallet.progressToNextLevelPercent,
                thisMonthPoints = wallet.thisMonthPoints,
                challengePoints = wallet.challengePoints,
                achievementBonusPoints = wallet.achievementBonusPoints,
                thisMonthKg = impact.recycledKg,
                thisMonthSubmissions = impact.submissions,
                streakDays = streak.currentDays,
                longestStreakDays = streak.longestDays,
                achievements = achievements.filter { it.isUnlocked }.take(3).map {
                    HomeAchievementUi(it.title, it.unlockedAt.orEmpty(), it.iconName)
                },
                isLoading = false,
                errorMessage = null
            )
        }
    }
}

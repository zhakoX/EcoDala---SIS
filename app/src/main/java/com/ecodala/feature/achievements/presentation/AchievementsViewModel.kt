package com.ecodala.feature.achievements.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.Achievement
import com.ecodala.core.domain.repository.PointsEconomyRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.Job
import com.ecodala.core.domain.usecase.GetAchievementProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AchievementsUiState(
    val achievements: List<Achievement> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class AchievementsViewModel(
    private val economy: PointsEconomyRepository,
    private val getAchievementProgressUseCase: GetAchievementProgressUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AchievementsUiState())
    val uiState: StateFlow<AchievementsUiState> = _uiState.asStateFlow()



    fun retry() = loadAchievements()

    private var observer: Job? = null

    init { loadAchievements() }

    private fun loadAchievements() {
        observer?.cancel()
        observer = viewModelScope.launch {
            _uiState.value = AchievementsUiState()
            economy.observe()
                .catch { _uiState.value = AchievementsUiState(isLoading = false, errorMessage = it.message ?: "Error") }
                .collect { progress ->
                    _uiState.value = AchievementsUiState(getAchievementProgressUseCase(progress), isLoading = false)
                }
        }
    }
}

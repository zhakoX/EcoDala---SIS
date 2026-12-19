package com.ecodala.feature.achievements.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.Achievement
import com.ecodala.core.domain.repository.AuthRepository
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
    private val auth: AuthRepository,
    private val getAchievementProgressUseCase: GetAchievementProgressUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AchievementsUiState())
    val uiState: StateFlow<AchievementsUiState> = _uiState.asStateFlow()

    init { loadAchievements() }

    fun retry() = loadAchievements()

    private fun loadAchievements() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val uid = auth.currentUser()?.id
            if (uid == null) {
                _uiState.value = AchievementsUiState(isLoading = false, errorMessage = "Sign in to view achievements.")
                return@launch
            }
            getAchievementProgressUseCase(uid)
                .onSuccess { _uiState.value = AchievementsUiState(achievements = it, isLoading = false) }
                .onFailure { _uiState.value = AchievementsUiState(isLoading = false, errorMessage = it.message ?: "Error") }
        }
    }
}

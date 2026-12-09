package com.ecodala.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.repository.AuthRepository
import com.ecodala.core.domain.repository.PointsEconomyRepository
import com.ecodala.core.domain.model.EcoRatingCalculator
import com.ecodala.core.domain.model.EcoUser
import com.ecodala.core.domain.usecase.GetMonthlyImpactUseCase
import com.ecodala.core.domain.usecase.GetPointsWalletUseCase
import com.ecodala.core.domain.usecase.GetStreakSummaryUseCase
import com.ecodala.core.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val thisMonthKg: Double = 0.0,
    val totalPoints: Int = 0,
    val thisMonthPoints: Int = 0,
    val trees: Int = 0,
    val streakDays: Int = 0,
    val nextStreakRewardPoints: Int = 0,
    val isEditingProfile: Boolean = false,
    val editFullName: String = "",
    val editEmail: String = "",
    val profileSaved: Boolean = false
)

class ProfileViewModel(
    pointsRepository: PointsEconomyRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val logoutUseCase = LogoutUseCase(authRepository)
    private val getPointsWalletUseCase = GetPointsWalletUseCase(pointsRepository)
    private val getMonthlyImpactUseCase = GetMonthlyImpactUseCase(pointsRepository)
    private val getStreakSummaryUseCase = GetStreakSummaryUseCase(pointsRepository)

    private val _user = MutableStateFlow(sessionUserOrFallback())
    val user: StateFlow<EcoUser> = _user

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    init {
        loadEconomy()
    }

    fun retry() {
        _user.value = sessionUserOrFallback()
        loadEconomy()
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onLoggedOut()
        }
    }

    fun startProfileEdit() {
        val user = _user.value
        _uiState.value = _uiState.value.copy(
            isEditingProfile = true,
            editFullName = user.fullName,
            editEmail = user.email,
            profileSaved = false
        )
    }

    fun cancelProfileEdit() {
        _uiState.value = _uiState.value.copy(
            isEditingProfile = false,
            profileSaved = false
        )
    }

    fun onEditFullNameChange(value: String) {
        _uiState.value = _uiState.value.copy(editFullName = value, profileSaved = false)
    }

    fun onEditEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(editEmail = value, profileSaved = false)
    }

    fun saveProfile() {
        val name = _uiState.value.editFullName.trim().ifBlank { _user.value.fullName }
        val email = _uiState.value.editEmail.trim().ifBlank { _user.value.email }
        viewModelScope.launch {
            authRepository.updateProfile(name, email)
                .onSuccess {
                    _user.value = sessionUserOrFallback()
                    _uiState.value = _uiState.value.copy(isEditingProfile = false, profileSaved = true, errorMessage = null)
                }
                .onFailure { error -> _uiState.value = _uiState.value.copy(errorMessage = error.message) }
        }
    }

    private fun loadEconomy() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val userId = _user.value.id
            val wallet = getPointsWalletUseCase(userId).getOrNull()
            val impact = getMonthlyImpactUseCase(userId).getOrNull()
            val streak = getStreakSummaryUseCase(userId).getOrNull()
            val total = wallet?.totalPoints ?: 0
            val rating = EcoRatingCalculator.calculate(total)

            _uiState.value = ProfileUiState(
                thisMonthKg = impact?.recycledKg ?: 0.0,
                totalPoints = total,
                thisMonthPoints = wallet?.thisMonthPoints ?: 0,
                trees = rating.level.coerceAtLeast(1),
                streakDays = streak?.currentDays ?: 0,
                nextStreakRewardPoints = streak?.nextRewardPoints ?: 0,
                editFullName = _user.value.fullName,
                editEmail = _user.value.email
            )
            _user.value = _user.value.copy(
                ecoPoints = total,
                level = rating.level
            )
        }
    }

    private fun sessionUserOrFallback(): EcoUser {
        return authRepository.currentUser() ?: EcoUser("", "", "", ecoPoints = 0, globalRank = 0, level = 1, joinedAt = "")
    }
}

package com.ecodala.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.EcoRatingCalculator
import com.ecodala.core.domain.model.EcoUser
import com.ecodala.core.domain.repository.AuthRepository
import com.ecodala.core.domain.usecase.GetMonthlyImpactUseCase
import com.ecodala.core.domain.usecase.GetPointsWalletUseCase
import com.ecodala.core.domain.usecase.GetStreakSummaryUseCase
import com.ecodala.core.domain.usecase.LogoutUseCase
import com.ecodala.core.domain.usecase.UpdateProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: EcoUser = EcoUser("", "", "", ecoPoints = 0, globalRank = 0, level = 1, joinedAt = ""),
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
    val saving: Boolean = false,
    val invalid: Boolean = false,
    val profileSaved: Boolean = false
)

class ProfileViewModel(
    private val getPointsWalletUseCase: GetPointsWalletUseCase,
    private val getMonthlyImpactUseCase: GetMonthlyImpactUseCase,
    private val getStreakSummaryUseCase: GetStreakSummaryUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState(user = sessionUserOrFallback()))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init { loadEconomy() }

    fun retry() {
        _uiState.value = _uiState.value.copy(user = sessionUserOrFallback())
        loadEconomy()
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onLoggedOut()
        }
    }

    fun startProfileEdit() {
        val user = _uiState.value.user
        _uiState.value = _uiState.value.copy(
            isEditingProfile = true, invalid = false, editFullName = user.fullName, editEmail = user.email, profileSaved = false
        )
    }

    fun cancelProfileEdit() {
        _uiState.value = _uiState.value.copy(isEditingProfile = false, profileSaved = false)
    }

    fun onEditFullNameChange(value: String) {
        _uiState.value = _uiState.value.copy(editFullName = value, profileSaved = false)
    }

    fun onEditEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(editEmail = value, profileSaved = false)
    }

    fun saveProfile() {
        val state = _uiState.value
        if (state.saving) return
        val name = state.editFullName.trim()
        val email = state.editEmail.trim()
        val validator = com.ecodala.core.validation.FormValidator
        if (validator.validateFullName(name) != com.ecodala.core.validation.ValidationResult.Valid ||
            validator.validateEmail(email) != com.ecodala.core.validation.ValidationResult.Valid) {
            _uiState.value = state.copy(invalid = true)
            return
        }
        _uiState.value = state.copy(saving = true, invalid = false)
        viewModelScope.launch {
            updateProfileUseCase(name, email)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        user = sessionUserOrFallback(), isEditingProfile = false, saving = false, profileSaved = true, errorMessage = null
                    )
                }
                .onFailure { error -> _uiState.value = _uiState.value.copy(saving = false, errorMessage = error.message ?: "Error") }
        }
    }

    private fun loadEconomy() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val user = sessionUserOrFallback()
            if (user.id.isBlank()) {
                _uiState.value = _uiState.value.copy(user = user, isLoading = false, errorMessage = "No session")
                return@launch
            }
            val walletResult = getPointsWalletUseCase(user.id)
            val impactResult = getMonthlyImpactUseCase(user.id)
            val streakResult = getStreakSummaryUseCase(user.id)
            val wallet = walletResult.getOrNull()
            val impact = impactResult.getOrNull()
            val streak = streakResult.getOrNull()
            val total = wallet?.totalPoints ?: 0
            val rating = EcoRatingCalculator.calculate(total)
            _uiState.value = _uiState.value.copy(
                user = user.copy(ecoPoints = total, level = rating.level),
                isLoading = false,
                errorMessage = listOf(walletResult, impactResult, streakResult)
                    .firstNotNullOfOrNull { it.exceptionOrNull()?.let { error -> error.message ?: "Error" } },
                thisMonthKg = impact?.recycledKg ?: 0.0,
                totalPoints = total,
                thisMonthPoints = wallet?.thisMonthPoints ?: 0,
                trees = rating.level.coerceAtLeast(1),
                streakDays = streak?.currentDays ?: 0,
                nextStreakRewardPoints = streak?.nextRewardPoints ?: 0,
                editFullName = if (_uiState.value.isEditingProfile) _uiState.value.editFullName else user.fullName,
                editEmail = if (_uiState.value.isEditingProfile) _uiState.value.editEmail else user.email
            )
        }
    }

    private fun sessionUserOrFallback(): EcoUser =
        authRepository.currentUser() ?: EcoUser("", "", "", ecoPoints = 0, globalRank = 0, level = 1, joinedAt = "")
}

package com.ecodala.feature.profile.presentation

import kotlinx.coroutines.flow.catch
import com.ecodala.core.domain.model.RecyclingProgress
import com.ecodala.core.domain.repository.PointsEconomyRepository
import kotlinx.coroutines.flow.update
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val user: EcoUser = EcoUser("", "", "", ecoPoints = 0, globalRank = 0, level = 0, joinedAt = ""),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val thisMonthKg: Double = 0.0,
    val totalPoints: Int = 0,
    val thisMonthPoints: Int = 0,
    val trees: Int = 0,
    val streakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val isEditingProfile: Boolean = false,
    val editFullName: String = "",
    val editEmail: String = "",
    val saving: Boolean = false,
    val invalid: Boolean = false,
    val globalRank: Int = 0,
    val hasUnread: Boolean = false,
    val emailPending: Boolean = false,
    val profileSaved: Boolean = false
)

class ProfileViewModel(
    private val economy: PointsEconomyRepository,
    private val getPointsWalletUseCase: GetPointsWalletUseCase,
    private val getMonthlyImpactUseCase: GetMonthlyImpactUseCase,
    private val getStreakSummaryUseCase: GetStreakSummaryUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val inbox: com.ecodala.core.domain.repository.NotificationRepository,
    private val authRepository: AuthRepository,
    private val rankings: com.ecodala.core.domain.repository.RankingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState(user = authRepository.currentUser() ?: ProfileUiState().user))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var observer: kotlinx.coroutines.Job? = null

    init {
        viewModelScope.launch {
            rankings.observe().collect { table ->
                _uiState.update { it.copy(globalRank = table.me?.rank ?: 0) }
            }
        }
        loadEconomy()
        viewModelScope.launch {
            inbox.notifications.catch { emit(emptyList()) }.collect { notifications ->
                _uiState.update { state -> state.copy(hasUnread = notifications.any { !it.isRead }) }
            }
        }
    }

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
                        user = sessionUserOrFallback(), isEditingProfile = false, saving = false,
                        emailPending = email != state.user.email, profileSaved = true, errorMessage = null
                    )
                }
                .onFailure { error -> _uiState.value = _uiState.value.copy(saving = false, errorMessage = error.message ?: "Error") }
        }
    }

    private fun loadEconomy() {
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
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        val user = sessionUserOrFallback()
        if (user.id.isBlank()) {
            _uiState.value = _uiState.value.copy(user = user, isLoading = false, errorMessage = "No session")
            return
        }
        val impact = getMonthlyImpactUseCase(progress)
        val wallet = getPointsWalletUseCase(progress, impact)
        val streak = getStreakSummaryUseCase(progress)
        val total = wallet.totalPoints
        val rating = progress.rating
        _uiState.value = _uiState.value.copy(
            user = user.copy(ecoPoints = total, level = rating.level),
            isLoading = false,
            errorMessage = null,
            thisMonthKg = impact.recycledKg,
            totalPoints = total,
            thisMonthPoints = wallet.thisMonthPoints,
            trees = rating.level,
            streakDays = streak.currentDays,
            longestStreakDays = streak.longestDays,
            editFullName = if (_uiState.value.isEditingProfile) _uiState.value.editFullName else user.fullName,
            editEmail = if (_uiState.value.isEditingProfile) _uiState.value.editEmail else user.email
        )
    }

    private fun sessionUserOrFallback(): EcoUser =
        authRepository.currentUser()?.let { user ->
            val state = _uiState.value
            if (user.id == state.user.id) user.copy(ecoPoints = state.totalPoints, level = state.user.level) else user
        } ?: EcoUser("", "", "", ecoPoints = 0, globalRank = 0, level = 0, joinedAt = "")
}

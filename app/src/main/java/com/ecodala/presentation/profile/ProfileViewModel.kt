package com.ecodala.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.data.dummy.DummyEcoData
import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.domain.model.EcoRatingCalculator
import com.ecodala.domain.model.EcoUser
import com.ecodala.domain.usecase.GetMonthlyImpactUseCase
import com.ecodala.domain.usecase.GetPointsWalletUseCase
import com.ecodala.domain.usecase.GetStreakSummaryUseCase
import com.ecodala.data.local.LocalProfileStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class ProfileUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val thisMonthKg: Double = 0.0,
    val totalPoints: Int = DummyEcoData.currentUser.ecoPoints,
    val thisMonthPoints: Int = 0,
    val trees: Int = 2,
    val streakDays: Int = 0,
    val nextStreakRewardPoints: Int = 0,
    val isEditingProfile: Boolean = false,
    val editFullName: String = "",
    val editEmail: String = "",
    val profileSaved: Boolean = false,
    val profileSaveError: Boolean = false
) {
    val sustainabilityScore: Int
        get() = (totalPoints.toLong() * 100 / (EcoRatingCalculator.MaxLevel * EcoRatingCalculator.PointsPerLevel))
            .coerceIn(0, 100).toInt()
    val nextMilestoneLevel: Int
        get() = (EcoRatingCalculator.calculate(totalPoints).level + 1).coerceAtMost(EcoRatingCalculator.MaxLevel)
}

class ProfileViewModel(
    private val repository: LocalEcoRepository = LocalEcoRepository.shared
) : ViewModel() {
    private val pointsRepository = repository
    private val getPointsWalletUseCase = GetPointsWalletUseCase(pointsRepository)
    private val getMonthlyImpactUseCase = GetMonthlyImpactUseCase(pointsRepository)
    private val getStreakSummaryUseCase = GetStreakSummaryUseCase(pointsRepository)

    private val _user = MutableStateFlow(localProfileUser())
    val user: StateFlow<EcoUser> = _user.asStateFlow()

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private var savingProfile = false

    init {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(repository.data, LocalProfileStore.profile) { data, profile -> data to profile }
                .collect { loadEconomy() }
        }
    }

    fun retry() {
        _user.value = localProfileUser()
        viewModelScope.launch { loadEconomy() }
    }

    fun startProfileEdit() {
        val user = _user.value
        _uiState.value = _uiState.value.copy(
            isEditingProfile = true,
            editFullName = user.fullName,
            editEmail = user.email,
            profileSaved = false,
            profileSaveError = false
        )
    }

    fun cancelProfileEdit() {
        _uiState.value = _uiState.value.copy(
            isEditingProfile = false,
            profileSaved = false,
            profileSaveError = false
        )
    }

    fun onEditFullNameChange(value: String) {
        _uiState.value = _uiState.value.copy(editFullName = value, profileSaved = false)
    }

    fun onEditEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(editEmail = value, profileSaved = false)
    }

    fun saveProfile() {
        if (savingProfile) return
        val name = _uiState.value.editFullName.trim().ifBlank { _user.value.fullName }
        val email = _uiState.value.editEmail.trim().ifBlank { _user.value.email }
        savingProfile = true
        _uiState.update { it.copy(profileSaveError = false) }

        viewModelScope.launch {
            try {
                LocalProfileStore.updateProfile(fullName = name, email = email)
                _user.update { it.copy(fullName = name, email = email) }
                _uiState.update {
                    it.copy(isEditingProfile = false, editFullName = name, editEmail = email, profileSaved = true)
                }
            } catch (_: IOException) {
                _uiState.update { it.copy(profileSaveError = true) }
            } finally {
                savingProfile = false
            }
        }
    }

    private suspend fun loadEconomy() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        val userResult = repository.currentUser()
        userResult.onSuccess { _user.value = it }

        val userId = DummyEcoData.currentUser.id
        val wallet = getPointsWalletUseCase(userId).getOrNull()
        val impact = getMonthlyImpactUseCase(userId).getOrNull()
        val streak = getStreakSummaryUseCase(userId).getOrNull()
        val total = wallet?.totalPoints ?: DummyEcoData.currentUser.ecoPoints
        val rating = EcoRatingCalculator.calculate(total)

        _uiState.update { state ->
            state.copy(
                isLoading = false,
                errorMessage = userResult.exceptionOrNull()?.message,
                thisMonthKg = impact?.recycledKg ?: 0.0,
                totalPoints = total,
                thisMonthPoints = wallet?.thisMonthPoints ?: 0,
                trees = rating.level.coerceAtLeast(1),
                streakDays = streak?.currentDays ?: 0,
                nextStreakRewardPoints = streak?.nextRewardPoints ?: 0,
            )
        }
        _user.update { it.copy(ecoPoints = total, level = rating.level) }
    }

    private fun localProfileUser(): EcoUser {
        val profile = LocalProfileStore.profile.value
        return DummyEcoData.currentUser.copy(
            fullName = profile.fullName ?: DummyEcoData.currentUser.fullName,
            email = profile.email ?: DummyEcoData.currentUser.email
        )
    }
}

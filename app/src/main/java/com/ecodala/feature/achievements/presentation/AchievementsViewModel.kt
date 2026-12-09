package com.ecodala.feature.achievements.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.repository.AuthRepository
import com.ecodala.core.domain.repository.PointsEconomyRepository
import com.ecodala.core.domain.model.Achievement
import com.ecodala.core.domain.usecase.GetAchievementProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AchievementsViewModel(
    private val auth: AuthRepository,
    pointsRepository: PointsEconomyRepository
) : ViewModel() {
    private val getAchievementProgressUseCase = GetAchievementProgressUseCase(pointsRepository)

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements: StateFlow<List<Achievement>> = _achievements

    init {
        loadAchievements()
    }

    private fun loadAchievements() {
        viewModelScope.launch {
            val uid = auth.currentUser()?.id ?: return@launch
            getAchievementProgressUseCase(uid).onSuccess { _achievements.value = it }
        }
    }
}

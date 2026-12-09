package com.ecodala.feature.challenges.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.data.repository.SubmissionRepository
import com.ecodala.core.domain.model.RecyclingChallenges
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ChallengesViewModel(repository: SubmissionRepository) : ViewModel() {
    val challenges = repository.observe().map { RecyclingChallenges.current(it) }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000, 0), emptyList())
}

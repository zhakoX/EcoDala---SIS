package com.ecodala.feature.challenges.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.Challenge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class ChallengesUiState(
    val challenges: List<Challenge> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class ChallengesViewModel(private val observeChallenges: com.ecodala.core.domain.usecase.ObserveChallenges) : ViewModel() {
    private val _uiState = MutableStateFlow(ChallengesUiState())
    val uiState: StateFlow<ChallengesUiState> = _uiState.asStateFlow()

    private var observer: kotlinx.coroutines.Job? = null

    init { retry() }

    fun retry() {
        observer?.cancel()
        _uiState.value = ChallengesUiState()
        observer = viewModelScope.launch {
            observeChallenges()
                .map { ChallengesUiState(challenges = it, isLoading = false) }
                .catch { _uiState.value = ChallengesUiState(isLoading = false, errorMessage = it.message ?: "Unable to load challenges.") }
                .collect { _uiState.value = it }
        }
    }
}

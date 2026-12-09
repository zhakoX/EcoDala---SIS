package com.ecodala.feature.leaderboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.data.repository.Rankings
import com.ecodala.core.data.repository.RankingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class LeaderboardState(val rankings: Rankings = Rankings(emptyList(), emptyList()), val loading: Boolean = true, val failed: Boolean = false)

class LeaderboardViewModel(private val repository: RankingsRepository) : ViewModel() {
    private val state = MutableStateFlow(LeaderboardState())
    val uiState = state.asStateFlow()
    private var observer: Job? = null

    init { retry() }

    fun retry() {
        observer?.cancel()
        state.value = LeaderboardState()
        observer = viewModelScope.launch {
            repository.observe().catch { state.value = LeaderboardState(loading = false, failed = true) }
                .collect { state.value = LeaderboardState(it, loading = false) }
        }
    }
}

package com.ecodala.feature.leaderboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.Faculty
import com.ecodala.core.domain.model.Rankings
import com.ecodala.core.domain.repository.RankingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class LeaderboardState(
    val rankings: Rankings = Rankings(loading = true),
    val saving: Boolean = false,
    val saveFailed: Boolean = false
)

class LeaderboardViewModel(private val repository: RankingsRepository) : ViewModel() {
    private val state = MutableStateFlow(LeaderboardState())
    val uiState = state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observe().collect { table ->
                state.update { it.copy(rankings = table) }
            }
        }
    }

    fun retry() = repository.retry()

    fun selectFaculty(faculty: Faculty?) {
        if (state.value.saving) return
        val uid = state.value.rankings.me?.userId ?: return
        state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val saved = try {
                withTimeoutOrNull(15000) { repository.selectFaculty(faculty) } != null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            }
            state.update { it.copy(saving = false, saveFailed = !saved && it.rankings.me?.userId == uid) }
        }
    }
}

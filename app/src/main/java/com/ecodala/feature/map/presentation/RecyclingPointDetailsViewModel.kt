package com.ecodala.feature.map.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.repository.RecyclingPointsRepository
import com.ecodala.core.domain.model.RecyclingPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecyclingPointDetailsUiState(
    val point: RecyclingPoint? = null,
    val loading: Boolean = true,
    val error: String? = null,
    val sustainableFact: String = "Recycling one ton of paper saves about 17 trees and thousands of liters of water."
)

class RecyclingPointDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RecyclingPointsRepository
) : ViewModel() {
    private val pointId: String = checkNotNull(savedStateHandle["pointId"])

    private val _uiState = MutableStateFlow(RecyclingPointDetailsUiState())
    val uiState: StateFlow<RecyclingPointDetailsUiState> = _uiState

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            try {
                val point = repository.findPoint(pointId)
                _uiState.update { it.copy(point = point, loading = false, error = if (point == null) "Point unavailable" else null) }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uiState.update { it.copy(loading = false, error = "Unable to load recycling point.") }
            }
        }
    }
}

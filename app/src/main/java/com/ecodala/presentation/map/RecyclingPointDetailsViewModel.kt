package com.ecodala.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.domain.repository.RecyclingPointsRepository
import kotlinx.coroutines.CancellationException
import com.ecodala.domain.model.RecyclingPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecyclingPointDetailsUiState(
    val point: RecyclingPoint? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val sustainableFact: String = "Recycling one ton of paper saves about 17 trees and thousands of liters of water."
)

class RecyclingPointDetailsViewModel(
    private val pointId: String,
    private val repository: RecyclingPointsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecyclingPointDetailsUiState())
    val uiState: StateFlow<RecyclingPointDetailsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (pointId.isBlank()) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Recycling point not found") }
                return@launch
            }
            try {
                val point = requireNotNull(repository.findPoint(pointId)) {
                    "Recycling point not found: $pointId"
                }
                _uiState.update { it.copy(point = point, isLoading = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
        }
    }
}

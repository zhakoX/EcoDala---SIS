package com.ecodala.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.data.dummy.DummyEcoData
import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.domain.model.WasteSubmission
import com.ecodala.domain.model.WasteType
import com.ecodala.domain.model.measuredWeightKg
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecyclingHistoryUiState(
    val submissions: List<WasteSubmission> = DummyEcoData.wasteSubmissions,
    val selectedType: WasteType? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredSubmissions: List<WasteSubmission>
        get() = selectedType?.let { type -> submissions.filter { it.wasteType == type } } ?: submissions

    val totalQuantityKg: Int
        get() = submissions.sumOf { it.measuredWeightKg }.toInt()

    val totalPoints: Int
        get() = submissions.sumOf { it.earnedPoints }
}

class RecyclingHistoryViewModel(
    private val repository: LocalEcoRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecyclingHistoryUiState())
    val uiState: StateFlow<RecyclingHistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { repository.data.collect { reloadHistory() } }
    }

    fun refresh() = reloadHistory()

    private fun reloadHistory() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        repository.submissions()
            .onSuccess { submissions ->
                _uiState.update { state ->
                    state.copy(
                        submissions = submissions,
                        isLoading = false
                    )
                }
            }
            .onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
            }
    }

    fun onTypeSelected(type: WasteType?) {
        _uiState.update { it.copy(selectedType = type) }
    }
}

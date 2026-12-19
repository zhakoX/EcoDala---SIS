package com.ecodala.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.repository.SubmissionRepository
import kotlinx.coroutines.flow.*
import com.ecodala.core.domain.model.WasteSubmission
import com.ecodala.core.domain.model.WasteType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecyclingHistoryUiState(
    val submissions: List<WasteSubmission> = emptyList(),
    val selectedType: WasteType? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredSubmissions: List<WasteSubmission>
        get() = selectedType?.let { type -> submissions.filter { it.wasteType == type } } ?: submissions

    val totalQuantityKg: Int
        get() = submissions
            .filter { it.unit == "kg" }
            .sumOf { it.quantity.toInt() }

    val totalPoints: Int
        get() = submissions.sumOf { it.earnedPoints }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class RecyclingHistoryViewModel(
    private val repository: SubmissionRepository
) : ViewModel() {
    private val revision = MutableStateFlow(0)
    private val filter = MutableStateFlow<WasteType?>(null)
    private val writeError = MutableStateFlow<String?>(null)
    private val entries = revision.flatMapLatest {
        repository.observe()
            .map { RecyclingHistoryUiState(submissions = it) }
            .onStart { emit(RecyclingHistoryUiState(submissions = emptyList(), isLoading = true)) }
            .catch { emit(RecyclingHistoryUiState(submissions = emptyList(), errorMessage = "Unable to load history.")) }
    }
    val uiState = combine(entries, filter, writeError) { state, type, error ->
        state.copy(selectedType = type, errorMessage = error ?: state.errorMessage)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000, replayExpirationMillis = 0), RecyclingHistoryUiState(submissions = emptyList(), isLoading = true))

    fun refresh() {
        writeError.value = null
        revision.update { it + 1 }
    }

    fun onTypeSelected(type: WasteType?) { filter.value = type }
    fun editComment(id: String, text: String) = change { repository.editComment(id, text) }
    fun delete(id: String) = change { repository.delete(id) }

    private fun change(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                writeError.value = null
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                writeError.value = "Unable to save the change."
            }
        }
    }
}

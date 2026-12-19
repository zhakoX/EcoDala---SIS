package com.ecodala.feature.tree.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.VirtualTree
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class VirtualTreeUiState(
    val tree: VirtualTree,
    val empty: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class VirtualTreeViewModel(private val observeTree: com.ecodala.core.domain.usecase.ObserveTree) : ViewModel() {
    private val _uiState = MutableStateFlow(VirtualTreeUiState(observeTree.preview(0)))
    val uiState: StateFlow<VirtualTreeUiState> = _uiState.asStateFlow()
    private var observer: Job? = null

    init { refresh() }

    fun refresh() {
        observer?.cancel()
        observer = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            observeTree().catch { error ->
                if (error is CancellationException) throw error
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message ?: "Unable to load tree progress.")
            }.collect { (tree, empty) ->
                _uiState.value = VirtualTreeUiState(tree, empty, isLoading = false)
            }
        }
    }

    fun previewLevel(level: Int) {
        _uiState.value = _uiState.value.copy(
            tree = observeTree.preview(level)
        )
    }
}

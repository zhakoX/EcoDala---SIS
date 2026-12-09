package com.ecodala.feature.scanner.presentation

import androidx.lifecycle.ViewModel
import com.ecodala.core.domain.model.WasteType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AiWasteScannerUiState(val photoPath: String? = null, val category: WasteType = WasteType.Plastic, val cameraError: Boolean = false)

class AiWasteScannerViewModel : ViewModel() {
    private val state = MutableStateFlow(AiWasteScannerUiState())
    val uiState = state.asStateFlow()

    fun capture(path: String?) {
        state.update { it.copy(photoPath = path, cameraError = path.isNullOrBlank()) }
    }

    fun select(category: WasteType) {
        state.update { it.copy(category = category) }
    }
}

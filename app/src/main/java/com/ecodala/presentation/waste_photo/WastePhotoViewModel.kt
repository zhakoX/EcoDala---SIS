package com.ecodala.presentation.waste_photo

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface WastePhotoUiState {
    data object Idle : WastePhotoUiState
    data object Loading : WastePhotoUiState
    data class Success(val photo: Bitmap) : WastePhotoUiState
    data class Error(val message: String) : WastePhotoUiState
}

class WastePhotoViewModel : ViewModel() {
    private val _state = MutableStateFlow<WastePhotoUiState>(WastePhotoUiState.Idle)
    val state = _state.asStateFlow()

    fun beginCapture(): Boolean {
        if (_state.value == WastePhotoUiState.Loading) return false
        _state.value = WastePhotoUiState.Loading
        return true
    }

    fun onCameraLaunchFailed() {
        _state.value = WastePhotoUiState.Error(
            "Не удалось открыть камеру. Проверьте, что на устройстве есть приложение камеры, и попробуйте ещё раз."
        )
    }

    fun onPermissionDenied() {
        _state.value = WastePhotoUiState.Error(
            "В доступе к камере отказано. Предоставьте разрешение, чтобы сделать снимок."
        )
    }

    fun onPhotoResult(bitmap: Bitmap?) {
        _state.value = if (bitmap == null) {
            WastePhotoUiState.Error("Съёмка отменена. Нажмите «Повторить», чтобы сделать снимок.")
        } else {
            WastePhotoUiState.Success(bitmap)
        }
    }
}
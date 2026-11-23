package com.ecodala.presentation.waste_photo

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// 1. Описываем 4 состояния экрана (UiState)
sealed interface WastePhotoUiState {
    data object Idle : WastePhotoUiState
    data object Loading : WastePhotoUiState
    data class Success(val photo: Bitmap) : WastePhotoUiState
    data class Error(val message: String) : WastePhotoUiState
}

// 2. Сам ViewModel
class WastePhotoViewModel : ViewModel() {

    // Приватное состояние, начинает с Idle
    private val _state = MutableStateFlow<WastePhotoUiState>(WastePhotoUiState.Idle)

    // Публичное неизменяемое состояние наружу для экрана
    val state = _state.asStateFlow()

    // Пользователь нажал кнопку "Сделать фото"
    fun onTakePhotoClicked(launchCamera: () -> Unit) {
        if (!beginCapture()) return

        launchCamera()
    }

    fun beginCapture(): Boolean {
        if (_state.value is WastePhotoUiState.Loading) {
            return false
        }

        _state.value = WastePhotoUiState.Loading
        return true
    }

    fun onCameraLaunchFailed() {
        _state.value = WastePhotoUiState.Error(
            "Не удалось открыть камеру. Проверьте, что на устройстве есть приложение камеры, и попробуйте ещё раз."
        )
    }


    // Юзер нажал "Don't allow" (Check 1: Say "No")
    fun onPermissionDenied() {
        _state.value = WastePhotoUiState.Error(
            "В доступе к камере отказано. Предоставьте разрешение, чтобы сделать снимок."
        )
    }

    // Камера вернула результат (Check 2: Say "Yes" и Check 5: Break it)
    fun onPhotoResult(bitmap: Bitmap?) {
        viewModelScope.launch {
            if (bitmap != null) {
                // Фото успешно сделано
                _state.value = WastePhotoUiState.Success(bitmap)
            } else {
                // Юзер нажал системную кнопку "Назад" в камере (отменил)
                _state.value = WastePhotoUiState.Error(
                    "Съемка отменена. Нажмите Повторить (Retry), чтобы сделать снимок."
                )
            }
        }
    }

    // Сброс ошибки при нажатии Retry
    fun retry() {
        _state.value = WastePhotoUiState.Idle
    }
}
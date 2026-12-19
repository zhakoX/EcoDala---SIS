package com.ecodala.feature.auth.presentation

import com.ecodala.core.domain.usecase.ResetPasswordUseCase
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val emailSent: Boolean = false,
    val errorMessage: String? = null
)

class ForgotPasswordViewModel(private val resetPasswordUseCase: ResetPasswordUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailSent = false,
                errorMessage = null
            )
        }
    }

    fun sendResetLink() {
        val email = _uiState.value.email.trim()

        if (_uiState.value.isLoading) return
        if (!email.contains("@") || !email.contains(".")) {
            _uiState.update { it.copy(emailSent = false, errorMessage = "invalid_email") }
            return
        }
        _uiState.update { it.copy(email = email, isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = resetPasswordUseCase(email)
            _uiState.update { it.copy(isLoading = false, emailSent = result.isSuccess, errorMessage = result.exceptionOrNull()?.message) }
        }
    }
}

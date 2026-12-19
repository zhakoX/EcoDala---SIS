package com.ecodala.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.SocialAuthProvider
import com.ecodala.core.domain.usecase.LoginUseCase
import com.ecodala.core.domain.usecase.LogoutUseCase
import com.ecodala.core.domain.usecase.RegisterUseCase
import com.ecodala.core.domain.usecase.ResendVerificationUseCase
import com.ecodala.core.domain.usecase.SocialLoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VerificationStatus { Ready, Sending, Sent, Failed }

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val fullName: String = "",
    val acceptedTerms: Boolean = false,
    val rememberMe: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val verificationStatus: VerificationStatus = VerificationStatus.Ready
)

class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val socialLoginUseCase: SocialLoginUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val resendVerificationUseCase: ResendVerificationUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun resendVerification() {
        if (_uiState.value.verificationStatus == VerificationStatus.Sending) return
        _uiState.update { it.copy(verificationStatus = VerificationStatus.Sending) }
        viewModelScope.launch {
            val result = resendVerificationUseCase()
            _uiState.update {
                it.copy(verificationStatus = if (result.isSuccess) VerificationStatus.Sent else VerificationStatus.Failed)
            }
        }
    }

    fun backToLogin(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onSignedOut()
        }
    }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, errorMessage = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, errorMessage = null) }
    fun onFullNameChange(value: String) = _uiState.update { it.copy(fullName = value, errorMessage = null) }
    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    fun onAcceptedTermsChange(value: Boolean) = _uiState.update { it.copy(acceptedTerms = value, errorMessage = null) }
    fun onRememberMeChange(value: Boolean) = _uiState.update { it.copy(rememberMe = value) }

    fun onLoginSubmit(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            loginUseCase(state.email, state.password)
                .onSuccess {
                    _uiState.update { current -> current.copy(isLoading = false) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Unable to sign in") }
                }
        }
    }

    fun onRegisterSubmit(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            registerUseCase(state.fullName, state.email, state.password, state.confirmPassword, state.acceptedTerms)
                .onSuccess {
                    _uiState.update { current -> current.copy(isLoading = false) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Unable to create account") }
                }
        }
    }

    fun onSocialLoginSubmit(provider: SocialAuthProvider, onSuccess: () -> Unit) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            socialLoginUseCase(provider)
                .onSuccess { user ->
                    _uiState.update { it.copy(isLoading = false, email = user.email, fullName = user.fullName) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Social sign in failed") }
                }
        }
    }
}

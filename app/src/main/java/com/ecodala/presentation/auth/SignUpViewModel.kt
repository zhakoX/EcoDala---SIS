package com.ecodala.presentation.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import androidx.lifecycle.viewModelScope
import com.ecodala.domain.repository.AuthRepository
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SignUpState {
    data object Idle : SignUpState
    data object Loading : SignUpState
    data object Success : SignUpState
    data class Error(val message: String) : SignUpState
}

class SignUpViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow<SignUpState>(SignUpState.Idle)
    val state = _state.asStateFlow()

    fun signUp(email: String, password: String) {
        authenticate(email, password, createAccount = true)
    }

    fun signIn(email: String, password: String) {
        authenticate(email, password, createAccount = false)
    }

    private fun authenticate(email: String, password: String, createAccount: Boolean) {
        if (_state.value is SignUpState.Loading || _state.value is SignUpState.Success) return

        val address = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
            _state.value = SignUpState.Error("Enter a valid email address.")
            return
        }
        if (password.isEmpty()) {
            _state.value = SignUpState.Error("Enter your password.")
            return
        }
        if (createAccount && password.length < 6) {
            _state.value = SignUpState.Error("Use at least 6 characters for your password.")
            return
        }

        _state.value = SignUpState.Loading

        viewModelScope.launch {
            try {
                if (createAccount) {
                    repository.signUp(address, password)
                } else {
                    repository.signIn(address, password)
                }
                _state.value = SignUpState.Success
            } catch (error: FirebaseException) {
                val message = when (error) {
                    is FirebaseAuthWeakPasswordException -> "Choose a stronger password."
                    is FirebaseAuthInvalidCredentialsException,
                    is FirebaseAuthInvalidUserException -> "Wrong email or password."
                    is FirebaseAuthUserCollisionException -> "This email already has an account."
                    is FirebaseNetworkException -> "No connection. Try again."
                    is FirebaseTooManyRequestsException -> "Too many attempts. Try again later."
                    else -> "Something went wrong. Try again."
                }
                _state.value = SignUpState.Error(message)
            }
        }
    }
}

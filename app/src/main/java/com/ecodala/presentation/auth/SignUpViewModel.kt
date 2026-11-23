package com.ecodala.presentation.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SignUpState {
    data object Idle : SignUpState
    data object Loading : SignUpState
    data class Success(val email: String) : SignUpState
    data class Error(val message: String) : SignUpState
}

class SignUpViewModel(private val auth: FirebaseAuth) : ViewModel() {
    private val _state = MutableStateFlow<SignUpState>(SignUpState.Idle)
    val state = _state.asStateFlow()

    fun signUp(email: String, password: String) {
        if (_state.value is SignUpState.Loading || _state.value is SignUpState.Success) return

        val address = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
            _state.value = SignUpState.Error("Enter a valid university email address.")
            return
        }
        if (password.length < 6) {
            _state.value = SignUpState.Error("Use at least 6 characters for your password.")
            return
        }

        _state.value = SignUpState.Loading
        auth.createUserWithEmailAndPassword(address, password)
            .addOnCompleteListener { task ->
                _state.value = if (task.isSuccessful) {
                    SignUpState.Success(address)
                } else {
                    val message = when (task.exception) {
                        is FirebaseAuthWeakPasswordException -> "Choose a stronger password."
                        is FirebaseAuthUserCollisionException -> "An account already exists for this email."
                        is FirebaseAuthInvalidCredentialsException -> "Check your email address."
                        is FirebaseNetworkException -> "Check your connection and try again."
                        is FirebaseTooManyRequestsException -> "Too many attempts. Try again later."
                        else -> "Could not create your account. Try again."
                    }
                    SignUpState.Error(message)
                }
            }
    }
}

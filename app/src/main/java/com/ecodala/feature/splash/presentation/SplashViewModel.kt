package com.ecodala.feature.splash.presentation

import androidx.lifecycle.ViewModel
import com.ecodala.core.domain.repository.AuthRepository
import com.ecodala.core.navigation.EcoDalaRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SplashUiState(
    val nextRoute: String = EcoDalaRoute.Login.route,
    val isReady: Boolean = false
)

class SplashViewModel(authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(
        SplashUiState(
            nextRoute = if (authRepository.currentUser() != null) EcoDalaRoute.Home.route else EcoDalaRoute.Login.route,
            isReady = true
        )
    )
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()
}

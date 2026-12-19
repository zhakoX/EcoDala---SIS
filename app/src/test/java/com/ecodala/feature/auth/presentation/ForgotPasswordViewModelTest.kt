package com.ecodala.feature.auth.presentation

import com.ecodala.core.domain.usecase.ResetPasswordUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ForgotPasswordViewModelTest {
    @get:org.junit.Rule val mainDispatcher = com.ecodala.core.testing.MainDispatcherRule()
    @Test
    fun sendResetLink_rejectsInvalidEmail() {
        val viewModel = ForgotPasswordViewModel(ResetPasswordUseCase(AuthViewModelTest.FakeAuthRepository()))

        viewModel.onEmailChange("invalid")
        viewModel.sendResetLink()

        assertFalse(viewModel.uiState.value.emailSent)
        assertEquals("invalid_email", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun sendResetLink_acceptsAndTrimsValidEmail() = runTest {
        val viewModel = ForgotPasswordViewModel(ResetPasswordUseCase(AuthViewModelTest.FakeAuthRepository()))

        viewModel.onEmailChange("  user@ecodala.kz ")
        viewModel.sendResetLink()

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.emailSent)
        assertEquals("user@ecodala.kz", viewModel.uiState.value.email)
    }
}

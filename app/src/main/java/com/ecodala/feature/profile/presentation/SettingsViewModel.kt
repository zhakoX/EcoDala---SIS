package com.ecodala.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.notifications.PushRegistration
import com.ecodala.core.domain.model.AppSettings
import com.ecodala.core.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow

typealias SettingsUiState = AppSettings

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val push: PushRegistration
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = settingsRepository.settings

    fun setPushNotificationsEnabled(value: Boolean) {
        settingsRepository.update { it.copy(pushNotificationsEnabled = value) }
        viewModelScope.launch {
            try {
                if (value) push.sync() else push.unregister()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // The saved preference remains effective while token changes can be retried.
            }
        }
    }

    fun setLocationEnabled(value: Boolean) {
        settingsRepository.update { it.copy(locationEnabled = value) }
    }

    fun setDarkModeEnabled(value: Boolean) {
        settingsRepository.update { it.copy(darkModeEnabled = value) }
    }

    fun setPreferredUnit(value: String) {
        settingsRepository.update { it.copy(preferredUnit = value) }
    }

    fun setAppLanguage(value: String) {
        settingsRepository.update { it.copy(appLanguageTag = value) }
    }
}

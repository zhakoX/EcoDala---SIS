package com.ecodala.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.notifications.PushRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.ecodala.core.settings.AppSettings
import com.ecodala.core.settings.AppSettingsStore
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val push: PushRegistration) : ViewModel() {
    val uiState: StateFlow<AppSettings> = AppSettingsStore.settings

    fun setPushNotificationsEnabled(value: Boolean) {
        AppSettingsStore.update { it.copy(pushNotificationsEnabled = value) }
        viewModelScope.launch {
            try {
                if (value) push.sync() else push.unregister()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // The local preference applies even if token cleanup needs a connection.
            }
        }
    }

    fun setLocationEnabled(value: Boolean) {
        AppSettingsStore.update { it.copy(locationEnabled = value) }
    }

    fun setDarkModeEnabled(value: Boolean) {
        AppSettingsStore.update { it.copy(darkModeEnabled = value) }
    }

    fun setPreferredUnit(value: String) {
        AppSettingsStore.update { it.copy(preferredUnit = value) }
    }

    fun setAppLanguage(value: String) {
        AppSettingsStore.update { it.copy(appLanguageTag = value) }
    }
}

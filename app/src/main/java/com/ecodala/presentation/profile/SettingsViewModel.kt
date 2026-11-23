package com.ecodala.presentation.profile

import androidx.lifecycle.ViewModel
import com.ecodala.core.settings.AppSettings
import com.ecodala.core.settings.AppSettingsStore
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val settingsStore: AppSettingsStore) : ViewModel() {
    val uiState: StateFlow<AppSettings> = settingsStore.settings

    fun setDarkModeEnabled(value: Boolean) {
        settingsStore.update { it.copy(darkModeEnabled = value) }
    }

    fun setPreferredUnit(value: String) {
        settingsStore.update { it.copy(preferredUnit = value) }
    }

    fun setAppLanguage(value: String) {
        settingsStore.update { it.copy(appLanguageTag = value) }
    }
}

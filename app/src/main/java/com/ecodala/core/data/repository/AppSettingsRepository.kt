package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.AppSettings
import com.ecodala.core.domain.repository.SettingsRepository
import com.ecodala.core.settings.AppSettingsStore
import kotlinx.coroutines.flow.StateFlow

class DataStoreSettingsRepository : SettingsRepository {
    override val settings: StateFlow<AppSettings> = AppSettingsStore.settings

    override fun update(transform: (AppSettings) -> AppSettings) {
        AppSettingsStore.update(transform)
    }
}

package com.ecodala.core.domain.model

data class AppSettings(
    val pushNotificationsEnabled: Boolean = true,
    val locationEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val preferredUnit: String = "kg",
    val appLanguageTag: String = "en"
)

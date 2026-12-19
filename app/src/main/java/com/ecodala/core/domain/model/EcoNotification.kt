package com.ecodala.core.domain.model

data class EcoNotification(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val type: NotificationType,
    val isRead: Boolean
)

enum class NotificationType { Achievement, Challenge, Recycling, System }

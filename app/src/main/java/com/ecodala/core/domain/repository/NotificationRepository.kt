package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.EcoNotification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    val notifications: Flow<List<EcoNotification>>
    fun receive(uid: String, item: EcoNotification)
    fun markAllAsRead()
    fun toggleRead(id: String)
}

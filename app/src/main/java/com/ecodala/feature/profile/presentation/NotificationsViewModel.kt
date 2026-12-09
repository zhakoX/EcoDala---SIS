package com.ecodala.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.notifications.NotificationInbox
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class NotificationsViewModel(private val inbox: NotificationInbox) : ViewModel() {
    val notifications = inbox.notifications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000, 0), emptyList())

    fun markAllAsRead() = inbox.markAllAsRead()
    fun toggleRead(id: String) = inbox.toggleRead(id)
}

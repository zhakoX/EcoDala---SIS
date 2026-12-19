package com.ecodala.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.model.EcoNotification
import com.ecodala.core.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

data class NotificationsUiState(
    val notifications: List<EcoNotification> = emptyList(),
    val loading: Boolean = true,
    val failed: Boolean = false
)

class NotificationsViewModel(private val repository: NotificationRepository) : ViewModel() {
    private val revision = kotlinx.coroutines.flow.MutableStateFlow(0)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<NotificationsUiState> = revision.flatMapLatest {
        repository.notifications.map { NotificationsUiState(it, loading = false) }
            .onStart { emit(NotificationsUiState()) }
            .catch { emit(NotificationsUiState(loading = false, failed = true)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000, 0), NotificationsUiState())

    fun retry() { revision.value++ }
    fun markAllAsRead() = repository.markAllAsRead()
    fun toggleRead(id: String) = repository.toggleRead(id)
}

package com.ecodala.feature.map.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.repository.FacilityNotesRepository
import com.ecodala.core.domain.model.EcoReport
import com.ecodala.core.domain.model.EcoReportComment
import com.ecodala.core.domain.model.EcoReportStatus
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReportDetailsState(val report: EcoReport? = null, val failed: Boolean = false, val saving: Boolean = false)

class ReportDetailsViewModel(handle: SavedStateHandle, private val notes: FacilityNotesRepository) : ViewModel() {
    private val id = checkNotNull(handle.get<String>("reportId"))
    private val state = MutableStateFlow(ReportDetailsState())
    val uiState = state.asStateFlow()

    init { load() }

    fun load() = action {
        checkNotNull(notes.all().firstOrNull { it.id == id })
    }

    fun verify() = edit { it.copy(status = EcoReportStatus.Verified, verificationCount = 1) }

    fun comment(issue: String) = edit {
        it.copy(comments = it.comments + EcoReportComment(it.reportedBy, issue, LocalDate.now().toString()))
    }

    fun attach(path: String) = edit { it.copy(photoPath = path) }

    private fun edit(transform: (EcoReport) -> EcoReport) = action {
        notes.update(id, transform)
        notes.all().first { it.id == id }
    }

    private fun action(block: suspend () -> EcoReport) {
        if (state.value.saving) return
        state.value = state.value.copy(saving = true, failed = false)
        viewModelScope.launch {
            try {
                state.value = ReportDetailsState(block())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state.value = state.value.copy(saving = false, failed = true)
            }
        }
    }
}

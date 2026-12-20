package com.ecodala.feature.submit.presentation

import com.ecodala.core.domain.model.AppSettings
import com.ecodala.core.domain.model.WasteSubmission
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.repository.SettingsRepository
import com.ecodala.core.domain.repository.SubmissionRepository
import com.ecodala.core.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SubmitWasteViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val result = CompletableDeferred<String>()
    private var requests = 0
    private val repository = object : SubmissionRepository {
        override fun observe() = emptyFlow<List<WasteSubmission>>()
        override suspend fun add(type: WasteType, quantity: Int, unit: String, comment: String): String {
            requests++
            return result.await()
        }
        override suspend fun delete(id: String) = error("Unexpected delete")
        override suspend fun editComment(id: String, comment: String) = error("Unexpected edit")
    }
    private val settings = object : SettingsRepository {
        override val settings = MutableStateFlow(AppSettings())
        override fun update(transform: (AppSettings) -> AppSettings) {
            settings.value = transform(settings.value)
        }
    }

    @Test
    fun repeatedTapWhilePendingCreatesOneRequest() = runTest {
        val model = SubmitWasteViewModel(repository, settings)
        model.submitWaste()
        model.submitWaste()
        runCurrent()
        assertEquals(1, requests)
        assertTrue(model.uiState.value.isSubmitting)
        assertFalse(model.uiState.value.submitFailed)
        result.complete("id")
        runCurrent()
        assertTrue(model.uiState.value.submitted)
    }

    @Test
    fun rejectedWritePreservesDraft() = runTest {
        val model = SubmitWasteViewModel(repository, settings)
        model.onCommentChange("Glass")
        model.submitWaste()
        result.completeExceptionally(IllegalStateException("Rejected"))
        runCurrent()
        assertTrue(model.uiState.value.submitFailed)
        assertFalse(model.uiState.value.isSubmitting)
        assertEquals("Glass", model.uiState.value.comment)
    }
}

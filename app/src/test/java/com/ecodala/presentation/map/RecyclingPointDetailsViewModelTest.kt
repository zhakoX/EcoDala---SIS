package com.ecodala.presentation.map

import com.ecodala.data.local.EcoLocalCache
import com.ecodala.data.local.LocalProfileStore

import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecyclingPointDetailsViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun pointIdParameterSelectsTheExactPoint() = runTest {
        val model = RecyclingPointDetailsViewModel("point-8", LocalEcoRepository(10, EcoLocalCache, LocalProfileStore))
        advanceUntilIdle()
        assertEquals("point-8", model.uiState.value.point?.id)
        assertFalse(model.uiState.value.isLoading)
    }

    @Test fun missingIdShowsErrorWithoutCrashing() = runTest {
        val model = RecyclingPointDetailsViewModel("", LocalEcoRepository(0, EcoLocalCache, LocalProfileStore))
        advanceUntilIdle()
        assertFalse(model.uiState.value.isLoading)
        assertNull(model.uiState.value.point)
        assertNotNull(model.uiState.value.errorMessage)
    }

    @Test fun invalidIdShowsError_insteadOfAnotherPoint() = runTest {
        val model = RecyclingPointDetailsViewModel("missing", LocalEcoRepository(10, EcoLocalCache, LocalProfileStore))
        advanceUntilIdle()
        assertNull(model.uiState.value.point)
        assertNotNull(model.uiState.value.errorMessage)
    }
}

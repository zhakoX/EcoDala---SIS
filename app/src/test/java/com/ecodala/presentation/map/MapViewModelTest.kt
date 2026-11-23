package com.ecodala.presentation.map

import com.ecodala.data.local.EcoLocalCache
import com.ecodala.data.local.LocalProfileStore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.ecodala.data.remote.OverpassApi
import com.ecodala.data.remote.OverpassElement
import com.ecodala.data.remote.OverpassResponse
import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.data.repository.OverpassRecyclingPointsRepository
import java.net.SocketTimeoutException
import com.ecodala.domain.model.WasteType
import com.ecodala.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun timedOutUpdateShowsSavedAlmatyPointsAndRetryUsesFreshData() = runTest {
        var fail = true
        val remote = OverpassRecyclingPointsRepository(object : OverpassApi {
            override suspend fun query(query: String): OverpassResponse {
                if (fail) throw SocketTimeoutException("timeout")
                val point = OverpassElement("node", 123L, 43.25, 76.95, null, mapOf("name" to "Fresh point"))
                return OverpassResponse(listOf(point), null)
            }
        })
        val model = MapViewModel(SavedStateHandle(), LocalEcoRepository(0, EcoLocalCache, LocalProfileStore), remote)
        advanceUntilIdle()
        assertNotNull(model.uiState.value.errorMessage)
        assertTrue(model.uiState.value.allPoints.any { it.name == "Ecosen" })
        assertEquals("Ecosen", remote.findPoint("osm-way-1282507236")?.name)

        fail = false
        model.onRetry()
        advanceUntilIdle()
        assertNull(model.uiState.value.errorMessage)
        assertEquals("Fresh point", model.uiState.value.allPoints.single().name)
        clear(model)
    }

    private fun clear(model: MapViewModel) {
        ViewModelStore().apply { put("map", model); clear() }
    }

    @Test fun searchAndCategory_matchEveryAcceptedTypeNotJustPrimaryType() = runTest {
        val repository = LocalEcoRepository(10, EcoLocalCache, LocalProfileStore)
        val model = MapViewModel(SavedStateHandle(), repository, repository)
        advanceUntilIdle()
        assertEquals(12, model.uiState.value.filteredPoints.size)
        model.onSearchQueryChange("campus")
        model.onCategorySelected(WasteType.Plastic)
        assertTrue(model.uiState.value.filteredPoints.any { it.id == "point-5" })
        assertTrue(model.uiState.value.filteredPoints.all { WasteType.Plastic in it.acceptedWasteTypes })
        model.onSearchQueryChange("does-not-exist")
        assertTrue(model.uiState.value.filteredPoints.isEmpty())
        clear(model)
    }

    @Test fun favouriteToggle_andSavedSearchSurviveViewModelRecreation() = runTest {
        val repository = LocalEcoRepository(10, EcoLocalCache, LocalProfileStore)
        val handle = SavedStateHandle()
        val model = MapViewModel(handle, repository, repository)
        advanceUntilIdle()
        model.onSearchQueryChange("campus")
        model.onCategorySelected(WasteType.Paper)
        model.onFavouriteClick("point-5")
        advanceUntilIdle()
        assertTrue("point-5" in model.uiState.value.favouriteIds)
        val restoredHandle = SavedStateHandle(mapOf("search" to handle.get<String>("search"), "category" to handle.get<String>("category")))
        clear(model)
        val restored = MapViewModel(restoredHandle, repository, repository)
        advanceUntilIdle()
        assertEquals("campus", restored.uiState.value.searchQuery)
        assertEquals(WasteType.Paper, restored.uiState.value.selectedWasteType)
        assertTrue("point-5" in restored.uiState.value.favouriteIds)
        restored.onFavouriteClick("point-5")
        advanceUntilIdle()
        assertFalse("point-5" in restored.uiState.value.favouriteIds)
        clear(restored)
    }

    @Test fun errorRetry_keepsErrorUntilSimulationIsDisabled() = runTest {
        val repository = LocalEcoRepository(10, EcoLocalCache, LocalProfileStore)
        val model = MapViewModel(SavedStateHandle(), repository, repository)
        assertTrue(model.uiState.value.isLoading)
        advanceUntilIdle()
        model.onDemoErrorClick()
        advanceUntilIdle()
        assertNotNull(model.uiState.value.errorMessage)
        assertTrue(model.uiState.value.allPoints.isEmpty())
        model.onRetry()
        advanceUntilIdle()
        assertNotNull(model.uiState.value.errorMessage)
        model.onDemoErrorDisabled()
        advanceUntilIdle()
        assertNull(model.uiState.value.errorMessage)
        assertFalse(model.uiState.value.isLoading)
        assertEquals(12, model.uiState.value.filteredPoints.size)
        clear(model)
    }
}

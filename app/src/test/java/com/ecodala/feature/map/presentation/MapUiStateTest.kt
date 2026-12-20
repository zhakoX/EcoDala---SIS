package com.ecodala.feature.map.presentation

import com.ecodala.core.data.dummy.DummyEcoData
import com.ecodala.core.domain.model.BiotoiletStatus
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.model.WaterStationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MapUiStateTest {
    @Test
    fun filteredPoints_filtersByWasteTypeAndSearchQuery() {
        val state = MapUiState(
            searchQuery = "green",
            selectedWasteType = WasteType.Plastic,
            allPoints = DummyEcoData.recyclingPoints
        )

        assertTrue(state.filteredPoints.isNotEmpty())
        assertTrue(state.filteredPoints.all { point ->
            WasteType.Plastic in point.acceptedWasteTypes &&
                point.name.lowercase().contains("green")
        })
    }

    @Test fun nearestAndRevocation() {
        val point = DummyEcoData.recyclingPoints.first()
        val state = MapUiState(allPoints = listOf(point.copy(latitude = 0.0), point), nearest = true)
        val located = state.located(com.ecodala.core.domain.model.MapPosition(point.latitude, point.longitude))
        assertEquals(0, located.filteredPoints.first().distanceMeters)
        assertTrue(located.located(null).filteredPoints.all { it.distanceMeters == null })
    }

    @Test fun filtersUseTags() {
        val tags = mapOf("amenity" to "drinking_water", "bottle" to "yes", "opening_hours" to "24/7")
        val facts = com.ecodala.core.data.remote.OsmFacts.facts(tags, com.ecodala.core.domain.model.MapCategory.Water)
        val water = DummyEcoData.waterStations.first().copy(facts = facts)
        val state = MapUiState(allWaterStations = listOf(water, water.copy(facts = null)),
            waterStationFilter = WaterStationFilter(refillOnly = true, listed24 = true))
        assertEquals(listOf(water), state.filteredWaterStations)
    }
}

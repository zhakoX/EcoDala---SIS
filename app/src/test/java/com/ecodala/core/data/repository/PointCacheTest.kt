package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.*
import com.ecodala.core.domain.model.WasteType
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PointCacheTest {
    private val rows = mutableMapOf<String, MapCache>()
    private val dao = object : PointDao() {
        override suspend fun cached(key: String) = rows[key]
        override suspend fun save(row: MapCache) { rows[row.query] = row }
    }
    private var response: OverpassResponse? = null
    private fun source() = MapSource(object : OverpassApi {
        override suspend fun query(query: String) = response ?: throw IOException()
    }, dao, com.squareup.moshi.Moshi.Builder().add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory()).build())
    private fun repository() = OverpassRecyclingPointsRepository(source())

    @Test fun restoresAfterRestartAndReplacesOnSuccess() = runTest {
        assertTrue(runCatching { repository().loadPoints() }.exceptionOrNull() is IOException)
        val node = OverpassElement("node", 1L, 43.2, 76.9, null, mapOf("amenity" to "recycling", "recycling:glass" to "yes"))
        response = OverpassResponse(listOf(node, node), null)
        val fresh = repository().loadPoints()
        assertFalse(fresh.offline)
        assertTrue(WasteType.Glass in fresh.points.single().acceptedWasteTypes)
        response = OverpassResponse(emptyList(), "timeout")
        assertTrue(repository().loadPoints().offline)
        assertTrue(runCatching { OverpassFacilitiesRepository(source()).toilets() }.isFailure)
        response = OverpassResponse(emptyList(), null)
        OverpassFacilitiesRepository(source()).toilets()
        repository().loadPoints(com.ecodala.core.domain.repository.MapArea(
            com.ecodala.core.domain.model.MapPosition(43.2, 76.9),
            com.ecodala.core.domain.model.MapPosition(43.3, 77.0)))
        response = null
        assertEquals(fresh.copy(offline = true), repository().loadPoints())
        response = OverpassResponse(emptyList(), null)
        assertTrue(repository().loadPoints().points.isEmpty())
        assertEquals(3, rows.size)
    }
}

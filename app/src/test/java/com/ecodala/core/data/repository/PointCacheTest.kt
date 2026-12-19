package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.*
import com.ecodala.core.domain.model.WasteType
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class PointCacheTest {
    private val rows = MutableStateFlow(emptyList<PointEntity>())
    private val dao = object : PointDao() {
        override fun observe() = rows
        override suspend fun clear() { rows.value = emptyList() }
        override suspend fun insert(rows: List<PointEntity>) { this@PointCacheTest.rows.value = rows }
    }
    private var response: OverpassResponse? = null
    private fun repository() = OverpassRecyclingPointsRepository(object : OverpassApi {
        override suspend fun query(query: String) = response ?: throw IOException()
    }, dao)

    @Test fun mapsAllFields() {
        for (types in listOf("", "Glass,Plastic")) {
            val row = PointEntity("a", "B", "C", "123", "24h", 1.0, 2.0, 3.5, 400, types, 20)
            assertEquals(row, row.toDomain().toEntity())
        }
    }

    @Test fun restoresAfterRestartAndReplacesOnSuccess() = runTest {
        assertTrue(runCatching { repository().loadPoints() }.exceptionOrNull() is IOException)
        val node = OverpassElement("node", 1L, 43.2, 76.9, null, mapOf("recycling:glass" to "yes"))
        response = OverpassResponse(listOf(node), null)
        val fresh = repository().loadPoints()
        assertFalse(fresh.offline)
        assertTrue(WasteType.Glass in fresh.points.single().acceptedWasteTypes)
        response = null
        assertEquals(fresh.copy(offline = true), repository().loadPoints())
        response = OverpassResponse(emptyList(), null)
        assertTrue(repository().loadPoints().points.isEmpty())
        assertTrue(rows.value.isEmpty())
    }
}

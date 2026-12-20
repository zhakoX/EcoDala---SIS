package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.PlaceDto
import com.ecodala.core.data.remote.PlacesApi
import com.ecodala.core.data.remote.PlacesPage
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PlacesRepositoryTest {
    @get:Rule val folder = TemporaryFolder()
    private val calls = mutableListOf<Int>()
    private val api = object : PlacesApi {
        override suspend fun search(session: String, topic: String, page: Int): PlacesPage {
            calls.add(page)
            val row = PlaceDto("1", "Test", null, "Test", 43.2, 76.9)
            return PlacesPage(listOf(row, row, row.copy(id = "2", lat = 45.0),
                row.copy(id = "../"), row.copy(id = "3", lon = Double.NaN)), more = true, unmatched = false)
        }
    }

    @Test fun onlyExplicitValidPagesAndInBoundsUniqueRecords() = runTest {
        val file = folder.newFile().apply { writeText("a".repeat(64)) }
        val repository = PlacesRepository(api, file)
        assertTrue(calls.isEmpty())
        val first = repository.search("glass", 1)
        assertEquals("1", first.items.single().id)
        assertNull(first.items.single().address)
        assertTrue(first.more)
        assertFalse(repository.search("glass", 5).more)
        assertTrue(runCatching { repository.search("glass", 6) }.isFailure)
        assertEquals(listOf(1, 5), calls)
    }

    @Test fun missingBridgeNeverStartsNetworkCall() = runTest {
        val repository = PlacesRepository(api, folder.root.resolve("absent"))
        assertTrue(runCatching { repository.search("water", 1) }.exceptionOrNull() is IOException)
        assertTrue(calls.isEmpty())
    }
}

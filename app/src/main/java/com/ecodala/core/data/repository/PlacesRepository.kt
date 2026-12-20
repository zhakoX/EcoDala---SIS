package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.PlacesApi
import com.ecodala.core.data.remote.PlacesPage
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PlacesRepository(private val api: PlacesApi, private val sessionFile: File) {
    suspend fun search(topic: String, page: Int): PlacesPage = withContext(Dispatchers.IO) {
        require(page in 1..5)
        val token = sessionFile.readText().trim()
        check(token.matches(Regex("[0-9a-f]{64}")))
        val response = api.search("Bearer $token", topic, page)
        val valid = response.items.filter {
            it.id.matches(Regex("[1-9][0-9]{0,24}")) && it.name.isNotBlank() &&
                it.category.isNotBlank() && it.lat in 43.12..43.38 && it.lon in 76.75..77.10
        }.distinctBy { it.id }
        response.copy(items = valid, more = response.more && page < 5)
    }
}

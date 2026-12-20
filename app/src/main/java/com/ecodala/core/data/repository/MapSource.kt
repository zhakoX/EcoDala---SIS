package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.*
import com.ecodala.core.domain.model.*
import com.ecodala.core.domain.repository.*
import com.squareup.moshi.Moshi
import java.io.IOException
import kotlinx.coroutines.*

class MapSource(private val api: OverpassApi, private val dao: PointDao, moshi: Moshi) {
    private val adapter = moshi.adapter(OverpassResponse::class.java)

    suspend fun <T> load(category: MapCategory, area: MapArea, convert: (Place) -> T): MapSnapshot<T> =
        withContext(Dispatchers.IO) {
            val key = OsmFacts.query(category, area.sw, area.ne)
            val fresh = try {
                api.query(key).also {
                    if (!it.remark.isNullOrBlank() || it.elements == null) throw IOException("Incomplete Overpass response")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val saved = dao.cached(key) ?: throw e
                val response = adapter.fromJson(saved.json) ?: throw e
                return@withContext MapSnapshot(response.places(category, convert), true, saved.received)
            }
            val points = fresh.places(category, convert)
            val row = MapCache(key, System.currentTimeMillis(), adapter.toJson(fresh))
            ensureActive()
            dao.save(row)
            MapSnapshot(points, false, row.received)
        }

    private fun <T> OverpassResponse.places(category: MapCategory, convert: (Place) -> T) =
        requireNotNull(elements).mapNotNull { element ->
            val tags = element.tags.orEmpty()
            val position = OsmFacts.position(element) ?: return@mapNotNull null
            val facts = OsmFacts.facts(tags, category) ?: return@mapNotNull null
            Place("osm-${element.type}-${element.id}", tags, position, facts)
        }.distinctBy { it.key }.map(convert)
}

data class Place(val key: String, val tags: Map<String, String>, val position: MapPosition, val facts: MapFacts) {
    val address get() = listOfNotNull(tags["addr:street"] ?: tags["addr:place"], tags["addr:housenumber"]).joinToString(", ")
    val name: String get() {
        val lang = com.ecodala.core.settings.AppSettingsStore.settings.value.appLanguageTag.substringBefore("-")
        listOf("name:$lang", "name", "operator").forEach { tag ->
            tags[tag]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        fun label(en: String, ru: String, kk: String) = when (lang) {
            "ru" -> ru
            "kk" -> kk
            else -> en
        }
        return when (facts.category) {
            MapCategory.Toilet -> label("Public toilet", "Общественный туалет", "Қоғамдық дәретхана")
            MapCategory.Water -> label("Drinking water", "Питьевая вода", "Ауыз су")
            MapCategory.Recycling -> when (facts.recyclingType) {
                "container" -> label("Recycling bin", "Контейнер", "Контейнер")
                "centre" -> label("Collection centre", "Пункт приёма", "Қабылдау орны")
                else -> label("Recycling", "Переработка", "Қайта өңдеу")
            }
        }
    }
}

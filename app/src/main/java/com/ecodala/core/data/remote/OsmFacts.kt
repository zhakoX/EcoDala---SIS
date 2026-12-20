package com.ecodala.core.data.remote

import com.ecodala.core.domain.model.MapCategory
import com.ecodala.core.domain.model.MapFacts
import com.ecodala.core.domain.model.MapPosition
import java.util.Locale

object OsmFacts {
    private fun known(value: String?): Boolean? = when (value) {
        "yes" -> true
        "no" -> false
        else -> null
    }

    fun position(element: OverpassElement): MapPosition? {
        if (element.id <= 0 || element.type !in setOf("node", "way", "relation")) return null
        val lat = (if (element.type == "node") element.lat else element.center?.lat) ?: return null
        val lon = (if (element.type == "node") element.lon else element.center?.lon) ?: return null
        if (lat !in -90.0..90.0 || lon !in -180.0..180.0) return null
        return MapPosition(lat, lon)
    }

    fun facts(tags: Map<String, String>, category: MapCategory): MapFacts? {
        val amenity = tags["amenity"]
        val access = tags["access"]
        if (access in setOf("no", "private") || tags["disused"] == "yes" ||
            tags["abandoned"] == "yes" || tags["construction"] == "yes") return null
        when (category) {
            MapCategory.Recycling -> if (amenity != "recycling") return null
            MapCategory.Toilet -> if (amenity != "toilets") return null
            MapCategory.Water -> {
                val drink = tags["drinking_water"]
                if (drink != null && drink != "yes") return null
                if (amenity != "drinking_water" && drink != "yes") return null
            }
        }
        return MapFacts(
            category, known(tags["fee"])?.not(), known(tags["wheelchair"]),
            known(tags["changing_table"]), known(tags["bottle"]),
            tags["opening_hours"]?.trim()?.takeIf { it.isNotEmpty() }, access,
            tags["recycling_type"], tags["wheelchair"] == "limited"
        )
    }

    // Only pass a viewport chosen by the user. No location is sent automatically.
    fun query(category: MapCategory, sw: MapPosition, ne: MapPosition): String {
        require(ne.latitude > sw.latitude && ne.longitude > sw.longitude)
        require(ne.latitude - sw.latitude <= 0.5 && ne.longitude - sw.longitude <= 0.75)
        val bbox = String.format(Locale.US, "(%.6f,%.6f,%.6f,%.6f)",
            sw.latitude, sw.longitude, ne.latitude, ne.longitude)
        val filters = when (category) {
            MapCategory.Recycling -> listOf("""["amenity"="recycling"]""")
            MapCategory.Toilet -> listOf("""["amenity"="toilets"]""")
            MapCategory.Water -> listOf("""["amenity"="drinking_water"]""", """["drinking_water"="yes"]""")
        }
        return "[out:json][timeout:20];(" + filters.joinToString("") { "nwr" + it + bbox + ";" } + ");out center;"
    }
}

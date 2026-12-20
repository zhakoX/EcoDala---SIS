package com.ecodala.core.domain.model

import kotlin.math.*

data class MapPosition(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
    }

    // Distance along the Earth's surface. OSRM route distance is a different metric.
    fun metersTo(other: MapPosition): Int {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(other.latitude)
        val dLon = Math.toRadians(other.longitude - longitude)
        val h = sin((lat2 - lat1) / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return (12_742_000.0 * asin(sqrt(h.coerceIn(0.0, 1.0)))).roundToInt()
    }
}

enum class MapCategory { Recycling, Toilet, Water }

data class MapFacts(
    val category: MapCategory,
    val free: Boolean?,
    val wheelchair: Boolean?,
    val changingTable: Boolean?,
    val bottleRefill: Boolean?,
    val hours: String?,
    val access: String?,
    val recyclingType: String?,
    val limited: Boolean,
    val acceptsClothes: Boolean = false,
    val source: String = "osm",
    val confirmedFeatures: List<String> = emptyList()
) {
    // No guess for conditional/holiday schedules. This is a schedule, not live status.
    val listedAs24Hours: Boolean get() = hours == "24/7"
}

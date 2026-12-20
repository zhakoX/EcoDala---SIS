package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.*
import com.ecodala.core.domain.repository.*

class OverpassRecyclingPointsRepository(private val source: MapSource) : RecyclingPointsRepository {
    private var last = emptyList<RecyclingPoint>()

    override suspend fun loadPoints(area: MapArea) =
        source.load(MapCategory.Recycling, area, Place::toRecyclingPoint).also { last = it.points }

    override suspend fun findPoint(id: String) =
        last.firstOrNull { it.id == id } ?: loadPoints().points.firstOrNull { it.id == id }
}

private fun Place.toRecyclingPoint(): RecyclingPoint {
    val latitude = position.latitude
    val longitude = position.longitude
    val metadata = tags
    fun accepts(vararg materials: String) = materials.any { metadata["recycling:$it"] == "yes" }
    return RecyclingPoint(
        id = key,
        facts = facts,
        name = name,
        address = address,
        phone = metadata["contact:phone"] ?: metadata["phone"].orEmpty(),
        openingHours = metadata["opening_hours"] ?: "",
        latitude = latitude,
        longitude = longitude,
        rating = null,
        distanceMeters = null,
        acceptedWasteTypes = buildList {
            if (accepts("plastic", "plastic_bottles", "plastic_packaging")) add(WasteType.Plastic)
            if (accepts("paper", "cardboard")) add(WasteType.Paper)
            if (accepts("glass", "glass_bottles")) add(WasteType.Glass)
            if (accepts("batteries")) add(WasteType.Batteries)
            if (accepts("electrical_appliances", "small_appliances", "electronics")) add(WasteType.Electronics)
            if (accepts("organic", "green_waste")) add(WasteType.Organic)
            if (accepts("cans", "scrap_metal", "metal")) add(WasteType.Metal)
        },
        rewardPoints = null,
    )
}

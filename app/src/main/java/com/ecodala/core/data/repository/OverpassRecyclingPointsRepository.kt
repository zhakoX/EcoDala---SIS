package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.OverpassApi
import com.ecodala.core.data.remote.OverpassElement
import com.ecodala.core.domain.model.RecyclingPoint
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.repository.RecyclingPointsRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException

class OverpassRecyclingPointsRepository(
    private val api: OverpassApi,
) : RecyclingPointsRepository {
    private val mutex = Mutex()
    private var cachedPoints: List<RecyclingPoint>? = null

    override suspend fun loadPoints(): List<RecyclingPoint> = mutex.withLock {
        val response = api.query(ALMATY_QUERY)
        if (!response.remark.isNullOrBlank()) throw IOException(response.remark)
        val elements = response.elements ?: throw IOException("Missing Overpass elements")
        elements.mapNotNull { it.toRecyclingPoint() }.also { cachedPoints = it }
    }

    override suspend fun findPoint(id: String): RecyclingPoint? {
        val points = mutex.withLock { cachedPoints } ?: loadPoints()
        return points.firstOrNull { it.id == id }
    }
}

private val ALMATY_QUERY = """
    [out:json][timeout:20];
    nwr["amenity"="recycling"](43.12,76.75,43.38,77.10);
    out center;
""".trimIndent().lineSequence().joinToString("")

private fun OverpassElement.toRecyclingPoint(): RecyclingPoint? {
    val latitude = lat ?: center?.lat ?: return null
    val longitude = lon ?: center?.lon ?: return null
    val metadata = tags.orEmpty()
    fun accepts(vararg materials: String) = materials.any { metadata["recycling:$it"] == "yes" }
    return RecyclingPoint(
        id = "osm-$type-$id",
        name = metadata["name"] ?: metadata["operator"] ?: "Recycling point",
        address = listOfNotNull(
            metadata["addr:street"] ?: metadata["addr:place"],
            metadata["addr:housenumber"],
        ).joinToString(", "),
        phone = metadata["contact:phone"] ?: metadata["phone"].orEmpty(),
        openingHours = metadata["opening_hours"] ?: "",
        latitude = latitude,
        longitude = longitude,
        rating = 0.0,
        distanceMeters = 0,
        acceptedWasteTypes = buildList {
            if (accepts("plastic", "plastic_bottles", "plastic_packaging")) add(WasteType.Plastic)
            if (accepts("paper", "cardboard")) add(WasteType.Paper)
            if (accepts("glass", "glass_bottles")) add(WasteType.Glass)
            if (accepts("batteries")) add(WasteType.Batteries)
            if (accepts("electrical_appliances", "small_appliances", "electronics")) add(WasteType.Electronics)
            if (accepts("organic", "green_waste")) add(WasteType.Organic)
            if (accepts("cans", "scrap_metal", "metal")) add(WasteType.Metal)
        },
        rewardPoints = 0,
    )
}

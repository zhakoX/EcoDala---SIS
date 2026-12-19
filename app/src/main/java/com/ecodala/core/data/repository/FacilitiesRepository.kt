package com.ecodala.core.data.repository

import com.ecodala.core.data.remote.OverpassApi
import com.ecodala.core.data.remote.OverpassElement
import com.ecodala.core.domain.model.*
import com.ecodala.core.domain.repository.FacilitiesRepository
import java.io.IOException

class OverpassFacilitiesRepository(private val api: OverpassApi) : FacilitiesRepository {
    private var toilets = emptyList<Biotoilet>()
    private var water = emptyList<WaterStation>()

    override suspend fun toilets(): List<Biotoilet> = load("toilets").mapNotNull { e ->
        val lat = e.lat ?: e.center?.lat ?: return@mapNotNull null
        val lon = e.lon ?: e.center?.lon ?: return@mapNotNull null
        val tags = e.tags.orEmpty()
        Biotoilet(id = e.key, name = tags["name"] ?: "Public toilet", photoLabel = "",
            address = e.address, latitude = lat, longitude = lon, distanceMeters = 0,
            openingHours = tags["opening_hours"].orEmpty(), status = BiotoiletStatus.Unknown,
            type = when (tags["fee"]) { "yes" -> BiotoiletType.Paid; "no" -> BiotoiletType.Free; else -> BiotoiletType.Unknown },
            isAccessible = tags["wheelchair"] == "yes", isFamilyFriendly = tags["changing_table"] == "yes",
            cleanlinessRating = 0.0, reviews = emptyList())
    }.also { toilets = it }

    override suspend fun waterStations(): List<WaterStation> = load("drinking_water").mapNotNull { e ->
        val lat = e.lat ?: e.center?.lat ?: return@mapNotNull null
        val lon = e.lon ?: e.center?.lon ?: return@mapNotNull null
        val tags = e.tags.orEmpty()
        WaterStation(id = e.key, name = tags["name"] ?: "Drinking water", photoLabel = "",
            address = e.address, latitude = lat, longitude = lon, distanceMeters = 0,
            workingHours = tags["opening_hours"].orEmpty(), waterType = if (tags["fee"] == "no") WaterStationType.FreeDrinkingWater else WaterStationType.DrinkingWater,
            status = WaterStationStatus.Unknown, rating = 0.0, reviews = emptyList())
    }.also { water = it }

    override suspend fun toilet(id: String) = toilets.firstOrNull { it.id == id } ?: toilets().firstOrNull { it.id == id }
    override suspend fun waterStation(id: String) = water.firstOrNull { it.id == id } ?: waterStations().firstOrNull { it.id == id }

    private suspend fun load(amenity: String): List<OverpassElement> {
        val query = """[out:json][timeout:20];nwr["amenity"="$amenity"](43.12,76.75,43.38,77.10);out center;"""
        val response = api.query(query)
        if (!response.remark.isNullOrBlank()) throw IOException("Incomplete map response.")
        return response.elements ?: throw IOException("Missing map elements.")
    }

    private val OverpassElement.key get() = "osm-$type-$id"
    private val OverpassElement.address get() = listOfNotNull(tags?.get("addr:street"), tags?.get("addr:housenumber")).joinToString(", ")
}

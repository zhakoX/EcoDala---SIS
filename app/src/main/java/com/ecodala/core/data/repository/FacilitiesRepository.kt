package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.*
import com.ecodala.core.domain.repository.FacilitiesRepository

import com.ecodala.core.domain.repository.MapArea

class OverpassFacilitiesRepository(private val source: MapSource) : FacilitiesRepository {
    private var toilets = emptyList<Biotoilet>()
    private var water = emptyList<WaterStation>()

    override suspend fun toilets(area: MapArea) = source.load(MapCategory.Toilet, area) { e ->
        val tags = e.tags
        Biotoilet(id = e.key, name = e.name, facts = e.facts, photoLabel = "",
            address = e.address, latitude = e.position.latitude, longitude = e.position.longitude, distanceMeters = null,
            openingHours = tags["opening_hours"].orEmpty(), status = BiotoiletStatus.Unknown,
            type = when (tags["fee"]) { "yes" -> BiotoiletType.Paid; "no" -> BiotoiletType.Free; else -> BiotoiletType.Unknown },
            isAccessible = e.facts.wheelchair, isFamilyFriendly = null,
            cleanlinessRating = null, reviews = emptyList())
    }.also { toilets = it.points }

    override suspend fun waterStations(area: MapArea) = source.load(MapCategory.Water, area) { e ->
        val tags = e.tags
        WaterStation(id = e.key, name = e.name, facts = e.facts, photoLabel = "",
            address = e.address, latitude = e.position.latitude, longitude = e.position.longitude, distanceMeters = null,
            workingHours = tags["opening_hours"].orEmpty(), waterType = if (tags["fee"] == "no") WaterStationType.FreeDrinkingWater else WaterStationType.DrinkingWater,
            status = WaterStationStatus.Unknown, rating = null, reviews = emptyList())
    }.also { water = it.points }

    override suspend fun toilet(id: String) = toilets.firstOrNull { it.id == id } ?: toilets().points.firstOrNull { it.id == id }
    override suspend fun waterStation(id: String) = water.firstOrNull { it.id == id } ?: waterStations().points.firstOrNull { it.id == id }

}

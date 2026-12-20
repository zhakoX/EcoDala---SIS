package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.RecyclingPoint

import com.ecodala.core.domain.model.MapPosition

data class MapArea(val sw: MapPosition, val ne: MapPosition) {
    companion object {
        val Almaty = MapArea(MapPosition(43.12, 76.75), MapPosition(43.38, 77.10))
    }
}

data class MapSnapshot<T>(val points: List<T>, val offline: Boolean, val received: Long)
typealias PointSnapshot = MapSnapshot<RecyclingPoint>

interface RecyclingPointsRepository {
    suspend fun loadPoints(area: MapArea = MapArea.Almaty): PointSnapshot
    suspend fun findPoint(id: String): RecyclingPoint?
}

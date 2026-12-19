package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.RecyclingPoint

data class PointSnapshot(val points: List<RecyclingPoint>, val offline: Boolean)

interface RecyclingPointsRepository {
    suspend fun loadPoints(): PointSnapshot
    suspend fun findPoint(id: String): RecyclingPoint?
}

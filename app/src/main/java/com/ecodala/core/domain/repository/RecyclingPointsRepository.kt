package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.RecyclingPoint

interface RecyclingPointsRepository {
    suspend fun loadPoints(): List<RecyclingPoint>
    suspend fun findPoint(id: String): RecyclingPoint?
}

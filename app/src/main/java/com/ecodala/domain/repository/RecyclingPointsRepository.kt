package com.ecodala.domain.repository

import com.ecodala.domain.model.RecyclingPoint

interface RecyclingPointsRepository {
    suspend fun loadPoints(): List<RecyclingPoint>
    suspend fun findPoint(id: String): RecyclingPoint?
}

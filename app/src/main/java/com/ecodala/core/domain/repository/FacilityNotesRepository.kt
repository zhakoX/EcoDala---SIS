package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.EcoReport

interface FacilityNotesRepository {
    suspend fun all(): List<EcoReport>
    suspend fun add(name: String, address: String, latitude: Double, longitude: Double, issue: String, rating: Int)
    suspend fun update(id: String, transform: (EcoReport) -> EcoReport)
}

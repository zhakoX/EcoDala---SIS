package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.RecyclingProgress
import com.ecodala.core.domain.repository.PointsEconomyRepository
import com.ecodala.core.domain.repository.SubmissionRepository
import kotlinx.coroutines.flow.map

class FirestorePointsRepository(private val entries: SubmissionRepository) : PointsEconomyRepository {
    override fun observe() = entries.observe().map(::RecyclingProgress)
}

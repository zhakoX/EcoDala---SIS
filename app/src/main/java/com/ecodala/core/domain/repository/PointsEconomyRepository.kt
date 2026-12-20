package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.RecyclingProgress
import kotlinx.coroutines.flow.Flow

interface PointsEconomyRepository {
    fun observe(): Flow<RecyclingProgress>
}

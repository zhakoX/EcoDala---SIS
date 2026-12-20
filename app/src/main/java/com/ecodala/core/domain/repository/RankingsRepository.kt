package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.Faculty
import com.ecodala.core.domain.model.Rankings
import kotlinx.coroutines.flow.Flow

interface RankingsRepository {
    fun observe(): Flow<Rankings>
    fun retry()
    suspend fun selectFaculty(faculty: Faculty?)
}

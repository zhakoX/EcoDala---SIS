package com.ecodala.core.domain.repository

import com.ecodala.core.domain.model.WasteSubmission
import com.ecodala.core.domain.model.WasteType
import kotlinx.coroutines.flow.Flow

interface SubmissionRepository {
    fun observe(): Flow<List<WasteSubmission>>
    suspend fun add(type: WasteType, quantity: Int, unit: String, comment: String): String
    suspend fun editComment(id: String, comment: String)
    suspend fun delete(id: String)
}

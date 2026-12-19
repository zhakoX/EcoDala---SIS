package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.RecyclingChallenges
import com.ecodala.core.domain.model.PointsEvent
import com.ecodala.core.domain.model.PointsSource
import com.ecodala.core.domain.model.WasteSubmission
import com.ecodala.core.domain.repository.SubmissionRepository
import com.ecodala.core.domain.repository.PointsEconomyRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class FirestorePointsRepository(private val entries: SubmissionRepository) : PointsEconomyRepository {
    override suspend fun getWasteSubmissions(userId: String): Result<List<WasteSubmission>> = try {
        Result.success(entries.observe().first().filter { it.userId == userId })
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }

    override suspend fun getPointEvents(userId: String) = getWasteSubmissions(userId).map { list ->
        list.map { PointsEvent(it.id, it.userId, PointsSource.WasteSubmission, it.wasteType.title,
            it.earnedPoints, it.createdAt.take(7), it.createdAt) } + RecyclingChallenges.rewards(list)
    }
}

package com.ecodala.core.data.repository

import androidx.annotation.Keep
import com.ecodala.core.domain.model.FacultyLeaderboardEntry
import com.ecodala.core.domain.model.LeaderboardEntry
import com.ecodala.core.domain.model.Rankings
import com.ecodala.core.domain.repository.RankingsRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Keep
data class PublishedFaculty(
    val name: String = "",
    val shortName: String = "",
    val points: Int = 0,
    val members: Int = 0,
    val topContributor: String = "",
    val weeklyGrowthPercent: Int = 0
)

@Keep
data class PublishedStudent(val alias: String = "", val points: Int = 0)

@Keep
data class PublishedRankings(
    val students: List<PublishedStudent> = emptyList(),
    val faculties: List<PublishedFaculty> = emptyList()
)

class FirestoreRankingsRepository(private val db: FirebaseFirestore) : RankingsRepository {
    override fun observe(): Flow<Rankings> = db.document("rankings/published").snapshots().map { snapshot ->
        val published = snapshot.toObject(PublishedRankings::class.java) ?: PublishedRankings()
        val students = published.students.filter { it.alias.isNotBlank() && it.points >= 0 }
            .sortedByDescending { it.points }.mapIndexed { index, student ->
                LeaderboardEntry(index + 1, student.alias, student.alias, student.points)
            }
        val faculties = published.faculties.filter { it.name.isNotBlank() && it.points >= 0 }
            .sortedByDescending { it.points }.mapIndexed { index, item ->
                FacultyLeaderboardEntry(index + 1, item.name, item.shortName, item.points,
                    item.members, item.topContributor, item.weeklyGrowthPercent, false)
            }
        Rankings(students, faculties)
    }
}

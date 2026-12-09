package com.ecodala.core.data.repository

import androidx.annotation.Keep
import com.ecodala.core.domain.model.LeaderboardEntry
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.map

@Keep
data class FacultyLeaderboardEntry(
    val rank: Int = 0,
    val name: String = "",
    val shortName: String = "",
    val points: Int = 0,
    val members: Int = 0,
    val topContributor: String = "",
    val weeklyGrowthPercent: Int = 0,
    val isCurrentFaculty: Boolean = false
)

@Keep
data class PublishedStudent(val alias: String = "", val points: Int = 0)

@Keep
data class PublishedRankings(val students: List<PublishedStudent> = emptyList(), val faculties: List<FacultyLeaderboardEntry> = emptyList())

data class Rankings(val students: List<LeaderboardEntry>, val faculties: List<FacultyLeaderboardEntry>)

class RankingsRepository(private val db: FirebaseFirestore) {
    fun observe() = db.document("rankings/published").snapshots().map { snapshot ->
        val published = snapshot.toObject(PublishedRankings::class.java) ?: PublishedRankings()
        val students = published.students.filter { it.alias.isNotBlank() && it.points >= 0 }
            .sortedByDescending { it.points }.mapIndexed { index, student ->
                LeaderboardEntry(index + 1, student.alias, student.alias, student.points)
            }
        val faculties = published.faculties.filter { it.name.isNotBlank() && it.points >= 0 }
            .sortedByDescending { it.points }.mapIndexed { index, item -> item.copy(rank = index + 1, isCurrentFaculty = false) }
        Rankings(students, faculties)
    }
}

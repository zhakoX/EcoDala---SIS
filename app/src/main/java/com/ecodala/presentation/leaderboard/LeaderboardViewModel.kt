package com.ecodala.presentation.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.data.dummy.DummyEcoData
import com.ecodala.data.local.LocalProfileStore
import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.domain.model.LeaderboardEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class FacultyLeaderboardEntry(
    val rank: Int,
    val name: String,
    val shortName: String,
    val points: Int,
    val members: Int,
    val topContributor: String,
    val weeklyGrowthPercent: Int,
    val isCurrentFaculty: Boolean = false
)

/** Faculty totals and ranking are prepared outside the Composable. */
data class FacultyLeaderboardSummary(
    val leader: FacultyLeaderboardEntry? = null,
    val totalPoints: Int = 0,
    val totalMembers: Int = 0
) {
    companion object {
        fun from(faculties: List<FacultyLeaderboardEntry>) = FacultyLeaderboardSummary(
            leader = faculties.maxByOrNull { it.points },
            totalPoints = faculties.sumOf { it.points },
            totalMembers = faculties.sumOf { it.members }
        )
    }
}

class LeaderboardViewModel(
    private val repository: LocalEcoRepository,
    private val profileStore: LocalProfileStore,
) : ViewModel() {
    private val currentUserPoints = DummyEcoData.pointsLedger
        .filter { it.userId == DummyEcoData.currentUser.id }
        .sumOf { it.points }

    private val _entries = MutableStateFlow(
        rankEntries(DummyEcoData.leaderboard.map { entry ->
            if (entry.isCurrentUser) {
                entry.copy(points = currentUserPoints)
            } else {
                entry
            }
        })
    )
    val entries: StateFlow<List<LeaderboardEntry>> = _entries.asStateFlow()

    private val _faculties = MutableStateFlow(
        listOf(
            FacultyLeaderboardEntry(
                rank = 1,
                name = "Computer Science",
                shortName = "CS",
                points = 8420,
                members = 128,
                topContributor = "Aibek",
                weeklyGrowthPercent = 18
            ),
            FacultyLeaderboardEntry(
                rank = 2,
                name = "Environmental Studies",
                shortName = "ENV",
                points = 7890,
                members = 96,
                topContributor = "Alina",
                weeklyGrowthPercent = 14,
                isCurrentFaculty = true
            ),
            FacultyLeaderboardEntry(
                rank = 3,
                name = "Business School",
                shortName = "BUS",
                points = 7310,
                members = 112,
                topContributor = "Yerzhan",
                weeklyGrowthPercent = 11
            ),
            FacultyLeaderboardEntry(
                rank = 4,
                name = "Engineering",
                shortName = "ENG",
                points = 6950,
                members = 104,
                topContributor = "Samat Bolat",
                weeklyGrowthPercent = 9
            ),
            FacultyLeaderboardEntry(
                rank = 5,
                name = "Medicine",
                shortName = "MED",
                points = 6410,
                members = 88,
                topContributor = "Aizhan K.",
                weeklyGrowthPercent = 7
            )
        )
    )
    val faculties: StateFlow<List<FacultyLeaderboardEntry>> = _faculties.asStateFlow()

    private val baseFaculties = _faculties.value
    private val _facultySummary = MutableStateFlow(FacultyLeaderboardSummary.from(baseFaculties))
    val facultySummary = _facultySummary.asStateFlow()

    init {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(repository.data, profileStore.profile) { data, profile -> data to profile }
                .collect {
                    repository.leaderboard().onSuccess { _entries.value = rankEntries(it) }
                    val addedPoints = repository.data.value.ecoPoints - DummyEcoData.currentUser.ecoPoints
                    _faculties.value = baseFaculties.map { faculty ->
                        if (faculty.isCurrentFaculty) faculty.copy(points = faculty.points + addedPoints) else faculty
                    }.sortedByDescending { it.points }.mapIndexed { index, faculty -> faculty.copy(rank = index + 1) }
                    _facultySummary.value = FacultyLeaderboardSummary.from(_faculties.value)
                }
        }
    }

    private fun rankEntries(entries: List<LeaderboardEntry>): List<LeaderboardEntry> {
        return entries
            .sortedByDescending { it.points }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }
}

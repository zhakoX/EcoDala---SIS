package com.ecodala.core.domain.model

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

data class Rankings(
    val students: List<LeaderboardEntry>,
    val faculties: List<FacultyLeaderboardEntry>
)

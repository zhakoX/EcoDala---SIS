package com.ecodala.core.domain.model

enum class Faculty { SITE, BS, KMA, ISE }

data class Participant(val uid: String, val points: Int, val faculty: Faculty?) {
    val alias get() = "Eco-" + uid.takeLast(6)
}

data class FacultyLeaderboardEntry(
    val rank: Int = 0,
    val name: String,
    val points: Long,
    val members: Int,
    val topContributor: String,
    val isCurrentFaculty: Boolean
)

data class Rankings(
    val students: List<LeaderboardEntry> = emptyList(),
    val faculties: List<FacultyLeaderboardEntry> = emptyList(),
    val myFaculty: Faculty? = null,
    val loading: Boolean = false,
    val failed: Boolean = false
) {
    val me = students.firstOrNull { it.isCurrentUser }

    companion object {
        fun calculate(rows: List<Participant>, uid: String): Rankings {
            // A query snapshot has one row per UID. Resolve ties identically on all devices.
            val sorted = rows.sortedWith(compareByDescending<Participant> { it.points }.thenBy { it.uid })
            val mine = sorted.firstOrNull { it.uid == uid }?.faculty
            val students = sorted.mapIndexed { index, row ->
                LeaderboardEntry(index + 1, row.uid, row.alias, row.points, isCurrentUser = row.uid == uid)
            }
            val faculties = sorted.filter { it.faculty != null }.groupBy { requireNotNull(it.faculty) }
                .map { (faculty, members) ->
                    FacultyLeaderboardEntry(
                        name = faculty.name, points = members.sumOf { it.points.toLong() },
                        members = members.size, topContributor = members.first().alias,
                        isCurrentFaculty = faculty == mine
                    )
                }
                .sortedWith(compareByDescending<FacultyLeaderboardEntry> { it.points }.thenBy { it.name })
                .mapIndexed { index, team -> team.copy(rank = index + 1) }
            return Rankings(students, faculties, mine)
        }
    }
}

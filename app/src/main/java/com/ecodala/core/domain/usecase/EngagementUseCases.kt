package com.ecodala.core.domain.usecase

import com.ecodala.core.domain.model.Achievement
import java.time.LocalDate
import com.ecodala.core.domain.model.StreakSummary
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.repository.PointsEconomyRepository

class GetAchievementProgressUseCase(
    private val repository: PointsEconomyRepository
) {
    suspend operator fun invoke(userId: String): Result<List<Achievement>> {
        val eventsResult = repository.getPointEvents(userId)
        val submissionsResult = repository.getWasteSubmissions(userId)

        return eventsResult.mapCatching { events ->
            val submissions = submissionsResult.getOrThrow()
            val totalPoints = events.sumOf { it.points }
            val submissionCount = submissions.size
            val plasticKg = submissions
                .filter { it.wasteType == WasteType.Plastic && it.unit == "kg" }
                .sumOf { it.quantity }
            val completedChallenges = if (submissions.any { it.wasteType == WasteType.Plastic && it.unit == "pcs" && it.quantity >= 5 }) 1 else 0
            val currentStreak = currentStreakDays(submissions.map { it.createdAt })

            listOf(
                buildAchievement(
                    id = "achievement-1",
                    title = "First Recycling",
                    description = "Submit your first recyclable waste",
                    iconName = "recycling",
                    current = submissionCount,
                    target = 1,
                    bonusPoints = 100
                ),
                buildAchievement(
                    id = "achievement-2",
                    title = "100 Points",
                    description = "Earn your first 100 EcoDala points",
                    iconName = "star",
                    current = totalPoints,
                    target = 100,
                    bonusPoints = 50
                ),
                buildAchievement(
                    id = "achievement-3",
                    title = "Challenge Joined",
                    description = "Complete your first daily challenge",
                    iconName = "group",
                    current = completedChallenges,
                    target = 1,
                    bonusPoints = 25
                ),
                buildAchievement(
                    id = "achievement-4",
                    title = "Plastic Saver",
                    description = "Recycle 10 kg of plastic",
                    iconName = "plastic",
                    current = plasticKg.toInt(),
                    target = 10,
                    bonusPoints = 120
                ),
                buildAchievement(
                    id = "achievement-5",
                    title = "7 Day Streak",
                    description = "Keep recycling activity for 7 active days",
                    iconName = "streak",
                    current = currentStreak,
                    target = 7,
                    bonusPoints = 150
                ),
                buildAchievement(
                    id = "achievement-6",
                    title = "Tree Keeper",
                    description = "Reach virtual tree level 5",
                    iconName = "tree",
                    current = totalPoints,
                    target = 1000,
                    bonusPoints = 200
                )
            )
        }
    }

    private fun buildAchievement(
        id: String,
        title: String,
        description: String,
        iconName: String,
        current: Int,
        target: Int,
        bonusPoints: Int,
        unlockedAt: String? = null
    ): Achievement {
        val progress = ((current.coerceAtMost(target) * 100f) / target).toInt()
        val unlocked = current >= target
        return Achievement(
            id = id,
            title = title,
            description = if (unlocked) description else "$description ($current/$target)",
            unlockedAt = if (unlocked) unlockedAt ?: "Unlocked" else null,
            iconName = iconName,
            isUnlocked = unlocked,
            progressPercent = progress,
            bonusPoints = bonusPoints
        )
    }
}

class GetStreakSummaryUseCase(
    private val repository: PointsEconomyRepository
) {
    suspend operator fun invoke(userId: String): Result<StreakSummary> {
        return repository.getWasteSubmissions(userId).map { submissions ->
            val current = currentStreakDays(submissions.map { it.createdAt })
            StreakSummary(
                currentDays = current,
                longestDays = longestStreakDays(submissions.map { it.createdAt }),
                nextRewardAtDays = 7,
                nextRewardPoints = 150
            )
        }
    }
}

private fun currentStreakDays(values: List<String>): Int {
    val days = values.mapNotNull { it.toLocalDay() }.toSet()
    var day = LocalDate.now()
    if (day !in days) day = day.minusDays(1)
    var count = 0
    while (day in days) {
        count++
        day = day.minusDays(1)
    }
    return count
}

private fun longestStreakDays(values: List<String>): Int {
    val days = values.mapNotNull { it.toLocalDay() }.distinct().sorted()
    var longest = 0
    var run = 0
    var previous: LocalDate? = null
    for (day in days) {
        run = if (day == previous?.plusDays(1)) run + 1 else 1
        longest = maxOf(longest, run)
        previous = day
    }
    return longest
}

private fun String.toLocalDay(): LocalDate? = runCatching { LocalDate.parse(this) }.getOrNull()

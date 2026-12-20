package com.ecodala.core.domain.usecase

import com.ecodala.core.domain.model.Achievement
import java.time.LocalDate
import com.ecodala.core.domain.model.StreakSummary
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.model.RecyclingProgress

class GetAchievementProgressUseCase {
    operator fun invoke(progress: RecyclingProgress): List<Achievement> {
        val submissions = progress.entries
        val totalPoints = progress.totalPoints
        val submissionCount = submissions.size
        val plasticKg = submissions
            .filter { it.wasteType == WasteType.Plastic && it.unit == "kg" }
            .sumOf { it.quantity }
        val completedChallenges = progress.rewards.count { it.title == "daily" || it.title == "plastic" }
        val bestStreak = longestStreakDays(submissions.map { it.createdAt })

        return listOf(
            buildAchievement(
                id = "achievement-1",
                title = "First Recycling",
                description = "Submit your first recyclable waste",
                iconName = "recycling",
                current = submissionCount,
                target = 1
            ),
            buildAchievement(
                id = "achievement-2",
                title = "100 Points",
                description = "Earn your first 100 EcoDala points",
                iconName = "star",
                current = totalPoints,
                target = 100
            ),
            buildAchievement(
                id = "achievement-3",
                title = "Challenge Joined",
                description = "Complete your first daily challenge",
                iconName = "group",
                current = completedChallenges,
                target = 1
            ),
            buildAchievement(
                id = "achievement-4",
                title = "Plastic Saver",
                description = "Recycle 10 kg of plastic",
                iconName = "plastic",
                current = plasticKg.toInt(),
                target = 10
            ),
            buildAchievement(
                id = "achievement-5",
                title = "7 Day Streak",
                description = "Keep recycling activity for 7 active days",
                iconName = "streak",
                current = bestStreak,
                target = 7
            ),
            buildAchievement(
                id = "achievement-6",
                title = "Tree Keeper",
                description = "Reach virtual tree level 5",
                iconName = "tree",
                current = progress.rating.level,
                target = 5
            )
        )
    }

    private fun buildAchievement(
        id: String,
        title: String,
        description: String,
        iconName: String,
        current: Int,
        target: Int,
        unlockedAt: String? = null
    ): Achievement {
        val progress = ((current.coerceAtMost(target) * 100f) / target).toInt()
        val unlocked = current >= target
        return Achievement(
            id = id,
            title = title,
            description = description,
            unlockedAt = if (unlocked) unlockedAt ?: "Unlocked" else null,
            iconName = iconName,
            isUnlocked = unlocked,
            progressPercent = progress
        )
    }
}

class GetStreakSummaryUseCase {
    operator fun invoke(progress: RecyclingProgress): StreakSummary {
        val dates = progress.entries.map { it.createdAt }
        return StreakSummary(
            currentDays = currentStreakDays(dates),
            longestDays = longestStreakDays(dates),
            nextRewardAtDays = 7,
            nextRewardPoints = 0
        )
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

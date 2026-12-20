package com.ecodala.core.domain.model

data class PointsEvent(
    val id: String,
    val userId: String,
    val source: PointsSource,
    val title: String,
    val points: Int,
    val monthKey: String,
    val createdAt: String
)

enum class PointsSource {
    WasteSubmission,
    ChallengeReward,
    AchievementBonus
}

data class PointsWallet(
    val totalPoints: Int,
    val thisMonthPoints: Int,
    val wastePoints: Int,
    val challengePoints: Int,
    val achievementBonusPoints: Int,
    val level: Int,
    val progressToNextLevelPercent: Int,
    val pointsInCurrentLevel: Int = 0,
    val pointsToNextLevel: Int = 0,
    val ratingTitle: String = ""
)

data class MonthlyImpact(
    val recycledKg: Double,
    val submissions: Int,
    val pointsEarned: Int,
    val challengeRewards: Int,
    val achievementBonuses: Int
)

/** All derived values belong to the same user and the same history revision. */
class RecyclingProgress(val entries: List<WasteSubmission>) {
    val rewards = RecyclingChallenges.rewards(entries)
    val totalPoints = entries.sumOf { it.earnedPoints } + rewards.sumOf { it.points }
    val rating = EcoRatingCalculator.calculate(totalPoints)
}

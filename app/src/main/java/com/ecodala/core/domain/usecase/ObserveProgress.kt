package com.ecodala.core.domain.usecase

import com.ecodala.core.domain.model.*
import com.ecodala.core.domain.repository.SubmissionRepository
import kotlinx.coroutines.flow.map

class ObserveChallenges(private val repository: SubmissionRepository) {
    operator fun invoke() = repository.observe().map { RecyclingChallenges.current(it) }
}

class ObserveTree(private val repository: SubmissionRepository) {
    operator fun invoke() = repository.observe().map { entries ->
        val points = entries.sumOf { it.earnedPoints } + RecyclingChallenges.rewards(entries).sumOf { it.points }
        buildTreeFromPoints(points) to entries.isEmpty()
    }

    fun preview(level: Int) = buildTreeFromPoints(
        level.coerceIn(0, EcoRatingCalculator.MaxLevel) * EcoRatingCalculator.PointsPerLevel
    )

    private fun buildTreeFromPoints(points: Int): VirtualTree {
        val rating = EcoRatingCalculator.calculate(points)
        return VirtualTree(
            level = rating.level,
            progressPercent = rating.progressPercent,
            currentXp = rating.pointsInCurrentLevel,
            nextLevelXp = rating.pointsForNextLevel,
            growthHistory = buildGrowthHistory(rating.level, rating.totalPoints)
        )
    }

    private fun buildGrowthHistory(level: Int, points: Int): List<TreeGrowthEvent> {
        val stageName = when (level) {
            0 -> "Twig"
            1, 2 -> "Seedling"
            3, 4 -> "Young tree"
            5, 6 -> "Growing tree"
            7, 8, 9 -> "Dense tree"
            else -> "Eco forest"
        }
        return listOf(
            TreeGrowthEvent("Now", "Level $level", "$stageName unlocked with $points EcoPoints"),
            TreeGrowthEvent("EcoPoints", "$points pts", "Every action grows your tree"),
            TreeGrowthEvent("Goal", "Level 10", "Reach ${EcoRatingCalculator.PointsPerLevel * EcoRatingCalculator.MaxLevel} EcoPoints")
        )
    }
}

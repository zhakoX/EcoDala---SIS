package com.ecodala.core.domain.usecase

import com.ecodala.core.domain.model.MonthlyImpact
import com.ecodala.core.domain.model.PointsWallet
import com.ecodala.core.domain.model.RecyclingProgress
import java.time.YearMonth

class GetMonthlyImpactUseCase {
    operator fun invoke(progress: RecyclingProgress, month: YearMonth = YearMonth.now()): MonthlyImpact {
        val submissions = progress.entries.filter { it.createdAt.startsWith("$month-") }
        val rewards = progress.rewards.filter { it.monthKey == month.toString() }.sumOf { it.points }
        return MonthlyImpact(
            recycledKg = submissions.filter { it.unit == "kg" }.sumOf { it.quantity },
            submissions = submissions.size,
            pointsEarned = submissions.sumOf { it.earnedPoints } + rewards,
            challengeRewards = rewards,
            achievementBonuses = 0
        )
    }
}

class GetPointsWalletUseCase {
    operator fun invoke(progress: RecyclingProgress, impact: MonthlyImpact): PointsWallet {
        val rating = progress.rating
        return PointsWallet(
            totalPoints = rating.totalPoints,
            thisMonthPoints = impact.pointsEarned,
            wastePoints = progress.entries.sumOf { it.earnedPoints },
            challengePoints = progress.rewards.sumOf { it.points },
            achievementBonusPoints = 0,
            level = rating.level,
            progressToNextLevelPercent = rating.progressPercent,
            pointsInCurrentLevel = rating.pointsInCurrentLevel,
            pointsToNextLevel = rating.pointsToNextLevel,
            ratingTitle = rating.title
        )
    }
}

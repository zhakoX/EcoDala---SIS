package com.ecodala.core.domain.model

import com.ecodala.core.domain.repository.PointsEconomyRepository
import com.ecodala.core.domain.usecase.*
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RecyclingProgressTest {
    private val today = LocalDate.of(2026, 12, 14)
    private fun entry(id: String, pcs: Int, day: LocalDate = today) = WasteSubmission(
        id, "user", WasteType.Plastic, pcs.toDouble(), "pcs", null, null,
        EcoRatingCalculator.pointsForWaste(WasteType.Plastic, pcs.toDouble(), "pcs"), day.toString()
    )

    private fun RecyclingProgress.unlocked(title: String) =
        GetAchievementProgressUseCase()(this).single { it.title == title }.isUnlocked

    @Test fun treeKeeperUsesLevelIncludingChallengePoints() {
        for (total in listOf(499, 500, 501, 1000)) {
            val progress = RecyclingProgress(listOf(entry("a", 1).copy(earnedPoints = total - 15)))
            assertEquals(total, progress.totalPoints)
            assertEquals(total >= 500, progress.unlocked("Tree Keeper"))
        }
    }

    @Test fun dailyChallengeDoesNotRequireFivePiecesInOneSubmission() {
        val entries = listOf(entry("a", 2), entry("b", 3))
        val progress = RecyclingProgress(entries)
        assertTrue(RecyclingProgress(entries.take(1)).unlocked("Challenge Joined"))
        assertEquals(ChallengeStatus.Completed, RecyclingChallenges.current(entries, today).first().status)
        assertEquals(35, progress.rewards.sumOf { it.points })
        assertEquals(1, (RecyclingProgress(entries + entry("c", 5))).rewards.count { it.title == "plastic" })
        assertFalse(RecyclingProgress(listOf(entries.first(), entry("b", 3, today.plusDays(1))))
            .rewards.any { it.title == "plastic" })
    }

    @Test fun treeWalletAndBadgesFollowAddAndDelete() = runBlocking {
        val entries = listOf(entry("1", 2), entry("2", 3), entry("3", 1))
        val revisions = listOf(0, 1, 2, 3, 2, 1, 0).map { RecyclingProgress(entries.take(it)) }
        val repository = object : PointsEconomyRepository {
            override fun observe() = flowOf(*revisions.toTypedArray())
        }
        val trees = ObserveTree(repository)().toList()
        assertEquals(listOf(0, 15, 35, 135, 35, 15, 0), revisions.map { it.rewards.sumOf { reward -> reward.points } })
        revisions.forEachIndexed { index, progress ->
            val impact = GetMonthlyImpactUseCase()(progress, YearMonth.from(today))
            val wallet = GetPointsWalletUseCase()(progress, impact)
            val (tree, empty) = trees[index]
            assertEquals(progress.entries.isEmpty(), empty)
            assertEquals(progress.entries.size, impact.submissions)
            assertEquals(wallet.totalPoints, impact.pointsEarned)
            assertEquals(wallet.level, tree.level)
            assertEquals(wallet.progressToNextLevelPercent, tree.progressPercent)
            assertEquals(!empty, progress.unlocked("Challenge Joined"))
            assertEquals(index == 3, progress.unlocked("100 Points"))
        }
    }

    @Test fun sevenDayBadgeSurvivesExpiredStreakButNotDeletedDay() {
        val week = (0L..6L).map { entry(it.toString(), 1, today.minusDays(it)) }
        assertTrue(RecyclingProgress(week).unlocked("7 Day Streak"))
        assertFalse(RecyclingProgress(week.dropLast(1)).unlocked("7 Day Streak"))
    }
}

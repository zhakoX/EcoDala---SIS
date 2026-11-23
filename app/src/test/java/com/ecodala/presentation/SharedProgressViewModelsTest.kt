package com.ecodala.presentation

import com.ecodala.data.local.EcoLocalCache
import com.ecodala.data.local.LocalProfileStore
import com.ecodala.core.settings.AppSettingsStore
import com.ecodala.domain.usecase.GetMonthlyImpactUseCase
import com.ecodala.domain.usecase.GetPointsWalletUseCase
import com.ecodala.domain.usecase.GetStreakSummaryUseCase
import com.ecodala.domain.usecase.GetAchievementProgressUseCase

import androidx.lifecycle.ViewModelStore
import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.domain.model.EcoRatingCalculator
import com.ecodala.domain.model.WasteType
import com.ecodala.core.testing.MainDispatcherRule
import com.ecodala.presentation.home.HomeViewModel
import com.ecodala.presentation.profile.ProfileViewModel
import com.ecodala.presentation.profile.RecyclingHistoryViewModel
import com.ecodala.presentation.tree.VirtualTreeViewModel
import com.ecodala.presentation.leaderboard.LeaderboardViewModel
import com.ecodala.presentation.challenges.ChallengesViewModel
import com.ecodala.presentation.achievements.AchievementsViewModel
import com.ecodala.presentation.submit.SubmitWasteViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SharedProgressViewModelsTest {
    @get:Rule val dispatcher = MainDispatcherRule()

    @Test fun submissionReachesEveryRetainedProgressViewModel() = runTest {
        val repository = LocalEcoRepository(0, EcoLocalCache, LocalProfileStore)
        val wallet = GetPointsWalletUseCase(repository)
        val impact = GetMonthlyImpactUseCase(repository)
        val streak = GetStreakSummaryUseCase(repository)
        val achievementProgress = GetAchievementProgressUseCase(repository)
        val home = HomeViewModel(repository, LocalProfileStore, wallet, impact, streak, achievementProgress)
        val profile = ProfileViewModel(repository, LocalProfileStore, wallet, impact, streak)
        val history = RecyclingHistoryViewModel(repository)
        val tree = VirtualTreeViewModel(repository)
        val leaderboard = LeaderboardViewModel(repository, LocalProfileStore)
        val challenges = ChallengesViewModel(repository)
        val achievements = AchievementsViewModel(repository, achievementProgress)
        val submit = SubmitWasteViewModel(repository, AppSettingsStore)
        val store = ViewModelStore()
        listOf(home, profile, history, tree, leaderboard, challenges, achievements, submit)
            .forEachIndexed { index, model -> store.put(index.toString(), model) }
        advanceUntilIdle()
        val count = history.uiState.value.submissions.size
        val challengeProgress = challenges.challenges.value.first().progress
        submit.onWasteTypeChange(WasteType.Plastic)
        submit.onUnitChange("kg")
        submit.onQuantityChange(5)
        profile.startProfileEdit()
        profile.onEditFullNameChange("Unsaved name")
        submit.submitWaste()
        submit.submitWaste()
        advanceUntilIdle()
        assertTrue(profile.uiState.value.isEditingProfile)
        assertEquals("Unsaved name", profile.uiState.value.editFullName)
        val total = repository.data.value.ecoPoints
        assertEquals(total, home.uiState.value.ecoPoints)
        assertEquals(10, home.uiState.value.nextTreeLevel)
        assertEquals(total, profile.uiState.value.totalPoints)
        assertEquals(100, profile.uiState.value.sustainabilityScore)
        assertEquals(10, profile.uiState.value.nextMilestoneLevel)
        assertEquals(total, leaderboard.entries.value.first { it.isCurrentUser }.points)
        assertEquals(count + 1, history.uiState.value.submissions.size)
        assertEquals(EcoRatingCalculator.calculate(total).level, tree.tree.value.level)
        assertTrue(challenges.challenges.value.first().progress > challengeProgress)
        assertTrue(achievements.achievements.value.first { it.title == "Plastic Saver" }.isUnlocked)
        store.clear()
    }
}

package com.ecodala.core.domain.model

import androidx.lifecycle.viewModelScope
import com.ecodala.core.data.repository.FirestorePointsRepository
import com.ecodala.core.domain.repository.*
import com.ecodala.core.domain.usecase.*
import com.ecodala.core.testing.MainDispatcherRule
import com.ecodala.feature.achievements.presentation.AchievementsViewModel
import com.ecodala.feature.auth.presentation.AuthViewModelTest
import com.ecodala.feature.challenges.presentation.ChallengesViewModel
import com.ecodala.feature.home.presentation.HomeViewModel
import com.ecodala.feature.profile.presentation.ProfileViewModel
import com.ecodala.feature.profile.presentation.RecyclingHistoryViewModel
import com.ecodala.feature.tree.presentation.VirtualTreeViewModel
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressSyncTest {
    @get:Rule val main = MainDispatcherRule()

    @Test fun createAndDeletePropagateAcrossScreens() = runTest {
        val entries = MutableStateFlow(emptyList<WasteSubmission>())
        val repository = object : SubmissionRepository {
            override fun observe() = entries
            override suspend fun add(type: WasteType, quantity: Int, unit: String, comment: String): String {
                val id = entries.value.size.toString()
                entries.value += WasteSubmission(id, "user", type, quantity.toDouble(), unit, null, comment,
                    EcoRatingCalculator.pointsForWaste(type, quantity.toDouble(), unit), LocalDate.now().toString())
                return id
            }
            override suspend fun delete(id: String) {
                entries.value = entries.value.filterNot { it.id == id }
            }
            override suspend fun editComment(id: String, comment: String) = error("Unexpected edit")
        }
        val settings = object : SettingsRepository {
            override val settings = MutableStateFlow(AppSettings())
            override fun update(transform: (AppSettings) -> AppSettings) {
                settings.value = transform(settings.value)
            }
        }
        val auth = object : AuthRepository by AuthViewModelTest.FakeAuthRepository() {
            override fun currentUser() = EcoUser("user", "", "", null, 0, 0, 0, "")
        }
        val economy = FirestorePointsRepository(repository)
        val impact = GetMonthlyImpactUseCase()
        val wallet = GetPointsWalletUseCase()
        val streak = GetStreakSummaryUseCase()
        val awards = GetAchievementProgressUseCase()
        val rankings = object : RankingsRepository {
            val table = MutableStateFlow(Rankings())
            override fun observe() = table
            override fun retry() = Unit
            override suspend fun selectFaculty(faculty: Faculty?) = error("Unexpected selection")
        }
        val home = HomeViewModel(economy, auth, wallet, impact, streak, awards, settings, rankings)
        val inbox = object : NotificationRepository {
            override val notifications = MutableStateFlow(emptyList<EcoNotification>())
            override fun receive(uid: String, item: EcoNotification) { notifications.value = listOf(item) }
            override fun markAllAsRead() { notifications.value = notifications.value.map { it.copy(isRead = true) } }
            override fun toggleRead(id: String) = error("Unexpected toggle")
        }
        val profile = ProfileViewModel(economy, wallet, impact, streak, LogoutUseCase(auth), UpdateProfileUseCase(auth), inbox, auth, rankings)
        val history = RecyclingHistoryViewModel(repository)
        val tree = VirtualTreeViewModel(ObserveTree(economy))
        val challenges = ChallengesViewModel(ObserveChallenges(repository))
        val achievements = AchievementsViewModel(economy, awards)
        backgroundScope.launch { history.uiState.collect {} }

        fun verify(count: Int, points: Int, plastic: Int) {
            runCurrent()
            val rating = EcoRatingCalculator.calculate(points)
            assertEquals(count, history.uiState.value.submissions.size)
            assertEquals(count, home.uiState.value.thisMonthSubmissions)
            assertEquals(points, home.uiState.value.ecoPoints)
            assertEquals(points, profile.uiState.value.totalPoints)
            assertEquals(rating.level, profile.uiState.value.user.level)
            assertEquals(rating.level, tree.uiState.value.tree.level)
            assertEquals(rating.progressPercent, tree.uiState.value.tree.progressPercent)
            assertEquals(plastic, challenges.uiState.value.challenges.single { it.id == "plastic" }.progress)
            val badges = achievements.uiState.value.achievements
            assertEquals(points >= 500, badges.single { it.title == "Tree Keeper" }.isUnlocked)
            assertEquals(count > 0, badges.single { it.title == "Challenge Joined" }.isUnlocked)
        }
        try {
            verify(0, 0, 0)
            rankings.table.value = Rankings.calculate(listOf(Participant("user", 0, null)), "user")
            runCurrent()
            assertEquals(1, home.uiState.value.globalRank)
            assertEquals(1, profile.uiState.value.globalRank)
            rankings.table.value = Rankings()
            runCurrent()
            assertEquals(0, home.uiState.value.globalRank)
            assertEquals(false, profile.uiState.value.hasUnread)
            inbox.receive("user", EcoNotification("1", "", "", "", NotificationType.System, false))
            runCurrent()
            assertEquals(true, profile.uiState.value.hasUnread)
            inbox.markAllAsRead()
            runCurrent()
            assertEquals(false, profile.uiState.value.hasUnread)
            val first = repository.add(WasteType.Plastic, 2, "pcs", "")
            verify(1, 20, 2)
            val second = repository.add(WasteType.Plastic, 3, "pcs", "")
            verify(2, 45, 5)
            val third = repository.add(WasteType.Plastic, 11, "kg", "")
            verify(3, 530, 5)
            history.delete(third)
            verify(2, 45, 5)
            history.delete(second)
            verify(1, 20, 2)
            history.delete(first)
            verify(0, 0, 0)
        } finally {
            listOf(home, profile, history, tree, challenges, achievements).forEach { it.viewModelScope.cancel() }
        }
    }
}

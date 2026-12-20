package com.ecodala

import androidx.test.platform.app.InstrumentationRegistry
import com.ecodala.core.data.repository.FirestoreRankingsRepository
import com.ecodala.core.data.repository.FirestoreSubmissionRepository
import com.ecodala.core.domain.model.Faculty
import com.ecodala.core.domain.model.Rankings
import com.ecodala.core.domain.model.WasteType
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class LeaderboardEmulatorTest {
    @Test fun liveRankingLifecycle() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("localRankings") == "true")
        val options = FirebaseOptions.Builder().setProjectId("demo-ecodala")
            .setApplicationId("1:123456789:android:abcdef1234567890").setApiKey("demo-only").build()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val app = FirebaseApp.initializeApp(context, options, "rank-" + System.nanoTime())
        val auth = FirebaseAuth.getInstance(app).apply { useEmulator("127.0.0.1", 9099) }
        val db = FirebaseFirestore.getInstance(app).apply { useEmulator("127.0.0.1", 8187) }
        val repository = FirestoreRankingsRepository(db, auth)
        val entries = FirestoreSubmissionRepository(auth, db)
        suspend fun table(uid: String, score: Int, faculty: Faculty? = null): Rankings = withTimeout(25000) {
            repository.observe().first {
                check(!it.failed) { "Ranking sync failed" }
                it.me?.userId == uid && it.me?.points == score && it.myFaculty == faculty
            }
        }
        try {
            val uid = auth.signInAnonymously().await().user!!.uid
            table(uid, 0)
            repository.selectFaculty(Faculty.SITE)
            table(uid, 0, Faculty.SITE)
            val first = entries.add(WasteType.Plastic, 2, "pcs", "")
            table(uid, 20, Faculty.SITE)
            val second = entries.add(WasteType.Plastic, 3, "pcs", "")
            table(uid, 45, Faculty.SITE)
            entries.editComment(second, "edited")
            repository.retry()
            table(uid, 45, Faculty.SITE)
            entries.delete(second)
            table(uid, 20, Faculty.SITE)
            entries.delete(first)
            table(uid, 0, Faculty.SITE)
            auth.signOut()
            withTimeout(5000) { repository.observe().first { it.students.isEmpty() && !it.loading } }
            val other = auth.signInAnonymously().await().user!!.uid
            assertNotEquals(uid, other)
            table(other, 0)
            repository.selectFaculty(Faculty.BS)
            entries.add(WasteType.Metal, 2, "kg", "")
            val result = table(other, 111, Faculty.BS)
            assertEquals(1, result.students.count { it.isCurrentUser })
            assertFalse(result.students.single { it.userId == uid }.isCurrentUser)
            assertTrue(result.me!!.rank < result.students.single { it.userId == uid }.rank)
            assertEquals("BS", result.faculties.single { it.isCurrentFaculty }.name)
        } finally {
            auth.signOut()
            db.terminate().await()
            app.delete()
        }
    }
}

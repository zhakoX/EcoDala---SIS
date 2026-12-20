package com.ecodala

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ecodala.core.data.repository.FirestoreSubmissionRepository
import com.ecodala.core.domain.model.WasteType
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import java.util.UUID
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FirebaseAcceptanceTest {
    @Test
    fun ownerReceivesLiveUpdatesAndAnotherAccountCannotAccessTheEntry() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        val emailA = args.getString("ecoEmailA").orEmpty()
        val emailB = args.getString("ecoEmailB").orEmpty()
        assumeTrue("Two explicitly approved test addresses are required", emailA.isNotBlank() && emailB.isNotBlank())
        require(!emailA.equals(emailB, ignoreCase = true))
        val options = FirebaseApp.getInstance().options
        require(options.projectId == "ecodala-70d79")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val runId = UUID.randomUUID().toString()
        val apps = listOf("owner", "reader", "other").map {
            FirebaseApp.initializeApp(context, options, "$it-$runId")
        }
        val (owner, reader, other) = apps.map { FirebaseAuth.getInstance(it) }
        val (db, readerDb, otherDb) = apps.map { FirebaseFirestore.getInstance(it) }
        val passwordA = UUID.randomUUID().toString() + "aA9!"
        val passwordB = UUID.randomUUID().toString() + "bB9!"
        var createdA: FirebaseUser? = null
        var createdB: FirebaseUser? = null
        var document: DocumentReference? = null
        try {
            createdA = requireNotNull(owner.createUserWithEmailAndPassword(emailA, passwordA).await().user)
            val uid = createdA.uid
            createdB = requireNotNull(other.createUserWithEmailAndPassword(emailB, passwordB).await().user)
            assertNotEquals(uid, createdB.uid)
            owner.signOut()
            assertNull(owner.currentUser)
            assertEquals(uid, owner.signInWithEmailAndPassword(emailA, passwordA).await().user?.uid)
            assertEquals(uid, reader.signInWithEmailAndPassword(emailA, passwordA).await().user?.uid)
            val submissions = FirestoreSubmissionRepository(owner, db)
            val observed = FirestoreSubmissionRepository(reader, readerDb)
            val edited = "Updated $runId"
            withTimeout(90000) {
                val live = async(start = CoroutineStart.UNDISPATCHED) {
                    observed.observe().first { rows -> rows.any { it.comment == edited } }
                }
                val id = submissions.add(WasteType.Paper, 1, "kg", runId)
                val entry = db.collection("users").document(uid).collection("submissions").document(id)
                document = entry
                assertEquals(runId, entry.get(Source.SERVER).await().getString("comment"))
                val privateEntry = otherDb.document(entry.path)
                denied { privateEntry.get(Source.SERVER).await() }
                denied { privateEntry.update("comment", "Unauthorized").await() }
                denied { privateEntry.delete().await() }
                submissions.editComment(id, edited)
                assertTrue(live.await().any { it.id == id && it.comment == edited })
                submissions.delete(id)
                assertFalse(entry.get(Source.SERVER).await().exists())
                document = null
            }
        } finally {
            try {
                document?.let { entry ->
                    check(owner.currentUser?.uid == createdA?.uid)
                    entry.delete().await()
                    check(!entry.get(Source.SERVER).await().exists())
                }
            } finally {
                try {
                    createdB?.delete()?.await()
                } finally {
                    try {
                        createdA?.let { user ->
                            val active = owner.currentUser ?: owner.signInWithEmailAndPassword(emailA, passwordA).await().user
                            check(active?.uid == user.uid)
                            requireNotNull(active).delete().await()
                        }
                    } finally {
                        reader.signOut()
                        apps.forEach { it.delete() }
                    }
                }
            }
        }
    }

    private suspend fun denied(operation: suspend () -> Unit) {
        try {
            operation()
            fail("Expected a permission denial from Firestore")
        } catch (error: FirebaseFirestoreException) {
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, error.code)
        }
    }
}

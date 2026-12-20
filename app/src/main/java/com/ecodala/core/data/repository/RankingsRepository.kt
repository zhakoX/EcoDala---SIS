package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.Faculty
import com.ecodala.core.domain.model.Participant
import com.ecodala.core.domain.model.Rankings
import com.ecodala.core.domain.model.RecyclingProgress
import com.ecodala.core.domain.repository.RankingsRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreRankingsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : RankingsRepository {
    private val board = db.collection("leaderboard")
    private val revision = MutableStateFlow(0)
    private val sessions = callbackFlow<String?> {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    // Process singleton: changing accounts cancels both listeners and clears the previous rank.
    private val state = combine(sessions, revision) { uid, _ -> uid }
        .flatMapLatest { uid ->
            if (uid == null) flowOf(Rankings())
            else standings(uid)
                .retryWhen { error, attempt ->
                    val code = (error as? FirebaseFirestoreException)?.code
                    if (attempt >= 3 || code !in setOf(
                            FirebaseFirestoreException.Code.UNAVAILABLE,
                            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
                            FirebaseFirestoreException.Code.ABORTED
                        )
                    ) return@retryWhen false
                    delay(1000L shl attempt.toInt())
                    true
                }
                .onStart { emit(Rankings(loading = true)) }
                .transformLatest { table ->
                    emit(table)
                    // Keep listening for connectivity, but never leave a spinner indefinitely.
                    if (table.loading) {
                        delay(15000)
                        emit(Rankings(failed = true))
                    }
                }
                .catch { emit(Rankings(failed = true)) }
        }
        .stateIn(CoroutineScope(SupervisorJob() + Dispatchers.Default), SharingStarted.Eagerly, Rankings(loading = true))

    override fun observe(): Flow<Rankings> = state

    override fun retry() { revision.update { it + 1 } }

    private fun standings(uid: String): Flow<Rankings> {
        // Never publish an incomplete offline cache or an unacknowledged local mutation.
        val scores = db.collection("users").document(uid).collection("submissions")
            .snapshots(MetadataChanges.INCLUDE)
            .filter { !it.metadata.isFromCache && !it.metadata.hasPendingWrites() }
            .map { snapshot ->
                val entries = snapshot.toObjects(SubmissionDocument::class.java).map { it.toSubmission(uid) }
                check(entries.all { it.createdAt.isNotEmpty() })
                RecyclingProgress(entries).totalPoints.also { check(it >= 0) }
            }
            .distinctUntilChanged()
            .onEach { score ->
                val ref = board.document(uid)
                db.runTransaction { tx ->
                    val previous = tx.get(ref)
                    check(auth.currentUser?.uid == uid)
                    if (!previous.exists()) {
                        tx.set(ref, mapOf("points" to score, "faculty" to ""))
                    } else if (previous.getLong("points") != score.toLong()) {
                        tx.update(ref, "points", score)
                    }
                    Unit
                }.await()
            }

        val rows = board.snapshots(MetadataChanges.INCLUDE)
            .filter { !it.metadata.isFromCache && !it.metadata.hasPendingWrites() }
            .map { snapshot ->
                snapshot.documents.map { doc ->
                    val points = requireNotNull(doc.getLong("points"))
                    require(points in 0..Int.MAX_VALUE.toLong())
                    val faculty = doc.getString("faculty")?.takeIf { it.isNotBlank() }?.let { Faculty.valueOf(it) }
                    Participant(doc.id, points.toInt(), faculty)
                }
            }
        return combine(scores, rows) { score, participants ->
            if (participants.none { it.uid == uid && it.points == score }) Rankings(loading = true)
            else Rankings.calculate(participants, uid)
        }.distinctUntilChanged()
    }

    override suspend fun selectFaculty(faculty: Faculty?) {
        val uid = checkNotNull(auth.currentUser?.uid)
        check(state.value.me?.userId == uid)
        board.document(uid).update("faculty", faculty?.name.orEmpty()).await()
    }
}

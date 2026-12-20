package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.EcoRatingCalculator
import com.ecodala.core.domain.model.WasteSubmission
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.repository.SubmissionRepository
import com.google.android.gms.tasks.Task
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.time.ZoneId

@androidx.annotation.Keep
data class SubmissionDocument(
    @get:DocumentId var id: String = "",
    var type: String = "",
    var quantity: Long = 0,
    var unit: String = "",
    var comment: String = "",
    var createdAt: Timestamp? = null
)

internal fun SubmissionDocument.toSubmission(uid: String): WasteSubmission {
    val waste = WasteType.valueOf(type)
    val date = createdAt?.toDate()?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
    return WasteSubmission(
        id, uid, waste, quantity.toDouble(), unit, null, comment,
        EcoRatingCalculator.pointsForWaste(waste, quantity.toDouble(), unit), date?.toString().orEmpty()
    )
}

class FirestoreSubmissionRepository(private val auth: FirebaseAuth, private val db: FirebaseFirestore) : SubmissionRepository {
    private fun collection(uid: String) = db.collection("users").document(uid).collection("submissions")
    private fun currentUid() = checkNotNull(auth.currentUser?.uid) { "Sign in to access recycling history." }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observe(): Flow<List<WasteSubmission>> = callbackFlow<String?> {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged().flatMapLatest { uid ->
        if (uid == null) kotlinx.coroutines.flow.flow { throw IllegalStateException("No session") } else collection(uid)
            .orderBy("createdAt", Query.Direction.DESCENDING).snapshots().map { snapshot ->
                snapshot.toObjects(SubmissionDocument::class.java).map { it.toSubmission(uid) }
            }
    }

    override suspend fun add(type: WasteType, quantity: Int, unit: String, comment: String): String {
        require(quantity in 1..100000 && unit in setOf("kg", "pcs", "bag") && comment.length <= 1000)
        val key = Draft(currentUid(), type, quantity, unit, comment)
        val (id, task) = enqueue(key)
        task.await()
        return id
    }

    // Leaving the form cancels await(), but Firestore keeps the write queued.
    private data class Draft(
        val uid: String, val type: WasteType, val quantity: Int, val unit: String, val comment: String
    )

    private val pending = mutableMapOf<Draft, Pair<String, Task<Void>>>()

    @Synchronized
    private fun enqueue(draft: Draft): Pair<String, Task<Void>> {
        pending[draft]?.let { return it }
        val document = collection(draft.uid).document()
        val task = document.set(
            mapOf(
                "type" to draft.type.name,
                "quantity" to draft.quantity,
                "unit" to draft.unit,
                "comment" to draft.comment,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        val write = document.id to task
        pending[draft] = write
        task.addOnCompleteListener { synchronized(this) { pending.remove(draft) } }
        return write
    }

    override suspend fun editComment(id: String, comment: String) {
        require(comment.length <= 1000)
        collection(currentUid()).document(id).update("comment", comment).await()
    }

    override suspend fun delete(id: String) {
        collection(currentUid()).document(id).delete().await()
    }
}

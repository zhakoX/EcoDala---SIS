package com.ecodala.core.data.repository

import com.ecodala.core.domain.model.EcoRatingCalculator
import com.ecodala.core.domain.model.WasteSubmission
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.repository.SubmissionRepository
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
import kotlinx.coroutines.flow.flowOf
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
                snapshot.toObjects(SubmissionDocument::class.java).map { entry ->
                    val type = WasteType.valueOf(entry.type)
                    val date = entry.createdAt?.toDate()?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
                    WasteSubmission(entry.id, uid, type, entry.quantity.toDouble(), entry.unit, null, entry.comment,
                        EcoRatingCalculator.pointsForWaste(type, entry.quantity.toDouble(), entry.unit), date?.toString().orEmpty())
                }
            }
    }

    override suspend fun add(type: WasteType, quantity: Int, unit: String, comment: String): String {
        require(quantity in 1..100000 && unit in setOf("kg", "pcs", "bag") && comment.length <= 1000)
        val document = collection(currentUid()).document()
        document.set(mapOf("type" to type.name, "quantity" to quantity,
            "unit" to unit, "comment" to comment, "createdAt" to FieldValue.serverTimestamp())).await()
        return document.id
    }

    override suspend fun editComment(id: String, comment: String) {
        require(comment.length <= 1000)
        collection(currentUid()).document(id).update("comment", comment).await()
    }

    override suspend fun delete(id: String) {
        collection(currentUid()).document(id).delete().await()
    }
}

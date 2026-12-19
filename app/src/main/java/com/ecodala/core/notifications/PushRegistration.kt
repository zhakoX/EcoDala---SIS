package com.ecodala.core.notifications

import com.ecodala.core.domain.repository.SettingsRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class PushRegistration(private val auth: FirebaseAuth, private val db: FirebaseFirestore, private val messaging: FirebaseMessaging, private val settings: SettingsRepository) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val operations = Mutex()
    private var generation = 0L

    fun sync() {
        val uid = auth.currentUser?.uid ?: return
        val requestGeneration = generation
        scope.launch {
            operations.withLock {
                if (!canStore(uid, requestGeneration)) return@withLock
                try {
                    withTimeoutOrNull(5000) {
                        messaging.isAutoInitEnabled = true
                        val token = messaging.token.await()
                        if (canStore(uid, requestGeneration)) {
                            db.collection("users").document(uid)
                                .set(mapOf("fcmToken" to token), SetOptions.merge()).await()
                        }
                    }
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // The next sign-in or refresh can retry registration.
                }
            }
        }
    }

    private fun canStore(uid: String, requestGeneration: Long): Boolean =
        generation == requestGeneration && auth.currentUser?.uid == uid &&
            settings.settings.value.pushNotificationsEnabled

    suspend fun unregister() {
        generation++
        operations.withLock {
            messaging.isAutoInitEnabled = false
            val uid = auth.currentUser?.uid ?: return@withLock
            try {
                withTimeoutOrNull(3000) {
                    val token = messaging.token.await()
                    val doc = db.collection("users").document(uid)
                    db.runTransaction { transaction ->
                        if (transaction.get(doc).getString("fcmToken") == token) {
                            transaction.update(doc, "fcmToken", "")
                        }
                        Unit
                    }.await()
                }
            } finally {
                withTimeoutOrNull(3000) { messaging.deleteToken().await() }
            }
        }
    }
}

package com.ecodala.core.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.ecodala.core.domain.model.EcoNotification
import com.ecodala.core.domain.model.NotificationType
import com.ecodala.core.domain.repository.NotificationRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.json.JSONArray
import org.json.JSONObject

class NotificationInbox(context: Context, private val auth: FirebaseAuth) : NotificationRepository {
    private val preferences = context.getSharedPreferences("notification_inbox", Context.MODE_PRIVATE)

    override val notifications: Flow<List<EcoNotification>> = callbackFlow {
        fun refresh() = trySend(auth.currentUser?.uid?.let(::read).orEmpty())
        val accountListener = FirebaseAuth.AuthStateListener { refresh() }
        val inboxListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == auth.currentUser?.uid) refresh()
        }
        preferences.registerOnSharedPreferenceChangeListener(inboxListener)
        auth.addAuthStateListener(accountListener)
        awaitClose {
            preferences.unregisterOnSharedPreferenceChangeListener(inboxListener)
            auth.removeAuthStateListener(accountListener)
        }
    }

    override fun receive(uid: String, item: EcoNotification) =
        change(uid) { (listOf(item) + it.filterNot { old -> old.id == item.id }).take(100) }

    override fun markAllAsRead() {
        auth.currentUser?.uid?.let { uid -> change(uid) { items -> items.map { it.copy(isRead = true) } } }
    }

    override fun toggleRead(id: String) {
        auth.currentUser?.uid?.let { uid ->
            change(uid) { items -> items.map { if (it.id == id) it.copy(isRead = !it.isRead) else it } }
        }
    }

    private fun read(uid: String): List<EcoNotification> {
        val rows = JSONArray(preferences.getString(uid, "[]"))
        return List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            EcoNotification(row.getString("id"), row.getString("title"), row.getString("body"),
                row.getString("time"), NotificationType.valueOf(row.getString("type")), row.getBoolean("read"))
        }
    }

    @Synchronized
    private fun change(uid: String, transform: (List<EcoNotification>) -> List<EcoNotification>) {
        if (auth.currentUser?.uid != uid) return
        val rows = JSONArray()
        for (item in transform(read(uid))) {
            rows.put(JSONObject().put("id", item.id).put("title", item.title).put("body", item.message)
                .put("time", item.time).put("type", item.type.name).put("read", item.isRead))
        }
        preferences.edit { putString(uid, rows.toString()) }
    }
}

package com.ecodala.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.ecodala.MainActivity
import com.ecodala.R
import com.ecodala.core.domain.model.EcoNotification
import com.ecodala.core.domain.model.NotificationType
import com.ecodala.core.domain.repository.NotificationRepository
import com.ecodala.core.domain.repository.SettingsRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.koin.android.ext.android.inject

class EcoMessagingService : FirebaseMessagingService() {
    private val registration: PushRegistration by inject()
    private val auth: FirebaseAuth by inject()

    private val inbox: NotificationRepository by inject()
    private val settings: SettingsRepository by inject()

    override fun onNewToken(token: String) {
        registration.sync()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val uid = auth.currentUser?.uid ?: return
        if (message.data["uid"]?.let { it != uid } == true || !settings.settings.value.pushNotificationsEnabled) return
        val title = message.notification?.title ?: message.data["title"] ?: "EcoDala"
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        val id = message.messageId ?: java.util.UUID.randomUUID().toString()
        val time = java.text.DateFormat.getDateTimeInstance().format(java.util.Date())
        inbox.receive(uid, EcoNotification(id, title, body, time, NotificationType.System, false))
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        createChannel(this)
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(open).setAutoCancel(true).build()
        getSystemService(NotificationManager::class.java).notify(id.hashCode(), notification)
    }

    companion object {
        const val CHANNEL = "ecodala_updates"
        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= 26) {
                context.getSystemService(NotificationManager::class.java).createNotificationChannel(
                    NotificationChannel(CHANNEL, "EcoDala", NotificationManager.IMPORTANCE_DEFAULT)
                )
            }
        }
    }
}

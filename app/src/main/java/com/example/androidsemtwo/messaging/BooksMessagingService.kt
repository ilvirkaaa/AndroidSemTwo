package com.example.androidsemtwo.messaging

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.androidsemtwo.AndroidSemTwoApplication
import com.example.androidsemtwo.MainActivity
import com.example.androidsemtwo.R
import com.example.androidsemtwo.telemetry.FirebaseTelemetry
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.Locale
import javax.inject.Inject

class BooksMessagingService : FirebaseMessagingService() {
    @Inject
    lateinit var telemetry: FirebaseTelemetry

    override fun onCreate() {
        super.onCreate()
        (application as AndroidSemTwoApplication).appComponent.inject(this)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val notificationData = DataNotification.from(message.data)
        telemetry.logPushReceived(notificationData.kind)
        showNotification(notificationData)
    }

    private fun showNotification(data: DataNotification) {
        createNotificationChannel(data.kind)

        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(EXTRA_PUSH_KIND, data.kind)

        val pendingIntent = PendingIntent.getActivity(
            this,
            data.notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, data.channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(data.title)
            .setContentText(data.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(data.message))
            .setPriority(data.priority)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        if (canPostNotifications()) {
            NotificationManagerCompat.from(this).notify(data.notificationId, notification)
        }
    }

    private fun createNotificationChannel(kind: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = when (kind) {
            KIND_PROMO -> NotificationChannel(
                CHANNEL_PROMO,
                "Промо",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            KIND_AUTH -> NotificationChannel(
                CHANNEL_AUTH,
                "Авторизация",
                NotificationManager.IMPORTANCE_HIGH,
            )
            else -> NotificationChannel(
                CHANNEL_GENERAL,
                "Open Library",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        }

        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun canPostNotifications(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    private data class DataNotification(
        val kind: String,
        val title: String,
        val message: String,
        val channelId: String,
        val priority: Int,
        val notificationId: Int = System.currentTimeMillis().toInt(),
    ) {
        companion object {
            fun from(data: Map<String, String>): DataNotification {
                val kind = data["kind"]
                    ?.lowercase(Locale.ROOT)
                    ?.takeIf { it.isNotBlank() }
                    ?: KIND_GENERAL
                val title = data["title"]?.takeIf { it.isNotBlank() } ?: kind.defaultTitle()
                val message = data["message"]?.takeIf { it.isNotBlank() } ?: "Новое уведомление"

                return DataNotification(
                    kind = kind,
                    title = title,
                    message = message,
                    channelId = kind.channelId(),
                    priority = kind.priority(),
                )
            }

            private fun String.channelId(): String =
                when (this) {
                    KIND_PROMO -> CHANNEL_PROMO
                    KIND_AUTH -> CHANNEL_AUTH
                    else -> CHANNEL_GENERAL
                }

            private fun String.priority(): Int =
                when (this) {
                    KIND_AUTH -> NotificationCompat.PRIORITY_HIGH
                    else -> NotificationCompat.PRIORITY_DEFAULT
                }

            private fun String.defaultTitle(): String =
                when (this) {
                    KIND_PROMO -> "Предложение"
                    KIND_AUTH -> "Авторизация"
                    else -> "Open Library"
                }
        }
    }

    companion object {
        const val EXTRA_PUSH_KIND = "push_kind"
        private const val KIND_PROMO = "promo"
        private const val KIND_AUTH = "auth"
        private const val KIND_GENERAL = "general"
        private const val CHANNEL_PROMO = "promo_notifications"
        private const val CHANNEL_AUTH = "auth_notifications"
        private const val CHANNEL_GENERAL = "general_notifications"
    }
}

package com.talha.quranapp.nativefeatures

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import com.talha.quranapp.R

class NotificationReceiver : BroadcastReceiver() {

    private val PRAYER_NOTIFICATION_CHANNEL_ID = "PrayerNotificationChannel"

    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("NOTIFICATION_TITLE") ?: "Notification"
        val message = intent.getStringExtra("NOTIFICATION_MESSAGE") ?: "You have a new notification."
        val notificationId = intent.getIntExtra("NOTIFICATION_ID", 0)

        Log.d("NotificationReceiver", "Notification received: $title - $message")

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, PRAYER_NOTIFICATION_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Replace with actual app icon
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}

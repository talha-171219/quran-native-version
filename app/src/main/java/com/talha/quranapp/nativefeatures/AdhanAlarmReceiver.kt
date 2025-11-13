package com.talha.quranapp.nativefeatures

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
package com.talha.quranapp.nativefeatures

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.talha.quranapp.R

class AdhanAlarmReceiver : BroadcastReceiver() {

    private val NOTIFICATION_CHANNEL_ID = "AdhanAlarmChannel"
    companion object {
        var mediaPlayer: MediaPlayer? = null
    }

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("PRAYER_NAME") ?: "Prayer"
        val notificationId = prayerName.hashCode()
        Log.d("AdhanAlarmReceiver", "Alarm received for $prayerName!")

        // Create PendingIntents for Stop and Snooze actions
        val stopIntent = Intent(context, AdhanStopReceiver::class.java).apply {
            putExtra("NOTIFICATION_ID", notificationId)
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, AdhanSnoozeReceiver::class.java).apply {
            putExtra("PRAYER_NAME", prayerName)
            putExtra("NOTIFICATION_ID", notificationId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 1, // Unique request code
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Show a notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel(notificationManager)

        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("$prayerName Adhan")
            .setContentText("It's time for $prayerName prayer.")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Replace with actual app icon
            .addAction(R.drawable.ic_launcher_foreground, "Stop", stopPendingIntent) // Replace with actual icon
            .addAction(R.drawable.ic_launcher_foreground, "Snooze", snoozePendingIntent) // Replace with actual icon
            .build()

        notificationManager.notify(notificationId, notification)

        // Play Adhan sound
        try {
            mediaPlayer?.release() // Release any previous media player
            mediaPlayer = MediaPlayer.create(context, R.raw.adhan)
            mediaPlayer?.setOnCompletionListener {
                it.release()
                mediaPlayer = null
                Log.d("AdhanAlarmReceiver", "MediaPlayer released.")
                notificationManager.cancel(notificationId) // Dismiss notification when sound finishes
            }
            mediaPlayer?.start()
            Log.d("AdhanAlarmReceiver", "Playing Adhan sound.")
        } catch (e: Exception) {
            Log.e("AdhanAlarmReceiver", "Error playing sound", e)
        }
    }

    private fun createNotificationChannel(notificationManager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Adhan Alarm Channel",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(serviceChannel)
        }
    }
}

package com.talha.quranapp.nativefeatures

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import com.talha.quranapp.R

class AdhanSnoozeReceiver : BroadcastReceiver() {

    private val SNOOZE_DURATION_MINUTES = 5
    private val NOTIFICATION_CHANNEL_ID = "AdhanAlarmChannel" // Re-use the same channel

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("PRAYER_NAME") ?: "Prayer"
        val notificationId = intent.getIntExtra("NOTIFICATION_ID", 0)
        Log.d("AdhanSnoozeReceiver", "Adhan snooze action received for $prayerName!")

        // Stop current Adhan playback if any
        AdhanAlarmReceiver.mediaPlayer?.stop()
        AdhanAlarmReceiver.mediaPlayer?.release()
        AdhanAlarmReceiver.mediaPlayer = null

        // Cancel the current notification
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(notificationId)

        // Schedule a new alarm for snooze duration
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val snoozeTime = SystemClock.elapsedRealtime() + SNOOZE_DURATION_MINUTES * 60 * 1000

        val snoozeIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            putExtra("PRAYER_NAME", prayerName)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            prayerName.hashCode(), // Use original request code to replace the alarm
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, snoozeTime, snoozePendingIntent)
            Log.d("AdhanSnoozeReceiver", "Adhan for $prayerName snoozed for $SNOOZE_DURATION_MINUTES minutes.")

            // Show a snooze notification
            val snoozeNotification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
                .setContentTitle("$prayerName Adhan Snoozed")
                .setContentText("Adhan will play again in $SNOOZE_DURATION_MINUTES minutes.")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Replace with actual app icon
                .build()
            notificationManager.notify(notificationId, snoozeNotification)

        } catch (e: SecurityException) {
            Log.e("AdhanSnoozeReceiver", "Could not set snooze alarm. Missing SCHEDULE_EXACT_ALARM permission?", e)
        }
    }
}

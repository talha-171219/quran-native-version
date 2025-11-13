package com.talha.quranapp.nativefeatures

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AdhanStopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AdhanStopReceiver", "Adhan stop action received!")
        AdhanAlarmReceiver.mediaPlayer?.stop()
        AdhanAlarmReceiver.mediaPlayer?.release()
        AdhanAlarmReceiver.mediaPlayer = null

        val notificationId = intent.getIntExtra("NOTIFICATION_ID", 0)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(notificationId)
        Log.d("AdhanStopReceiver", "Adhan stopped and notification cancelled.")
    }
}

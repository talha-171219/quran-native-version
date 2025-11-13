package com.talha.quranapp.nativefeatures

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

class PrayerTimeService : Service() {

    private val NOTIFICATION_CHANNEL_ID = "PrayerTimeServiceChannel"
    private val PRAYER_NOTIFICATION_CHANNEL_ID = "PrayerNotificationChannel"

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("PrayerTimeService", "Service is starting.")
        createNotificationChannels()
        val notification = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Quran App")
            .setContentText("Calculating prayer times...")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Replace with actual app icon
            .build()

        startForeground(1, notification)
        scheduleNextDayPrayerTimes()

        return START_STICKY
    }

    private fun scheduleNextDayPrayerTimes() {
        // Hardcoded coordinates for Makkah for now
        val coordinates = Coordinates(21.4225, 39.8262)
        val date = DateComponents.from(Date())
        val params = CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
        val prayerTimes = PrayerTimes(coordinates, date, params)

        Log.d("PrayerTimeService", "Fajr: " + prayerTimes.fajr)
        Log.d("PrayerTimeService", "Dhuhr: " + prayerTimes.dhuhr)
        Log.d("PrayerTimeService", "Asr: " + prayerTimes.asr)
        Log.d("PrayerTimeService", "Maghrib: " + prayerTimes.maghrib)
        Log.d("PrayerTimeService", "Isha: " + prayerTimes.isha)

        setAlarm(prayerTimes.fajr, "Fajr")
        setAlarm(prayerTimes.dhuhr, "Dhuhr")
        setAlarm(prayerTimes.asr, "Asr")
        setAlarm(prayerTimes.maghrib, "Maghrib")
        setAlarm(prayerTimes.isha, "Isha")

        schedulePrayerApproachingNotification(prayerTimes.fajr, "Fajr")
        schedulePrayerApproachingNotification(prayerTimes.dhuhr, "Dhuhr")
        schedulePrayerApproachingNotification(prayerTimes.asr, "Asr")
        schedulePrayerApproachingNotification(prayerTimes.maghrib, "Maghrib")
        schedulePrayerApproachingNotification(prayerTimes.isha, "Isha")
    }

    private fun setAlarm(prayerTime: Date, prayerName: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AdhanAlarmReceiver::class.java)
        intent.putExtra("PRAYER_NAME", prayerName)

        val pendingIntent = PendingIntent.getBroadcast(this, prayerName.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val calendar = Calendar.getInstance()
        calendar.time = prayerTime

        // Check if the prayer time is in the past, if so, schedule for the next day
        if (calendar.before(Calendar.getInstance())) {
             Log.d("PrayerTimeService", "$prayerName is in the past, skipping for today.")
            return
        }

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            Log.d("PrayerTimeService", "Alarm set for $prayerName at ${calendar.time}")
        } catch (e: SecurityException) {
            Log.e("PrayerTimeService", "Could not set alarm. Missing SCHEDULE_EXACT_ALARM permission?", e)
        }
    }

    private fun schedulePrayerApproachingNotification(prayerTime: Date, prayerName: String) {
        val notificationTime = Calendar.getInstance().apply {
            time = prayerTime
            add(Calendar.MINUTE, -10) // 10 minutes before prayer
        }

        if (notificationTime.before(Calendar.getInstance())) {
            Log.d("PrayerTimeService", "Approaching notification for $prayerName is in the past, skipping.")
            return
        }

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, NotificationReceiver::class.java)
        intent.putExtra("NOTIFICATION_TITLE", "Prayer Time Approaching")
        intent.putExtra("NOTIFICATION_MESSAGE", "$prayerName prayer is in 10 minutes!")
        intent.putExtra("NOTIFICATION_ID", prayerName.hashCode() + 1) // Unique ID for approaching notification

        val pendingIntent = PendingIntent.getBroadcast(this, prayerName.hashCode() + 1, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, notificationTime.timeInMillis, pendingIntent)
            Log.d("PrayerTimeService", "Approaching notification set for $prayerName at ${notificationTime.time}")
        } catch (e: SecurityException) {
            Log.e("PrayerTimeService", "Could not set approaching notification. Missing SCHEDULE_EXACT_ALARM permission?", e)
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Prayer Time Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val notificationChannel = NotificationChannel(
                PRAYER_NOTIFICATION_CHANNEL_ID,
                "Prayer Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
            manager.createNotificationChannel(notificationChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("PrayerTimeService", "Service is being destroyed.")
    }
}

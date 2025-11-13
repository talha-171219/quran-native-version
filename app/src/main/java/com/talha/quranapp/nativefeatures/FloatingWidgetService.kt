package com.talha.quranapp.nativefeatures

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import com.talha.quranapp.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Timer
import java.util.TimerTask

class FloatingWidgetService : Service() {

    private var mWindowManager: WindowManager? = null
    private var mFloatingWidgetView: View? = null
    private var timer: Timer? = null

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()

        mFloatingWidgetView = LayoutInflater.from(this).inflate(R.layout.floating_widget_layout, null)

        val LAYOUT_FLAG: Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            LAYOUT_FLAG,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 100
        }

        mWindowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        mWindowManager?.addView(mFloatingWidgetView, params)

        // Initialize views
        val nextPrayerName: TextView = mFloatingWidgetView!!.findViewById(R.id.floating_next_prayer_name)
        val countdown: TextView = mFloatingWidgetView!!.findViewById(R.id.floating_countdown)
        val stopButton: Button = mFloatingWidgetView!!.findViewById(R.id.floating_stop_button)

        // For now, hardcode values
        nextPrayerName.text = "Fajr"
        countdown.text = "00:00:00"

        stopButton.setOnClickListener {
            // Implement stop Adhan logic here, similar to AdhanStopReceiver
            AdhanAlarmReceiver.mediaPlayer?.stop()
            AdhanAlarmReceiver.mediaPlayer?.release()
            AdhanAlarmReceiver.mediaPlayer = null
            // Optionally, dismiss a notification if it's active
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(nextPrayerName.text.hashCode()) // Assuming notification ID is prayer name hashcode
            Log.d("FloatingWidgetService", "Stop Adhan button clicked.")
        }

        // Update widget periodically (e.g., every second for countdown)
        timer = Timer()
        timer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                updateFloatingWidget()
            }
        }, 0, 1000) // Update every 1 second
    }

    private fun updateFloatingWidget() {
        // This method will be called every second to update the countdown
        // For now, it just updates the current time (placeholder)
        val currentTime = SimpleDateFormat("hh:mm:ss", Locale.getDefault()).format(Date())
        mFloatingWidgetView?.findViewById<TextView>(R.id.floating_countdown)?.text = currentTime
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        if (mFloatingWidgetView != null) {
            mWindowManager?.removeView(mFloatingWidgetView)
        }
    }
}

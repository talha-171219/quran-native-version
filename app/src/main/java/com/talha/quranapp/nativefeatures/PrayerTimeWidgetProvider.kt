package com.talha.quranapp.nativefeatures

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerTimeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        // There may be multiple widgets active, so update all of them
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.prayer_time_widget)

        // Update current time
        val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        views.setTextViewText(R.id.widget_current_time, currentTime)

        // For now, hardcode next prayer and countdown
        views.setTextViewText(R.id.widget_next_prayer_name, "Fajr")
        views.setTextViewText(R.id.widget_countdown, "00:00:00")

        // Instruct the widget manager to update the widget
        appWidgetManager.updateAppWidget(appWidgetId, views)
        Log.d("PrayerTimeWidget", "Widget updated: $appWidgetId")
    }
}

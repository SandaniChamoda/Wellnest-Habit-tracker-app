package com.example.Wellnest.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.Wellnest.MainActivity
import com.example.Wellnest.R
import com.example.Wellnest.utils.PreferencesManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SimpleProgressWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_REFRESH = "com.example.Wellnest.widgets.ACTION_REFRESH"
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(
                ComponentName(context, SimpleProgressWidget::class.java)
            )
            onUpdate(context, appWidgetManager, ids)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_simple_progress)
        val prefs = PreferencesManager(context)

        // Today key for per-day snapshots
        val cal = Calendar.getInstance()
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)

        val total = prefs.getHabitTotalForDate(dateKey).let { if (it == 0) prefs.getHabits().size else it }
        val completed = prefs.getHabitCompletedForDate(dateKey).coerceAtMost(total)
        val water = prefs.getWaterForDateKey(dateKey)
        val goal = prefs.getDailyWaterGoal()

        val percent = if (total > 0) (completed * 100 / total) else 0

        // Bind text
        views.setTextViewText(R.id.tv_percentage, "$percent%")
        views.setProgressBar(R.id.pb_progress, 100, percent, false)
        views.setTextViewText(R.id.tv_habits, "$completed/$total habits")
        views.setTextViewText(R.id.tv_water, "$water/$goal water")

        // Tap opens app
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPending)

        // Refresh button
        val refreshIntent = Intent(context, SimpleProgressWidget::class.java).apply { action = ACTION_REFRESH }
        val refreshPending = PendingIntent.getBroadcast(
            context, 1, refreshIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btn_refresh, refreshPending)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}

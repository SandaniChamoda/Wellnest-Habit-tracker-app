package com.example.Wellnest.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.Wellnest.R
import com.example.Wellnest.utils.PreferencesManager

class HabitSummaryWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, HabitSummaryWidget::class.java)
            val ids = manager.getAppWidgetIds(component)
            onUpdate(context, manager, ids)
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_habit_summary)

        val prefs = PreferencesManager(context)
        // Use per-day snapshot for accuracy
        val todayKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val total = prefs.getHabitTotalForDate(todayKey).let { if (it == 0) prefs.getHabits().size else it }
        val completed = prefs.getHabitCompletedForDate(todayKey)
        val percentage = if (total > 0) (completed * 100) / total else 0

        views.setTextViewText(R.id.tv_widget_percentage, "$percentage%")

        // Open app on widget tap
        val openAppIntent = Intent(context, com.example.Wellnest.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPending = PendingIntent.getActivity(
            context, 0, openAppIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.tv_widget_percentage, openAppPending)

        // Refresh button intent
        val refreshIntent = Intent(context, HabitSummaryWidget::class.java).apply { action = ACTION_REFRESH }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(context, 0, refreshIntent, pendingFlags)
        views.setOnClickPendingIntent(R.id.btn_widget_refresh, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        const val ACTION_REFRESH = "com.example.wellnesshub.widgets.ACTION_REFRESH"
    }
}

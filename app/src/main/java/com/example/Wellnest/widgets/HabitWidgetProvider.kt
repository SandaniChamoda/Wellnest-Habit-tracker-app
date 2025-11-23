package com.example.Wellnest.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.Wellnest.R
import com.example.Wellnest.utils.PreferencesManager

class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
    }

    companion object {
        internal fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefsManager = PreferencesManager(context)
            val habits = prefsManager.getHabits()

            val completedCount = habits.count { it.isCompleted }
            val totalCount = habits.size

            val progress = if (totalCount > 0) {
                (completedCount * 100) / totalCount
            } else 0

            // Construct the RemoteViews object
            val views = RemoteViews(context.packageName, R.layout.widget_habit)
            views.setTextViewText(R.id.widget_title, "Today's Progress")
            views.setTextViewText(R.id.widget_progress_text, "$progress%")
            views.setTextViewText(R.id.widget_habits_text, "$completedCount of $totalCount habits")
            views.setProgressBar(R.id.widget_progress_bar, 100, progress, false)

            // Instruct the widget manager to update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
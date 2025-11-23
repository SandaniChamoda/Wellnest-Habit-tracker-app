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

class DailyProgressWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_ADD_WATER = "com.example.wellnesshub.widgets.ACTION_ADD_WATER"
        private const val REQUEST_CODE_ADD_WATER = 1001
        private const val REQUEST_CODE_OPEN_APP = 1002
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_ADD_WATER) {
            val prefs = PreferencesManager(context)
            val current = prefs.getWaterCount()
            prefs.setWaterCount(current + 1)
            // refresh all widgets
            val manager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, DailyProgressWidget::class.java)
            val ids = manager.getAppWidgetIds(thisWidget)
            onUpdate(context, manager, ids)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.daily_progress_widget)

            val prefs = PreferencesManager(context)

            // today key
            val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayCal = Calendar.getInstance()
            val todayKey = keyFmt.format(todayCal.time)

            // habits
            val totalHabits = prefs.getHabitTotalForDate(todayKey).let { if (it == 0) prefs.getHabits().size else it }
            val completedHabits = prefs.getHabitCompletedForDate(todayKey)

            // water
            val water = prefs.getWaterForDateKey(todayKey)
            val goal = prefs.getDailyWaterGoal()

            views.setTextViewText(R.id.tv_widget_habits, "$completedHabits/$totalHabits")
            views.setTextViewText(R.id.tv_widget_water, "$water/$goal")

            // add water action
            val addWaterIntent = Intent(context, DailyProgressWidget::class.java).apply { action = ACTION_ADD_WATER }
            val addWaterPending = PendingIntent.getBroadcast(
                context, REQUEST_CODE_ADD_WATER, addWaterIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.btn_widget_add_water, addWaterPending)

            // open app action
            val openIntent = Intent(context, MainActivity::class.java)
            val openPending = PendingIntent.getActivity(
                context, REQUEST_CODE_OPEN_APP, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

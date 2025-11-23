package com.example.Wellnest.receivers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.Wellnest.MainActivity
import com.example.Wellnest.R
import com.example.Wellnest.utils.NotificationHelper

class HabitReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return

        val habitName = intent?.getStringExtra("habit_name") ?: "Your habit"
        val habitId = intent?.getStringExtra("habit_id") ?: ""
        val hour = intent?.getIntExtra("hour", -1) ?: -1
        val minute = intent?.getIntExtra("minute", -1) ?: -1

        showNotification(context, habitName, habitId)

        // Reschedule the next day's exact alarm at the same time
        if (hour in 0..23 && minute in 0..59 && habitId.isNotEmpty()) {
            NotificationHelper.scheduleHabitReminder(context, habitId, habitName, hour, minute)
        }
    }

    private fun showNotification(context: Context, habitName: String, habitId: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Habit Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for your daily habits"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent to open app when notification is clicked
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_habits", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            habitId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_habit)
            .setContentTitle("Time for: $habitName")
            .setContentText("Don't forget to complete your habit today!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Don't forget to complete your habit today! Stay consistent with your wellness journey.")
            )
            .build()

        notificationManager.notify(habitId.hashCode(), notification)
    }

    companion object {
        private const val CHANNEL_ID = "habit_reminders"
    }
}

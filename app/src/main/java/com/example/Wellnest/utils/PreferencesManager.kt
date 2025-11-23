package com.example.Wellnest.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.Wellnest.models.Habit
import com.example.Wellnest.models.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("wellnesshub_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // User Settings
    fun getUserName(): String = prefs.getString("user_name", "User") ?: "User"
    fun setUserName(name: String) = prefs.edit().putString("user_name", name).apply()

    fun isReminderEnabled(): Boolean = prefs.getBoolean("reminder_enabled", true)
    fun setReminderEnabled(enabled: Boolean) = prefs.edit().putBoolean("reminder_enabled", enabled).apply()

    fun isDarkModeEnabled(): Boolean = prefs.getBoolean("dark_mode", false)
    fun setDarkMode(enabled: Boolean) = prefs.edit().putBoolean("dark_mode", enabled).apply()

    // Onboarding
    fun hasCompletedOnboarding(): Boolean = prefs.getBoolean("onboarding_completed", false)
    fun setOnboardingCompleted(completed: Boolean) = prefs.edit().putBoolean("onboarding_completed", completed).apply()

    // User logged in
    fun isUserLoggedIn(): Boolean = prefs.getBoolean("user_logged_in", false)
    fun setUserLoggedIn(loggedIn: Boolean) = prefs.edit().putBoolean("user_logged_in", loggedIn).apply()

    // Habits
    fun getHabits(): MutableList<Habit> {
        val json = prefs.getString("habits", "[]") ?: "[]"
        val type = object : TypeToken<MutableList<Habit>>() {}.type
        return try {
            gson.fromJson<MutableList<Habit>>(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            // Data may be from an older version or corrupted; reset to empty list
            prefs.edit().remove("habits").apply()
            mutableListOf()
        }
    }

    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        prefs.edit().putString("habits", json).apply()
    }

    // Mood Entries
    fun getMoodEntries(): MutableList<MoodEntry> {
        val json = prefs.getString("mood_entries", "[]") ?: "[]"
        val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
        return try {
            gson.fromJson<MutableList<MoodEntry>>(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            // Fallback migration: attempt to parse as a list of maps to preserve older entries
            try {
                val rawType = object : TypeToken<List<Map<String, Any?>>>() {}.type
                val rawList: List<Map<String, Any?>> = gson.fromJson(json, rawType) ?: emptyList()
                val migrated = rawList.map { map ->
                    com.example.Wellnest.models.MoodEntry(
                        id = (map["id"] as? String) ?: java.util.UUID.randomUUID().toString(),
                        mood = (map["mood"] as? String) ?: "",
                        emoji = (map["emoji"] as? String) ?: "",
                        note = (map["note"] as? String) ?: "",
                        timestamp = when (val ts = map["timestamp"]) {
                            is Number -> ts.toLong()
                            is String -> ts.toLongOrNull() ?: System.currentTimeMillis()
                            else -> System.currentTimeMillis()
                        }
                    )
                }.toMutableList()
                migrated
            } catch (e2: Exception) {
                // As a last resort, return empty but DO NOT delete the stored data
                mutableListOf()
            }
        }
    }

    fun saveMoodEntries(entries: List<MoodEntry>) {
        val json = gson.toJson(entries)
        // Commit synchronously to ensure data is written before immediate reads
        prefs.edit().putString("mood_entries", json).commit()
    }

    // Hydration
    fun getWaterCount(): Int {
        // Prefer per-day value for today if present
        val todayKey = dateKey(Calendar.getInstance())
        val log = getIntMap("water_log")
        if (log.containsKey(todayKey)) return log[todayKey] ?: 0
        return prefs.getInt("water_count", 0)
    }
    fun setWaterCount(count: Int) {
        prefs.edit().putInt("water_count", count).apply()
        setWaterForDate(dateKey(Calendar.getInstance()), count)
    }

    fun getDailyWaterGoal(): Int = prefs.getInt("water_goal", 8)
    fun setDailyWaterGoal(goal: Int) = prefs.edit().putInt("water_goal", goal).apply()

    fun getLastWaterResetDate(): String = prefs.getString("last_water_reset", "") ?: ""
    fun setLastWaterResetDate(date: String) = prefs.edit().putString("last_water_reset", date).apply()

    // Hydration reminder settings
    fun isHydrationReminderEnabled(): Boolean = prefs.getBoolean("hydration_reminder_enabled", false)
    fun setHydrationReminderEnabled(enabled: Boolean) = prefs.edit().putBoolean("hydration_reminder_enabled", enabled).apply()

    fun getHydrationReminderHour(): Int = prefs.getInt("hydration_reminder_hour", 9)
    fun getHydrationReminderMinute(): Int = prefs.getInt("hydration_reminder_minute", 0)
    fun setHydrationReminderTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt("hydration_reminder_hour", hour)
            .putInt("hydration_reminder_minute", minute)
            .apply()
    }

    fun getHydrationIntervalMinutes(): Int = prefs.getInt("hydration_interval_minutes", 120)
    fun setHydrationIntervalMinutes(minutes: Int) =
        prefs.edit().putInt("hydration_interval_minutes", minutes).apply()

    // --- Per-day tracking helpers ---
    private fun dateKey(cal: Calendar): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return fmt.format(cal.time)
    }

    private fun getIntMap(key: String): MutableMap<String, Int> {
        val json = prefs.getString(key, "{}") ?: "{}"
        val type = object : TypeToken<MutableMap<String, Int>>() {}.type
        return try {
            gson.fromJson<MutableMap<String, Int>>(json, type) ?: mutableMapOf()
        } catch (e: Exception) {
            prefs.edit().remove(key).apply()
            mutableMapOf()
        }
    }

    private fun saveIntMap(key: String, map: Map<String, Int>) {
        val json = gson.toJson(map)
        prefs.edit().putString(key, json).apply()
    }

    // Per-day water log
    fun getWaterForDateKey(dateKey: String): Int {
        val map = getIntMap("water_log")
        return map[dateKey] ?: 0
    }

    fun setWaterForDate(dateKey: String, value: Int) {
        val map = getIntMap("water_log")
        map[dateKey] = value
        saveIntMap("water_log", map)
    }

    // Per-day habit snapshot (completed and total counts)
    fun getHabitCompletedForDate(dateKey: String): Int {
        val map = getIntMap("habit_completed_log")
        return map[dateKey] ?: 0
    }

    fun setHabitCompletedForDate(dateKey: String, value: Int) {
        val map = getIntMap("habit_completed_log")
        map[dateKey] = value
        saveIntMap("habit_completed_log", map)
    }

    fun getHabitTotalForDate(dateKey: String): Int {
        val map = getIntMap("habit_total_log")
        return map[dateKey] ?: 0
    }

    fun setHabitTotalForDate(dateKey: String, value: Int) {
        val map = getIntMap("habit_total_log")
        map[dateKey] = value
        saveIntMap("habit_total_log", map)
    }

    // Convenience for today
    fun updateTodayHabitSnapshotFromCurrent() {
        val todayKey = dateKey(Calendar.getInstance())
        val habits = getHabits()
        val completed = habits.count { it.isCompleted }
        setHabitCompletedForDate(todayKey, completed)
        setHabitTotalForDate(todayKey, habits.size)
    }

    // Clear all data
    fun clearAllData() {
        prefs.edit().clear().apply()
    }
}
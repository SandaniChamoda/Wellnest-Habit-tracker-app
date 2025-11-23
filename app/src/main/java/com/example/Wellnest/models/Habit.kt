package com.example.Wellnest.models

data class Habit(
    val id: String,
    val name: String,
    val target: String,
    val icon: String,
    var isCompleted: Boolean = false,
    var currentProgress: Int = 0,
    var targetValue: Int = 1,
    val createdDate: Long = System.currentTimeMillis(),
    val timePeriod: String = "All Day" // "Morning", "Evening", "All Day"
)

data class MoodEntry(
    val id: String,
    val mood: String = "",
    val emoji: String = "",
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class WaterLog(
    val date: String,
    val glasses: Int,
    val goal: Int
)
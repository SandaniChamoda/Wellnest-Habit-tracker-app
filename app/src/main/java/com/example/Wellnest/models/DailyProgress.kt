package com.example.Wellnest.models

data class DailyProgress(
    val date: String,
    val habitsCompleted: Int,
    val habitsTotal: Int,
    val waterGlasses: Int,
    val moodEmoji: String
)

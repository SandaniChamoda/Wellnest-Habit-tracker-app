package com.example.Wellnest.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.Wellnest.MoodHistoryActivity
import com.example.Wellnest.R
import com.example.Wellnest.models.MoodEntry
import com.example.Wellnest.utils.PreferencesManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.util.*
import java.util.Calendar

class MoodFragment : Fragment() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var tvSelectedMood: TextView
    private lateinit var etMoodNote: TextInputEditText
    private lateinit var btnSaveMood: MaterialButton
    private lateinit var btnViewHistory: MaterialButton
    private lateinit var tvStreakCount: TextView
    private lateinit var tvTotalCount: TextView

    private var selectedMood = ""
    private var selectedEmoji = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager = PreferencesManager(requireContext())

        initViews(view)
        setupMoodSelectors(view)
        setupClickListeners()
        updateStats()
    }

    private fun initViews(view: View) {
        tvSelectedMood = view.findViewById(R.id.tv_selected_mood)
        etMoodNote = view.findViewById(R.id.et_mood_note)
        btnSaveMood = view.findViewById(R.id.btn_save_mood)
        btnViewHistory = view.findViewById(R.id.btn_view_history)
        tvStreakCount = view.findViewById(R.id.tv_streak_count)
        tvTotalCount = view.findViewById(R.id.tv_total_count)
    }

    private fun setupMoodSelectors(view: View) {
        val moodHappy = view.findViewById<LinearLayout>(R.id.mood_happy)
        val moodSad = view.findViewById<LinearLayout>(R.id.mood_sad)
        val moodCalm = view.findViewById<LinearLayout>(R.id.mood_calm)
        val moodAngry = view.findViewById<LinearLayout>(R.id.mood_angry)
        val moodNeutral = view.findViewById<LinearLayout>(R.id.mood_neutral)
        val moodExcited = view.findViewById<LinearLayout>(R.id.mood_excited)
        val moodAnxious = view.findViewById<LinearLayout>(R.id.mood_anxious)
        val moodTired = view.findViewById<LinearLayout>(R.id.mood_tired)
        val moodLoved = view.findViewById<LinearLayout>(R.id.mood_loved)
        val moodConfused = view.findViewById<LinearLayout>(R.id.mood_confused)


        moodHappy.setOnClickListener { selectMood("Happy", "😊") }
        moodSad.setOnClickListener { selectMood("Sad", "😢") }
        moodCalm.setOnClickListener { selectMood("Calm", "😌") }
        moodAngry.setOnClickListener { selectMood("Angry", "😠") }
        moodNeutral.setOnClickListener { selectMood("Neutral", "😐") }
        moodExcited.setOnClickListener { selectMood("Excited", "🤩") }
        moodAnxious.setOnClickListener { selectMood("Anxious", "😰") }
        moodTired.setOnClickListener { selectMood("Tired", "😴") }
        moodLoved.setOnClickListener { selectMood("Loved", "🥰") }
        moodConfused.setOnClickListener { selectMood("Confused", "😕") }
    }

    private fun selectMood(mood: String, emoji: String) {
        selectedMood = mood
        selectedEmoji = emoji
        tvSelectedMood.text = "Selected: $emoji $mood"
        tvSelectedMood.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.colorPrimary))
    }


    private fun setupClickListeners() {
        btnSaveMood.setOnClickListener {
            saveMood()
        }
   // intent
        btnViewHistory.setOnClickListener {
            val intent = Intent(requireContext(), MoodHistoryActivity::class.java)
            startActivity(intent)
        }
    }

    private fun saveMood() {
        if (selectedMood.isEmpty()) {
            Toast.makeText(context, "Please select a mood", Toast.LENGTH_SHORT).show()
            return
        }

        val note = etMoodNote.text.toString().trim()
        val moodEntry = MoodEntry(
            id = UUID.randomUUID().toString(),
            mood = selectedMood,
            emoji = selectedEmoji,
            note = note
        )

        // Append safely to avoid accidental overwrites
        val current = prefsManager.getMoodEntries()
        val updated = mutableListOf<MoodEntry>().apply {
            addAll(current)
            add(moodEntry)
        }
        prefsManager.saveMoodEntries(updated)

        // Clear inputs
        selectedMood = ""
        selectedEmoji = ""
        etMoodNote.text?.clear()
        tvSelectedMood.text = "No mood selected"
        tvSelectedMood.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.colorTextSecondary))

        Toast.makeText(context, "Mood saved!", Toast.LENGTH_SHORT).show()
        
        // Update stats after saving
        updateStats()
    }

    private fun updateStats() {
        val allMoods = prefsManager.getMoodEntries()
        
        // Total count
        tvTotalCount.text = allMoods.size.toString()
        
        // Calculate streak
        val streak = calculateStreak(allMoods)
        tvStreakCount.text = streak.toString()
    }

    private fun calculateStreak(moods: List<MoodEntry>): Int {
        if (moods.isEmpty()) return 0
        
        val sortedMoods = moods.sortedByDescending { it.timestamp }
        val calendar = Calendar.getInstance()
        
        // Check if there's an entry today
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis
        
        val hasToday = sortedMoods.any { it.timestamp >= todayStart }
        if (!hasToday) return 0
        
        var streak = 1
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        
        // Count consecutive days
        for (i in 1 until 365) {
            val dayStart = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_MONTH, -1)
            val dayEnd = calendar.timeInMillis
            
            val hasEntry = sortedMoods.any { it.timestamp in dayEnd..dayStart }
            if (hasEntry) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }

    override fun onResume() {
        super.onResume()
        updateStats()
    }

}
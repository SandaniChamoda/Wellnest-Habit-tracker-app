package com.example.Wellnest

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.Wellnest.adapters.MoodAdapter
import com.example.Wellnest.models.MoodEntry
import com.example.Wellnest.utils.PreferencesManager
import java.util.Calendar

class MoodHistoryActivity : AppCompatActivity() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var rvMoodHistory: RecyclerView
    private lateinit var emptyMoodState: LinearLayout
    private lateinit var historySection: LinearLayout
    private lateinit var moodAdapter: MoodAdapter
    private lateinit var tvTotalEntries: TextView
    private lateinit var tvWeekEntries: TextView
    private lateinit var tvCommonMood: TextView
    private val moodEntries = mutableListOf<MoodEntry>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_history)

        prefsManager = PreferencesManager(this)

        initViews()
        setupRecyclerView()
        loadMoodHistory()
    }

    private fun initViews() {
        rvMoodHistory = findViewById(R.id.rv_mood_history)
        emptyMoodState = findViewById(R.id.empty_mood_state)
        historySection = findViewById(R.id.history_section)
        tvTotalEntries = findViewById(R.id.tv_total_entries)
        tvWeekEntries = findViewById(R.id.tv_week_entries)
        tvCommonMood = findViewById(R.id.tv_common_mood)

        // Setup toolbar back button
        val btnBackToolbar = findViewById<ImageButton>(R.id.btn_back_toolbar)
        btnBackToolbar.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(
            moods = moodEntries,
            onDeleteClick = { moodEntry ->
                deleteMoodEntry(moodEntry)
            }
        )

        rvMoodHistory.apply {
            layoutManager = LinearLayoutManager(this@MoodHistoryActivity)
            adapter = moodAdapter
        }
    }

    private fun loadMoodHistory() {
        moodEntries.clear()
        val loaded = prefsManager.getMoodEntries().sortedByDescending { it.timestamp }
        moodEntries.addAll(loaded)
        moodAdapter.notifyDataSetChanged()
        updateUI()
        updateStatistics()
    }

    private fun updateUI() {
        if (moodEntries.isEmpty()) {
            emptyMoodState.visibility = View.VISIBLE
            historySection.visibility = View.GONE
        } else {
            emptyMoodState.visibility = View.GONE
            historySection.visibility = View.VISIBLE
        }
    }

    private fun updateStatistics() {
        // Total entries
        tvTotalEntries.text = moodEntries.size.toString()

        // This week entries
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val weekStartTime = calendar.timeInMillis

        val weekEntries = moodEntries.count { entry ->
            entry.timestamp >= weekStartTime
        }
        tvWeekEntries.text = weekEntries.toString()

        // Most common mood
        if (moodEntries.isNotEmpty()) {
            val moodCounts = moodEntries.groupingBy { it.emoji }.eachCount()
            val mostCommon = moodCounts.maxByOrNull { it.value }
            tvCommonMood.text = mostCommon?.key ?: "😊"
        } else {
            tvCommonMood.text = "-"
        }
    }

    private fun deleteMoodEntry(moodEntry: MoodEntry) {
        val allMoods = prefsManager.getMoodEntries()
        allMoods.removeAll { it.id == moodEntry.id }
        prefsManager.saveMoodEntries(allMoods)
        loadMoodHistory()
        Toast.makeText(this, "Mood entry deleted", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        loadMoodHistory()
    }
}

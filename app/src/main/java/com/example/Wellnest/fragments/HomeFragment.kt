package com.example.Wellnest.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.Wellnest.R
import com.example.Wellnest.adapters.HomeHabitAdapter
import com.example.Wellnest.utils.PreferencesManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class HomeFragment : Fragment() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var rvHabits: RecyclerView
    private lateinit var habitAdapter: HomeHabitAdapter
    private val dayViews = mutableListOf<TextView>()
    private var weekStartDate: Calendar? = null // unused now, but kept if future persistence is desired

    private lateinit var tvWelcome: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvHabitsCount: TextView
    private lateinit var tvWaterCount: TextView
    private lateinit var tvStreakCount: TextView
    private lateinit var tvLatestMoodEmoji: TextView
    private lateinit var tvLatestMoodTime: TextView
    private val moodDayViews = mutableListOf<TextView>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager = PreferencesManager(requireContext())

        initViews(view)
        setupWeekCalendar()
        loadData()
        setupClickListeners(view)
    }

    private fun initViews(view: View) {
        // Header
        tvWelcome = view.findViewById(R.id.tv_welcome)
        tvDate = view.findViewById(R.id.tv_date)
        
        // Stats
        tvHabitsCount = view.findViewById(R.id.tv_habits_count)
        tvWaterCount = view.findViewById(R.id.tv_water_count)
        tvStreakCount = view.findViewById(R.id.tv_streak_count)
        tvLatestMoodEmoji = view.findViewById(R.id.tv_latest_mood_emoji)
        tvLatestMoodTime = view.findViewById(R.id.tv_latest_mood_time)
        
        // Mood trend views
        moodDayViews.add(view.findViewById(R.id.tv_mood_day1))
        moodDayViews.add(view.findViewById(R.id.tv_mood_day2))
        moodDayViews.add(view.findViewById(R.id.tv_mood_day3))
        moodDayViews.add(view.findViewById(R.id.tv_mood_day4))
        moodDayViews.add(view.findViewById(R.id.tv_mood_day5))
        moodDayViews.add(view.findViewById(R.id.tv_mood_day6))
        moodDayViews.add(view.findViewById(R.id.tv_mood_day7))
        
        // RecyclerView
        rvHabits = view.findViewById(R.id.rv_habits)
        rvHabits.layoutManager = LinearLayoutManager(requireContext())

        // Collect day views
        dayViews.add(view.findViewById(R.id.day_1))
        dayViews.add(view.findViewById(R.id.day_2))
        dayViews.add(view.findViewById(R.id.day_3))
        dayViews.add(view.findViewById(R.id.day_4))
        dayViews.add(view.findViewById(R.id.day_5))
        dayViews.add(view.findViewById(R.id.day_6))
        dayViews.add(view.findViewById(R.id.day_7))
        
        // Set welcome message
        val userName = prefsManager.getUserName()
        tvWelcome.text = "Welcome back, $userName!"
        
        // Set date
        val dateFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
        tvDate.text = dateFormat.format(Calendar.getInstance().time)
    }

    private fun setupWeekCalendar() {
        val todayCal = Calendar.getInstance()
        val dayFormat = SimpleDateFormat("EEE\ndd", Locale.getDefault())

        // Always compute CURRENT week's start based on locale
        val weekStart = (todayCal.clone() as Calendar).apply {
            firstDayOfWeek = todayCal.firstDayOfWeek
            val diff = (7 + (get(Calendar.DAY_OF_WEEK) - firstDayOfWeek)) % 7
            add(Calendar.DAY_OF_MONTH, -diff)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val iter = weekStart.clone() as Calendar
        dayViews.forEach { textView ->
            textView.text = dayFormat.format(iter.time)

            // Highlight today using exact date match
            val isToday = iter.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                    iter.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
            if (isToday) {
                textView.setTextColor(resources.getColor(R.color.white, null))
                textView.setBackgroundResource(R.drawable.selected_day_background)
                textView.textSize = 14f
                textView.setPadding(8, 8, 8, 8)
            } else {
                textView.setTextColor(resources.getColor(R.color.darkTextSecondary, null))
                textView.background = null
                textView.textSize = 12f
                textView.setPadding(0, 0, 0, 0)
            }

            iter.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    private fun loadData() {
        val habits = prefsManager.getHabits()
        val completedHabits = habits.count { it.isCompleted }

        // Update stats
        tvHabitsCount.text = "$completedHabits/${habits.size}"

        val waterCount = prefsManager.getWaterCount()
        val waterGoal = prefsManager.getDailyWaterGoal()
        tvWaterCount.text = "$waterCount/$waterGoal"

        // Calculate streak
        val streak = calculateStreak(habits)
        tvStreakCount.text = streak.toString()

        // Latest mood
        val moods = prefsManager.getMoodEntries()
        if (moods.isNotEmpty()) {
            val latest = moods.maxByOrNull { it.timestamp }!!
            tvLatestMoodEmoji.text = if (latest.emoji.isNotBlank()) latest.emoji else "🙂"
            val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
            tvLatestMoodTime.text = timeFmt.format(java.util.Date(latest.timestamp))
        } else {
            tvLatestMoodEmoji.text = "🙂"
            tvLatestMoodTime.text = "No mood yet"
        }
        
        // Load weekly mood trend
        loadWeeklyMoodTrend(moods)

        // Load habits
        habitAdapter = HomeHabitAdapter(habits) { habit ->
            val progressFragment = HabitProgressFragment.newInstance(habit.id)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, progressFragment)
                .addToBackStack(null)
                .commit()
        }
        rvHabits.adapter = habitAdapter
        
        // Keep today's habit snapshot up to date for Progress/Widget
        prefsManager.updateTodayHabitSnapshotFromCurrent()
    }

    private fun calculateStreak(habits: List<com.example.Wellnest.models.Habit>): Int {
        if (habits.isEmpty()) return 0
        val oldest = habits.minByOrNull { it.createdDate } ?: return 0
        val days = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - oldest.createdDate).toInt()
        return if (days > 0) days else 1
    }

    private fun setupClickListeners(view: View) {
        // View Progress button
        view.findViewById<View>(R.id.btn_view_progress).setOnClickListener {
            Toast.makeText(requireContext(), "Opening Progress...", Toast.LENGTH_SHORT).show()
            try {
                navigateToFragment(ProgressFragment())
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Failed to open Progress: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
        
        // Latest mood card and Log button -> Mood screen
        view.findViewById<View>(R.id.card_latest_mood).setOnClickListener {
            navigateToFragment(MoodFragment())
        }
        view.findViewById<View>(R.id.btn_log_mood).setOnClickListener {
            navigateToFragment(MoodFragment())
        }

        // Quick Action cards
        view.findViewById<MaterialCardView>(R.id.card_log_mood).setOnClickListener {
            navigateToFragment(MoodFragment())
        }
        view.findViewById<MaterialCardView>(R.id.card_track_water).setOnClickListener {
            navigateToFragment(HydrationFragment())
        }
    }

    private fun navigateToFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()

        // Only update bottom nav for actual tab destinations
        val itemId: Int? = when (fragment) {
            is MoodFragment -> R.id.nav_mood
            is HydrationFragment -> R.id.nav_hydration
            else -> null // Keep current selection for non-tab screens like Progress/HabitProgress
        }
        if (itemId != null) updateBottomNavigation(itemId)
    }

    private fun updateBottomNavigation(itemId: Int) {
        activity?.findViewById<BottomNavigationView>(R.id.bottom_navigation)?.selectedItemId = itemId
    }
    
    private fun loadWeeklyMoodTrend(moods: List<com.example.Wellnest.models.MoodEntry>) {
        val cal = Calendar.getInstance()
        // Start from 6 days ago and move forward
        for (i in 0..6) {
            cal.timeInMillis = System.currentTimeMillis()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.add(Calendar.DAY_OF_YEAR, -(6 - i))
            val dayStart = cal.apply { 
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis
            val dayEnd = cal.apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis
            
            val dayMood = moods.filter { it.timestamp in dayStart..dayEnd }
                .maxByOrNull { it.timestamp }
            
            moodDayViews[i].text = dayMood?.emoji ?: "−"
            moodDayViews[i].alpha = if (dayMood != null) 1.0f else 0.3f
        }
    }

    override fun onResume() {
        super.onResume()
        setupWeekCalendar() // ensure we show the current week when returning
        loadData()
    }
}

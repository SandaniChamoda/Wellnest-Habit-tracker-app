package com.example.Wellnest.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.Wellnest.R
import com.example.Wellnest.adapters.DailyProgressAdapter
import com.example.Wellnest.models.DailyProgress
import com.example.Wellnest.utils.PreferencesManager
import com.example.Wellnest.views.WeeklyProgressChart
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.*

class ProgressFragment : Fragment() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var rvDailyProgress: RecyclerView
    private lateinit var tvSelectedDate: TextView
    private lateinit var tvDayHabits: TextView
    private lateinit var tvDayWater: TextView
    private lateinit var tvDayMood: TextView
    private lateinit var cardWeekView: MaterialCardView
    private lateinit var weeklyChart: WeeklyProgressChart
    private lateinit var habitsChart: com.example.Wellnest.views.HabitsProgressChart
    private lateinit var hydrationChart: com.example.Wellnest.views.HydrationProgressChart
    
    private val dayViews = mutableListOf<TextView>()
    private var selectedDate = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_progress, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager = PreferencesManager(requireContext())

        initViews(view)
        setupCalendar()
        loadProgressForDate(selectedDate)
    }

    private fun initViews(view: View) {
        // Back button
        view.findViewById<View>(R.id.btn_back)?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        tvSelectedDate = view.findViewById(R.id.tv_selected_date)
        tvDayHabits = view.findViewById(R.id.tv_day_habits)
        tvDayWater = view.findViewById(R.id.tv_day_water)
        tvDayMood = view.findViewById(R.id.tv_day_mood)
        rvDailyProgress = view.findViewById(R.id.rv_daily_progress)
        weeklyChart = view.findViewById(R.id.weekly_chart)
        habitsChart = view.findViewById(R.id.habits_chart)
        hydrationChart = view.findViewById(R.id.hydration_chart)
        
        rvDailyProgress.layoutManager = LinearLayoutManager(requireContext())

        // Collect week day views
        dayViews.add(view.findViewById(R.id.cal_day_1))
        dayViews.add(view.findViewById(R.id.cal_day_2))
        dayViews.add(view.findViewById(R.id.cal_day_3))
        dayViews.add(view.findViewById(R.id.cal_day_4))
        dayViews.add(view.findViewById(R.id.cal_day_5))
        dayViews.add(view.findViewById(R.id.cal_day_6))
        dayViews.add(view.findViewById(R.id.cal_day_7))

        // Previous/Next week buttons
        view.findViewById<View>(R.id.btn_prev_week).setOnClickListener {
            selectedDate.add(Calendar.WEEK_OF_YEAR, -1)
            setupCalendar()
            loadProgressForDate(selectedDate)
        }

        view.findViewById<View>(R.id.btn_next_week).setOnClickListener {
            selectedDate.add(Calendar.WEEK_OF_YEAR, 1)
            setupCalendar()
            loadProgressForDate(selectedDate)
        }
    }

    private fun setupCalendar() {
        val today = Calendar.getInstance()
        val dayFormat = SimpleDateFormat("EEE\ndd", Locale.getDefault())

        // Compute start of week (Monday) for the selected date
        val weekStart = (selectedDate.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            val currentDow = get(Calendar.DAY_OF_WEEK)
            val diffToMonday = when (currentDow) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                Calendar.SUNDAY -> 6
                else -> 0
            }
            add(Calendar.DAY_OF_MONTH, -diffToMonday)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val iter = weekStart.clone() as Calendar
        dayViews.forEach { textView ->
            textView.text = dayFormat.format(iter.time)

            // Highlight selected day
            if (isSameDay(iter, selectedDate)) {
                textView.setBackgroundResource(R.drawable.selected_day_background)
                textView.setTextColor(resources.getColor(R.color.white, null))
                textView.alpha = 1.0f
            } else if (isSameDay(iter, today)) {
                textView.setBackgroundResource(R.drawable.today_background)
                textView.setTextColor(resources.getColor(R.color.colorPrimary, null))
                textView.alpha = 1.0f
            } else {
                textView.background = null
                // Gray out future days
                if (iter.after(today)) {
                    textView.setTextColor(resources.getColor(R.color.darkTextSecondary, null))
                    textView.alpha = 0.4f
                } else {
                    textView.setTextColor(resources.getColor(R.color.darkTextSecondary, null))
                    textView.alpha = 1.0f
                }
            }

            val dayToSelect = iter.clone() as Calendar
            textView.setOnClickListener {
                // Do not allow selecting future days
                if (dayToSelect.after(today)) return@setOnClickListener
                selectedDate = dayToSelect
                setupCalendar()
                loadProgressForDate(selectedDate)
            }

            iter.add(Calendar.DAY_OF_MONTH, 1)
        }

        // Disable next-week button if next week's start is after today
        val nextWeekStart = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 7) }
        val canGoNextWeek = !nextWeekStart.after(today)
        val nextBtn = view?.findViewById<TextView>(R.id.btn_next_week)
        nextBtn?.isEnabled = canGoNextWeek
        nextBtn?.alpha = if (canGoNextWeek) 1.0f else 0.4f
    }

    private fun loadProgressForDate(date: Calendar) {
        val dateFormat = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault())
        tvSelectedDate.text = dateFormat.format(date.time)

        val dayStart = date.clone() as Calendar
        dayStart.set(Calendar.HOUR_OF_DAY, 0)
        dayStart.set(Calendar.MINUTE, 0)
        dayStart.set(Calendar.SECOND, 0)
        
        val dayEnd = date.clone() as Calendar
        dayEnd.set(Calendar.HOUR_OF_DAY, 23)
        dayEnd.set(Calendar.MINUTE, 59)
        dayEnd.set(Calendar.SECOND, 59)

        // Date key for per-day values
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateKey = keyFmt.format(date.time)

        // Ensure today's snapshot is up to date
        if (isSameDay(date, Calendar.getInstance())) {
            prefsManager.updateTodayHabitSnapshotFromCurrent()
        }

        // Habits per-day snapshot (recompute for today if missing)
        var completedHabits = prefsManager.getHabitCompletedForDate(dateKey)
        val totalHabits = prefsManager.getHabitTotalForDate(dateKey).let { if (it == 0) prefsManager.getHabits().size else it }
        if (isSameDay(date, Calendar.getInstance()) && completedHabits == 0) {
            completedHabits = prefsManager.getHabits().count { it.isCompleted }
            // persist for today so weekly view uses it immediately
            prefsManager.updateTodayHabitSnapshotFromCurrent()
        }
        tvDayHabits.text = "$completedHabits/$totalHabits completed"

        // Water per-day snapshot
        val waterCount = prefsManager.getWaterForDateKey(dateKey)
        val waterGoal = prefsManager.getDailyWaterGoal()
        tvDayWater.text = "$waterCount/$waterGoal glasses"

        // Get mood for the day
        val moods = prefsManager.getMoodEntries()
        val dayMood = moods.filter { 
            it.timestamp in dayStart.timeInMillis..dayEnd.timeInMillis 
        }.maxByOrNull { it.timestamp }
        
        tvDayMood.text = if (dayMood != null) {
            "${dayMood.emoji} ${dayMood.note.ifEmpty { "No note" }}"
        } else {
            "No mood logged"
        }

        // Load weekly summary
        loadWeeklySummary()
    }

    private fun loadWeeklySummary() {
        val summaryList = mutableListOf<DailyProgress>()
        val today = Calendar.getInstance()

        // Monday of the selected week's window
        val cal = (selectedDate.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            val currentDow = get(Calendar.DAY_OF_WEEK)
            val diffToMonday = when (currentDow) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                Calendar.SUNDAY -> 6
                else -> 0
            }
            add(Calendar.DAY_OF_MONTH, -diffToMonday)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Keep today's habit snapshot refreshed so charts render live
        prefsManager.updateTodayHabitSnapshotFromCurrent()

        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        for (i in 0..6) {
            val dayStart = cal.clone() as Calendar
            dayStart.set(Calendar.HOUR_OF_DAY, 0)
            dayStart.set(Calendar.MINUTE, 0)
            dayStart.set(Calendar.SECOND, 0)
            
            val dayEnd = cal.clone() as Calendar
            dayEnd.set(Calendar.HOUR_OF_DAY, 23)
            dayEnd.set(Calendar.MINUTE, 59)
            dayEnd.set(Calendar.SECOND, 59)

            val isFuture = cal.after(today)

            val dateKey = keyFmt.format(cal.time)
            val total = prefsManager.getHabitTotalForDate(dateKey).let { if (it == 0) prefsManager.getHabits().size else it }
            val completed = if (isFuture) 0 else if (isSameDay(cal, today)) {
                // recompute from current habits for today to be live
                prefsManager.getHabits().count { it.isCompleted }
            } else {
                prefsManager.getHabitCompletedForDate(dateKey)
            }

            val moods = prefsManager.getMoodEntries()
            val dayMood = if (!isFuture) moods.filter {
                it.timestamp in dayStart.timeInMillis..dayEnd.timeInMillis
            }.maxByOrNull { it.timestamp } else null

            val dateFormat = SimpleDateFormat("EEE, MMM dd", Locale.getDefault())
            
            summaryList.add(
                DailyProgress(
                    date = dateFormat.format(cal.time),
                    habitsCompleted = completed,
                    habitsTotal = total,
                    waterGlasses = if (isFuture) -1 else prefsManager.getWaterForDateKey(dateKey),
                    moodEmoji = dayMood?.emoji ?: if (isFuture) "•" else "—"
                )
            )

            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        rvDailyProgress.adapter = DailyProgressAdapter(summaryList)
        
        // Update chart with weekly percentages
        val percentages = summaryList.map { progress ->
            if (progress.habitsTotal > 0) {
                (progress.habitsCompleted * 100) / progress.habitsTotal
            } else 0
        }
        weeklyChart.setData(percentages)
        
        // Update habits chart with completed/total pairs
        val habitsData = summaryList.map { progress ->
            Pair(progress.habitsCompleted, progress.habitsTotal)
        }
        habitsChart.setData(habitsData)
        
        // Update hydration chart with glasses per day
        val hydrationData = summaryList.map { progress ->
            if (progress.waterGlasses < 0) 0 else progress.waterGlasses
        }
        hydrationChart.setData(hydrationData, prefsManager.getDailyWaterGoal())
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    override fun onResume() {
        super.onResume()
        loadProgressForDate(selectedDate)
    }
}

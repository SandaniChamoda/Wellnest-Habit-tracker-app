package com.example.Wellnest.fragments

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.Wellnest.R
import com.example.Wellnest.models.Habit
import com.example.Wellnest.utils.PreferencesManager
import java.util.concurrent.TimeUnit

class HabitProgressFragment : Fragment() {

    private lateinit var prefsManager: PreferencesManager
    private var habitId: String? = null
    private var habit: Habit? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        habitId = arguments?.getString(ARG_HABIT_ID)
    }

    private fun incrementProgress() {
        val h = habit ?: return
        if (h.targetValue > 0) {
            h.currentProgress = (h.currentProgress + 1).coerceAtMost(h.targetValue)
            h.isCompleted = h.currentProgress >= h.targetValue
        } else {
            // Boolean habit
            h.isCompleted = true
        }
        saveHabit(h)
        android.widget.Toast.makeText(requireContext(), "Added +1", android.widget.Toast.LENGTH_SHORT).show()
        prefsManager.updateTodayHabitSnapshotFromCurrent()
        notifyWidget()
        loadHabitData()
    }

    private fun markDone() {
        val h = habit ?: return
        if (h.targetValue > 0) {
            h.currentProgress = h.targetValue
        }
        h.isCompleted = true
        saveHabit(h)
        prefsManager.updateTodayHabitSnapshotFromCurrent()
        android.widget.Toast.makeText(requireContext(), "Marked as done", android.widget.Toast.LENGTH_SHORT).show()
        notifyWidget()
        loadHabitData()
    }

    private fun resetProgress() {
        val h = habit ?: return
        h.currentProgress = 0
        h.isCompleted = false
        saveHabit(h)
        prefsManager.updateTodayHabitSnapshotFromCurrent()
        android.widget.Toast.makeText(requireContext(), "Progress reset", android.widget.Toast.LENGTH_SHORT).show()
        notifyWidget()
        loadHabitData()
    }

    private fun saveHabit(updated: com.example.Wellnest.models.Habit) {
        val list = prefsManager.getHabits()
        val idx = list.indexOfFirst { it.id == updated.id }
        if (idx >= 0) {
            list[idx] = updated
            prefsManager.saveHabits(list)
        }
    }

    private fun notifyWidget() {
        // Send a broadcast to update the widget
        val intent = android.content.Intent(requireContext(), com.example.Wellnest.widgets.HabitSummaryWidget::class.java)
        intent.action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
        val ids = android.appwidget.AppWidgetManager.getInstance(requireContext())
            .getAppWidgetIds(android.content.ComponentName(requireContext(), com.example.Wellnest.widgets.HabitSummaryWidget::class.java))
        intent.putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        requireContext().sendBroadcast(intent)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habit_progress, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager = PreferencesManager(requireContext())
        
        // Find habit
        habit = prefsManager.getHabits().find { it.id == habitId }

        setupViews(view)
        loadHabitData()
    }

    private fun setupViews(view: View) {
        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Actions
        view.findViewById<View>(R.id.btn_increment).setOnClickListener {
            incrementProgress()
        }
        view.findViewById<View>(R.id.btn_mark_done).setOnClickListener {
            markDone()
        }
        view.findViewById<View>(R.id.btn_reset).setOnClickListener {
            resetProgress()
        }
    }

    private fun loadHabitData() {
        val view = view ?: return
        val currentHabit = habit ?: return

        // Set habit name and icon
        view.findViewById<TextView>(R.id.tv_habit_icon_large).text = currentHabit.icon
        view.findViewById<TextView>(R.id.tv_habit_name_large).text = currentHabit.name

        // Calculate progress
        val progress = if (currentHabit.targetValue > 0) {
            ((currentHabit.currentProgress.toFloat() / currentHabit.targetValue) * 100).toInt()
        } else {
            if (currentHabit.isCompleted) 100 else 0
        }

        // Animate progress
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_circular)
        val tvProgressPercentage = view.findViewById<TextView>(R.id.tv_progress_percentage)
        animateProgress(progressBar, tvProgressPercentage, progress)

        // Calculate streak
        val daysSinceCreation = TimeUnit.MILLISECONDS.toDays(
            System.currentTimeMillis() - currentHabit.createdDate
        ).toInt()
        val streakDays = if (daysSinceCreation > 0) daysSinceCreation else 1

        view.findViewById<TextView>(R.id.tv_streak_days).text = "$streakDays Days"

        // Set stats
        val habits = prefsManager.getHabits()
        val completedCount = habits.count { it.isCompleted }
        val totalCount = habits.size
        val skippedCount = totalCount - completedCount

        view.findViewById<TextView>(R.id.tv_stat1_value).text = completedCount.toString()
        view.findViewById<TextView>(R.id.tv_stat2_value).text = skippedCount.toString()
        view.findViewById<TextView>(R.id.tv_stat3_value).text = "0"

        // Productivity message
        val message = when {
            progress >= 80 -> "Excellent work! You're crushing your goals!"
            progress >= 60 -> "You can do it! Just make sure you complete all your habits, and mark them as done."
            progress >= 40 -> "Keep going! You're making progress!"
            else -> "Don't give up! Every step counts!"
        }
        view.findViewById<TextView>(R.id.tv_productivity_message).text = message

        // Comparison (mock data for now)
        val comparison = if (progress > 50) "+12% than previous day" else "-5% than previous day"
        val tvComparison = view.findViewById<TextView>(R.id.tv_comparison)
        tvComparison.text = comparison
        tvComparison.setTextColor(
            if (progress > 50) 
                resources.getColor(R.color.colorSuccess, null)
            else 
                resources.getColor(R.color.colorError, null)
        )
    }

    private fun animateProgress(progressBar: ProgressBar, textView: TextView, targetProgress: Int) {
        val currentProgress = progressBar.progress
        
        // Animate progress bar
        val progressAnimator = ObjectAnimator.ofInt(progressBar, "progress", currentProgress, targetProgress)
        progressAnimator.duration = 800
        progressAnimator.interpolator = DecelerateInterpolator()
        progressAnimator.start()
        
        // Animate percentage text
        val textAnimator = ValueAnimator.ofInt(currentProgress, targetProgress)
        textAnimator.duration = 800
        textAnimator.interpolator = DecelerateInterpolator()
        textAnimator.addUpdateListener { animation ->
            val animatedValue = animation.animatedValue as Int
            textView.text = "$animatedValue%"
            
            // Change color based on progress
            val color = when {
                animatedValue >= 80 -> resources.getColor(R.color.colorSuccess, null)
                animatedValue >= 50 -> resources.getColor(R.color.colorPrimary, null)
                else -> resources.getColor(R.color.colorWarning, null)
            }
            textView.setTextColor(color)
            
            // Celebration animation when reaching 100%
            if (animatedValue == 100 && currentProgress < 100) {
                celebrateCompletion(textView)
            }
        }
        textAnimator.start()
    }
    
    private fun celebrateCompletion(view: View) {
        // Scale up and down animation
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.2f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.2f, 1f)
        scaleX.duration = 400
        scaleY.duration = 400
        scaleX.start()
        scaleY.start()
    }

    companion object {
        private const val ARG_HABIT_ID = "habit_id"

        fun newInstance(habitId: String): HabitProgressFragment {
            val fragment = HabitProgressFragment()
            val args = Bundle()
            args.putString(ARG_HABIT_ID, habitId)
            fragment.arguments = args
            return fragment
        }
    }
}

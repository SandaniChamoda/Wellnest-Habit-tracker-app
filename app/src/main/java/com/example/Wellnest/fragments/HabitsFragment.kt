package com.example.Wellnest.fragments

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.Wellnest.R
import com.example.Wellnest.adapters.HabitAdapter
import com.example.Wellnest.models.Habit
import com.example.Wellnest.utils.NotificationHelper
import com.example.Wellnest.utils.PreferencesManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class HabitsFragment : Fragment() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var rvHabits: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var fabAddHabit: FloatingActionButton
    private lateinit var habitAdapter: HabitAdapter
    private val habits = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager = PreferencesManager(requireContext())

        rvHabits = view.findViewById(R.id.rv_habits)
        emptyState = view.findViewById(R.id.empty_habits_state)
        fabAddHabit = view.findViewById(R.id.fab_add_habit)

        setupRecyclerView()
        loadHabits()

        // Ensure FAB is on top and clickable
        fabAddHabit.bringToFront()
        fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun setupRecyclerView() {
        habitAdapter = HabitAdapter(
            habits = habits,
            onToggleComplete = { habit ->
                // Persist completion toggle and update snapshot + widget
                updateHabit(habit)
                prefsManager.updateTodayHabitSnapshotFromCurrent()
                notifyWidget()
            },
            onEditClick = { habit ->
                showEditHabitDialog(habit)
            },
            onDeleteClick = { habit ->
                deleteHabit(habit)
            }
        )
        rvHabits.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitAdapter
        }
    }

    private fun loadHabits() {
        habits.clear()
        habits.addAll(prefsManager.getHabits())
        if (this::habitAdapter.isInitialized) {
            habitAdapter.notifyDataSetChanged()
        }
        updateUI()
    }

    private fun updateUI() {
        if (!this::rvHabits.isInitialized || !this::emptyState.isInitialized) return
        if (habits.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            rvHabits.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            rvHabits.visibility = View.VISIBLE
        }
    }

    fun showAddHabitDialog() {
        try {
            val dialogView =
                LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
            val etHabitName = dialogView.findViewById<TextInputEditText>(R.id.et_habit_name)
            val etHabitTarget = dialogView.findViewById<TextInputEditText>(R.id.et_habit_target)
            val tvSelectedIcon = dialogView.findViewById<TextView>(R.id.tv_selected_icon)
            val switchReminder = dialogView.findViewById<SwitchMaterial>(R.id.switch_reminder)
            val timePickerLayout = dialogView.findViewById<LinearLayout>(R.id.time_picker_layout)
            val btnSelectTime = dialogView.findViewById<MaterialButton>(R.id.btn_select_time)

            var selectedIcon = "💪"
            var reminderHour = 9
            var reminderMinute = 0
            var isReminderEnabled = false

            // Emoji picker
            val emojis = listOf(
                "💪",
                "🏃",
                "📚",
                "💧",
                "🧘",
                "🎯",
                "🍎",
                "😴",
                "🎵",
                "✍️",
                "🚴",
                "🌱",
                "☕",
                "🎨",
                "🏋️",
                "🎮",
                "🧠",
                "❤️"
            )
            for (i in emojis.indices) {
                val emojiId =
                    resources.getIdentifier("emoji_${i + 1}", "id", requireContext().packageName)
                dialogView.findViewById<TextView>(emojiId)?.setOnClickListener {
                    selectedIcon = emojis[i]
                    tvSelectedIcon.text = selectedIcon
                }
            }

            // Toggle time picker visibility
            switchReminder.setOnCheckedChangeListener { _, isChecked ->
                isReminderEnabled = isChecked
                timePickerLayout.visibility = if (isChecked) View.VISIBLE else View.GONE
            }

            // Show time picker dialog
            btnSelectTime.setOnClickListener {
                TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        reminderHour = hourOfDay
                        reminderMinute = minute

                        val calendar = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, hourOfDay)
                            set(Calendar.MINUTE, minute)
                        }
                        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        btnSelectTime.text = timeFormat.format(calendar.time)
                    },
                    reminderHour,
                    reminderMinute,
                    false
                ).show()
            }

            AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create()
                .apply {
                    dialogView.findViewById<MaterialButton>(R.id.btn_save).setOnClickListener {
                        val name = etHabitName.text.toString().trim()
                        val target = etHabitTarget.text.toString().trim()

                        if (name.isEmpty()) {
                            Toast.makeText(context, "Please enter habit name", Toast.LENGTH_SHORT)
                                .show()
                            return@setOnClickListener
                        }

                        val habit = Habit(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            target = target.ifEmpty { "Daily" },
                            icon = selectedIcon,
                            timePeriod = "All Day" // Default to All Day
                        )

                        val allHabits = prefsManager.getHabits()
                        allHabits.add(habit)
                        prefsManager.saveHabits(allHabits)
                        prefsManager.updateTodayHabitSnapshotFromCurrent()
                        notifyWidget()

                        // Schedule notification if reminder is enabled
                        if (isReminderEnabled) {
                            NotificationHelper.scheduleHabitReminder(
                                requireContext(),
                                habit.id,
                                habit.name,
                                reminderHour,
                                reminderMinute
                            )
                            Toast.makeText(
                                context,
                                "Habit added with reminder!",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(context, "Habit added!", Toast.LENGTH_SHORT).show()
                        }

                        loadHabits()
                        dismiss()
                    }

                    dialogView.findViewById<MaterialButton>(R.id.btn_cancel).setOnClickListener {
                        dismiss()
                    }

                    show()
                }
        } catch (e: Exception) {
            Toast.makeText(context, "Error opening dialog: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun showEditHabitDialog(existing: Habit) {
        val dialogView =
            LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<TextInputEditText>(R.id.et_habit_name)
        val etHabitTarget = dialogView.findViewById<TextInputEditText>(R.id.et_habit_target)
        val tvSelectedIcon = dialogView.findViewById<TextView>(R.id.tv_selected_icon)
        val switchReminder = dialogView.findViewById<SwitchMaterial>(R.id.switch_reminder)
        val timePickerLayout = dialogView.findViewById<LinearLayout>(R.id.time_picker_layout)
        val btnSelectTime = dialogView.findViewById<MaterialButton>(R.id.btn_select_time)

        // Prefill
        etHabitName.setText(existing.name)
        etHabitTarget.setText(existing.target)
        tvSelectedIcon.text = existing.icon

        var selectedIcon = existing.icon
        var reminderHour = 9
        var reminderMinute = 0
        var isReminderEnabled = false

        // Emoji picker
        val emojis = listOf(
            "💪",
            "🏃",
            "📚",
            "💧",
            "🧘",
            "🎯",
            "🍎",
            "😴",
            "🎵",
            "✍️",
            "🚴",
            "🌱",
            "☕",
            "🎨",
            "🏋️",
            "🎮",
            "🧠",
            "❤️"
        )
        for (i in emojis.indices) {
            val emojiId =
                resources.getIdentifier("emoji_${i + 1}", "id", requireContext().packageName)
            dialogView.findViewById<TextView>(emojiId)?.setOnClickListener {
                selectedIcon = emojis[i]
                tvSelectedIcon.text = selectedIcon
            }
        }

        // Reminder controls (optional for edit)
        switchReminder.setOnCheckedChangeListener { _, checked ->
            isReminderEnabled = checked
            timePickerLayout.visibility = if (checked) View.VISIBLE else View.GONE
        }
        btnSelectTime.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, h, m ->
                    reminderHour = h
                    reminderMinute = m
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, h)
                        set(Calendar.MINUTE, m)
                    }
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    btnSelectTime.text = timeFormat.format(cal.time)
                },
                reminderHour,
                reminderMinute,
                false
            ).show()
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
            .apply {
                dialogView.findViewById<MaterialButton>(R.id.btn_save).setOnClickListener {
                    val name = etHabitName.text?.toString()?.trim().orEmpty()
                    val target = etHabitTarget.text?.toString()?.trim().orEmpty()
                    if (name.isEmpty()) {
                        Toast.makeText(context, "Please enter habit name", Toast.LENGTH_SHORT)
                            .show()
                        return@setOnClickListener
                    }

                    // Build updated Habit preserving progress fields
                    val updated = Habit(
                        id = existing.id,
                        name = name,
                        target = target.ifEmpty { existing.target },
                        icon = selectedIcon,
                        isCompleted = existing.isCompleted,
                        currentProgress = existing.currentProgress,
                        targetValue = existing.targetValue,
                        createdDate = existing.createdDate,
                        timePeriod = existing.timePeriod
                    )

                    val all = prefsManager.getHabits()
                    val index = all.indexOfFirst { it.id == existing.id }
                    if (index != -1) {
                        all[index] = updated
                        prefsManager.saveHabits(all)
                        prefsManager.updateTodayHabitSnapshotFromCurrent()
                        notifyWidget()
                        Toast.makeText(context, "Habit updated", Toast.LENGTH_SHORT).show()
                    }

                    // Handle reminder action on edit if opted
                    if (isReminderEnabled) {
                        NotificationHelper.scheduleHabitReminder(
                            requireContext(),
                            updated.id,
                            updated.name,
                            reminderHour,
                            reminderMinute
                        )
                    } else {
                        // If user turned it off (no state tracking, safe to cancel)
                        NotificationHelper.cancelHabitReminder(requireContext(), updated.id)
                    }

                    loadHabits()
                    dismiss()
                }
                dialogView.findViewById<MaterialButton>(R.id.btn_cancel)
                    .setOnClickListener { dismiss() }
                show()
            }
    }

    private fun updateHabit(habit: Habit) {
        val allHabits = prefsManager.getHabits()
        val index = allHabits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            allHabits[index] = habit
            prefsManager.saveHabits(allHabits)
        }
    }

    private fun deleteHabit(habit: Habit) {
        val allHabits = prefsManager.getHabits()
        allHabits.removeAll { it.id == habit.id }
        prefsManager.saveHabits(allHabits)
        prefsManager.updateTodayHabitSnapshotFromCurrent()
        notifyWidget()
        // Cancel any scheduled reminder for this habit
        NotificationHelper.cancelHabitReminder(requireContext(), habit.id)
        loadHabits()
        Toast.makeText(context, "Habit deleted", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        loadHabits()
    }

    private fun notifyWidget() {
        val intent = android.content.Intent(
            requireContext(),
            com.example.Wellnest.widgets.HabitSummaryWidget::class.java
        )
        intent.action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
        val ids = android.appwidget.AppWidgetManager.getInstance(requireContext())
            .getAppWidgetIds(
                android.content.ComponentName(
                    requireContext(),
                    com.example.Wellnest.widgets.HabitSummaryWidget::class.java
                )
            )
        intent.putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        requireContext().sendBroadcast(intent)
    }
}
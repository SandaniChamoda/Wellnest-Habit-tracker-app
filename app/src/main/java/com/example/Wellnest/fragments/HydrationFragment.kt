package com.example.Wellnest.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.Wellnest.R
import com.example.Wellnest.utils.PreferencesManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*
import android.app.TimePickerDialog
import com.example.Wellnest.utils.NotificationHelper
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.HapticFeedbackConstants
import kotlin.math.sqrt

class HydrationFragment : Fragment() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var tvWaterCountLarge: TextView
    private lateinit var tvWaterPercentage: TextView
    private lateinit var tvWaterStatus: TextView
    private lateinit var progressWater: ProgressBar
    private lateinit var btnAddWater: MaterialButton
    private lateinit var btnRemoveWater: MaterialButton
    private lateinit var btnSaveGoal: MaterialButton
    private lateinit var etWaterGoal: TextInputEditText
    private lateinit var switchEnable: com.google.android.material.switchmaterial.SwitchMaterial
    private lateinit var etInterval: TextInputEditText
    private lateinit var btnSetInterval: MaterialButton

    // Shake detection
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var shakeListener: SensorEventListener? = null
    private var lastShakeTs: Long = 0L
    private var shakeWindowStart: Long = 0L
    private var shakeCount: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager = PreferencesManager(requireContext())

        initViews(view)
        checkAndResetDaily()
        updateWaterDisplay()
        setupClickListeners()

        // Initialize sensors (only once)
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        initShakeDetection()
    }

    private fun initViews(view: View) {
        tvWaterCountLarge = view.findViewById(R.id.tv_water_count_large)
        tvWaterPercentage = view.findViewById(R.id.tv_water_percentage)
        tvWaterStatus = view.findViewById(R.id.tv_water_status)
        progressWater = view.findViewById(R.id.progress_water)
        btnAddWater = view.findViewById(R.id.btn_add_water)
        btnRemoveWater = view.findViewById(R.id.btn_remove_water)
        btnSaveGoal = view.findViewById(R.id.btn_save_goal)
        etWaterGoal = view.findViewById(R.id.et_water_goal)
        switchEnable = view.findViewById(R.id.switch_hydration_enable)
        etInterval = view.findViewById(R.id.et_hydration_interval)
        btnSetInterval = view.findViewById(R.id.btn_set_hydration_interval)

        // Set current goal
        etWaterGoal.setText(prefsManager.getDailyWaterGoal().toString())

        // Preload saved interval
        etInterval.setText(prefsManager.getHydrationIntervalMinutes().toString())

        // Init enable switch state
        switchEnable.isChecked = prefsManager.isHydrationReminderEnabled()
    }

    private fun checkAndResetDaily() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastReset = prefsManager.getLastWaterResetDate()

        if (lastReset != today) {
            prefsManager.setWaterCount(0)
            prefsManager.setLastWaterResetDate(today)
        }

        // Moved listeners out of this block
    }

    private fun updateWaterDisplay() {
        val count = prefsManager.getWaterCount()
        val goal = prefsManager.getDailyWaterGoal()

        tvWaterCountLarge.text = "$count / $goal"
        progressWater.max = goal
        progressWater.progress = count

        val percentage = if (goal > 0) (count * 100) / goal else 0
        tvWaterPercentage.text = "$percentage% of daily goal"

        // Update status message
        tvWaterStatus.text = when {
            percentage >= 100 -> "🎉 Goal achieved! Great job!"
            percentage >= 75 -> "💪 Almost there! Keep going!"
            percentage >= 50 -> "👍 Halfway done!"
            percentage >= 25 -> "💧 Good start!"
            else -> "Let's start hydrating!"
        }
    }

    private fun setupClickListeners() {
        btnAddWater.setOnClickListener {
            val currentCount = prefsManager.getWaterCount()
            prefsManager.setWaterCount(currentCount + 1)
            updateWaterDisplay()
            Toast.makeText(context, "Glass added! 💧", Toast.LENGTH_SHORT).show()
        }

        btnRemoveWater.setOnClickListener {
            val currentCount = prefsManager.getWaterCount()
            if (currentCount > 0) {
                prefsManager.setWaterCount(currentCount - 1)
                updateWaterDisplay()
                Toast.makeText(context, "Glass removed", Toast.LENGTH_SHORT).show()
            }
        }

        btnSaveGoal.setOnClickListener {
            val goalText = etWaterGoal.text.toString()
            val goal = goalText.toIntOrNull()

            if (goal != null && goal > 0) {
                prefsManager.setDailyWaterGoal(goal)
                updateWaterDisplay()
                Toast.makeText(context, "Goal updated!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Please enter a valid number", Toast.LENGTH_SHORT).show()
            }
        }

        // Enable/disable switch
        switchEnable.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.setHydrationReminderEnabled(isChecked)
            if (isChecked) {
                NotificationHelper.scheduleHydrationReminder(requireContext())
                Toast.makeText(requireContext(), "Hydration reminders enabled", Toast.LENGTH_SHORT)
                    .show()
            } else {
                NotificationHelper.cancelHydrationReminder(requireContext())
                Toast.makeText(requireContext(), "Hydration reminders disabled", Toast.LENGTH_SHORT)
                    .show()
            }
        }

        // Set interval
        btnSetInterval.setOnClickListener {
            val minutes = etInterval.text?.toString()?.toIntOrNull()
            if (minutes == null || minutes <= 0) {
                Toast.makeText(requireContext(), "Enter valid minutes (>0)", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            prefsManager.setHydrationIntervalMinutes(minutes)
            if (switchEnable.isChecked) {
                NotificationHelper.scheduleHydrationReminder(requireContext())
            }
            Toast.makeText(
                requireContext(),
                "Interval set to ${minutes} minutes",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun initShakeDetection() {
        if (accelerometer == null) return
        // Thresholds tuned for double-shake while holding the phone
        val shakeForceThreshold = 2.2f // g-units
        val minShakeGapMs = 200L
        val windowMs = 1500L // time to complete double-shake

        shakeListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]

                val gX = ax / SensorManager.GRAVITY_EARTH
                val gY = ay / SensorManager.GRAVITY_EARTH
                val gZ = az / SensorManager.GRAVITY_EARTH
                val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

                val now = System.currentTimeMillis()
                if (gForce > shakeForceThreshold) {
                    if (now - lastShakeTs < minShakeGapMs) return
                    lastShakeTs = now

                    // Start/reset window
                    if (now - shakeWindowStart > windowMs) {
                        shakeWindowStart = now
                        shakeCount = 0
                    }
                    shakeCount += 1

                    if (shakeCount >= 2) {
                        // Double-shake detected -> add a glass
                        val current = prefsManager.getWaterCount()
                        prefsManager.setWaterCount(current + 1)
                        updateWaterDisplay()
                        try {
                            view?.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        } catch (_: Exception) {
                        }
                        Toast.makeText(
                            requireContext(),
                            "Shake detected: +1 glass ",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Reset for next detection
                        shakeWindowStart = now
                        shakeCount = 0
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { /* no-op */
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateWaterDisplay()
        // Register accelerometer listener only while visible
        accelerometer?.let { acc ->
            shakeListener?.let { listener ->
                sensorManager.registerListener(listener, acc, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // Unregister to save battery
        shakeListener?.let { sensorManager.unregisterListener(it) }
    }
}
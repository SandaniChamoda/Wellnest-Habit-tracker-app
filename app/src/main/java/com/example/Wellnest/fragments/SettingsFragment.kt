package com.example.Wellnest.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AppCompatDelegate
import com.example.Wellnest.R
import com.example.Wellnest.utils.NotificationHelper
import com.example.Wellnest.utils.PreferencesManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText

class SettingsFragment : Fragment() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var etUserName: TextInputEditText
    private lateinit var btnSaveName: MaterialButton
    private lateinit var switchNotifications: SwitchMaterial
    private lateinit var switchDarkMode: SwitchMaterial
    private lateinit var btnExportData: MaterialButton
    private lateinit var btnClearData: MaterialButton
    private lateinit var btnTestNotification: MaterialButton
    private lateinit var btnLogout: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefsManager = PreferencesManager(requireContext())

        initViews(view)
        loadSettings()
        setupClickListeners()
    }

    private fun initViews(view: View) {
        etUserName = view.findViewById(R.id.et_user_name)
        btnSaveName = view.findViewById(R.id.btn_save_name)
        switchNotifications = view.findViewById(R.id.switch_notifications)
        switchDarkMode = view.findViewById(R.id.switch_dark_mode)
        btnExportData = view.findViewById(R.id.btn_export_data)
        btnClearData = view.findViewById(R.id.btn_clear_data)
        btnTestNotification = view.findViewById(R.id.btn_test_notification)
        btnLogout = view.findViewById(R.id.btn_logout)
    }

    private fun loadSettings() {
        etUserName.setText(prefsManager.getUserName())
        switchNotifications.isChecked = prefsManager.isReminderEnabled()
        switchDarkMode.isChecked = prefsManager.isDarkModeEnabled()
    }

    private fun setupClickListeners() {
        btnSaveName.setOnClickListener {
            val name = etUserName.text.toString().trim()
            if (name.isNotEmpty()) {
                prefsManager.setUserName(name)
                Toast.makeText(context, "Name saved!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Please enter a name", Toast.LENGTH_SHORT).show()
            }
        }

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.setReminderEnabled(isChecked)
            Toast.makeText(
                context,
                if (isChecked) "Notifications enabled" else "Notifications disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefsManager.setDarkMode(isChecked)
            // Apply theme immediately
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
            // Recreate activity to reflect theme change
            activity?.recreate()
            Toast.makeText(
                context,
                if (isChecked) "Dark mode enabled" else "Light mode enabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnExportData.setOnClickListener {
            exportData()
        }

        btnClearData.setOnClickListener {
            showClearDataConfirmation()
        }

        btnTestNotification.setOnClickListener {
            // Show immediate test notification
            NotificationHelper.sendTestNotification(requireContext(), "Daily Meditation")
            Toast.makeText(context, "Test notification sent! Check your notification panel.", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(context)
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Log Out") { _, _ ->
                prefsManager.setUserLoggedIn(false)
                Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
                

                //use intent
                // Navigate to SignInActivity
                val intent = Intent(requireContext(), com.example.Wellnest.SignInActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Cancel", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    private fun exportData() {
        val habits = prefsManager.getHabits()
        val moods = prefsManager.getMoodEntries()
        val waterCount = prefsManager.getWaterCount()

        val exportText = buildString {
            appendLine("=== WellnessHub Data Export ===\n")
            appendLine("USER: ${prefsManager.getUserName()}\n")

            appendLine("HABITS (${habits.size}):")
            habits.forEach {
                appendLine("- ${it.icon} ${it.name}: ${it.target}")
            }

            appendLine("\nMOOD ENTRIES (${moods.size}):")
            moods.takeLast(10).forEach {
                appendLine("- ${it.emoji} ${it.mood}: ${it.note}")
            }

            appendLine("\nHYDRATION:")
            appendLine("- Today: $waterCount/${prefsManager.getDailyWaterGoal()} glasses")
        }
        //use implicite intent
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, exportText)
            type = "text/plain"
        }

        startActivity(Intent.createChooser(shareIntent, "Export Data"))
    }

    private fun showClearDataConfirmation() {
        AlertDialog.Builder(context)
            .setTitle("Clear All Data")
            .setMessage("Are you sure? This will delete all your habits, mood entries, and settings. This action cannot be undone.")
            .setPositiveButton("Clear") { _, _ ->
                prefsManager.clearAllData()
                Toast.makeText(context, "All data cleared", Toast.LENGTH_SHORT).show()
                loadSettings()
            }
            .setNegativeButton("Cancel", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }
}
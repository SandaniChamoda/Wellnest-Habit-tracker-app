package com.example.Wellnest

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.Wellnest.utils.PreferencesManager

class SplashActivity : AppCompatActivity() {

    private val SPLASH_DELAY = 2500L // 2.5 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Apply saved theme at the very start to avoid flash of wrong theme
        val prefs = PreferencesManager(this)
        AppCompatDelegate.setDefaultNightMode(
            if (prefs.isDarkModeEnabled()) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
        setContentView(R.layout.activity_splash)

        // Navigate after delay
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToNextScreen()
        }, SPLASH_DELAY)
    }

    private fun navigateToNextScreen() {
        val prefsManager = PreferencesManager(this)
        // Always clear any stale logged-in state on app launch
        prefsManager.setUserLoggedIn(false)

        // Require sign-in after onboarding on every app launch
        val hasCompletedOnboarding = prefsManager.hasCompletedOnboarding()
        val intent = if (!hasCompletedOnboarding) {
            Intent(this, OnboardingActivity::class.java)
        } else {
            Intent(this, SignInActivity::class.java)
        }
        
        startActivity(intent)
        finish()
    }
}

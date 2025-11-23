package com.example.Wellnest

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.Wellnest.adapters.OnboardingAdapter

class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        viewPager = findViewById(R.id.viewpager_onboarding)
        viewPager.adapter = OnboardingAdapter(this, viewPager)
    }

    fun navigateToSignIn() {
        // Mark onboarding as completed
        val prefsManager = com.example.Wellnest.utils.PreferencesManager(this)
        prefsManager.setOnboardingCompleted(true)
        
        startActivity(Intent(this, SignInActivity::class.java))
        finish()
    }
}

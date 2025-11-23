package com.example.Wellnest

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.Wellnest.utils.PreferencesManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class SignInActivity : AppCompatActivity() {

    private lateinit var prefsManager: PreferencesManager
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnSignIn: MaterialButton
    private lateinit var btnGoogle: MaterialButton
    private lateinit var btnSkip: MaterialButton
    private lateinit var tvSignUp: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signin)

        prefsManager = PreferencesManager(this)

        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        btnSignIn = findViewById(R.id.btn_signin)
        btnGoogle = findViewById(R.id.btn_google)
        btnSkip = findViewById(R.id.btn_skip)
        tvSignUp = findViewById(R.id.tv_signup)

        btnSignIn.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simple validation (in real app, use Firebase Auth or backend)
            if (email.isNotEmpty() && password.length >= 6) {
                prefsManager.setUserName(email.substringBefore("@"))
                navigateToMain()
            } else {
                Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show()
            }
        }

        btnGoogle.setOnClickListener {
            Toast.makeText(this, "Google Sign-In coming soon!", Toast.LENGTH_SHORT).show()
        }

        btnSkip.setOnClickListener {
            navigateToMain()
        }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }

    private fun navigateToMain() {
        // Mark session as logged in (Splash resets this on fresh app launch)
        prefsManager.setUserLoggedIn(true)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

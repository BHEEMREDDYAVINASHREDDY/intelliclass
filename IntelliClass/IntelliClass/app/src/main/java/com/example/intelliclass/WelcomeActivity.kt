package com.example.intelliclass

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.intelliclass.databinding.ActivityWelcomeBinding

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGetStarted.setOnClickListener {
            // 🟢 Save flag: user has completed onboarding
            val prefs = getSharedPreferences("IntelliClassPrefs", MODE_PRIVATE)
            prefs.edit().putBoolean("onboardingCompleted", true).apply()

            // Go to role selection next
            startActivity(Intent(this, RoleSelectionActivity::class.java))
            finish()
        }
    }
}

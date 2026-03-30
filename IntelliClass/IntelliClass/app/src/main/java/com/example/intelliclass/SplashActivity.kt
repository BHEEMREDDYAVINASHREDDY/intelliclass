package com.example.intelliclass

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // 🔹 Toggle this to TRUE when you want to demo the app from start
    // 🔹 Set it to FALSE for real production behavior
    private val isDemoMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (isDemoMode) {
            // 🧹 Reset everything for demo
            resetAppStateForDemo()
        }

        // Add a short splash delay for a smooth launch
        Handler(Looper.getMainLooper()).postDelayed({
            checkUserStatus()
        }, 2000)
    }

    private fun resetAppStateForDemo() {
        // 🔸 Sign out any logged-in user
        auth.signOut()

        // 🔸 Clear SharedPreferences (removes onboardingCompleted flag)
        val prefs = getSharedPreferences("IntelliClassPrefs", MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    private fun checkUserStatus() {
        val prefs = getSharedPreferences("IntelliClassPrefs", MODE_PRIVATE)
        val onboardingDone = prefs.getBoolean("onboardingCompleted", false)
        val currentUser = auth.currentUser

        when {
            // 🟢 Case 1: User is logged in → Go to correct dashboard
            currentUser != null -> {
                db.collection("users").document(currentUser.uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        when (doc.getString("role")) {
                            "student" -> startActivity(Intent(this, StudentDashboardActivity::class.java))
                            "teacher" -> startActivity(Intent(this, TeacherDashboardActivity::class.java))
                            else -> startActivity(Intent(this, LoginActivity::class.java))
                        }
                        finish()
                    }
                    .addOnFailureListener {
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
            }

            // 🟢 Case 2: First-time user → Show Welcome screen
            !onboardingDone -> {
                startActivity(Intent(this, WelcomeActivity::class.java))
                finish()
            }

            // 🟢 Case 3: Onboarding done but not logged in → Go to Login screen
            else -> {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }
}

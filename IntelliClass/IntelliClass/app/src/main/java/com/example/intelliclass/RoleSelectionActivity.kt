package com.example.intelliclass

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.intelliclass.databinding.ActivityRoleSelectionBinding

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRoleSelectionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoleSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Fade-in animations for both cards
        binding.teacherCard.alpha = 0f
        binding.studentCard.alpha = 0f
        binding.teacherCard.animate().alpha(1f).setDuration(800).start()
        binding.studentCard.animate().alpha(1f).setDuration(800).setStartDelay(300).start()

        // Click listeners
        binding.teacherCard.setOnClickListener {
            navigateWithRole("teacher")
        }

        binding.studentCard.setOnClickListener {
            navigateWithRole("student")
        }
    }

    private fun navigateWithRole(role: String) {
        val intent = Intent(this, LoginActivity::class.java)
        intent.putExtra("ROLE", role) // ✅ Consistent key
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}

package com.example.intelliclass

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.intelliclass.databinding.ActivityTeacherDashboardBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*
import kotlin.jvm.java

class TeacherDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTeacherDashboardBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeacherDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // 🔹 Load teacher details from Firestore
        loadTeacherData()

        // 🔹 Navigation actions
        binding.cardMarkAttendance.setOnClickListener {
            startActivity(Intent(this, QRAttendanceActivity::class.java))
        }

        binding.cardAnnouncements.setOnClickListener {
            startActivity(Intent(this, AnnouncementsActivity::class.java))
        }
        binding.cardResults.setOnClickListener {
            startActivity(Intent(this, TeacherAddResultActivity::class.java))
        }

        binding.cardQuizzes.setOnClickListener {
            startActivity(Intent(this, QuizActivity::class.java))
        }
        binding.cardAddExam.setOnClickListener {
            startActivity(Intent(this, TeacherAddExamActivity::class.java))
        }


        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.btnAI.setOnClickListener {
            startActivity(Intent(this, ChatBotActivity::class.java))
        }

        binding.btnHome.setOnClickListener {
            Toast.makeText(this, "You're already on Home 🏠", Toast.LENGTH_SHORT).show()
        }

        // 🔹 Profile icon action
        binding.ivProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    // 🔹 Fetch teacher details from Firestore
    private fun loadTeacherData() {
        val user = auth.currentUser ?: return

        firestore.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val name = doc.getString("name") ?: "Teacher"
                    val schoolId = doc.getString("schoolId") ?: "N/A"
                    val subjects = (doc.get("subjects") as? List<*>)?.joinToString(", ") ?: "N/A"
                    val standards = (doc.get("standards") as? List<*>)?.joinToString(", ") ?: "N/A"

                    val greeting = getGreetingMessage()
                    binding.tvGreeting.text = "$greeting, $name 👋"

                    // 🔹 Dynamically show ID below greeting
                    Toast.makeText(this, "ID: $schoolId", Toast.LENGTH_SHORT).show()

                } else {
                    binding.tvGreeting.text = "Hello, User 👋"
                    Toast.makeText(this, "Data not found!", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                binding.tvGreeting.text = "Hello, User 👋"
                Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show()
            }
    }

    private fun getGreetingMessage(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 0..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
}

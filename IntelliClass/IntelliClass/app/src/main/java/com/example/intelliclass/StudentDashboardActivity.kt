    package com.example.intelliclass

    import android.content.Context
    import android.content.Intent
    import android.os.Bundle
    import android.widget.Toast
    import androidx.appcompat.app.AppCompatActivity
    import com.example.intelliclass.databinding.ActivityStudentDashboardBinding
    import com.google.firebase.auth.FirebaseAuth
    import com.google.firebase.firestore.FirebaseFirestore

    class StudentDashboardActivity : AppCompatActivity() {

        private lateinit var binding: ActivityStudentDashboardBinding
        private lateinit var firestore: FirebaseFirestore
        private lateinit var auth: FirebaseAuth

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            binding = ActivityStudentDashboardBinding.inflate(layoutInflater)
            setContentView(binding.root)

            firestore = FirebaseFirestore.getInstance()
            auth = FirebaseAuth.getInstance()

            loadStudentDetails()
            setupClicks()
        }

        private fun loadStudentDetails() {
            val prefs = getSharedPreferences("IntelliClassPrefs", Context.MODE_PRIVATE)
            val savedName = prefs.getString("name", null)
            val savedSchoolId = prefs.getString("schoolId", null)
            val savedRole = prefs.getString("role", "student")

            if (!savedName.isNullOrEmpty() && !savedSchoolId.isNullOrEmpty()) {
                // ✅ Display saved data
                binding.tvGreeting.text = "Hello, $savedName 👋\nID: $savedSchoolId"
            } else {
                // If not in prefs, fetch directly from Firestore (in case first-time login)
                val uid = auth.currentUser?.uid
                if (uid != null) {
                    val collectionName = if (savedRole == "teacher") "Users" else "users"

                    firestore.collection(collectionName).document(uid).get()
                        .addOnSuccessListener { doc ->
                            val name = doc.getString("name") ?: "Student"
                            val schoolId = doc.getString("schoolId") ?: "N/A"

                            // ✅ Update UI
                            binding.tvGreeting.text = "Hello, $name 👋\nID: $schoolId"

                            // ✅ Save locally for next time
                            prefs.edit()
                                .putString("name", name)
                                .putString("schoolId", schoolId)
                                .apply()
                        }
                        .addOnFailureListener {
                            binding.tvGreeting.text = "Hello, Student 👋"
                        }
                } else {
                    // Fallback if user is null
                    binding.tvGreeting.text = "Hello, Student 👋"
                }
            }
        }

        private fun setupClicks() {
            binding.ivProfile.setOnClickListener {
                Toast.makeText(this, "Profile clicked!", Toast.LENGTH_SHORT).show()
            }

            binding.cardAttendance.setOnClickListener {
                startActivity(Intent(this, AttendanceActivity::class.java))
            }


            binding.cardAnnouncements.setOnClickListener {
                startActivity(Intent(this, AnnouncementsActivity::class.java))
            }
            binding.cardResults.setOnClickListener {
                startActivity(Intent(this, StudentResultsActivity::class.java))
            }


            binding.cardExams.setOnClickListener {
                startActivity(Intent(this, ExamsActivity::class.java))
            }

            binding.cardLessons.setOnClickListener {
                startActivity(Intent(this, LessonsActivity::class.java))
            }


            binding.btnHome.setOnClickListener {
                Toast.makeText(this, "Already on Home", Toast.LENGTH_SHORT).show()
            }

            binding.btnChatBot.setOnClickListener {
                startActivity(Intent(this, ChatBotActivity::class.java))
            }

            binding.btnQuickQuiz.setOnClickListener {
                startActivity(Intent(this, QuizActivity::class.java))
            }

            binding.ivMenu.setOnClickListener {
                Toast.makeText(this, "Menu coming soon!", Toast.LENGTH_SHORT).show()
            }
        }
    }

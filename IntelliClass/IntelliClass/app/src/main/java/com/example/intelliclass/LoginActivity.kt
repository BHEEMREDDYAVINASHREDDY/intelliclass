package com.example.intelliclass

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.intelliclass.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private var role: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        role = intent.getStringExtra("ROLE") // ✅ Consistent key usage

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                showToast("Please fill in all fields!")
            } else {
                loginUser(email, password)
            }
        }

        binding.tvSignup.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            intent.putExtra("ROLE", role)
            startActivity(intent)
        }
    }

    private fun loginUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                saveSchoolIdAfterLogin(uid)
            }
            .addOnFailureListener {
                showToast("Login failed: ${it.message}")
            }
    }

    private fun saveSchoolIdAfterLogin(uid: String) {
        // ✅ Choose collection based on role
        val collectionName = if (role == "teacher") "Users" else "users"

        firestore.collection(collectionName).document(uid).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: "User"
                val schoolId = doc.getString("schoolId") ?: "N/A"
                val userRole = doc.getString("role") ?: role ?: "student"

                // ✅ Save locally
                val prefs = getSharedPreferences("IntelliClassPrefs", Context.MODE_PRIVATE)
                prefs.edit()
                    .putString("name", name)
                    .putString("schoolId", schoolId)
                    .putString("role", userRole)
                    .apply()

                Toast.makeText(this, "Welcome, $name", Toast.LENGTH_SHORT).show()

                // ✅ Redirect based on role
                if (userRole == "teacher") {
                    val intent = Intent(this, TeacherDashboardActivity::class.java)
                    intent.putExtra("username", name)
                    startActivity(intent)
                } else {
                    val intent = Intent(this, StudentDashboardActivity::class.java)
                    intent.putExtra("username", name)
                    startActivity(intent)
                }
                finish()
            }
            .addOnFailureListener {
                showToast("Failed to fetch user details.")
            }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}

package com.example.intelliclass

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.intelliclass.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // To store teacher selections
    private val selectedStandards = mutableListOf<String>()
    private val selectedSubjects = mutableListOf<String>()

    private val standardsList = listOf("Class 6", "Class 7", "Class 8", "Class 9", "Class 10")
    private val subjectsList = listOf("English", "Mathematics", "Science", "Social Studies", "Computer Science")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val role = intent.getStringExtra("ROLE") ?: "student"
        setupRoleUI(role)

        binding.btnSignUp.setOnClickListener {
            val name = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registerUser(name, email, pass, role)
        }

        binding.tvAlreadyAccount.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("ROLE", role)
            startActivity(intent)
            finish()
        }
    }

    private fun setupRoleUI(role: String) {
        val studentStandards = listOf("Class 6", "Class 7", "Class 8", "Class 9", "Class 10")

        if (role == "teacher") {
            binding.teacherOptionsLayout.visibility = View.VISIBLE
            binding.spinnerStandard.visibility = View.GONE

            // Set click listeners for multi-select dialogs
            binding.tvSelectedStandards.setOnClickListener { showMultiSelectDialog("Select Standards", standardsList, selectedStandards, binding.tvSelectedStandards) }
            binding.tvSelectedSubjects.setOnClickListener { showMultiSelectDialog("Select Subjects", subjectsList, selectedSubjects, binding.tvSelectedSubjects) }

        } else {
            binding.teacherOptionsLayout.visibility = View.GONE
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, studentStandards)
            binding.spinnerStandard.adapter = adapter
        }
    }

    private fun showMultiSelectDialog(
        title: String,
        items: List<String>,
        selectedItems: MutableList<String>,
        targetTextView: android.widget.TextView
    ) {
        val checkedItems = BooleanArray(items.size) { selectedItems.contains(items[it]) }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMultiChoiceItems(items.toTypedArray(), checkedItems) { _, which, isChecked ->
                if (isChecked) {
                    selectedItems.add(items[which])
                } else {
                    selectedItems.remove(items[which])
                }
            }
            .setPositiveButton("Done") { _, _ ->
                val displayText = if (selectedItems.isEmpty()) "Choose..." else selectedItems.joinToString(", ")
                targetTextView.text = displayText
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun registerUser(name: String, email: String, pass: String, role: String) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                val schoolId = if (role == "teacher") "T${(1000..9999).random()}" else "S${(1000..9999).random()}"

                val data = hashMapOf<String, Any>(
                    "uid" to uid,
                    "name" to name,
                    "email" to email,
                    "role" to role,
                    "schoolId" to schoolId
                )

                if (role == "teacher") {
                    data["standards"] = selectedStandards.ifEmpty { listOf("N/A") }
                    data["subjects"] = selectedSubjects.ifEmpty { listOf("N/A") }
                } else {
                    data["standard"] = binding.spinnerStandard.selectedItem.toString()
                }

                db.collection("users").document(uid).set(data)
                    .addOnSuccessListener {
                        showSuccessDialog(name, schoolId, role)
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Auth Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showSuccessDialog(name: String, schoolId: String, role: String) {
        AlertDialog.Builder(this)
            .setTitle("🎓 Account Created Successfully!")
            .setMessage("Welcome, $name!\nYour ID: $schoolId")
            .setPositiveButton("Continue to Login") { _, _ ->
                val intent = Intent(this, LoginActivity::class.java)
                intent.putExtra("ROLE", role)
                startActivity(intent)
                finish()
            }
            .setCancelable(false)
            .show()
    }
}

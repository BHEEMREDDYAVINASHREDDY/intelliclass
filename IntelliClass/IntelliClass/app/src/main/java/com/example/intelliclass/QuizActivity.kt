package com.example.intelliclass

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.jvm.java

class QuizActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val uid = auth.currentUser?.uid
        if (uid == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role") ?: "student"
                when (role.lowercase()) {
                    "teacher" -> {
                        startActivity(Intent(this, TeacherCreateQuizActivity::class.java))
                    }
                    "student" -> {
                        startActivity(Intent(this, StudentQuizListActivity::class.java))
                    }
                    else -> {
                        Toast.makeText(this, "Role not recognized!", Toast.LENGTH_SHORT).show()
                    }
                }
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load user role", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}

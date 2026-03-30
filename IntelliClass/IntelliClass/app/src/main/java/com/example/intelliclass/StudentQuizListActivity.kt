package com.example.intelliclass

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class StudentQuizListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: QuizListAdapter
    private val quizList = mutableListOf<QuizModel>()
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_quiz_list)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = QuizListAdapter(quizList) { quiz ->
            startActivity(Intent(this, StudentQuizAttemptActivity::class.java).apply {
                putExtra("QUIZ_ID", quiz.id)
                putExtra("STANDARD", quiz.standard)
            })
        }
        recyclerView.adapter = adapter

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        loadStudentQuizzes()
    }

    private fun loadStudentQuizzes() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val standard = doc.getString("standard") ?: doc.getString("class") ?: "Class 10"
                firestore.collection("quizzes").document(standard)
                    .collection("quizList")
                    .orderBy("timestamp")
                    .get()
                    .addOnSuccessListener { snap ->
                        quizList.clear()
                        for (d in snap.documents) {
                            val id = d.getString("id").orEmpty()
                            val title = d.getString("title").orEmpty()
                            val subject = d.getString("subject").orEmpty()
                            val std = d.getString("standard").orEmpty()
                            val createdBy = d.getString("createdBy").orEmpty()
                            val ts = d.getLong("timestamp") ?: 0L
                            quizList.add(QuizModel(id, title, subject, std, createdBy, ts))
                        }
                        adapter.notifyDataSetChanged()
                    }
                    .addOnFailureListener { Toast.makeText(this, "Failed to load quizzes", Toast.LENGTH_SHORT).show() }
            }
    }
}

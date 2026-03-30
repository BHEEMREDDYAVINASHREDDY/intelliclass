package com.example.intelliclass

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.intelliclass.databinding.ActivityExamsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.jvm.java

class ExamsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExamsBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val examList = mutableListOf<ExamModel>()
    private lateinit var adapter: ExamAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExamsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ExamAdapter(examList)
        binding.recyclerExams.layoutManager = LinearLayoutManager(this)
        binding.recyclerExams.adapter = adapter

        loadExams()
    }

    private fun loadExams() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            val standard = (userDoc.get("standards") as? List<*>)?.firstOrNull()?.toString() ?: "Class 10"

            db.collection("Exams").whereEqualTo("class", standard)
                .get().addOnSuccessListener { snapshot ->
                    examList.clear()
                    for (doc in snapshot) {
                        val exam = doc.toObject(ExamModel::class.java)
                        examList.add(exam)
                    }
                    adapter.notifyDataSetChanged()
                }
        }
    }
}

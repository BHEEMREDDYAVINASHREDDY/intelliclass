package com.example.intelliclass

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.intelliclass.databinding.ActivityLessonsBinding
import com.google.firebase.firestore.FirebaseFirestore

class LessonsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLessonsBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var adapter: ExpandableLessonsAdapter
    private val allLessons = mutableListOf<ClassLessonModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLessonsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()
        binding.recyclerViewLessons.layoutManager = LinearLayoutManager(this)

        adapter = ExpandableLessonsAdapter(allLessons)
        binding.recyclerViewLessons.adapter = adapter

        loadAllStandards()
    }

    private fun loadAllStandards() {
        firestore.collection("lessons").get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    allLessons.clear()
                    for (doc in snapshot.documents) {
                        val standard = doc.id
                        val subjects = (doc.get("subjects") as? List<Map<String, Any>>)?.map {
                            LessonModel(
                                subjectName = it["subjectName"].toString(),
                                chapters = it["chapters"] as? List<String> ?: emptyList()
                            )
                        } ?: emptyList()

                        allLessons.add(ClassLessonModel(standard, subjects))
                    }
                    adapter.notifyDataSetChanged()
                } else {
                    loadDefaultLessons()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Loading default syllabus", Toast.LENGTH_SHORT).show()
                loadDefaultLessons()
            }
    }

    private fun loadDefaultLessons() {
        allLessons.clear()
        val classes = listOf("Class 6", "Class 7", "Class 8", "Class 9", "Class 10")

        for (std in classes) {
            allLessons.add(ClassLessonModel(std, getDefaultLessons(std)))
        }
        adapter.notifyDataSetChanged()
    }

    private fun getDefaultLessons(standard: String): List<LessonModel> {
        return when (standard) {
            "Class 6" -> listOf(
                LessonModel("Mathematics", listOf("Integers", "Fractions", "Decimals", "Geometry")),
                LessonModel("Science", listOf("Living Organisms", "Motion", "Electricity")),
                LessonModel("English", listOf("Prose", "Poem", "Grammar"))
            )
            "Class 7" -> listOf(
                LessonModel("Mathematics", listOf("Algebra", "Simple Equations", "Rational Numbers")),
                LessonModel("Science", listOf("Nutrition", "Light", "Heat")),
                LessonModel("English", listOf("Reading", "Writing", "Poetry"))
            )
            "Class 8" -> listOf(
                LessonModel("Mathematics", listOf("Linear Equations", "Mensuration", "Factorization")),
                LessonModel("Science", listOf("Cells", "Force", "Friction")),
                LessonModel("English", listOf("Essay Writing", "Comprehension", "Grammar Review"))
            )
            "Class 9" -> listOf(
                LessonModel("Mathematics", listOf("Polynomials", "Triangles", "Coordinate Geometry")),
                LessonModel("Science", listOf("Matter in Our Surroundings", "Atoms & Molecules")),
                LessonModel("English", listOf("Prose", "Poetry", "Drama"))
            )
            "Class 10" -> listOf(
                LessonModel("Mathematics", listOf("Real Numbers", "Quadratic Equations", "Probability")),
                LessonModel("Science", listOf("Life Processes", "Electricity", "Magnetic Effects")),
                LessonModel("English", listOf("Prose", "Grammar", "Formal Letter Writing"))
            )
            else -> emptyList()
        }
    }
}

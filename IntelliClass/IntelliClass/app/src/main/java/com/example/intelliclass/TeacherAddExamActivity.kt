package com.example.intelliclass

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.intelliclass.databinding.ActivityTeacherAddExamBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class TeacherAddExamActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTeacherAddExamBinding
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeacherAddExamBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        setupDateTimePickers()

        binding.btnSaveExam.setOnClickListener { saveExamToFirestore() }
    }

    private fun setupSpinners() {
        val classList = listOf("Class 8", "Class 9", "Class 10")
        val subjectList = listOf("Mathematics", "Science", "English", "History")

        binding.spinnerClass.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, classList)
        binding.spinnerSubject.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, subjectList)
    }

    private fun setupDateTimePickers() {
        val calendar = Calendar.getInstance()

        binding.etExamDate.setOnClickListener {
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, day ->
                    val date = "${year}-${month + 1}-${day}"
                    binding.etExamDate.setText(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }

        binding.etStartTime.setOnClickListener {
            val timePicker = TimePickerDialog(
                this,
                { _, hour, minute ->
                    val formatted = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val time = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                    }
                    binding.etStartTime.setText(formatted.format(time.time))
                },
                9, 0, false
            )
            timePicker.show()
        }

        binding.etEndTime.setOnClickListener {
            val timePicker = TimePickerDialog(
                this,
                { _, hour, minute ->
                    val formatted = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val time = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                    }
                    binding.etEndTime.setText(formatted.format(time.time))
                },
                12, 0, false
            )
            timePicker.show()
        }
    }

    private fun saveExamToFirestore() {
        val className = binding.spinnerClass.selectedItem.toString()
        val subject = binding.spinnerSubject.selectedItem.toString()
        val type = binding.etExamType.text.toString()
        val examDate = binding.etExamDate.text.toString()
        val startTime = binding.etStartTime.text.toString()
        val endTime = binding.etEndTime.text.toString()
        val syllabus = binding.etSyllabus.text.toString()

        val teacher = auth.currentUser?.uid ?: return

        if (examDate.isEmpty() || startTime.isEmpty() || type.isEmpty()) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
            return
        }

        val examData = hashMapOf(
            "class" to className,
            "subject" to subject,
            "type" to type,
            "examDate" to examDate,
            "startTime" to startTime,
            "endTime" to endTime,
            "syllabus" to syllabus,
            "teacher" to teacher,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("Exams").add(examData)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Exam Added Successfully!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "❌ Failed to add exam.", Toast.LENGTH_SHORT).show()
            }
    }
}

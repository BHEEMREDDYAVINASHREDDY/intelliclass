package com.example.intelliclass

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.intelliclass.databinding.ActivityQrAttendanceBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.text.SimpleDateFormat
import java.util.*

class QRAttendanceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQrAttendanceBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrAttendanceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        loadTeacherStandardsAndSubjects()

        binding.btnGenerate.setOnClickListener {
            val selectedStandard = binding.spinnerStandard.selectedItem?.toString()?.trim()
            val selectedSubject = binding.spinnerSubject.selectedItem?.toString()?.trim()

            if (selectedStandard.isNullOrEmpty()) {
                Toast.makeText(this, "Please select a standard!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedSubject.isNullOrEmpty()) {
                Toast.makeText(this, "Please select a subject!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val teacherId = auth.currentUser?.uid ?: "unknownTeacher"

            // ✅ QR now contains date, standard, subject, and teacher ID
            val qrData = "$currentDate|$selectedStandard|$selectedSubject|$teacherId"

            try {
                val barcodeEncoder = BarcodeEncoder()
                val bitmap: Bitmap = barcodeEncoder.encodeBitmap(qrData, BarcodeFormat.QR_CODE, 400, 400)
                binding.ivQRCode.setImageBitmap(bitmap)
                binding.ivQRCode.visibility = android.view.View.VISIBLE

                Toast.makeText(this, "✅ QR Generated for $selectedSubject ($selectedStandard)", Toast.LENGTH_SHORT).show()
            } catch (e: WriterException) {
                e.printStackTrace()
                Toast.makeText(this, "❌ Error generating QR", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnViewSummary.setOnClickListener {
            val selectedStandard = binding.spinnerStandard.selectedItem?.toString()?.trim()
            val selectedSubject = binding.spinnerSubject.selectedItem?.toString()?.trim()

            if (selectedStandard.isNullOrEmpty()) {
                Toast.makeText(this, "Please select a standard!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedSubject.isNullOrEmpty()) {
                Toast.makeText(this, "Select a subject!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, AttendanceSummaryActivity::class.java)
            intent.putExtra("STANDARD", selectedStandard)
            intent.putExtra("SUBJECT", selectedSubject)
            startActivity(intent)
        }
    }

    private fun loadTeacherStandardsAndSubjects() {
        val user = auth.currentUser ?: return
        firestore.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                val standards = doc.get("standards") as? List<*> ?: emptyList<Any>()
                val subjects = doc.get("subjects") as? List<*> ?: emptyList<Any>()

                if (standards.isEmpty()) {
                    Toast.makeText(this, "No standards assigned!", Toast.LENGTH_SHORT).show()
                } else {
                    val stdAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, standards.map { it.toString() })
                    binding.spinnerStandard.adapter = stdAdapter
                }

                if (subjects.isEmpty()) {
                    Toast.makeText(this, "No subjects assigned!", Toast.LENGTH_SHORT).show()
                } else {
                    val subjAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, subjects.map { it.toString() })
                    binding.spinnerSubject.adapter = subjAdapter
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "❌ Failed to load teacher data", Toast.LENGTH_SHORT).show()
            }
    }
}

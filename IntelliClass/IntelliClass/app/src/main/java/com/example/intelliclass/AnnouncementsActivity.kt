package com.example.intelliclass

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.intelliclass.databinding.ActivityAnnouncementsBinding
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

data class Announcement(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val author: String = "",
    val uid: String = "",
    val timestamp: Timestamp? = null
)

class AnnouncementsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementsBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: AnnouncementsAdapter
    private val announcementsList = mutableListOf<Announcement>()
    private var listener: ListenerRegistration? = null
    private var role: String? = null
    private var currentUid: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        currentUid = auth.currentUser?.uid

        // 🔹 Get stored role from SharedPreferences
        val prefs = getSharedPreferences("IntelliClassPrefs", Context.MODE_PRIVATE)
        role = prefs.getString("role", "student")

        setupRecyclerView()

        // 🔹 Only teachers can post announcements
        if (role == "teacher") {
            binding.layoutPost.visibility = View.VISIBLE
            setupPostFeature()
        } else {
            binding.layoutPost.visibility = View.GONE
        }

        startRealTimeListener()
        setupBottomNav()
    }

    private fun setupRecyclerView() {
        adapter = AnnouncementsAdapter(
            announcementsList,
            role ?: "student",
            currentUid ?: "",
            ::deleteAnnouncement
        )
        binding.rvAnnouncements.layoutManager = LinearLayoutManager(this)
        binding.rvAnnouncements.adapter = adapter
    }

    private fun startRealTimeListener() {
        binding.progressBar.visibility = View.VISIBLE

        listener = firestore.collection("Announcements")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                announcementsList.clear()
                if (snapshot != null && !snapshot.isEmpty) {
                    for (doc in snapshot.documents) {
                        val ann = Announcement(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            content = doc.getString("content") ?: "",
                            author = doc.getString("author") ?: "",
                            uid = doc.getString("uid") ?: "",
                            timestamp = doc.getTimestamp("timestamp")
                        )
                        announcementsList.add(ann)
                    }
                    adapter.notifyDataSetChanged()
                    binding.progressBar.visibility = View.GONE
                } else {
                    binding.progressBar.visibility = View.GONE
                }
            }
    }

    private fun setupPostFeature() {
        binding.btnPost.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val content = binding.etContent.text.toString().trim()
            val author = binding.etAuthor.text.toString().trim()

            if (title.isEmpty() || content.isEmpty() || author.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val announcement = hashMapOf(
                "title" to title,
                "content" to content,
                "author" to author,
                "uid" to (auth.currentUser?.uid ?: ""),
                "timestamp" to Timestamp.now()
            )

            firestore.collection("Announcements").add(announcement)
                .addOnSuccessListener {
                    Toast.makeText(this, "✅ Announcement posted!", Toast.LENGTH_SHORT).show()
                    binding.etTitle.text.clear()
                    binding.etContent.text.clear()
                    binding.etAuthor.text.clear()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun deleteAnnouncement(id: String) {
        AlertDialog.Builder(this)
            .setTitle("Delete Announcement?")
            .setMessage("Are you sure you want to delete this announcement?")
            .setPositiveButton("Delete") { _, _ ->
                firestore.collection("Announcements").document(id).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "🗑️ Deleted successfully", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupBottomNav() {
        binding.navHome.setOnClickListener {
            if (role == "teacher") {
                startActivity(Intent(this, TeacherDashboardActivity::class.java))
            } else {
                startActivity(Intent(this, StudentDashboardActivity::class.java))
            }
            finish()
        }

        binding.navChatBot.setOnClickListener {
            if (role == "teacher") {
                startActivity(Intent(this, ChatBotActivity::class.java))
            } else {
                startActivity(Intent(this, QuizActivity::class.java))
            }
        }

        binding.navProfile.setOnClickListener {
            Toast.makeText(this, "Profile feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        listener?.remove()
    }
}

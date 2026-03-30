package com.example.intelliclass

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.intelliclass.databinding.ActivityChatBotBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.*

class ChatBotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBotBinding
    private lateinit var adapter: ChatAdapter
    private val messages = mutableListOf<MessageModel>()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val client = OkHttpClient()
    private val geminiApiKey = "AIzaSyAirtyVMzGKz3zEparkOlqpwxFYYYTWjHQ"

    private var userName: String? = null
    private var userRole: String? = null
    private var userClass: String? = null
    private var userSubjects: List<String> = emptyList()
    private var userStandards: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ChatAdapter(messages)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        fetchUserDetails()

        binding.btnSend.setOnClickListener {
            val input = binding.etMessage.text.toString().trim()
            if (input.isNotEmpty()) {
                addMessage("You", input)
                binding.etMessage.text.clear()
                handleUserInput(input)
            }
        }
    }

    // ------------------------- FETCH FIREBASE USER DATA -------------------------
    private fun fetchUserDetails() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            addMessage("Bot", "⚠️ You're not logged in.")
            return
        }

        db.collection("users").document(userId).get()
            .addOnSuccessListener { doc ->
                userName = doc.getString("name") ?: "User"
                userRole = doc.getString("role") ?: "student"
                userStandards = (doc.get("standards") as? List<String>) ?: emptyList()
                userSubjects = (doc.get("subjects") as? List<String>) ?: emptyList()

                when (userRole) {
                    "teacher" -> {
                        addMessage(
                            "Bot",
                            "👋 Hello $userName! You teach ${userSubjects.joinToString()} " +
                                    "for ${userStandards.joinToString()}. How can I help you today?"
                        )
                    }
                    "student" -> {
                        userClass = userStandards.firstOrNull() ?: "Unknown"
                        addMessage(
                            "Bot",
                            "👋 Hi $userName! You are in $userClass. " +
                                    "Would you like to see announcements, quizzes, or attendance?"
                        )
                    }
                }
            }
            .addOnFailureListener {
                addMessage("Bot", "⚠️ Failed to load your profile from Firebase.")
            }
    }

    // ------------------------- CHAT MESSAGE DISPLAY -------------------------
    private fun addMessage(sender: String, message: String) {
        messages.add(MessageModel(sender, message))
        adapter.notifyItemInserted(messages.size - 1)
        binding.recyclerView.scrollToPosition(messages.size - 1)
    }

    // ------------------------- MESSAGE LOGIC -------------------------
    private fun handleUserInput(input: String) {
        when {
            input.contains("announcement", ignoreCase = true) -> fetchAnnouncements()
            input.contains("quiz", ignoreCase = true) -> fetchQuizzes()
            input.contains("attendance", ignoreCase = true) -> fetchAttendance()
            else -> sendMessageToGemini(input)
        }
    }

    // ------------------------- FIREBASE DATA ACCESS -------------------------
    private fun fetchAnnouncements() {
        db.collection("Announcements").get().addOnSuccessListener { docs ->
            if (docs.isEmpty) {
                addMessage("Bot", "No announcements available.")
            } else {
                val list = docs.map {
                    val title = it.getString("title")
                    val content = it.getString("content")
                    val author = it.getString("author")
                    "📢 *$title* by $author\n$content"
                }
                addMessage("Bot", list.joinToString("\n\n"))
            }
        }
    }

    private fun fetchQuizzes() {
        if (userRole == "teacher") {
            db.collection("quizzes")
                .document("Class 10")
                .collection("quizList")
                .get()
                .addOnSuccessListener { docs ->
                    val list = docs.map {
                        val title = it.getString("title")
                        val subject = it.getString("subject")
                        "🧠 Quiz: $title ($subject)"
                    }
                    addMessage("Bot", list.joinToString("\n"))
                }
        } else if (userRole == "student") {
            db.collection("quizzes")
                .document(userClass ?: "Class 10")
                .collection("quizList")
                .get()
                .addOnSuccessListener { docs ->
                    if (docs.isEmpty) addMessage("Bot", "No quizzes available.")
                    else {
                        val list = docs.map {
                            val title = it.getString("title")
                            val subject = it.getString("subject")
                            "🧩 Quiz: $title ($subject)"
                        }
                        addMessage("Bot", list.joinToString("\n"))
                    }
                }
        }
    }

    private fun fetchAttendance() {
        if (userRole == "student") {
            db.collection("Attendance")
                .get()
                .addOnSuccessListener { snapshots ->
                    var found = false
                    for (doc in snapshots) {
                        val students = doc.reference.collection("Students")
                        students.whereEqualTo("name", userName)
                            .get()
                            .addOnSuccessListener { res ->
                                if (!res.isEmpty) {
                                    found = true
                                    val rec = res.documents[0]
                                    val subject = rec.getString("subject")
                                    val time = rec.getString("time")
                                    addMessage(
                                        "Bot",
                                        "✅ Attendance found for $subject at $time."
                                    )
                                }
                            }
                    }
                    if (!found) addMessage("Bot", "⚠️ No attendance record found.")
                }
        } else {
            addMessage("Bot", "📋 Teachers can mark attendance via the dashboard.")
        }
    }

    // ------------------------- GEMINI RESPONSE -------------------------
    private fun sendMessageToGemini(userMessage: String) {
        binding.progressBar.visibility = View.VISIBLE

        val jsonBody = JSONObject().apply {
            val contents = JSONArray().apply {
                put(
                    JSONObject()
                        .put("role", "user")
                        .put(
                            "parts",
                            JSONArray().put(
                                JSONObject().put(
                                    "text",
                                    "User ($userRole): $userMessage"
                                )
                            )
                        )
                )
            }
            put("contents", contents)
        }

        val body = jsonBody.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$geminiApiKey")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    binding.progressBar.visibility = View.GONE
                    addMessage("Bot", "⚠️ Network error: ${e.message}")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val result = if (response.isSuccessful) {
                    try {
                        val json = JSONObject(response.body?.string() ?: "")
                        val text = json.getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                        text
                    } catch (e: Exception) {
                        "⚠️ Could not parse Gemini response."
                    }
                } else {
                    "⚠️ API Error: ${response.code}"
                }

                runOnUiThread {
                    binding.progressBar.visibility = View.GONE
                    addMessage("Bot", result)
                }
            }
        })
    }
}

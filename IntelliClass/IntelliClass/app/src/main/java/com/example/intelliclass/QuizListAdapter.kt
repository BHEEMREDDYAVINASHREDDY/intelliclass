package com.example.intelliclass

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class QuizListAdapter(
    private val quizList: List<QuizModel>,
    private val onQuizClick: (QuizModel) -> Unit
) : RecyclerView.Adapter<QuizListAdapter.QuizViewHolder>() {

    inner class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: CardView = itemView.findViewById(R.id.quizCard)
        val title: TextView = itemView.findViewById(R.id.tvTitle)
        val subject: TextView = itemView.findViewById(R.id.tvSubject)
        val standard: TextView = itemView.findViewById(R.id.tvStandard)
        val icon: ImageView = itemView.findViewById(R.id.imgSubject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quiz, parent, false)
        return QuizViewHolder(view)
    }

    override fun getItemCount(): Int = quizList.size

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val quiz = quizList[position]

        holder.title.text = quiz.title.uppercase()
        holder.subject.text = "Subject: ${quiz.subject}"
        holder.standard.text = "Class ${quiz.standard}"

        holder.icon.setImageResource(R.drawable.ic_quiz) // default icon

        holder.card.setOnClickListener {
            onQuizClick(quiz)
        }
    }
}

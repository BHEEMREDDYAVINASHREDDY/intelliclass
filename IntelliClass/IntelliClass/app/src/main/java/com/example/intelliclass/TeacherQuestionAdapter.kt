package com.example.intelliclass

import android.text.Spanned
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TeacherQuestionAdapter(
    private val items: MutableList<QuestionModel>,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<TeacherQuestionAdapter.VH>() {

    class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_teacher_question, parent, false)
    ) {
        val tv: TextView = itemView.findViewById(R.id.tvPreview)
        val btnDel: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(p: ViewGroup, v: Int) = VH(p)

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val q = items[pos]
        val formatted: Spanned = QuestionFormatter.renderPreview(
            index = pos + 1, q = q
        )
        h.tv.text = formatted
        h.btnDel.setOnClickListener { onDelete(pos) }
    }
}

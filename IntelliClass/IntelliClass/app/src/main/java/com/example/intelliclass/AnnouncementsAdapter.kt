package com.example.intelliclass

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.intelliclass.databinding.ItemAnnouncementBinding
import java.text.SimpleDateFormat
import java.util.Locale

class AnnouncementsAdapter(
    private val list: List<Announcement>,
    private val role: String,
    private val currentUid: String,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<AnnouncementsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemAnnouncementBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAnnouncementBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvTitle.text = item.title
        holder.binding.tvContent.text = item.content
        holder.binding.tvAuthor.text = "– ${item.author}"

        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        holder.binding.tvTime.text = item.timestamp?.toDate()?.let { sdf.format(it) } ?: ""

        // 🗑️ Show delete button only for teacher who created it
        if (role == "teacher") {
            holder.binding.btnDelete.visibility = View.VISIBLE
        } else {
            holder.binding.btnDelete.visibility = View.GONE
        }

        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick(item.id)
        }
    }
}

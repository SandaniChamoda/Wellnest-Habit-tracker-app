package com.example.Wellnest.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.Wellnest.R
import com.example.Wellnest.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(
    private val moods: List<MoodEntry>,
    private val onDeleteClick: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moods[position])
    }

    override fun getItemCount(): Int = moods.size

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMoodEmoji: TextView = itemView.findViewById(R.id.tv_mood_emoji)
        private val tvMoodName: TextView = itemView.findViewById(R.id.tv_mood_name)
        private val tvMoodNote: TextView = itemView.findViewById(R.id.tv_mood_note)
        private val tvMoodTime: TextView = itemView.findViewById(R.id.tv_mood_time)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_mood)
        private val noteContainer: View = itemView.findViewById(R.id.note_container)

        fun bind(mood: MoodEntry) {
            tvMoodEmoji.text = mood.emoji
            tvMoodName.text = mood.mood
            tvMoodTime.text = formatTime(mood.timestamp)

            // Show note section only if note exists
            if (mood.note.isNotEmpty()) {
                tvMoodNote.text = mood.note
                noteContainer.visibility = View.VISIBLE
            } else {
                noteContainer.visibility = View.GONE
            }

            btnDelete.setOnClickListener {
                onDeleteClick(mood)
            }
        }

        private fun formatTime(timestamp: Long): String {
            val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
}
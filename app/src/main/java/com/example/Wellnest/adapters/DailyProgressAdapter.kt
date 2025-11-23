package com.example.Wellnest.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.Wellnest.R
import com.example.Wellnest.models.DailyProgress

class DailyProgressAdapter(
    private val progressList: List<DailyProgress>
) : RecyclerView.Adapter<DailyProgressAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tv_progress_date)
        val tvHabits: TextView = view.findViewById(R.id.tv_progress_habits)
        val tvWater: TextView = view.findViewById(R.id.tv_progress_water)
        val tvMood: TextView = view.findViewById(R.id.tv_progress_mood)
        val progressBar: ProgressBar = view.findViewById(R.id.progress_bar)
        val tvPercent: TextView = view.findViewById(R.id.tv_percent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_daily_progress, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val progress = progressList[position]
        holder.tvDate.text = progress.date

        // Habits text and percent
        val completed = progress.habitsCompleted.coerceAtLeast(0)
        val total = progress.habitsTotal.coerceAtLeast(0)
        holder.tvHabits.text = "$completed/$total habits"
        val percent = if (total > 0) (completed * 100) / total else 0
        holder.progressBar.progress = percent
        holder.tvPercent.text = "$percent%"

        // Water text (handle future marker -1)
        val isFuture = progress.waterGlasses < 0
        holder.tvWater.text = if (isFuture) "— 💧" else "${progress.waterGlasses} 💧"

        // Mood
        holder.tvMood.text = progress.moodEmoji

        // Gray out future days
        val alpha = if (isFuture) 0.4f else 1.0f
        holder.itemView.alpha = alpha
    }

    override fun getItemCount() = progressList.size
}

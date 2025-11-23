package com.example.Wellnest.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.Wellnest.R
import com.example.Wellnest.models.Habit
import com.google.android.material.card.MaterialCardView

class HomeHabitAdapter(
    private val habits: List<Habit>,
    private val onHabitClick: (Habit) -> Unit
) : RecyclerView.Adapter<HomeHabitAdapter.HabitViewHolder>() {

    // Color palette for habit cards
    private val habitColors = listOf(
        R.color.colorPrimary,
        R.color.colorAccent,
        R.color.colorSuccess,
        R.color.moodCalm,
        R.color.moodHappy,
        R.color.gradientStart
    )

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardHabit: MaterialCardView = itemView.findViewById(R.id.card_habit)
        val iconContainer: CardView = itemView.findViewById(R.id.icon_container)
        val tvIcon: TextView = itemView.findViewById(R.id.tv_habit_icon)
        val tvName: TextView = itemView.findViewById(R.id.tv_habit_name)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_habit_status)
        val tvCount: TextView = itemView.findViewById(R.id.tv_habit_count)
        val tvUnit: TextView = itemView.findViewById(R.id.tv_habit_unit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        val context = holder.itemView.context

        holder.tvIcon.text = habit.icon
        holder.tvName.text = habit.name

        // Set status
        holder.tvStatus.text = if (habit.isCompleted) "• Completed" else "• New"
        holder.tvStatus.setTextColor(
            context.getColor(
                if (habit.isCompleted) R.color.colorSuccess else R.color.colorAccent
            )
        )

        // Set progress/count
        if (habit.targetValue > 1) {
            holder.tvCount.text = habit.currentProgress.toString()
            holder.tvUnit.text = habit.target.lowercase()
        } else {
            holder.tvCount.text = if (habit.isCompleted) "1" else "0"
            holder.tvUnit.text = "times"
        }

        // Set icon background color (cycle through colors)
        val colorRes = habitColors[position % habitColors.size]
        holder.iconContainer.setCardBackgroundColor(context.getColor(colorRes))

        // Click listener
        holder.cardHabit.setOnClickListener {
            onHabitClick(habit)
        }
    }

    override fun getItemCount(): Int = habits.size
}

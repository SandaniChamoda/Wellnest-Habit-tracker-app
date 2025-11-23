package com.example.Wellnest.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.Wellnest.R
import com.example.Wellnest.models.Habit

class HabitAdapter(
    private val habits: List<Habit>,
    private val onToggleComplete: (Habit) -> Unit,
    private val onEditClick: (Habit) -> Unit,
    private val onDeleteClick: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHabitIcon: TextView = itemView.findViewById(R.id.tv_habit_icon)
        private val tvHabitName: TextView = itemView.findViewById(R.id.tv_habit_name)
        private val tvHabitTarget: TextView = itemView.findViewById(R.id.tv_habit_target)
        private val checkboxComplete: CheckBox = itemView.findViewById(R.id.checkbox_complete)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btn_edit_habit)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_habit)

        fun bind(habit: Habit) {
            tvHabitIcon.text = habit.icon
            tvHabitName.text = habit.name
            tvHabitTarget.text = habit.target
            checkboxComplete.isChecked = habit.isCompleted

            checkboxComplete.setOnCheckedChangeListener { _, isChecked ->
                habit.isCompleted = isChecked
                onToggleComplete(habit)
            }

            // Edit button opens edit dialog
            btnEdit.setOnClickListener {
                onEditClick(habit)
            }

            btnDelete.setOnClickListener {
                onDeleteClick(habit)
            }
        }
    }
}
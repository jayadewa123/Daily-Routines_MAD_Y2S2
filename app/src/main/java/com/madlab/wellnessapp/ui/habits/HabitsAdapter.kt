package com.madlab.wellnessapp.ui.habits

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.madlab.wellnessapp.R
import com.madlab.wellnessapp.databinding.ItemHabitBinding

class HabitsAdapter(
    private var habits: List<Habit>,
    private val onHabitClick: (Habit) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    class HabitViewHolder(private val binding: ItemHabitBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(
            habit: Habit,
            onHabitClick: (Habit) -> Unit,
            onHabitEdit: (Habit) -> Unit,
            onHabitDelete: (Habit) -> Unit
        ) {
            binding.apply {
                tvHabitName.text = habit.name
                tvHabitGoal.text = "Goal: ${habit.goal}"
                cbHabitCompleted.isChecked = habit.completed

                // Set checked state appearance
                if (habit.completed) {
                    tvHabitName.alpha = 0.6f
                    tvHabitGoal.alpha = 0.6f
                    root.alpha = 0.8f
                } else {
                    tvHabitName.alpha = 1.0f
                    tvHabitGoal.alpha = 1.0f
                    root.alpha = 1.0f
                }

                // Click listeners
                root.setOnClickListener {
                    onHabitClick(habit)
                }

                cbHabitCompleted.setOnClickListener {
                    onHabitClick(habit)
                }

                ivEditHabit.setOnClickListener {
                    onHabitEdit(habit)
                }

                ivDeleteHabit.setOnClickListener {
                    onHabitDelete(habit)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position], onHabitClick, onHabitEdit, onHabitDelete)
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }
}

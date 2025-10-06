package com.madlab.wellnessapp.ui.dailyroutines

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.madlab.wellnessapp.R
import com.madlab.wellnessapp.databinding.ItemRoutineBinding

class RoutinesAdapter(private val routines: List<RoutineItem>) :
    RecyclerView.Adapter<RoutinesAdapter.RoutineViewHolder>() {

    class RoutineViewHolder(private val binding: ItemRoutineBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(routine: RoutineItem) {
            binding.apply {
                ivRoutineIcon.setImageResource(routine.icon)
                tvRoutineTitle.text = routine.title
                tvRoutineDescription.text = routine.description
                tvRoutineTips.text = routine.tips.joinToString("\n") { "• $it" }
                
                // Set icon tint color to white for better visibility on colored background
                ivRoutineIcon.setColorFilter(
                    itemView.context.getColor(android.R.color.white),
                    android.graphics.PorterDuff.Mode.SRC_IN
                )
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoutineViewHolder {
        val binding = ItemRoutineBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RoutineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoutineViewHolder, position: Int) {
        holder.bind(routines[position])
    }

    override fun getItemCount(): Int = routines.size
}

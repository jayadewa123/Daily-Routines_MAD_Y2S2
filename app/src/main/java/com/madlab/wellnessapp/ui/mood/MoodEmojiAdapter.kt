package com.madlab.wellnessapp.ui.mood

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MoodEmojiAdapter(
    private val moods: List<String>,
    private val onMoodSelected: (String) -> Unit
) : RecyclerView.Adapter<MoodEmojiAdapter.MoodEmojiViewHolder>() {

    class MoodEmojiViewHolder(private val textView: TextView) : RecyclerView.ViewHolder(textView) {
        fun bind(mood: String, onMoodSelected: (String) -> Unit) {
            textView.text = mood
            textView.setOnClickListener {
                onMoodSelected(mood)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodEmojiViewHolder {
        val textView = TextView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            textSize = 24f
            gravity = android.view.Gravity.CENTER
            setPadding(16, 16, 16, 16)
            background = parent.context.getDrawable(android.R.drawable.btn_default_small)
        }
        return MoodEmojiViewHolder(textView)
    }

    override fun onBindViewHolder(holder: MoodEmojiViewHolder, position: Int) {
        holder.bind(moods[position], onMoodSelected)
    }

    override fun getItemCount(): Int = moods.size
}

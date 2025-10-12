package com.madlab.wellnessapp.ui.mood

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.madlab.wellnessapp.R
import com.madlab.wellnessapp.databinding.ItemMoodEntryBinding
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(
    private var moodEntries: List<MoodEntry>,
    private val onMoodDelete: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    class MoodViewHolder(private val binding: ItemMoodEntryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(
            moodEntry: MoodEntry,
            onMoodDelete: (MoodEntry) -> Unit
        ) {
            binding.apply {
                tvMoodEmoji.text = moodEntry.mood
                tvMoodDate.text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(moodEntry.date))
                tvMoodTime.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(moodEntry.time))
                
                if (moodEntry.note.isNotEmpty()) {
                    tvMoodNote.text = moodEntry.note
                    tvMoodNote.visibility = View.VISIBLE
                } else {
                    tvMoodNote.visibility = View.GONE
                }

                ivDeleteMood.setOnClickListener {
                    onMoodDelete(moodEntry)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val binding = ItemMoodEntryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moodEntries[position], onMoodDelete)
    }

    override fun getItemCount(): Int = moodEntries.size

    fun updateMoodEntries(newMoodEntries: List<MoodEntry>) {
        moodEntries = newMoodEntries
        notifyDataSetChanged()
    }
}

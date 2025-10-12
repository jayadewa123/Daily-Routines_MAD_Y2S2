package com.madlab.wellnessapp.ui.mood

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.madlab.wellnessapp.R
import com.madlab.wellnessapp.databinding.FragmentMoodJournalBinding
import com.madlab.wellnessapp.utils.SharedPreferencesHelper
import java.text.SimpleDateFormat
import java.util.*

class MoodJournalFragment : Fragment() {

    private var _binding: FragmentMoodJournalBinding? = null
    private val binding get() = _binding!!
    private lateinit var moodAdapter: MoodAdapter
    private lateinit var sharedPrefs: SharedPreferencesHelper
    private var moodEntries = mutableListOf<MoodEntry>()
    private var selectedMood = "😊"
    private var selectedDate = Calendar.getInstance()
    private var selectedTime = Calendar.getInstance()

    private val moods = listOf(
        "😊", "😄", "😍", "🥰", "😘", "😎", "🤗", "😌",
        "😐", "😑", "😕", "😞", "😔", "😟", "😢", "😭",
        "😠", "😡", "🤬", "😤", "🥺", "😨", "😰", "😱"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPrefs = SharedPreferencesHelper(requireContext())
        setupRecyclerView()
        loadMoodEntries()
        setupClickListeners()
        setupMoodSelector()
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(
            moodEntries = moodEntries,
            onMoodDelete = { mood -> showDeleteConfirmation(mood) }
        )
        
        binding.recyclerViewMoodHistory.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnAddMood.setOnClickListener {
            showAddMoodDialog()
        }
        
        binding.btnSelectDate.setOnClickListener {
            showDatePicker()
        }
        
        binding.btnSelectTime.setOnClickListener {
            showTimePicker()
        }
        
        binding.btnShareMood.setOnClickListener {
            shareMoodSummary()
        }
        
        binding.btnViewChart.setOnClickListener {
            // Navigate to mood chart
            showMoodChart()
        }
    }

    private fun setupMoodSelector() {
        // Setup mood selector grid
        setupMoodGrid()
    }

    private fun setupMoodGrid() {
        // Create a simple grid layout for mood emojis
        val gridLayout = binding.gridMoodSelector
        gridLayout.removeAllViews()
        
        // Create rows for the grid
        val rows = 3
        val cols = 8
        
        for (row in 0 until rows) {
            val rowLayout = android.widget.LinearLayout(requireContext()).apply {
                orientation = android.widget.LinearLayout.HORIZONTAL
                layoutParams = android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            
            for (col in 0 until cols) {
                val moodIndex = row * cols + col
                if (moodIndex < moods.size) {
                    val mood = moods[moodIndex]
                    val textView = android.widget.TextView(requireContext()).apply {
                        text = mood
                        textSize = 24f
                        gravity = android.view.Gravity.CENTER
                        setPadding(16, 16, 16, 16)
                        background = requireContext().getDrawable(android.R.drawable.btn_default_small)
                        layoutParams = android.widget.LinearLayout.LayoutParams(
                            0,
                            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        ).apply {
                            setMargins(4, 4, 4, 4)
                        }
                        setOnClickListener {
                            selectedMood = mood
                            binding.tvSelectedMood.text = "Selected: $mood"
                            // Update all text views to show selection
                            updateMoodSelection(gridLayout, mood)
                        }
                    }
                    rowLayout.addView(textView)
                }
            }
            gridLayout.addView(rowLayout)
        }
    }

    private fun updateMoodSelection(gridLayout: android.widget.LinearLayout, selectedMood: String) {
        for (rowIndex in 0 until gridLayout.childCount) {
            val rowLayout = gridLayout.getChildAt(rowIndex) as android.widget.LinearLayout
            for (colIndex in 0 until rowLayout.childCount) {
                val textView = rowLayout.getChildAt(colIndex) as android.widget.TextView
                textView.background = if (textView.text == selectedMood) {
                    requireContext().getDrawable(android.R.drawable.btn_default_small)
                } else {
                    requireContext().getDrawable(android.R.drawable.btn_default_small)
                }
            }
        }
    }

    private fun showAddMoodDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_mood, null)
        val etMoodNote = dialogView.findViewById<EditText>(R.id.et_mood_note)
        val tvDate = dialogView.findViewById<TextView>(R.id.tv_selected_date)
        val tvTime = dialogView.findViewById<TextView>(R.id.tv_selected_time)
        val tvMood = dialogView.findViewById<TextView>(R.id.tv_selected_mood)

        // Set current values
        tvDate.text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(selectedDate.time)
        tvTime.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(selectedTime.time)
        tvMood.text = selectedMood

        AlertDialog.Builder(requireContext())
            .setTitle("Add Mood Entry")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val note = etMoodNote.text.toString().trim()
                val moodEntry = MoodEntry(
                    id = System.currentTimeMillis(),
                    mood = selectedMood,
                    note = note,
                    date = selectedDate.timeInMillis,
                    time = selectedTime.timeInMillis
                )
                addMoodEntry(moodEntry)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDatePicker() {
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                selectedDate.set(year, month, dayOfMonth)
                binding.tvCurrentDate.text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(selectedDate.time)
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedTime.set(Calendar.MINUTE, minute)
                binding.tvCurrentTime.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(selectedTime.time)
            },
            selectedTime.get(Calendar.HOUR_OF_DAY),
            selectedTime.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun showDeleteConfirmation(moodEntry: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                deleteMoodEntry(moodEntry)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addMoodEntry(moodEntry: MoodEntry) {
        moodEntries.add(0, moodEntry) // Add to beginning for newest first
        saveMoodEntries()
        moodAdapter.notifyItemInserted(0)
        updateMoodStats()
        Toast.makeText(context, "Mood entry added successfully", Toast.LENGTH_SHORT).show()
    }

    private fun deleteMoodEntry(moodEntry: MoodEntry) {
        val index = moodEntries.indexOfFirst { it.id == moodEntry.id }
        if (index != -1) {
            moodEntries.removeAt(index)
            saveMoodEntries()
            moodAdapter.notifyItemRemoved(index)
            updateMoodStats()
            Toast.makeText(context, "Mood entry deleted successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveMoodEntries() {
        sharedPrefs.saveMoodEntries(moodEntries)
    }

    private fun loadMoodEntries() {
        moodEntries = sharedPrefs.loadMoodEntries().toMutableList()
        moodAdapter.updateMoodEntries(moodEntries)
        updateMoodStats()
    }

    private fun updateMoodStats() {
        if (moodEntries.isEmpty()) {
            binding.tvMoodStats.text = "No mood entries yet"
            return
        }

        val recentEntries = moodEntries.take(7) // Last 7 entries
        val positiveMoods = recentEntries.count { mood ->
            mood.mood in listOf("😊", "😄", "😍", "🥰", "😘", "😎", "🤗", "😌")
        }
        
        binding.tvMoodStats.text = "Recent Mood: ${moodEntries.firstOrNull()?.mood ?: "No entries"}\n" +
                "Positive days: $positiveMoods/7"
    }

    private fun showMoodChart() {
        val chartFragment = MoodChartFragment()
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, chartFragment)
            .addToBackStack(null)
            .commit()
    }

    private fun shareMoodSummary() {
        if (moodEntries.isEmpty()) {
            Toast.makeText(context, "No mood entries to share", Toast.LENGTH_SHORT).show()
            return
        }

        val recentEntries = moodEntries.take(7)
        val summary = "My Mood Journal Summary:\n\n" +
                recentEntries.joinToString("\n") { entry ->
                    val date = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(entry.date))
                    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(entry.time))
                    "$date $time - ${entry.mood} ${entry.note.takeIf { it.isNotEmpty() } ?: ""}"
                }

        val intent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, summary)
        }
        startActivity(android.content.Intent.createChooser(intent, "Share Mood Summary"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

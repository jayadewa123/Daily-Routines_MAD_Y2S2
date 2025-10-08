package com.madlab.wellnessapp.ui.habits

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.madlab.wellnessapp.R
import com.madlab.wellnessapp.databinding.FragmentHabitsBinding
import com.madlab.wellnessapp.utils.SharedPreferencesHelper

class HabitsFragment : Fragment() {

    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    private lateinit var habitsAdapter: HabitsAdapter
    private lateinit var sharedPrefs: SharedPreferencesHelper
    private var habitsList = mutableListOf<Habit>()

    class HabitsFragment : Fragment() {
        private lateinit var db: AppDatabase
        private lateinit var repository: HabitRepository
        private lateinit var habitList: MutableList<HabitEntity>

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)

            db = AppDatabase.getDatabase(requireContext())
            repository = HabitRepository(db.habitDao())

            lifecycleScope.launch {
                repository.allHabits.collect { habits ->
                    habitList = habits.toMutableList()
                    // Update RecyclerView adapter here
                }
            }

            // Example: Add new habit
            binding.addHabitButton.setOnClickListener {
                val name = binding.habitName.text.toString()
                val goal = binding.habitGoal.text.toString()
                lifecycleScope.launch(Dispatchers.IO) {
                    repository.insert(HabitEntity(name = name, goal = goal))
                }
            }
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPrefs = SharedPreferencesHelper(requireContext())
        setupRecyclerView()
        loadHabits()
        setupClickListeners()
        updateProgress()
    }

    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(
            habits = habitsList,
            onHabitClick = { habit -> toggleHabitCompletion(habit) },
            onHabitEdit = { habit -> showEditHabitDialog(habit) },
            onHabitDelete = { habit -> showDeleteConfirmation(habit) }
        )
        
        binding.recyclerViewHabits.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<EditText>(R.id.et_habit_name)
        val etHabitGoal = dialogView.findViewById<EditText>(R.id.et_habit_goal)

        AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val goal = etHabitGoal.text.toString().trim()
                
                if (name.isNotEmpty()) {
                    val newHabit = Habit(
                        id = System.currentTimeMillis(),
                        name = name,
                        goal = goal.ifEmpty { "1" },
                        completed = false,
                        date = System.currentTimeMillis()
                    )
                    addHabit(newHabit)
                } else {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<EditText>(R.id.et_habit_name)
        val etHabitGoal = dialogView.findViewById<EditText>(R.id.et_habit_goal)
        
        etHabitName.setText(habit.name)
        etHabitGoal.setText(habit.goal)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val goal = etHabitGoal.text.toString().trim()
                
                if (name.isNotEmpty()) {
                    val updatedHabit = habit.copy(
                        name = name,
                        goal = goal.ifEmpty { "1" }
                    )
                    updateHabit(updatedHabit)
                } else {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmation(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                deleteHabit(habit)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addHabit(habit: Habit) {
        habitsList.add(habit)
        saveHabits()
        habitsAdapter.notifyItemInserted(habitsList.size - 1)
        updateProgress()
        Toast.makeText(context, "Habit added successfully", Toast.LENGTH_SHORT).show()
    }

    private fun updateHabit(habit: Habit) {
        val index = habitsList.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habitsList[index] = habit
            saveHabits()
            habitsAdapter.notifyItemChanged(index)
            Toast.makeText(context, "Habit updated successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteHabit(habit: Habit) {
        val index = habitsList.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habitsList.removeAt(index)
            saveHabits()
            habitsAdapter.notifyItemRemoved(index)
            updateProgress()
            Toast.makeText(context, "Habit deleted successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleHabitCompletion(habit: Habit) {
        val index = habitsList.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habitsList[index] = habit.copy(completed = !habit.completed)
            saveHabits()
            habitsAdapter.notifyItemChanged(index)
            updateProgress()
        }
    }

    private fun saveHabits() {
        sharedPrefs.saveHabits(habitsList)
    }

    private fun loadHabits() {
        habitsList = sharedPrefs.loadHabits().toMutableList()
        habitsAdapter.updateHabits(habitsList)
    }

    private fun updateProgress() {
        val completedHabits = habitsList.count { it.completed }
        val totalHabits = habitsList.size
        
        if (totalHabits > 0) {
            val progress = (completedHabits * 100) / totalHabits
            binding.progressBarHabits.progress = progress
            binding.tvProgressText.text = "Today's Progress: $completedHabits/$totalHabits habits completed"
            binding.tvProgressPercentage.text = "$progress%"
        } else {
            binding.progressBarHabits.progress = 0
            binding.tvProgressText.text = "No habits yet. Add your first habit!"
            binding.tvProgressPercentage.text = "0%"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

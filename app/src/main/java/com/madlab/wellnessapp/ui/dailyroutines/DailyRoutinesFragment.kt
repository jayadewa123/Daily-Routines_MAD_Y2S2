package com.madlab.wellnessapp.ui.dailyroutines

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.madlab.wellnessapp.MainActivity
import com.madlab.wellnessapp.R
import com.madlab.wellnessapp.databinding.FragmentDailyRoutinesBinding

class DailyRoutinesFragment : Fragment() {

    private var _binding: FragmentDailyRoutinesBinding? = null   // view binding object
    private val binding get() = _binding!! //Non-null binding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDailyRoutinesBinding.inflate(inflater, container, false) //Inflate layout
        return binding.root //return root view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView() //load routine list
        setupClickListeners() //setup button clicks
    }

    private fun setupRecyclerView() {
        //daily routine list items
        val routines = listOf(
            RoutineItem(
                title = "Hydration",
                description = "Drink 8–10 glasses (2–3L) of water daily, one glass after waking up. Prevents dehydration, headaches, fatigue, kidney issues, and supports digestion.",
                icon = R.drawable.ic_water,
                color = R.color.primary_dark,
                tips = listOf("Start your day with a glass of water", "Keep a water bottle nearby", "Set hourly reminders")
            ),
            RoutineItem(
                title = "Physical Activity",
                description = "Walk 8,000–10,000 steps or do 30 mins exercise daily. Improves heart health, mood, and energy; prevents obesity and chronic disease.",
                icon = R.drawable.ic_exercise,
                color = R.color.accent_brown,
                tips = listOf("Take the stairs", "Park farther away", "Use a fitness tracker")
            ),
            RoutineItem(
                title = "Stress Management",
                description = "Practice 10–15 mins meditation/mindfulness daily. Reduces stress, improves focus, sleep, and emotional balance.",
                icon = R.drawable.ic_meditation,
                color = R.color.success_green,
                tips = listOf("Try guided meditation apps", "Practice deep breathing", "Find a quiet space")
            ),
            RoutineItem(
                title = "Balanced Diet",
                description = "Eat 3 healthy meals (fruits, veggies, protein, whole grains). Avoid junk food and overeating. Supports immunity and prevents disease.",
                icon = R.drawable.ic_nutrition,
                color = R.color.warning_orange,
                tips = listOf("Plan meals in advance", "Include colorful vegetables", "Limit processed foods")
            ),
            RoutineItem(
                title = "Sleep & Digital Detox",
                description = "Get 7–8 hours of sleep. Limit screens/caffeine before bed. Boosts focus, memory, mood, and immunity.",
                icon = R.drawable.ic_sleep,
                color = R.color.error_red,
                tips = listOf("Create a bedtime routine", "Avoid screens 1 hour before bed", "Keep bedroom cool and dark")
            )
        )
        //adapter for recyclerView
        val adapter = RoutinesAdapter(routines)
        binding.recyclerViewRoutines.apply {
            layoutManager = LinearLayoutManager(context) //vertical list
            this.adapter = adapter
        }
    }

    private fun setupClickListeners() {
        // Quick action buttons - Navigate to other pages
        binding.btnWaterReminder.setOnClickListener {
            // Navigate to settings page (water reminder settings)
            navigateToSettings()
        }
        
        binding.btnHabitTracker.setOnClickListener {
            // Navigate to habit tracker page
            navigateToHabits()
        }
        
        binding.btnMoodCheck.setOnClickListener {
            // Navigate to mood journal page
            navigateToMood()
        }
        
        // Progress indicators
        binding.progressWater.setOnClickListener {
            // Show water intake dialog
            showWaterIntakeDialog()
        }
        
        binding.progressSteps.setOnClickListener {
            // Show steps goal dialog
            showStepsDialog()
        }
        
        // Daily tips
        binding.btnDailyTip.setOnClickListener {
            // Show random health tip
            showDailyTip()
        }
        
        // Emergency contacts
        binding.btnEmergencyInfo.setOnClickListener {
            // Show emergency health info
            showEmergencyInfo()
        }
    }

    private fun navigateToSettings() {
        // Switch to settings tab
        (requireActivity() as MainActivity).switchToTab(3) // Settings is tab 3
    }

    private fun navigateToHabits() {
        // Switch to habits tab
        (requireActivity() as MainActivity).switchToTab(1) // Habits is tab 1
    }

    private fun navigateToMood() {
        // Switch to mood tab
        (requireActivity() as MainActivity).switchToTab(2) // Mood is tab 2
    }

    private fun showWaterIntakeDialog() {
        // Show water reminder dialog
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("💧 Water Intake")
            .setMessage("You've had 6/8 glasses today. Keep hydrating for better health!")
            .setPositiveButton("Add Glass", null)
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showStepsDialog() {
        // Show steps progress dialog
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("🚶 Steps Progress")
            .setMessage("You've walked 7,500/10,000 steps today. Great progress!")
            .setPositiveButton("View Details", null)
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showDailyTip() {
        // Show random health tip
        val tips = listOf(
            "💡 Did you know? Drinking water before meals can help with portion control and weight management.",
            "🏃‍♂️ Tip: Take the stairs instead of elevators to add more steps to your day!",
            "🧘‍♀️ Remember: Just 10 minutes of meditation daily can significantly reduce stress levels.",
            "🥗 Healthy tip: Include colorful vegetables in every meal for better nutrition.",
            "😴 Sleep tip: Avoid screens 1 hour before bedtime for better sleep quality."
        )
        val randomTip = tips.random()
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Daily Health Tip")
            .setMessage(randomTip)
            .setPositiveButton("Thanks!", null)
            .show()
    }

    private fun showEmergencyInfo() {
        // Show emergency contacts info
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("🚨 Emergency Information")
            .setMessage("Emergency: 911\nPoison Control: 1-800-222-1222\n\nKeep emergency contacts handy for quick access during health emergencies.")
            .setPositiveButton("Save Contacts", null)
            .setNegativeButton("Close", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null   // Clear binding when view destroyed
    }
}

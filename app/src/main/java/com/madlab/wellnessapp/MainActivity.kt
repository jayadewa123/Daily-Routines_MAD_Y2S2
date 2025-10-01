package com.madlab.wellnessapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.madlab.wellnessapp.databinding.ActivityMainBinding
import com.madlab.wellnessapp.ui.dailyroutines.DailyRoutinesFragment
import com.madlab.wellnessapp.ui.habits.HabitsFragment
import com.madlab.wellnessapp.ui.mood.MoodJournalFragment
import com.madlab.wellnessapp.ui.settings.SettingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupBottomNavigation()
        
        // Set default fragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DailyRoutinesFragment())
                .commit()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_daily_routines -> DailyRoutinesFragment()
                R.id.nav_habits -> HabitsFragment()
                R.id.nav_mood -> MoodJournalFragment()
                R.id.nav_settings -> SettingsFragment()
                else -> DailyRoutinesFragment()
            }
            
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
            
            true
        }
    }

    fun switchToTab(tabIndex: Int) {
        val menuId = when (tabIndex) {
            0 -> R.id.nav_daily_routines
            1 -> R.id.nav_habits
            2 -> R.id.nav_mood
            3 -> R.id.nav_settings
            else -> R.id.nav_daily_routines
        }
        binding.bottomNavigation.selectedItemId = menuId
    }
}

package com.madlab.wellnessapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.madlab.wellnessapp.ui.habits.Habit
import com.madlab.wellnessapp.ui.mood.MoodEntry

class SharedPreferencesHelper(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "wellness_app_prefs"
        private const val KEY_HABITS = "habits"
        private const val KEY_MOOD_ENTRIES = "mood_entries"
        private const val KEY_WATER_INTAKE = "water_intake"
        private const val KEY_WATER_GOAL = "water_goal"
        private const val KEY_WATER_REMINDER_INTERVAL = "water_reminder_interval"
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_FIRST_LAUNCH = "first_launch"
    }

    // Habits Management
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPreferences.edit().putString(KEY_HABITS, json).apply()
    }

    fun loadHabits(): List<Habit> {
        val json = sharedPreferences.getString(KEY_HABITS, null) ?: return emptyList()
        val type = object : TypeToken<List<Habit>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    // Mood Entries Management
    fun saveMoodEntries(moodEntries: List<MoodEntry>) {
        val json = gson.toJson(moodEntries)
        sharedPreferences.edit().putString(KEY_MOOD_ENTRIES, json).apply()
    }

    fun loadMoodEntries(): List<MoodEntry> {
        val json = sharedPreferences.getString(KEY_MOOD_ENTRIES, null) ?: return emptyList()
        val type = object : TypeToken<List<MoodEntry>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    // Water Intake Management
    fun setWaterIntake(glasses: Int) {
        sharedPreferences.edit().putInt(KEY_WATER_INTAKE, glasses).apply()
    }

    fun getWaterIntake(): Int {
        return sharedPreferences.getInt(KEY_WATER_INTAKE, 0)
    }

    fun setWaterGoal(glasses: Int) {
        sharedPreferences.edit().putInt(KEY_WATER_GOAL, glasses).apply()
    }

    fun getWaterGoal(): Int {
        return sharedPreferences.getInt(KEY_WATER_GOAL, 8)
    }

    // Water Reminder Settings
    fun setWaterReminderInterval(intervalMinutes: Int) {
        sharedPreferences.edit().putInt(KEY_WATER_REMINDER_INTERVAL, intervalMinutes).apply()
    }

    fun getWaterReminderInterval(): Int {
        return sharedPreferences.getInt(KEY_WATER_REMINDER_INTERVAL, 60)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
    }

    fun getNotificationsEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
    }

    // User Preferences
    fun setUserName(name: String) {
        sharedPreferences.edit().putString(KEY_USER_NAME, name).apply()
    }

    fun getUserName(): String {
        return sharedPreferences.getString(KEY_USER_NAME, "") ?: ""
    }

    fun setFirstLaunch(isFirstLaunch: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_FIRST_LAUNCH, isFirstLaunch).apply()
    }

    fun isFirstLaunch(): Boolean {
        return sharedPreferences.getBoolean(KEY_FIRST_LAUNCH, true)
    }

    // Reset all data
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }

    // Reset daily data (water intake, habits completion)
    fun resetDailyData() {
        sharedPreferences.edit()
            .remove(KEY_WATER_INTAKE)
            .apply()
        
        // Reset habit completion status
        val habits = loadHabits()
        val resetHabits = habits.map { it.copy(completed = false) }
        saveHabits(resetHabits)
    }

    // Get user statistics
    fun getUserStats(): UserStats {
        val habits = loadHabits()
        val moodEntries = loadMoodEntries()
        val waterIntake = getWaterIntake()
        val waterGoal = getWaterGoal()

        val completedHabits = habits.count { it.completed }
        val totalHabits = habits.size
        val habitProgress = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0

        val waterProgress = if (waterGoal > 0) (waterIntake * 100) / waterGoal else 0

        val recentMoods = moodEntries.take(7)
        val positiveMoods = recentMoods.count { mood ->
            mood.mood in listOf("😊", "😄", "😍", "🥰", "😘", "😎", "🤗", "😌")
        }
        val db = AppDatabase.getDatabase(context)

// Insert water
        val water = WaterEntity(glasses = 3)
        db.waterDao().insertWater(water)

// Get today's water
        val todayWater = db.waterDao().getAllWater().firstOrNull()?.glasses ?: 0


        return UserStats(
            habitProgress = habitProgress,
            waterProgress = waterProgress,
            moodScore = if (recentMoods.isNotEmpty()) (positiveMoods * 100) / recentMoods.size else 0,
            totalHabits = totalHabits,
            completedHabits = completedHabits,
            waterIntake = waterIntake,
            waterGoal = waterGoal,
            moodEntriesCount = moodEntries.size
        )
    }

    data class UserStats(
        val habitProgress: Int,
        val waterProgress: Int,
        val moodScore: Int,
        val totalHabits: Int,
        val completedHabits: Int,
        val waterIntake: Int,
        val waterGoal: Int,
        val moodEntriesCount: Int
    )
}

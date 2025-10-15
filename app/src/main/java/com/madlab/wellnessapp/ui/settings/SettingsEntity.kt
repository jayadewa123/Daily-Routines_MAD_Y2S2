package com.madlab.wellnessapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val waterGoal: Int = 8,
    val waterReminderInterval: Int = 60,
    val notificationsEnabled: Boolean = true,
    val userName: String = ""
)

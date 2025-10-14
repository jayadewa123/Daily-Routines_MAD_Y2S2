package com.madlab.wellnessapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water")
data class WaterEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val glasses: Int,
    val timestamp: Long = System.currentTimeMillis()
)

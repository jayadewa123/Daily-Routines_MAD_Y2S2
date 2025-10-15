package com.madlab.wellnessapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MoodDao {
    @Insert
    suspend fun insertMood(mood: MoodEntity)

    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    suspend fun getAllMoods(): List<MoodEntity>

    @Query("DELETE FROM mood_entries")
    suspend fun clearAll()
}

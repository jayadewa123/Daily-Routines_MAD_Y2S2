package com.madlab.wellnessapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface WaterDao {
    @Insert
    suspend fun insertWater(water: WaterEntity)

    @Query("SELECT * FROM water ORDER BY timestamp DESC")
    suspend fun getAllWater(): List<WaterEntity>

    @Query("DELETE FROM water")
    suspend fun clearAll()
}

package com.madlab.wellnessapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WaterEntity::class, SettingsEntity::class, HabitEntity::class, MoodEntity::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun waterDao(): WaterDao
    abstract fun settingsDao(): SettingsDao
    abstract fun habitDao(): HabitDao
    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wellness_app_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

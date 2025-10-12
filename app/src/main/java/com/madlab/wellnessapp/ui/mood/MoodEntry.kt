package com.madlab.wellnessapp.ui.mood

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class MoodEntry(
    val id: Long,
    val mood: String,
    val note: String,
    val date: Long,
    val time: Long
) : Parcelable

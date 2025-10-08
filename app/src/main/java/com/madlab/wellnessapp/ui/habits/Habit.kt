package com.madlab.wellnessapp.ui.habits

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Habit(
    val id: Long,
    val name: String,
    val goal: String,
    val completed: Boolean,
    val date: Long
) : Parcelable

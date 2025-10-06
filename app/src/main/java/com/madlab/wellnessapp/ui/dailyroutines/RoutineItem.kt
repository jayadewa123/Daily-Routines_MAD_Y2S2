package com.madlab.wellnessapp.ui.dailyroutines

data class RoutineItem(
    val title: String,
    val description: String,
    val icon: Int,
    val color: Int,
    val tips: List<String>
)

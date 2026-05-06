package com.example.mygymbroapp.model

data class SavedRoutine(
    val id: String,
    val dayIndex: Int,
    val station: String,
    val muscleGroup: String,
    val goal: String,
    val oneRM: Float,
    val unit: String,
    val roundingFactor: Float,
    val savedAt: Long,
    val highlightedWeek: Int = -1,
    val notes: List<String> = emptyList()
)

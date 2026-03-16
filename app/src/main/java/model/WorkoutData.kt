package com.example.mygymbroapp.model

data class SetData(
    val weight: Float,
    val reps: Int
)

data class WorkoutData(
    val exercise: String,
    val sets: List<SetData>
)
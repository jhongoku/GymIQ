package com.example.mygymbroapp.model

data class SetData(
    val weight: Float,
    val reps: Int
)

data class WorkoutData(
    val exercise: String,
    val sets: List<SetData>
)
data class CompletedWorkout(
    val dayIndex: Int,
    val exercises: List<Exercise>,
    val timestamp: Long = System.currentTimeMillis(),
    val score: Int = 0
)
data class ComparisonPoint(
    val date: Long,
    val maxWeight: Float,
    val maxReps: Int
)
package com.example.mygymbroapp.model

data class ActiveWorkout(
    val exercises: List<Exercise>,
    val currentExerciseIndex: Int = 0,
    val currentSetIndex: Int = 0
)
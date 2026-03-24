package com.example.mygymbroapp

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.mygymbroapp.model.DayPlan
import com.example.mygymbroapp.model.WeekEvent
import com.example.mygymbroapp.model.*
import com.example.mygymbroapp.R
import androidx.compose.runtime.mutableStateOf
import com.example.mygymbroapp.model.WorkoutData
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


class GymViewModel : ViewModel() {

    val appConfig = AppConfig(
        appName = "GymBroApp",
        logoRes = R.drawable.ic_launcher_foreground
    )

    var timeline = mutableStateListOf<WeekEvent>()
        private set
    var currentWorkout: WorkoutData? by mutableStateOf(null)
        private set
    var selectedDay: Int by mutableStateOf(0)
        private set

    var currentExerciseIndex: Int by mutableStateOf(0)
        private set

    fun getCurrentExercise(): WorkoutData? {
        return currentWorkout
    }
    fun moveToNextSet(): Boolean {

        val workout = currentWorkout ?: return false

        return if (currentSetIndexVM < workout.sets.lastIndex) {
            currentSetIndexVM++
            true
        } else {
            false
        }
    }
    fun moveToNextExercise(): Boolean {
        // ⚠️ Por ahora no manejamos múltiples ejercicios
        return false
    }
    fun advanceWorkout(): Boolean {

        // intenta avanzar set
        if (moveToNextSet()) return true

        // si no puede, intenta cambiar ejercicio
        if (moveToNextExercise()) return true

        // si no hay más, terminó
        return false
    }

    var currentSetIndexVM: Int by mutableStateOf(0)
        private set

    fun addOrUpdateEvent(
        selectedDay: Int,
        exerciseName: String,
        workoutSets: List<SetData>,
        insertIndex: Int,
        isRest: Boolean
    ) {

        val existingEventIndex = timeline.indexOfFirst {
            it.dayIndex == selectedDay
        }

        val existingEvent = if (existingEventIndex != -1) {
            timeline[existingEventIndex]
        } else null

        if (existingEvent != null) {

            if (isRest) {
                existingEvent.exercises.clear()
                existingEvent.exercises.add(
                    Exercise(
                        name = "Descanso",
                        sets = emptyList()
                    )
                )
            } else {

                val newExercise = Exercise(
                    name = exerciseName,
                    sets = workoutSets
                )

                if (insertIndex >= 0 && insertIndex < existingEvent.exercises.size) {
                    existingEvent.exercises[insertIndex] = newExercise
                } else {
                    existingEvent.exercises.add(newExercise)
                }
            }

        } else {

            val newEvent = WeekEvent(
                dayIndex = selectedDay,
                type = EventType.TRAINING,
                exercises = if (isRest) {
                    mutableListOf(
                        Exercise(
                            name = "Descanso",
                            sets = emptyList()
                        )
                    )
                } else {
                    mutableListOf(
                        Exercise(
                            name = exerciseName,
                            sets = workoutSets
                        )
                    )
                }
            )

            if (insertIndex >= 0) {
                timeline.add(insertIndex, newEvent)
            } else {
                timeline.add(newEvent)
            }
        }
    }

    fun setWorkout(workout: WorkoutData) {
        currentWorkout = workout
    }

    fun resetTrainingState() {
        currentExerciseIndex = 0
        currentSetIndexVM = 0
    }
}
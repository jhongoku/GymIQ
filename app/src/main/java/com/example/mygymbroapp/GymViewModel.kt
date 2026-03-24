package com.example.mygymbroapp

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.mygymbroapp.model.DayPlan
import com.example.mygymbroapp.model.WeekEvent
import com.example.mygymbroapp.model.*
import com.example.mygymbroapp.R

class GymViewModel : ViewModel() {

    val appConfig = AppConfig(
        appName = "GymBroApp",
        logoRes = R.drawable.ic_launcher_foreground
    )

    var timeline = mutableStateListOf<WeekEvent>()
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
}
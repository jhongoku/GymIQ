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
import com.example.mygymbroapp.model.ActiveWorkout
import com.example.mygymbroapp.ui.screens.analyzeProgress


class GymViewModel : ViewModel() {

    val appConfig = AppConfig(
        appName = "GymBroApp",
        logoRes = R.drawable.ic_launcher_foreground
    )

    var timeline = mutableStateListOf<WeekEvent>()
        private set
    var workoutHistory = mutableStateListOf<CompletedWorkout>()
        private set
    var currentWorkout: WorkoutData? by mutableStateOf(null)
        private set
    var activeWorkout: ActiveWorkout? by mutableStateOf(null)
        private set
    var selectedDay: Int by mutableStateOf(0)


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

                // 🚫 FILTRAR EJERCICIOS VACÍOS
                if (exerciseName.isBlank() && !isRest) return

                val newExercise = Exercise(
                    name = exerciseName,
                    sets = workoutSets.filter { it.reps > 0 || it.weight > 0f }
                )

                if (insertIndex >= 0) {

                    if (insertIndex < existingEvent.exercises.size) {
                        // ✅ reemplazar correctamente
                        existingEvent.exercises[insertIndex] = newExercise
                    } else {
                        // ⚠️ evitar duplicados forzando último índice válido
                        existingEvent.exercises.add(newExercise)
                    }

                } else {
                    // ✅ nuevo ejercicio real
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
    fun startWorkoutFromEvent(dayIndex: Int) {

        val event = timeline.find { it.dayIndex == dayIndex }

        if (event == null || event.exercises.isEmpty()) {
            activeWorkout = null
            return
        }

        activeWorkout = ActiveWorkout(
            exercises = event.exercises,
            currentExerciseIndex = 0,
            currentSetIndex = 0
        )

        if (event.type == EventType.REST) {
            activeWorkout = null
            return
        }

        activeWorkout = ActiveWorkout(
            exercises = event.exercises,
            currentExerciseIndex = 0,
            currentSetIndex = 0
        )
    }

    fun moveToNextStep(): Boolean {

        val workout = activeWorkout ?: return false

        val currentExercise = workout.exercises.getOrNull(workout.currentExerciseIndex)
            ?: return false

        return if (workout.currentSetIndex < currentExercise.sets.lastIndex) {

            activeWorkout = workout.copy(
                currentSetIndex = workout.currentSetIndex + 1
            )
            true

        } else if (workout.currentExerciseIndex < workout.exercises.lastIndex) {

            activeWorkout = workout.copy(
                currentExerciseIndex = workout.currentExerciseIndex + 1,
                currentSetIndex = 0
            )
            true

        } else {

            // 🔥 GUARDAR ENTRENAMIENTO COMPLETADO
            val workout = activeWorkout

            if (workout != null) {
                // 🔥 CALCULAR SCORE DEL ENTRENAMIENTO
                val comparisonData = getComparisonData(selectedDay)

                val previousData = comparisonData.map {
                    Triple(it.date, it.maxWeight, it.maxReps)
                }

// 🔥 AGREGAR ENTRENAMIENTO ACTUAL
                var currentMaxWeight = 0f
                var currentMaxReps = 0

                workout.exercises.forEach { exercise ->

                    val isRest = exercise.name.lowercase() == "descanso"
                    if (isRest) return@forEach

                    exercise.sets.forEach { set ->

                        if (set.weight > currentMaxWeight) {
                            currentMaxWeight = set.weight
                        }

                        if (set.reps > currentMaxReps) {
                            currentMaxReps = set.reps
                        }
                    }
                }

                val currentData = Triple(
                    System.currentTimeMillis(),
                    currentMaxWeight,
                    currentMaxReps
                )

                val dataForAnalysis = previousData + currentData

                val analysisResult = analyzeProgress(dataForAnalysis)

// 🔥 GUARDAR CON SCORE
                workoutHistory.add(
                    CompletedWorkout(
                        dayIndex = selectedDay,
                        exercises = workout.exercises.map { exercise ->
                            exercise.copy(
                                sets = exercise.sets.map { set ->
                                    set.copy()
                                }
                            )
                        },
                        score = analysisResult.score
                    )
                )

                println("HISTORIAL SIZE: ${workoutHistory.size}")
                println(getComparisonData(selectedDay))

// 🔥 NUEVO (AQUÍ EXACTO)
                println("SCORE HISTORY: ${getScoreHistory(selectedDay)}")
            }

            false
        }
    }
    // 🔥 INICIAR DESDE EJERCICIO SELECCIONADO (FASE 3)
    fun startFromExercise(index: Int, newList: List<Exercise>) {

        val workout = activeWorkout ?: return

        activeWorkout = workout.copy(
            exercises = newList,
            currentExerciseIndex = index,
            currentSetIndex = 0
        )
    }

    fun getComparisonData(day: Int): List<ComparisonPoint> {



        return workoutHistory
            .filter { it.dayIndex == day }
            .sortedBy { it.timestamp }
            .takeLast(4)
            .map { workout ->

                var maxWeight = 0f
                var maxReps = 0

                workout.exercises.forEach { exercise ->

                    val isRest = exercise.name.lowercase() == "descanso"
                    if (isRest) return@forEach

                    exercise.sets.forEach { set ->

                        if (set.weight > maxWeight) {
                            maxWeight = set.weight
                        }

                        if (set.reps > maxReps) {
                            maxReps = set.reps
                        }
                    }
                }

                ComparisonPoint(
                    date = workout.timestamp,
                    maxWeight = maxWeight,
                    maxReps = maxReps
                )
            }
    }
    fun getScoreHistory(day: Int): List<Pair<Long, Int>> {
        fun getWeeklySummary(day: Int): String {
            fun getWeeklySummary(day: Int): String {

                val scores = workoutHistory
                    .filter { it.dayIndex == day }
                    .sortedBy { it.timestamp }
                    .map { it.score }

                if (scores.size < 2) {
                    return "Aún no hay suficientes datos para un resumen semanal."
                }

                val first = scores.first()
                val last = scores.last()
                val diff = last - first

                return when {
                    diff > 15 ->
                        "Tu rendimiento ha mejorado significativamente esta semana. Sigue así."

                    diff > 5 ->
                        "Hay una mejora progresiva en tu rendimiento. Buen trabajo."

                    diff < -10 ->
                        "Tu rendimiento ha disminuido esta semana. Considera descansar o ajustar carga."

                    else ->
                        "Tu rendimiento se mantiene estable. Puedes aumentar ligeramente la intensidad."
                }
            }

            val scores = workoutHistory
                .filter { it.dayIndex == day }
                .sortedBy { it.timestamp }
                .map { it.score }

            if (scores.size < 2) {
                return "Aún no hay suficientes datos para un resumen semanal."
            }

            val first = scores.first()
            val last = scores.last()
            val diff = last - first

            return when {
                diff > 15 ->
                    "Tu rendimiento ha mejorado significativamente esta semana. Sigue así."

                diff > 5 ->
                    "Hay una mejora progresiva en tu rendimiento. Buen trabajo."

                diff < -10 ->
                    "Tu rendimiento ha disminuido esta semana. Considera descansar o ajustar carga."

                else ->
                    "Tu rendimiento se mantiene estable. Puedes aumentar ligeramente la intensidad."
            }
        }

        return workoutHistory
            .filter { it.dayIndex == day }
            .sortedBy { it.timestamp }
            .map { workout ->
                Pair(workout.timestamp, workout.score)
            }
    }

}
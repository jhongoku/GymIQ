package com.example.mygymbroapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mygymbroapp.R
import com.example.mygymbroapp.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import android.content.SharedPreferences



class GymViewModel : ViewModel() {
    enum class Trend {
        UP, DOWN, SAME
    }

    data class AnalysisResult(
        val weightTrend: Trend,
        val repsTrend: Trend,
        val message: String,
        val score: Int,
        val level: String,
        val insight: String
    )

    fun analyzeProgress(data: List<Triple<Long, Float, Int>>): AnalysisResult {

        if (data.size < 2) {
            return AnalysisResult(
                Trend.SAME,
                Trend.SAME,
                "No hay suficientes datos",
                0,
                "Sin datos",
                "Entrena al menos dos veces para obtener análisis inteligente."
            )
        }

        // 🔥 ANÁLISIS MULTI-SESIÓN

        val weights = data.map { it.second }
        val reps = data.map { it.third }

// 📊 PROMEDIOS
        val avgWeight = weights.average()
        val avgReps = reps.average()

// 📈 DIFERENCIA TOTAL
        val weightDiff = weights.last() - weights.first()
        val repsDiff = reps.last() - reps.first()

// 📉 DETECCIÓN DE TENDENCIA REAL
        val weightTrend = when {
            weightDiff > 0 -> Trend.UP
            weightDiff < 0 -> Trend.DOWN
            else -> Trend.SAME
        }

        val repsTrend = when {
            repsDiff > 0 -> Trend.UP
            repsDiff < 0 -> Trend.DOWN
            else -> Trend.SAME
        }

// 🔁 CONSISTENCIA (si sube o baja constantemente)
        // 🔁 CONSISTENCIA REAL (peso + reps)
        val isWeightIncreasing = weights.zipWithNext().all { it.second >= it.first }
        val isWeightDecreasing = weights.zipWithNext().all { it.second <= it.first }

        val isRepsIncreasing = reps.zipWithNext().all { it.second >= it.first }
        val isRepsDecreasing = reps.zipWithNext().all { it.second <= it.first }

// 💀 DETECCIÓN CLAVE
        val isRealProgress = isWeightIncreasing && (isRepsIncreasing || reps.last() >= reps.first())
        val isFatigue = isWeightDecreasing && isRepsDecreasing
        val isOverload = isWeightIncreasing && isRepsDecreasing

// 🧠 MENSAJES INTELIGENTES
        val message = when {

            // ⚠️ PRIORIDAD 1 — SOBRECARGA (CRÍTICO)
            isOverload ->
                "Estás aumentando peso pero perdiendo repeticiones.\n" +
                        "Esto indica una sobrecarga progresiva.\n" +
                        "Reduce ligeramente el peso y estabiliza antes de seguir subiendo."

            // 🚨 PRIORIDAD 2 — FATIGA
            isFatigue ->
                "Tu rendimiento está disminuyendo de forma progresiva.\n" +
                        "Esto indica fatiga acumulada.\n" +
                        "Considera descansar o reducir la intensidad temporalmente."

            // 💀 PRIORIDAD 3 — PROGRESO REAL
            isRealProgress ->
                "Estás progresando de forma consistente en las últimas sesiones.\n" +
                        "Tu fuerza está aumentando de manera sólida.\n" +
                        "Sigue así, este es el mejor tipo de progreso."

            // 🚨 ESTANCAMIENTO
            weightTrend == Trend.SAME && repsTrend == Trend.SAME && data.size >= 3 ->
                "No hay cambios en múltiples sesiones.\n" +
                        "Esto indica estancamiento.\n" +
                        "Es momento de variar carga o repeticiones."

            // 💪 PROGRESO GENERAL
            weightTrend == Trend.UP || repsTrend == Trend.UP ->
                "Hay señales de mejora en tu rendimiento.\n" +
                        "Sigue progresando de forma controlada."

            else ->
                "Tu rendimiento se mantiene estable.\n" +
                        "Intenta aumentar ligeramente la intensidad en tu próxima sesión."
        }

        // 🧠 SCORE DE RENDIMIENTO
        var score = 70

        if (isRealProgress) score += 20
        if (isFatigue) score -= 25
        if (isOverload) score -= 15

        if (weightTrend == Trend.UP) score += 5
        if (repsTrend == Trend.UP) score += 5

// límites
        if (score > 100) score = 100
        if (score < 0) score = 0

// 🏷️ NIVEL
        val level = when {
            score >= 85 -> "Excelente"
            score >= 70 -> "Bueno"
            score >= 55 -> "Regular"
            else -> "Bajo"
        }
        // 🧠 INSIGHTS INTELIGENTES
        val insight = when {

            isOverload ->
                "Estás intentando aumentar peso demasiado rápido.\n" +
                        "Primero consolida repeticiones antes de seguir progresando."

            isFatigue ->
                "Tu rendimiento indica fatiga acumulada.\n" +
                        "Podrías beneficiarte de más descanso o una semana ligera."

            isRealProgress ->
                "Tu progreso es sólido y sostenible.\n" +
                        "Este es el enfoque correcto para ganar fuerza a largo plazo."

            weightTrend == Trend.SAME && repsTrend == Trend.SAME ->
                "Tu cuerpo ya se adaptó a este estímulo.\n" +
                        "Necesitas un nuevo desafío para seguir mejorando."

            else ->
                "Tu rendimiento es estable.\n" +
                        "Puedes ajustar ligeramente la intensidad para mejorar."
        }

        return AnalysisResult(weightTrend, repsTrend, message, score, level, insight)
    }

    val appConfig = AppConfig(
        appName = "GymIQ",
        defaultLogoRes = R.drawable.ic_launcher_foreground,
        defaultPrimaryColorHex = "#000000"
    )
    // 🔐 MONETIZACIÓN — ESTADO PREMIUM (FASE 4.3)
    var isPremiumUser by mutableStateOf(false)
        private set

    fun activatePremium() {
        isPremiumUser = true
    }

    fun deactivatePremium() {
        isPremiumUser = false
    }
    var userProfile by mutableStateOf(UserProfile())
        private set

    var timeline = mutableStateListOf<WeekEvent>()
        private set
    var workoutHistory = mutableStateListOf<CompletedWorkout>()
        private set
    var activeWorkout: ActiveWorkout? by mutableStateOf(null)
        private set
    var selectedDay: Int by mutableStateOf(0)
    private val gson = Gson()
    // 🔥 FIREBASE BASE — FASE 6.3 / PASO 2
    // Solo prepara acceso mínimo y seguro.
    // Todavía NO se usa para login, lectura ni escritura real.
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    // 🔥 FIREBASE BASE — FASE 6.3 / PASO 3
    // Verificación mínima y segura de disponibilidad de Firebase.
    // No hace login, no escribe datos y no cambia el flujo actual de la app.
        fun debugCheckFirebaseAvailability(): String {
            val authReady = try {
                firebaseAuth.app != null
            } catch (e: Exception) {
                false
            }
    
            val firestoreReady = try {
                firestore.app != null
            } catch (e: Exception) {
                false
            }
    
            return when {
                authReady && firestoreReady ->
                    "FirebaseAuth y FirebaseFirestore están disponibles"
    
                authReady && !firestoreReady ->
                    "FirebaseAuth disponible, FirebaseFirestore no disponible"
    
                !authReady && firestoreReady ->
                    "FirebaseFirestore disponible, FirebaseAuth no disponible"
    
                else ->
                    "Firebase no disponible"
            }
        }
    // 🔥 FIREBASE BASE — FASE 6.3 / PASO 4
    // Escritura mínima de prueba en Firestore
    // No afecta usuario, no reemplaza persistencia local
    fun debugWriteTestToFirestore() {

        val testData = hashMapOf(
            "message" to "GymIQ Firebase test OK",
            "timestamp" to System.currentTimeMillis()
        )

        firestore.collection("debug_test")
            .add(testData)
            .addOnSuccessListener { documentReference ->
                println("FIREBASE OK: Documento creado con ID ${documentReference.id}")
            }
            .addOnFailureListener { e ->
                println("FIREBASE ERROR: ${e.message}")
            }
    }
    // 🔥 FIREBASE BASE — FASE 6.3 / PASO 5
    // Guarda el perfil actual en Firestore sin reemplazar la persistencia local.
    fun saveUserProfileToFirestore() {

        val documentId = userProfile.idNumber.trim()

        if (documentId.isBlank()) {
            println("FIREBASE PROFILE ERROR: idNumber vacío, no se puede guardar el perfil.")
            return
        }

        val profileData = hashMapOf(
            "idNumber" to userProfile.idNumber,
            "name" to userProfile.name,
            "nickname" to userProfile.nickname,
            "imageUri" to userProfile.imageUri,
            "bodyWeight" to userProfile.bodyWeight,
            "height" to userProfile.height,
            "goal" to userProfile.goal,
            "gymId" to userProfile.gymId,
            "gymName" to userProfile.gymName,
            "gymPrimaryColorHex" to userProfile.gymPrimaryColorHex,
            "updatedAt" to System.currentTimeMillis()
        )

        firestore.collection("user_profiles")
            .document(documentId)
            .set(profileData, SetOptions.merge())
            .addOnSuccessListener {
                println("FIREBASE PROFILE OK: Perfil guardado correctamente para $documentId")
            }
            .addOnFailureListener { e ->
                println("FIREBASE PROFILE ERROR: ${e.message}")
            }
    }

    fun exportTimelineToJson(): String {
        return gson.toJson(timeline)
    }
    // 🔥 FIREBASE BASE — FASE 6.3 / PASO 6
    // Lee el perfil desde Firestore sin romper el respaldo local.
    fun loadUserProfileFromFirestore(
        idNumber: String,
        sharedPreferences: SharedPreferences
    ) {
        val documentId = idNumber.trim()

        if (documentId.isBlank()) {
            println("FIREBASE PROFILE READ ERROR: idNumber vacío, no se puede leer el perfil.")
            return
        }

        firestore.collection("user_profiles")
            .document(documentId)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    println("FIREBASE PROFILE READ: No existe perfil remoto para $documentId")
                    return@addOnSuccessListener
                }

                val remoteProfile = UserProfile(
                    idNumber = document.getString("idNumber") ?: "",
                    name = document.getString("name") ?: "",
                    nickname = document.getString("nickname") ?: "",
                    imageUri = document.getString("imageUri"),
                    bodyWeight = document.getString("bodyWeight") ?: "",
                    height = document.getString("height") ?: "",
                    goal = document.getString("goal") ?: "",
                    gymId = document.getString("gymId") ?: "",
                    gymName = document.getString("gymName") ?: "",
                    gymPrimaryColorHex = document.getString("gymPrimaryColorHex") ?: ""
                )

                userProfile = remoteProfile

                sharedPreferences.edit()
                    .putString("idNumber", remoteProfile.idNumber)
                    .putString("name", remoteProfile.name)
                    .putString("nickname", remoteProfile.nickname)
                    .putString("imageUri", remoteProfile.imageUri)
                    .putString("bodyWeight", remoteProfile.bodyWeight)
                    .putString("height", remoteProfile.height)
                    .putString("goal", remoteProfile.goal)
                    .putString("gymId", remoteProfile.gymId)
                    .putString("gymName", remoteProfile.gymName)
                    .putString("gymPrimaryColorHex", remoteProfile.gymPrimaryColorHex)
                    .apply()

                println("FIREBASE PROFILE READ OK: Perfil cargado correctamente para $documentId")
            }
            .addOnFailureListener { e ->
                println("FIREBASE PROFILE READ ERROR: ${e.message}")
            }
    }

    fun importTimelineFromJson(json: String) {
        if (json.isBlank()) return

        val type = object : TypeToken<List<WeekEvent>>() {}.type
        val savedTimeline: List<WeekEvent> = gson.fromJson(json, type) ?: emptyList()

        timeline.clear()
        timeline.addAll(savedTimeline)
    }

    fun exportWorkoutHistoryToJson(): String {
        return gson.toJson(workoutHistory)
    }

    fun importWorkoutHistoryFromJson(json: String) {
        if (json.isBlank()) return

        val type = object : TypeToken<List<CompletedWorkout>>() {}.type
        val savedHistory: List<CompletedWorkout> = gson.fromJson(json, type) ?: emptyList()

        workoutHistory.clear()
        workoutHistory.addAll(savedHistory)
    }

    fun addOrUpdateEvent(
        selectedDay: Int,
        exerciseName: String,
        workoutSets: List<SetData>,
        insertIndex: Int
    ) {

        if (exerciseName.isBlank()) return

        val filteredSets = workoutSets.filter { it.reps > 0 || it.weight > 0f }
        val newExercise = Exercise(
            name = exerciseName,
            sets = filteredSets
        )

        val existingEventIndex = timeline.indexOfFirst {
            it.dayIndex == selectedDay
        }

        val existingEvent = if (existingEventIndex != -1) {
            timeline[existingEventIndex]
        } else {
            null
        }

        if (existingEvent != null) {
            val updatedExercises = existingEvent.exercises.toMutableList()

            if (insertIndex >= 0 && insertIndex < updatedExercises.size) {
                updatedExercises[insertIndex] = newExercise
            } else {
                updatedExercises.add(newExercise)
            }

            timeline[existingEventIndex] = existingEvent.copy(
                type = EventType.TRAINING,
                exercises = updatedExercises
            )
        } else {
            val newEvent = WeekEvent(
                dayIndex = selectedDay,
                type = EventType.TRAINING,
                exercises = mutableListOf(newExercise)
            )

            timeline.add(newEvent)
        }
    }

    fun resetTrainingState() {
        activeWorkout = activeWorkout?.copy(
            currentExerciseIndex = 0,
            currentSetIndex = 0
        )
    }
    fun updateUserProfile(
        idNumber: String,
        name: String,
        nickname: String,
        imageUri: String?,
        bodyWeight: String,
        height: String,
        goal: String,
        gymId: String,
        gymName: String,
        gymPrimaryColorHex: String
    ) {
        userProfile = userProfile.copy(
            idNumber = idNumber,
            name = name,
            nickname = nickname,
            imageUri = imageUri,
            bodyWeight = bodyWeight,
            height = height,
            goal = goal,
            gymId = gymId,
            gymName = gymName,
            gymPrimaryColorHex = gymPrimaryColorHex
        )
    }
    fun loadUserProfile(
        idNumber: String,
        name: String,
        nickname: String,
        imageUri: String?,
        bodyWeight: String,
        height: String,
        goal: String,
        gymId: String,
        gymName: String,
        gymPrimaryColorHex: String
    ) {
        userProfile = UserProfile(
            idNumber = idNumber,
            name = name,
            nickname = nickname,
            imageUri = imageUri,
            bodyWeight = bodyWeight,
            height = height,
            goal = goal,
            gymId = gymId,
            gymName = gymName,
            gymPrimaryColorHex = gymPrimaryColorHex
        )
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
    fun updateCurrentSetReps(delta: Int) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex
        val setIndex = workout.currentSetIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        val currentSet = currentExercise.sets.getOrNull(setIndex) ?: return

        val newReps = (currentSet.reps + delta).coerceAtLeast(1)

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets[setIndex] = currentSet.copy(reps = newReps)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(exercises = updatedExercises)
    }

    fun updateCurrentSetWeight(delta: Float) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex
        val setIndex = workout.currentSetIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        val currentSet = currentExercise.sets.getOrNull(setIndex) ?: return

        val newWeight = (currentSet.weight + delta).coerceAtLeast(0f)

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets[setIndex] = currentSet.copy(weight = newWeight)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(exercises = updatedExercises)
    }

    fun updateSetRepsAt(setIndex: Int, delta: Int) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        val targetSet = currentExercise.sets.getOrNull(setIndex) ?: return

        val newReps = (targetSet.reps + delta).coerceAtLeast(1)

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets[setIndex] = targetSet.copy(reps = newReps)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(exercises = updatedExercises)
    }

    fun updateSetWeightAt(setIndex: Int, delta: Float) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return
        val targetSet = currentExercise.sets.getOrNull(setIndex) ?: return

        val newWeight = (targetSet.weight + delta).coerceAtLeast(0f)

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets[setIndex] = targetSet.copy(weight = newWeight)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(exercises = updatedExercises)
    }

    fun addSetToCurrentExercise() {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return

        if (currentExercise.sets.isEmpty()) return

        val lastSet = currentExercise.sets.last()

        // 🔥 CLONAR ÚLTIMO SET
        val newSet = lastSet.copy()

        val updatedSets = currentExercise.sets.toMutableList()
        updatedSets.add(newSet)

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(
            exercises = updatedExercises
        )
    }
    fun removeSetAt(setIndex: Int) {

        val workout = activeWorkout ?: return
        val exerciseIndex = workout.currentExerciseIndex

        val currentExercise = workout.exercises.getOrNull(exerciseIndex) ?: return

        // 🚨 PROTECCIÓN: no dejar ejercicio sin sets
        if (currentExercise.sets.size <= 1) return

        val updatedSets = currentExercise.sets.toMutableList()

        if (setIndex !in updatedSets.indices) return

        // 🗑️ ELIMINAR SET
        updatedSets.removeAt(setIndex)

        // 🔧 AJUSTAR currentSetIndex
        var newSetIndex = workout.currentSetIndex

        if (setIndex < newSetIndex) {
            newSetIndex -= 1
        } else if (setIndex == newSetIndex) {
            newSetIndex = newSetIndex.coerceAtMost(updatedSets.lastIndex)
        }

        val updatedExercises = workout.exercises.toMutableList()
        updatedExercises[exerciseIndex] = currentExercise.copy(sets = updatedSets)

        activeWorkout = workout.copy(
            exercises = updatedExercises,
            currentSetIndex = newSetIndex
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

    // 🔥 HISTORIAL DE SCORE (LIMPIO)
    fun getScoreHistory(day: Int): List<Pair<Long, Int>> {

        return workoutHistory
            .filter { it.dayIndex == day }
            .sortedBy { it.timestamp }
            .map { workout ->
                Pair(workout.timestamp, workout.score)
            }
    }
    // 🔥 PROMEDIOS SEMANALES (REAL)
    fun getWeeklyAverages(day: Int): List<Pair<Int, Int>> {

        val scores = workoutHistory
            .filter { it.dayIndex == day }
            .sortedBy { it.timestamp }
            .map { it.score }

        // 🔥 Ignorar el primer entrenamiento
        if (scores.size < 4) return emptyList()

        val validScores = scores.drop(1)

        val weeklyAverages = mutableListOf<Pair<Int, Int>>()

        var weekIndex = 1

        for (i in validScores.indices step 3) {

            val chunk = validScores.drop(i).take(3)

            if (chunk.size == 3) {
                val avg = chunk.sum() / chunk.size
                weeklyAverages.add(Pair(weekIndex, avg))
                weekIndex++
            }
        }

        return weeklyAverages
    }


    // 🔥 RESUMEN SEMANAL (FUERA, NO ANIDADO)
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

}
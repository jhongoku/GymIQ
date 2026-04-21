package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mygymbroapp.model.SetData
import com.example.mygymbroapp.model.WorkoutData
import androidx.compose.foundation.layout.Spacer
import com.example.mygymbroapp.model.WeeklyPlan
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.mygymbroapp.model.WeekEvent
import com.example.mygymbroapp.model.EventType
import com.example.mygymbroapp.model.Exercise
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import com.example.mygymbroapp.GymViewModel
import androidx.compose.ui.text.style.TextOverflow
import com.example.mygymbroapp.model.CompletedWorkout
data class Recommendation(
    val lastWeight: Float,
    val lastReps: Int,
    val suggestedWeight: Float,
    val suggestedReps: Int
)

fun getExerciseRecommendation(
    history: List<CompletedWorkout>,
    exerciseName: String
): Recommendation? {



    if (exerciseName.isBlank()) return null

    val normalizedInput = exerciseName.trim().lowercase()

    val exerciseHistory = history
        .sortedBy { it.timestamp }
        .mapNotNull { workout ->

            val exercise = workout.exercises.find {
                it.name.trim().lowercase().contains(normalizedInput)
            }

            if (exercise != null) {
                Pair(workout.timestamp, exercise)
            } else null
        }

    if (exerciseHistory.isEmpty()) return null

    val lastExercise = exerciseHistory.last().second

    val maxWeight = lastExercise.sets.maxOfOrNull { it.weight } ?: return null
    val maxReps = lastExercise.sets.maxOfOrNull { it.reps } ?: return null

    val suggestedWeight = when {
        maxReps >= 10 -> maxWeight + 2.5f
        maxReps >= 8 -> maxWeight + 2.5f
        else -> maxWeight
    }

    val suggestedReps = when {
        maxReps < 8 -> maxReps + 2
        else -> maxReps + 1
    }

    return Recommendation(
        lastWeight = maxWeight,
        lastReps = maxReps,
        suggestedWeight = suggestedWeight,
        suggestedReps = suggestedReps
    )
}
fun getAutoRecommendationForDay(
    history: List<CompletedWorkout>,
    exercises: List<Exercise>
): List<Pair<String, Recommendation>> {

    val result = mutableListOf<Pair<String, Recommendation>>()

    exercises.forEach { exercise ->

        val recommendation = getExerciseRecommendation(
            history,
            exercise.name
        )

        // 🔥 SOLO DESDE EL TERCER ENTRENAMIENTO
        val count = history.count { workout ->
            workout.exercises.any {
                it.name.trim().lowercase()
                    .contains(exercise.name.trim().lowercase())
            }
        }

        if (recommendation != null && count >= 3) {
            result.add(Pair(exercise.name, recommendation))
        }
    }

    return result
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SetupScreen(
    weeklyPlan: WeeklyPlan,
    viewModel: GymViewModel,
    onStartTraining: (WorkoutData) -> Unit
) {

    var exerciseName by remember { mutableStateOf("") }
    var selectedDay by remember { mutableStateOf(viewModel.selectedDay) }
    var series by remember { mutableStateOf(1) }
    var insertIndex by remember { mutableStateOf(-1) }
    var deleteRequest by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val isPremiumUser = viewModel.isPremiumUser

    val currentDayEvent = viewModel.timeline.find { it.dayIndex == selectedDay }
    val currentDayExercises = currentDayEvent?.exercises ?: emptyList()

    val currentDayExerciseCount = currentDayExercises.size

    val isEditingExistingExercise = insertIndex != -1

    val hasReachedFreeExerciseLimit =
        !isPremiumUser && !isEditingExistingExercise && currentDayExerciseCount >= 3

    val weights = remember { mutableStateListOf<String>() }
    val repetitions = remember { mutableStateListOf<String>() }

    val gymPrimaryColor = try {
        Color(android.graphics.Color.parseColor(viewModel.userProfile.gymPrimaryColorHex))
    } catch (e: Exception) {
        Color(android.graphics.Color.parseColor(viewModel.appConfig.defaultPrimaryColorHex))
    }

    val primaryTextColor = Color.White
    val secondaryButtonColor = Color.Black
    val unselectedButtonColor = Color(0xFF5F677A)
    val panelBackgroundColor = Color.White
    val panelTextColor = Color.Black
    val cardBackgroundColor = Color(0xFFF2F2F7)
    val inputBackgroundColor = Color.White

    LaunchedEffect(viewModel.userProfile.individualExercises) {
        val remoteExercises = viewModel.userProfile.individualExercises

        if (remoteExercises.isEmpty()) return@LaunchedEffect

        val groupedByDay = remoteExercises.groupBy { it.day }

        groupedByDay.forEach { (dayIndex, exercisesForDay) ->

            val parsedExercises = exercisesForDay.map { individualExercise ->
                Exercise(
                    name = individualExercise.name,
                    sets = individualExercise.sets.map { individualSet ->
                        SetData(
                            weight = individualSet.weight,
                            reps = individualSet.reps
                        )
                    }
                )
            }

            val existingEventIndex = viewModel.timeline.indexOfFirst { it.dayIndex == dayIndex }

            if (existingEventIndex != -1) {
                viewModel.timeline[existingEventIndex] = viewModel.timeline[existingEventIndex].copy(
                    type = EventType.TRAINING,
                    exercises = parsedExercises.toMutableList()
                )
            } else {
                viewModel.timeline.add(
                    WeekEvent(
                        dayIndex = dayIndex,
                        type = EventType.TRAINING,
                        exercises = parsedExercises.toMutableList()
                    )
                )
            }
        }
    }

    LaunchedEffect(series) {

        while (weights.size < series) {
            weights.add("")
            repetitions.add("")
        }

        while (weights.size > series) {
            weights.removeAt(weights.lastIndex)
            repetitions.removeAt(repetitions.lastIndex)
        }
    }
    LaunchedEffect(selectedDay, viewModel.timeline.size, viewModel.userProfile.individualExercises) {

        val dayExercises = viewModel.timeline
            .find { it.dayIndex == selectedDay }
            ?.exercises
            ?: emptyList()

        if (dayExercises.isNotEmpty()) {

            val lastExercise = dayExercises.last()

            exerciseName = lastExercise.name

            weights.clear()
            repetitions.clear()

            lastExercise.sets.forEach {
                weights.add(it.weight.toString())
                repetitions.add(it.reps.toString())
            }

            series = lastExercise.sets.size.coerceAtLeast(1)

        } else {
            exerciseName = ""
            weights.clear()
            repetitions.clear()
            series = 1
        }
    }

    Column(
        modifier = Modifier
            .background(gymPrimaryColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Selecciona el día",
            color = primaryTextColor
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            for (i in 0..6) {

                Button(
                    onClick = {
                        selectedDay = i
                        viewModel.selectedDay = i
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (selectedDay == i)
                                secondaryButtonColor
                            else
                                unselectedButtonColor,
                        contentColor = Color.White
                    )
                ) {
                    Text("Día ${i + 1}")
                }
            }
        }
        Text(
            text = "Gym Bro Tracker",
            color = primaryTextColor
        )

        if (viewModel.timeline.isNotEmpty()) {
            deleteRequest?.let { (eventIndex, exerciseIndex) ->

                val event = viewModel.timeline.getOrNull(eventIndex)

                if (event != null && exerciseIndex < event.exercises.size) {

                    val newExercises = event.exercises.toMutableList()
                    newExercises.removeAt(exerciseIndex)

                    viewModel.timeline[eventIndex] = event.copy(exercises = newExercises)
                    insertIndex = -1
                }

                deleteRequest = null
            }

            val scrollState = rememberScrollState()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {

                viewModel.timeline.forEachIndexed { index, event ->

                    Column(
                        modifier = Modifier
                            .width(300.dp)
                            .background(panelBackgroundColor)
                            .border(1.dp, Color.Gray)
                            .padding(6.dp)
                    ) {

                        val title = "Día ${event.dayIndex + 1}"
                        Text(
                            text = title,
                            color = panelTextColor
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        if (event.type == EventType.TRAINING) {


                            Spacer(modifier = Modifier.height(4.dp))
                            // 🔥 HEADER GLOBAL (SOLO UNA VEZ)
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Ejercicio",
                                    modifier = Modifier.weight(2.5f),
                                    color = panelTextColor
                                )
                                Text(
                                    text = "Peso",
                                    modifier = Modifier.weight(1f),
                                    color = panelTextColor
                                )
                                Text(
                                    text = "",
                                    modifier = Modifier.weight(0.5f),
                                    color = panelTextColor
                                )
                                Text(
                                    text = "Reps",
                                    modifier = Modifier.weight(1f),
                                    color = panelTextColor
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            event.exercises.forEachIndexed { exerciseIndex, exercise ->

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = {
                                                selectedDay = event.dayIndex
                                                viewModel.selectedDay = event.dayIndex

                                                exerciseName = exercise.name
                                                series = exercise.sets.size.coerceAtLeast(1)

                                                weights.clear()
                                                repetitions.clear()

                                                exercise.sets.forEach {
                                                    weights.add(it.weight.toString())
                                                    repetitions.add(it.reps.toString())
                                                }

                                                insertIndex = exerciseIndex
                                            },
                                            onLongClick = {
                                                deleteRequest = Pair(index, exerciseIndex)
                                            }
                                        )
                                        .padding(6.dp)
                                ) {

                                    Spacer(modifier = Modifier.height(4.dp))

                                    exercise.sets.forEachIndexed { i, set ->

                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                        ) {

                                            if (i == 0) {
                                                Text(
                                                    text = "💪 ${exercise.name}",
                                                    modifier = Modifier.weight(2f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    color = panelTextColor
                                                )
                                            } else {
                                                Spacer(modifier = Modifier.weight(2f))
                                            }

                                            Text(
                                                text = "${set.weight}",
                                                modifier = Modifier.weight(1f),
                                                color = panelTextColor
                                            )

                                            Text(
                                                text = " x ",
                                                modifier = Modifier.weight(0.5f),
                                                color = panelTextColor
                                            )

                                            Text(
                                                text = "${set.reps}",
                                                modifier = Modifier.weight(1f),
                                                color = panelTextColor
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
        val autoRecommendations = getAutoRecommendationForDay(
            viewModel.workoutHistory,
            currentDayExercises
        )

        if (currentDayExercises.isNotEmpty()) {

            Text(
                text = "Ejercicios del día:",
                color = primaryTextColor
            )

            currentDayExercises.forEach {
                Text(
                    text = "- ${it.name}",
                    color = primaryTextColor
                )
            }
        }


        // 🔥 RECOMENDACIONES AUTOMÁTICAS DEL DÍA
        if (autoRecommendations.isNotEmpty()) {

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "🧠 Recomendaciones del día",
                style = MaterialTheme.typography.titleMedium,
                color = primaryTextColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            autoRecommendations.forEach { (name, rec) ->

                Text(
                    text = "💪 $name",
                    style = MaterialTheme.typography.titleSmall,
                    color = primaryTextColor
                )

                Text(
                    text = "Último registro: ${rec.lastWeight.toInt()}kg x ${rec.lastReps}",
                    color = primaryTextColor
                )

                Text(
                    text = "Sugerido:",
                    color = primaryTextColor
                )

                Text(
                    text = "→ ${rec.suggestedWeight.toInt()}kg x ${rec.lastReps}-${rec.suggestedReps}",
                    color = primaryTextColor
                )

                Text(
                    text = "→ o ${rec.lastWeight.toInt()}kg x ${rec.suggestedReps}",
                    color = primaryTextColor
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Text(
            text = "¿Qué ejercicio estás haciendo?",
            color = primaryTextColor
        )

        if (hasReachedFreeExerciseLimit) {
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = cardBackgroundColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "Límite FREE alcanzado",
                        style = MaterialTheme.typography.titleMedium,
                        color = panelTextColor
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "El plan FREE permite máximo 3 ejercicios por día. " +
                                "Activa PREMIUM para agregar ejercicios ilimitados.",
                        color = panelTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        val recommendation = getExerciseRecommendation(
            viewModel.workoutHistory,
            exerciseName
        )

        if (recommendation != null && exerciseName.isNotBlank()) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "🧠 Recomendación",
                style = MaterialTheme.typography.titleMedium,
                color = primaryTextColor
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Último registro: ${recommendation.lastWeight.toInt()}kg x ${recommendation.lastReps}",
                color = primaryTextColor
            )

            Text(
                text = "Sugerido:",
                color = primaryTextColor
            )

            Text(
                text = "→ ${recommendation.suggestedWeight.toInt()}kg x ${recommendation.lastReps}-${recommendation.suggestedReps}",
                color = primaryTextColor
            )

            Text(
                text = "→ o ${recommendation.lastWeight.toInt()}kg x ${recommendation.suggestedReps}",
                color = primaryTextColor
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        TextField(
            value = exerciseName,
            onValueChange = {
                exerciseName = it
            },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = inputBackgroundColor,
                unfocusedContainerColor = inputBackgroundColor,
                disabledContainerColor = inputBackgroundColor,
                focusedTextColor = panelTextColor,
                unfocusedTextColor = panelTextColor,
                disabledTextColor = panelTextColor,
                focusedLabelColor = Color.DarkGray,
                unfocusedLabelColor = Color.DarkGray,
                cursorColor = secondaryButtonColor
            )
        )

        Text(
            text = "¿Cuántas series?",
            color = primaryTextColor
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            for (i in 1..7) {

                Button(
                    onClick = { series = i },
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (series == i)
                                secondaryButtonColor
                            else
                                unselectedButtonColor,
                        contentColor = Color.White
                    )
                ) {
                    Text("$i")
                }
            }
        }

        Text(
            text = "Series seleccionadas: $series",
            color = primaryTextColor
        )

        if (weights.size < series) {
            repeat(series - weights.size) {
                weights.add("")
                repetitions.add("")
            }
        }

        for (index in 0 until series) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Serie ${index + 1}",
                    color = primaryTextColor
                )

                TextField(
                    value = weights.getOrNull(index) ?: "",
                    onValueChange = {
                        if (index < weights.size) {
                            weights[index] = it
                        }
                    },
                    label = { Text("Peso") },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = inputBackgroundColor,
                        unfocusedContainerColor = inputBackgroundColor,
                        disabledContainerColor = inputBackgroundColor,
                        focusedTextColor = panelTextColor,
                        unfocusedTextColor = panelTextColor,
                        disabledTextColor = panelTextColor,
                        focusedLabelColor = Color.DarkGray,
                        unfocusedLabelColor = Color.DarkGray,
                        cursorColor = secondaryButtonColor
                    )
                )

                TextField(
                    value = repetitions.getOrNull(index) ?: "",
                    onValueChange = {
                        if (index < repetitions.size) {
                            repetitions[index] = it
                        }
                    },
                    label = { Text("Reps") },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = inputBackgroundColor,
                        unfocusedContainerColor = inputBackgroundColor,
                        disabledContainerColor = inputBackgroundColor,
                        focusedTextColor = panelTextColor,
                        unfocusedTextColor = panelTextColor,
                        disabledTextColor = panelTextColor,
                        focusedLabelColor = Color.DarkGray,
                        unfocusedLabelColor = Color.DarkGray,
                        cursorColor = secondaryButtonColor
                    )
                )
            }
        }

        // 🔥 BOTÓN 1: AGREGAR EJERCICIO
        Button(
            onClick = {

                if (hasReachedFreeExerciseLimit) return@Button

                if (exerciseName.isNotBlank()) {

                    val workout = WorkoutData(
                        exercise = exerciseName,
                        sets = List(series) { index ->
                            SetData(
                                weight = weights.getOrNull(index)?.toFloatOrNull() ?: 0f,
                                reps = repetitions.getOrNull(index)?.toIntOrNull() ?: 0
                            )
                        }
                    )

                    viewModel.addOrUpdateEvent(
                        selectedDay = selectedDay,
                        exerciseName = exerciseName,
                        workoutSets = workout.sets,
                        insertIndex = insertIndex
                    )

                    // 🔥 RESET FORMULARIO
                    insertIndex = -1
                    exerciseName = ""
                    series = 1
                    weights.clear()
                    repetitions.clear()
                }
            },
            enabled = !hasReachedFreeExerciseLimit || isEditingExistingExercise,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = secondaryButtonColor,
                contentColor = Color.White,
                disabledContainerColor = secondaryButtonColor,
                disabledContentColor = Color.White
            )
        ) {
            Text("Agregar ejercicio")
        }

        Spacer(modifier = Modifier.height(8.dp))

// 🔥 BOTÓN 2: COMENZAR ENTRENAMIENTO
        Button(
            onClick = {

                viewModel.startWorkoutFromEvent(selectedDay)

                onStartTraining(WorkoutData("", emptyList()))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = secondaryButtonColor,
                contentColor = Color.White
            )
        ) {
            Text("Comenzar entrenamiento")
        }
    }
}
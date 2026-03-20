package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color

@Composable
fun SetupScreen(
    weeklyPlan: WeeklyPlan,
    timeline: MutableList<WeekEvent>,
    onStartTraining: (WorkoutData) -> Unit
) {

    var exerciseName by remember { mutableStateOf("") }
    var selectedDay by remember { mutableStateOf(0) }
    var series by remember { mutableStateOf(1) }

    val weights = remember { mutableStateListOf<String>() }
    val repetitions = remember { mutableStateListOf<String>() }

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
    LaunchedEffect(selectedDay) {

        if (selectedDay == 7) {
            exerciseName = ""
            weights.clear()
            repetitions.clear()
            series = 1
            return@LaunchedEffect
        }

        val dayPlan = weeklyPlan.days[selectedDay]

        if (dayPlan.exercises.isNotEmpty()) {

            val lastExercise = dayPlan.exercises.last()

            exerciseName = lastExercise.name

            weights.clear()
            repetitions.clear()

            lastExercise.sets.forEach {
                weights.add(it.weight.toString())
                repetitions.add(it.reps.toString())
            }

            series = lastExercise.sets.size

        } else {
            exerciseName = ""
            weights.clear()
            repetitions.clear()
            series = 1
        }
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Selecciona el día")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            for (i in 0..7) {

                Button(
                    onClick = { selectedDay = i },
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (selectedDay == i)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(
                        if (i == 7) "Descanso"
                        else "Día ${i + 1}"
                    )
                }
            }
        }

        Text("Gym Bro Tracker")

        if (timeline.isNotEmpty()) {

            val scrollState = rememberScrollState()

            val maxRows = timeline.maxOfOrNull { event ->
                if (event.type == EventType.REST) 1
                else event.exercises.size
            } ?: 0

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {

                // HEADER
                Row {
                    timeline.forEachIndexed { index, event ->
                        // ...
                    }
                }

                // ✅ EL FOR VA AQUÍ DENTRO
                for (rowIndex in 0 until maxRows) {

                    Row {
                        timeline.forEach { event ->
                            val text = when {
                                event.type == EventType.REST && rowIndex == 0 -> "---"
                                event.type == EventType.TRAINING &&
                                        rowIndex < event.exercises.size ->
                                    event.exercises[rowIndex].name
                                else -> ""
                            }

                            Text(
                                text = text,
                                modifier = Modifier
                                    .width(120.dp)
                                    .border(1.dp, Color.Gray)
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
        }

            val currentDayPlan = if (selectedDay != 7) {
                weeklyPlan.days[selectedDay]
            } else null

            if (currentDayPlan != null && currentDayPlan.exercises.isNotEmpty()) {

                Text("Ejercicios del día:")

                currentDayPlan.exercises.forEach {
                    Text("- ${it.name}")
                }
            }

            Text("¿Qué ejercicio estás haciendo?")

            TextField(
                value = if (selectedDay == 7) "Descanso" else exerciseName,
                onValueChange = {
                    if (selectedDay != 7) exerciseName = it
                },
                enabled = selectedDay != 7,
                modifier = Modifier.fillMaxWidth()
            )

            Text("¿Cuántas series?")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                for (i in 1..7) {

                    Button(
                        onClick = { series = i },
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (series == i)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text("$i")
                    }
                }
            }

            Text("Series seleccionadas: $series")

// Asegurar tamaño de listas
            if (weights.size < series) {
                repeat(series - weights.size) {
                    weights.add("")
                    repetitions.add("")
                }
            }

// Inputs dinámicos
            for (index in 0 until series) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text("Serie ${index + 1}")

                    TextField(
                        value = weights.getOrNull(index) ?: "",
                        onValueChange = {
                            if (index < weights.size) {
                                weights[index] = it
                            }
                        },
                        label = { Text("Peso") },
                        modifier = Modifier.weight(1f)
                    )

                    TextField(
                        value = repetitions.getOrNull(index) ?: "",
                        onValueChange = {
                            if (index < repetitions.size) {
                                repetitions[index] = it
                            }
                        },
                        label = { Text("Repeticiones") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Button(
                onClick = {

                    if (selectedDay == 7) {

                        timeline.add(
                            WeekEvent(
                                dayIndex = selectedDay,
                                type = EventType.REST
                            )
                        )

                        timeline.sortBy { it.dayIndex }

                    } else {

                        val workout = WorkoutData(
                            exercise = exerciseName,
                            sets = List(series) { index ->
                                SetData(
                                    weight = weights[index].toFloatOrNull() ?: 0f,
                                    reps = repetitions[index].toIntOrNull() ?: 0
                                )
                            }
                        )

                        val existingEvent = timeline.find { it.dayIndex == selectedDay }

                        if (existingEvent != null && existingEvent.type == EventType.TRAINING) {

                            existingEvent.exercises.add(
                                Exercise(
                                    name = exerciseName,
                                    sets = workout.sets
                                )
                            )

                        } else {

                            timeline.add(
                                WeekEvent(
                                    dayIndex = selectedDay,
                                    type = EventType.TRAINING,
                                    exercises = mutableListOf(
                                        Exercise(
                                            name = exerciseName,
                                            sets = workout.sets
                                        )
                                    )
                                )
                            )
                        }

                        timeline.sortBy { it.dayIndex }

                        onStartTraining(workout)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Comenzar entrenamiento")
            }
        }
    }


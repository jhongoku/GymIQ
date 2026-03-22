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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SetupScreen(
    weeklyPlan: WeeklyPlan,
    timeline: MutableList<WeekEvent>,
    onStartTraining: (WorkoutData) -> Unit
) {

    var exerciseName by remember { mutableStateOf("") }
    var selectedDay by remember { mutableStateOf(0) }
    var series by remember { mutableStateOf(1) }
    var insertIndex by remember { mutableStateOf(-1) }
    var deleteRequest by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val weights = remember { mutableStateListOf<String>() }
    val repetitions = remember { mutableStateListOf<String>() }
    val isRest = exerciseName.lowercase() == "descanso"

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
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Selecciona el día")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            for (i in 0..6) {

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
                    Text("Día ${i + 1}")
                }
            }
        }
        Text("Gym Bro Tracker")

        if (timeline.isNotEmpty()) {
            deleteRequest?.let { (eventIndex, exerciseIndex) ->

                val event = timeline.getOrNull(eventIndex)

                if (event != null && exerciseIndex < event.exercises.size) {

                    val newExercises = event.exercises.toMutableList()
                    newExercises.removeAt(exerciseIndex)

                    timeline[eventIndex] = event.copy(exercises = newExercises)
                }

                deleteRequest = null
            }

            val scrollState = rememberScrollState()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {

                timeline.forEachIndexed { index, event ->

                    Column(
                        modifier = Modifier
                            .width(160.dp)
                            .border(1.dp, Color.Gray)
                            .padding(6.dp)
                    ) {

                        val title = "Día ${event.dayIndex + 1}"
                        Text(text = title)

                        Spacer(modifier = Modifier.height(6.dp))

                        if (event.type == EventType.TRAINING) {

                            Row {
                                Text("Ejercicio", modifier = Modifier.weight(1f))
                                Text("Peso", modifier = Modifier.weight(1f))
                                Text("Reps", modifier = Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            event.exercises.forEachIndexed { exerciseIndex, exercise ->

                                val isRest = exercise.name.lowercase() == "descanso"

                                if (isRest) {
                                    Text(
                                        text = "Descanso",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                exerciseName = "descanso"
                                                series = 1
                                                weights.clear()
                                                repetitions.clear()
                                            }
                                    )
                                } else {

                                    exercise.sets.forEachIndexed { i, set ->

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .combinedClickable(
                                                    onClick = {

                                                        exerciseName = exercise.name

                                                        series = exercise.sets.size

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
                                        ) {

                                            if (i == 0) {
                                                Text(
                                                    text = exercise.name,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            } else {
                                                Text("", Modifier.weight(1f))
                                            }

                                            Text(set.weight.toString(), Modifier.weight(1f))
                                            Text(set.reps.toString(), Modifier.weight(1f))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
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

        if (isRest) {

            Text("Día de descanso")

        } else {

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
        }

        Button(
            onClick = {

                val isRest = exerciseName.lowercase() == "descanso"

                val workout = WorkoutData(
                    exercise = exerciseName,
                    sets = List(series) { index ->
                        SetData(
                            weight = weights[index].toFloatOrNull() ?: 0f,
                            reps = repetitions[index].toIntOrNull() ?: 0
                        )
                    }
                )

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
                            sets = workout.sets
                        )

                        if (insertIndex >= 0 && insertIndex < existingEvent.exercises.size) {

                            existingEvent.exercises[insertIndex] = newExercise
                            insertIndex = -1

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
                                    sets = workout.sets
                                )
                            )
                        }
                    )

                    if (insertIndex >= 0) {
                        timeline.add(insertIndex, newEvent)
                        insertIndex = -1
                    } else {
                        timeline.add(newEvent)
                    }
                }

                onStartTraining(workout)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Comenzar entrenamiento")
        }
    }
}
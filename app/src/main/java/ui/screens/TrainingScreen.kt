package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mygymbroapp.model.WorkoutData
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height

@Composable
fun TrainingScreen(
    viewModel: com.example.mygymbroapp.GymViewModel,
    navController: NavController
) {

    val activeWorkout = viewModel.activeWorkout

    if (activeWorkout == null) {
        Text("No hay entrenamiento activo")
        return
    }

    val currentExercise =
        activeWorkout.exercises.getOrNull(activeWorkout.currentExerciseIndex)
    val isRest = currentExercise?.name?.lowercase() == "descanso"

    val currentSet =
        currentExercise?.sets?.getOrNull(activeWorkout.currentSetIndex)

    var restMinutes by remember { mutableStateOf(3) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // 🔥 SELECTOR DE DÍAS (PRO)
        Text(
            text = "¿Qué día entrenas hoy?",
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            for (day in 0..6) {

                val isSelected = viewModel.selectedDay == day

                val isCompleted = viewModel.timeline.any {
                    it.dayIndex == day && it.exercises.isNotEmpty()
                }

                val color = when {
                    isSelected -> Color(0xFF4CAF50)
                    isCompleted -> Color.LightGray
                    else -> Color.White
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp)
                        .background(color)
                        .clickable {
                            viewModel.selectedDay = day
                            viewModel.startWorkoutFromEvent(day)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${day + 1}")
                }
            }
        }
        // 🔥 TABLA DE EJERCICIOS (PRO)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEFEFEF))
                .padding(8.dp)
        ) {

            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Ejercicio", modifier = Modifier.weight(1f))
                Text("Series", modifier = Modifier.weight(1f))
                Text("Reps", modifier = Modifier.weight(1f))
                Text("Peso", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.size(6.dp))

            // FILAS
            activeWorkout.exercises.forEachIndexed { index, exercise ->

                val isCompleted = index < activeWorkout.currentExerciseIndex
                val isCurrent = index == activeWorkout.currentExerciseIndex

                val rowColor =
                    when {
                        isCompleted -> Color.LightGray
                        isCurrent -> Color(0xFF4CAF50) // verde
                        else -> Color.White
                    }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowColor)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    val progressText =
                        when {
                            index < activeWorkout.currentExerciseIndex ->
                                "${exercise.sets.size}/${exercise.sets.size}"

                            index == activeWorkout.currentExerciseIndex ->
                                "${activeWorkout.currentSetIndex}/${exercise.sets.size}"

                            else ->
                                "0/${exercise.sets.size}"
                        }

                    Text(
                        text = "${exercise.name} ($progressText)",
                        modifier = Modifier.weight(1f)
                    )

                    val setsCount = exercise.sets.size
                    val reps = exercise.sets.firstOrNull()?.reps ?: 0
                    val weight = exercise.sets.firstOrNull()?.weight ?: 0f

                    Text("$setsCount", modifier = Modifier.weight(1f))
                    Text("$reps", modifier = Modifier.weight(1f))
                    Text("$weight", modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.size(4.dp))
            }
        }

        if (isRest) {

            Text(
                text = "Descanso",
                style = MaterialTheme.typography.headlineMedium
            )

        } else {

            Text("Ejercicio: ${currentExercise?.name ?: ""}")
        }

        if (!isRest) {

        Text(
            "Serie actual: ${activeWorkout.currentSetIndex + 1} / ${
                currentExercise?.sets?.size ?: 0
            }"
        )

        Text("Peso objetivo: ${currentSet?.weight ?: 0f}")
        Text("Repeticiones objetivo: ${currentSet?.reps ?: 0}")
        }
        if (isRest) {

            Text("Descanso")

        } else {

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in 1..5) {

                    Button(
                        onClick = { restMinutes = i },
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (restMinutes == i)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text("${i}m")
                    }
                }
            }

            Button(
                onClick = {
                    val seconds = restMinutes * 60
                    navController.navigate("rest/$seconds")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Iniciar descanso (${restMinutes}m)")
            }
        }        }    }
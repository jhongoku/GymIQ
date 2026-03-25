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

        // 🔥 LISTA DE EJERCICIOS
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            activeWorkout.exercises.forEachIndexed { index, exercise ->

                val color =
                    when {
                        index < activeWorkout.currentExerciseIndex ->
                            MaterialTheme.colorScheme.primary

                        index == activeWorkout.currentExerciseIndex ->
                            Color.Green

                        else -> Color.LightGray
                    }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(color, CircleShape)
                    )

                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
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

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            currentExercise?.sets?.forEachIndexed { index, _ ->

                val color =
                    when {
                        index < activeWorkout.currentSetIndex ->
                            MaterialTheme.colorScheme.primary

                        index == activeWorkout.currentSetIndex ->
                            Color.Green

                        else -> Color.LightGray
                    }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(color, CircleShape)
                )
            }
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
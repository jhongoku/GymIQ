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

@Composable
fun TrainingScreen(
    workout: WorkoutData,
    navController: NavController,
    currentSetIndex: Int,
    onNextSet: () -> Unit
) {

    var restMinutes by remember { mutableStateOf(3) }

    val currentSet = workout.sets.getOrNull(currentSetIndex)

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text("Ejercicio: ${workout.exercise}")

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            for (i in 0 until workout.sets.size) {

                val color =
                    when {
                        i < currentSetIndex -> MaterialTheme.colorScheme.primary
                        i == currentSetIndex -> Color.Green
                        else -> Color.LightGray
                    }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(color, CircleShape)
                )
            }
        }

        Text("Serie actual: ${currentSetIndex + 1} / ${workout.sets.size}")

        Text("Peso objetivo: ${currentSet?.weight ?: 0f}")
        Text("Repeticiones objetivo: ${currentSet?.reps ?: 0}")

        Text("Descanso")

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
    }
}
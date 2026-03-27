package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mygymbroapp.GymViewModel

@Composable
fun ComparisonScreen(
    viewModel: GymViewModel
) {

    val selectedDay = viewModel.selectedDay
    val data = viewModel.getComparisonData(selectedDay)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Comparación de entrenamientos",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Día seleccionado: ${selectedDay + 1}")

        Spacer(modifier = Modifier.height(16.dp))

        if (data.size <= 1) {

            Text("No hay suficientes datos para comparar")

        } else {

            data.forEach {

                Text(
                    text = "Peso max: ${it.maxWeight} | Reps max: ${it.maxReps}"
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
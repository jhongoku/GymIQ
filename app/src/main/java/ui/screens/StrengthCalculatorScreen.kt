package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mygymbroapp.GymViewModel
import com.example.mygymbroapp.model.StrengthExerciseCatalog
import com.example.mygymbroapp.ui.screens.GymThemeBackground

@Composable
fun StrengthCalculatorScreen(
    viewModel: GymViewModel = viewModel()
) {
    var selectedExercise by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var repsInput by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableStateOf("kg") }
    var selectedCategory by remember { mutableStateOf("Todos") }

    val exerciseOptions = StrengthExerciseCatalog.allExercises
    val categoryOptions = listOf(
        "Todos",
        "Pierna",
        "Pecho",
        "Espalda",
        "Hombro",
        "Bíceps",
        "Tríceps",
        "Core"
    )

    val filteredExercises = if (selectedCategory == "Todos") {
        exerciseOptions
    } else {
        exerciseOptions.filter { it.category == selectedCategory }
    }

    val weightValue = weightInput.toFloatOrNull()
    val repsValue = repsInput.toIntOrNull()

    val estimatedOneRepMax = if (
        selectedExercise.isNotBlank() &&
        weightValue != null &&
        repsValue != null &&
        weightValue > 0f &&
        repsValue > 0
    ) {
        weightValue * (1 + repsValue / 30f)
    } else {
        null
    }
    val strengthWeight = estimatedOneRepMax?.let { it * 0.9f }
    val hypertrophyWeight = estimatedOneRepMax?.let { it * 0.75f }
    val enduranceWeight = estimatedOneRepMax?.let { it * 0.6f }

    val gymPrimaryColor = Color(0xFFD32F2F)
    val gymSecondaryColor = Color.Black
    val primaryTextColor = Color.White
    val unselectedButtonBackground = Color.White
    val unselectedButtonTextColor = Color.Black

    val selectedButtonColors = ButtonDefaults.buttonColors(
        containerColor = gymSecondaryColor,
        contentColor = Color.White
    )

    val unselectedOutlinedButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = unselectedButtonBackground,
        contentColor = unselectedButtonTextColor
    )

    val whiteInputColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        disabledContainerColor = Color.White,
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        disabledTextColor = Color.Black,
        focusedLabelColor = Color.Black,
        unfocusedLabelColor = Color.DarkGray,
        disabledLabelColor = Color.DarkGray,
        cursorColor = Color.Black,
        focusedIndicatorColor = gymSecondaryColor,
        unfocusedIndicatorColor = Color.Gray,
        disabledIndicatorColor = Color.Gray
    )

    Box(modifier = Modifier.fillMaxSize()) {
        GymThemeBackground(
            primaryColor = viewModel.userProfile.gymPrimaryColorHex,
            secondaryColor = viewModel.userProfile.gymSecondaryColorHex,
            tertiaryColor = viewModel.userProfile.gymTertiaryColorHex,
            themeStyle = viewModel.userProfile.gymThemeStyle
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Top
        ) {
        Text(
            text = "Calculadora de fuerza (1RM)",
            style = MaterialTheme.typography.headlineSmall,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Selecciona un ejercicio, ingresa el peso, las repeticiones y la unidad.",
            style = MaterialTheme.typography.bodyMedium,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Ejercicio seleccionado",
            style = MaterialTheme.typography.titleMedium,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (selectedExercise.isBlank()) {
                "Aún no has seleccionado un ejercicio"
            } else {
                selectedExercise
            },
            style = MaterialTheme.typography.bodyLarge,
            color = primaryTextColor
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Categoría activa: $selectedCategory",
            style = MaterialTheme.typography.bodyMedium,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Catálogo inicial",
            style = MaterialTheme.typography.titleMedium,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Filtros de categoría",
            style = MaterialTheme.typography.titleSmall,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        categoryOptions.forEach { category ->
            if (selectedCategory == category) {
                Button(
                    onClick = { selectedCategory = category },
                    modifier = Modifier.fillMaxWidth(),
                    colors = selectedButtonColors
                ) {
                    Text(category)
                }
            } else {
                OutlinedButton(
                    onClick = { selectedCategory = category },
                    modifier = Modifier.fillMaxWidth(),
                    colors = unselectedOutlinedButtonColors
                ) {
                    Text(category)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Elige el ejercicio específico",
            style = MaterialTheme.typography.titleSmall,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        filteredExercises.forEach { exercise ->
            if (selectedExercise == exercise.name) {
                Button(
                    onClick = { selectedExercise = exercise.name },
                    modifier = Modifier.fillMaxWidth(),
                    colors = selectedButtonColors
                ) {
                    Text("${exercise.name} • ${exercise.category}")
                }
            } else {
                OutlinedButton(
                    onClick = { selectedExercise = exercise.name },
                    modifier = Modifier.fillMaxWidth(),
                    colors = unselectedOutlinedButtonColors
                ) {
                    Text("${exercise.name} • ${exercise.category}")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = weightInput,
            onValueChange = { weightInput = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Peso") },
            singleLine = true,
            colors = whiteInputColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = repsInput,
            onValueChange = { repsInput = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Repeticiones") },
            singleLine = true,
            colors = whiteInputColors
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Unidad",
            style = MaterialTheme.typography.titleMedium,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (selectedUnit == "kg") {
                Button(
                    onClick = { selectedUnit = "kg" },
                    modifier = Modifier.weight(1f),
                    colors = selectedButtonColors
                ) {
                    Text("kg")
                }
            } else {
                OutlinedButton(
                    onClick = { selectedUnit = "kg" },
                    modifier = Modifier.weight(1f),
                    colors = unselectedOutlinedButtonColors
                ) {
                    Text("kg")
                }
            }

            if (selectedUnit == "lb") {
                Button(
                    onClick = { selectedUnit = "lb" },
                    modifier = Modifier.weight(1f),
                    colors = selectedButtonColors
                ) {
                    Text("lb")
                }
            } else {
                OutlinedButton(
                    onClick = { selectedUnit = "lb" },
                    modifier = Modifier.weight(1f),
                    colors = unselectedOutlinedButtonColors
                ) {
                    Text("lb")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Unidad seleccionada: $selectedUnit",
            style = MaterialTheme.typography.bodyLarge,
            color = primaryTextColor
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "1RM estimado",
            style = MaterialTheme.typography.titleMedium,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (estimatedOneRepMax != null) {
                String.format("%.1f %s", estimatedOneRepMax, selectedUnit)
            } else {
                "Completa ejercicio, peso y repeticiones para calcular"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = primaryTextColor
        )
        if (estimatedOneRepMax != null) {

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Recomendaciones de entrenamiento",
                style = MaterialTheme.typography.titleMedium,
                color = primaryTextColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Fuerza",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Peso sugerido: ${String.format("%.1f", strengthWeight)} $selectedUnit",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = "Repeticiones sugeridas: 4 - 6",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Hipertrofia",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Peso sugerido: ${String.format("%.1f", hypertrophyWeight)} $selectedUnit",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = "Repeticiones sugeridas: 8 - 12",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Resistencia",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Peso sugerido: ${String.format("%.1f", enduranceWeight)} $selectedUnit",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = "Repeticiones sugeridas: 12 - 15",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
    }
}
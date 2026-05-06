package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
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
import com.example.mygymbroapp.ui.screens.GymThemeBackground
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

@Composable
fun TrainingScreen(
    viewModel: com.example.mygymbroapp.GymViewModel,
    navController: NavController
) {

    val activeWorkout = viewModel.activeWorkout

    if (activeWorkout == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFD32F2F)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No hay entrenamiento activo",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    )
                ) {
                    Text("Volver al inicio")
                }
            }
        }
        return
    }

    val currentExercise =
        activeWorkout.exercises.getOrNull(activeWorkout.currentExerciseIndex)

    val currentSet =
        currentExercise?.sets?.getOrNull(activeWorkout.currentSetIndex)

    var restMinutes by remember { mutableStateOf(3) }

// 🔥 NUEVO ESTADO (FASE 1)
    var isEditMode by remember { mutableStateOf(false) }
    // 🔥 SELECCIÓN DE INICIO (FASE 2)
    var selectedStartIndex by remember { mutableStateOf<Int?>(null) }
    // 🔥 LISTA TEMPORAL PARA REORDENAR
    var tempExercises by remember {
        mutableStateOf(activeWorkout.exercises.toMutableList())
    }
    var showStartConfirmDialog by remember { mutableStateOf(false) }
    var showFinishConfirmDialog by remember { mutableStateOf(false) }

    val gymPrimaryColor = remember(viewModel.userProfile.gymPrimaryColorHex) {
        runCatching {
            Color(android.graphics.Color.parseColor(viewModel.userProfile.gymPrimaryColorHex))
        }.getOrElse {
            Color(0xFFD32F2F)
        }
    }

    val gymSecondaryColor = Color.Black
    val primaryTextColor = Color.White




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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)

        ) {
        // 🔥 BOTÓN AJUSTAR ENTRENAMIENTO (FASE 1)
        Button(
            onClick = { isEditMode = !isEditMode },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = gymSecondaryColor,
                contentColor = Color.White
            )
        ) {
            Text(
                if (isEditMode) "Salir de ajuste"
                else "Ajustar entrenamiento"
            )
        }

        // 🔥 SELECTOR DE DÍAS (PRO)
        Text(
            text = "¿Qué día entrenas hoy?",
            style = MaterialTheme.typography.titleMedium,
            color = primaryTextColor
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
            tempExercises.forEachIndexed { index, exercise ->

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
                        .background(
                            when {
                                selectedStartIndex == index -> Color(0xFFFFF59D) // amarillo selección
                                else -> rowColor
                            }
                        )
                        .clickable(enabled = isEditMode) {
                            selectedStartIndex = index
                        }
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    val progressText =
                        when {
                            index < activeWorkout.currentExerciseIndex ->
                                "${exercise.sets.size}/${exercise.sets.size}"

                            index == activeWorkout.currentExerciseIndex ->
                                "${activeWorkout.currentSetIndex + 1}/${exercise.sets.size}"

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
                    if (isEditMode) {

                        Column {

                            Button(
                                onClick = {
                                    if (index > 0) {
                                        val newList = tempExercises.toMutableList()
                                        val temp = newList[index]
                                        newList[index] = newList[index - 1]
                                        newList[index - 1] = temp
                                        tempExercises = newList
                                    }
                                }
                            ) {
                                Text("⬆️")
                            }

                            Button(
                                onClick = {
                                    if (index < tempExercises.lastIndex) {
                                        val newList = tempExercises.toMutableList()
                                        val temp = newList[index]
                                        newList[index] = newList[index + 1]
                                        newList[index + 1] = temp
                                        tempExercises = newList
                                    }
                                }
                            ) {
                                Text("⬇️")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.size(4.dp))
            }
            // 🔥 BOTÓN INICIAR DESDE AQUÍ (FASE 2)
            if (isEditMode && selectedStartIndex != null) {

                Button(
                    onClick = {
                        showStartConfirmDialog = true

                        // ⚠️ FASE 3: aquí irá la lógica real
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar desde aquí")
                }
            }
        }

        Text(
            text = "Ejercicio: ${currentExercise?.name ?: ""}",
            color = primaryTextColor
        )

        Text(
            text = "Serie actual: ${activeWorkout.currentSetIndex + 1} / ${
                currentExercise?.sets?.size ?: 0
            }",
            color = primaryTextColor
        )

        Text(
            text = "Peso objetivo: ${currentSet?.weight ?: 0f}",
            color = primaryTextColor
        )

        Text(
            text = "Repeticiones objetivo: ${currentSet?.reps ?: 0}",
            color = primaryTextColor
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Editar sets del ejercicio actual",
            style = MaterialTheme.typography.titleMedium,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        currentExercise?.sets?.forEachIndexed { setIndex, setData ->

            val isCurrentDisplayedSet = setIndex == activeWorkout.currentSetIndex

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isCurrentDisplayedSet) Color(0xFFE8F5E9) else Color(0xFFF7F7F7)
                    )
                    .padding(10.dp)
            ) {
                Text("Set ${setIndex + 1}")

                Spacer(modifier = Modifier.height(4.dp))

                Text("Reps: ${setData.reps}")
                Text("Peso: ${setData.weight}")

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { viewModel.updateSetRepsAt(setIndex, -1) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gymSecondaryColor,
                            contentColor = Color.White
                        )
                    ) {
                        Text("- Reps")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.updateSetRepsAt(setIndex, 1) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gymSecondaryColor,
                            contentColor = Color.White
                        )
                    ) {
                        Text("+ Reps")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { viewModel.updateSetWeightAt(setIndex, -2.5f) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gymSecondaryColor,
                            contentColor = Color.White
                        )
                    ) {
                        Text("- Peso")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.updateSetWeightAt(setIndex, 2.5f) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gymSecondaryColor,
                            contentColor = Color.White
                        )
                    ) {
                        Text("+ Peso")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.addSetToCurrentExercise()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = gymSecondaryColor,
                        contentColor = Color.White
                    )
                ) {
                    Text("+ Agregar set")
                }

                Button(
                    onClick = {
                        viewModel.removeSetAt(setIndex)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )
                ) {
                    Text("Eliminar set")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }


        Text(
            text = "Descanso sugerido: ${restMinutes} min",
            style = MaterialTheme.typography.bodyMedium,
            color = primaryTextColor
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 1..5) {
                Button(
                    onClick = { restMinutes = i },
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (restMinutes == i) gymSecondaryColor
                            else Color.DarkGray,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("${i}m")
                }
            }
        }

        Button(
            onClick = {

                val workout = viewModel.activeWorkout

                val isLastExercise =
                    workout?.currentExerciseIndex == workout?.exercises?.lastIndex

                val currentExercise =
                    workout?.exercises?.getOrNull(workout.currentExerciseIndex)

                val isLastSet =
                    workout?.currentSetIndex == currentExercise?.sets?.lastIndex

                if (isLastExercise && isLastSet) {
                    showFinishConfirmDialog = true
                } else {

                    val hasNext = viewModel.moveToNextStep()

                    if (hasNext) {
                        navController.navigate("training") {
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate("finish")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = gymSecondaryColor,
                contentColor = Color.White
            )
        ) {
            Text("Completar serie")
        }

        Button(
            onClick = {
                val seconds = restMinutes * 60
                navController.navigate("rest/$seconds")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = gymSecondaryColor,
                contentColor = Color.White
            )
        ) {
            Text("Iniciar descanso (${restMinutes}m)")
        }

        // 🔥 DIÁLOGO DE CONFIRMACIÓN (FASE 3)
        if (showStartConfirmDialog && selectedStartIndex != null) {

            androidx.compose.material3.AlertDialog(
                onDismissRequest = {
                    showStartConfirmDialog = false
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.startFromExercise(
                                selectedStartIndex!!,
                                tempExercises
                            )

                            isEditMode = false
                            selectedStartIndex = null
                            showStartConfirmDialog = false
                        }
                    ) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            showStartConfirmDialog = false
                        }
                    ) {
                        Text("Cancelar")
                    }
                },
                title = {
                    Text("Iniciar desde este ejercicio")
                },
                text = {
                    Text("Vas a cambiar el punto de inicio del entrenamiento. ¿Deseas continuar?")
                }
            )
        }

        if (showFinishConfirmDialog) {

            androidx.compose.material3.AlertDialog(
                onDismissRequest = {
                    showFinishConfirmDialog = false
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showFinishConfirmDialog = false
                            viewModel.moveToNextStep()
                            navController.navigate("finish")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Finalizar")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            showFinishConfirmDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Cancelar")
                    }
                },
                text = {
                    Text("Estás en el último set del último ejercicio. ¿Deseas finalizar el entrenamiento?")
                }
            )
        }

    }
    }
}
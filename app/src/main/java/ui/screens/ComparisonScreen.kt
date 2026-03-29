package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mygymbroapp.GymViewModel
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import android.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

@Composable
fun ComparisonScreen(
    viewModel: GymViewModel
) {

    val selectedDay = viewModel.selectedDay
    val data = viewModel.getComparisonData(selectedDay)

    // 🔥 ESTADO DE SELECCIÓN POR COLUMNA
    val selectedExercises = remember {
        mutableStateMapOf<Int, String?>()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "Comparación de entrenamientos",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        var expanded by remember { mutableStateOf(false) }

        Box {

            OutlinedButton(
                onClick = { expanded = true }
            ) {
                Text("Día ${selectedDay + 1}")
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {

                for (day in 0..6) {

                    DropdownMenuItem(
                        text = { Text("Día ${day + 1}") },
                        onClick = {
                            viewModel.selectedDay = day
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (data.size <= 1) {

            Text("No hay suficientes datos para comparar")

        } else {


            // 🔥 DATOS BASADOS EN SELECCIÓN
            val workouts = viewModel.workoutHistory
                .filter { it.dayIndex == selectedDay }
                .sortedBy { it.timestamp }
                .takeLast(4)

// 🔥 DATOS BASADOS EN SELECCIÓN
            val selectedData = workouts.mapIndexedNotNull { colIndex, workout ->

                val selectedName = selectedExercises[colIndex]

                if (selectedName == null) return@mapIndexedNotNull null

                val exercise = workout.exercises.find {
                    it.name == selectedName
                } ?: return@mapIndexedNotNull null

                var maxWeight = 0f
                var maxReps = 0

                exercise.sets.forEach { set ->
                    if (set.weight > maxWeight) maxWeight = set.weight
                    if (set.reps > maxReps) maxReps = set.reps
                }

                Triple(workout.timestamp, maxWeight, maxReps)
            }

            Spacer(modifier = Modifier.height(16.dp))

// 🔥 LISTA DE FECHAS (VERTICAL)
            Column {
                workouts.forEach {
                    Text("D${selectedDay + 1} ${formatDate(it.timestamp)}")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

// 🔥 TABLA HORIZONTAL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                workouts.forEachIndexed { colIndex, workout ->

                    Column(
                        modifier = Modifier
                            .width(270.dp)
                            .padding(8.dp)
                    ) {

                        // 🟡 HEADER DE COLUMNA
                        Text(
                            text = "D${selectedDay + 1} ${formatDate(workout.timestamp)}",
                            style = MaterialTheme.typography.titleSmall

                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {

                            // espacio del radio button
                            Spacer(modifier = Modifier.width(60.dp))

                            Text(
                                text = "Ejercicio",
                                modifier = Modifier.weight(3f),
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )

                            Text(
                                text = "Peso",
                                modifier = Modifier.weight(1.2f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )

                            Text(
                                text = "Reps",
                                modifier = Modifier.weight(1.2f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Spacer(modifier = Modifier.height(8.dp))

                        // 🔥 EJERCICIOS
                        workout.exercises.forEachIndexed { index, exercise ->

                            // 🚫 ignorar descanso
                            if (exercise.name.lowercase() == "descanso") return@forEachIndexed

                            var maxWeight = 0f
                            var maxReps = 0

                            exercise.sets.forEach { set ->

                                if (set.weight > maxWeight) {
                                    maxWeight = set.weight
                                }

                                if (set.reps > maxReps) {
                                    maxReps = set.reps
                                }
                            }

                            val isSelected = selectedExercises[colIndex] == exercise.name

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp)
                                    .background(
                                        if (isSelected) Color(0xFFE3F2FD) else Color.Transparent
                                    )
                                    .padding(6.dp)
                            ) {

                                // 🔘 Selector (columna fija)
                                Box(
                                    modifier = Modifier.width(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    RadioButton(
                                        selected = selectedExercises[colIndex] == exercise.name,
                                        onClick = {
                                            val current = selectedExercises[colIndex]

                                            selectedExercises[colIndex] =
                                                if (current == exercise.name) null
                                                else exercise.name
                                        }
                                    )
                                }

                                // 🏋️ Ejercicio
                                Text(
                                    text = exercise.name,
                                    modifier = Modifier.weight(3f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // ⚖️ Peso
                                Text(
                                    text = "${maxWeight.toInt()}",
                                    modifier = Modifier.weight(1.2f),
                                    textAlign = TextAlign.Center
                                )

                                // 🔢 Reps
                                Text(
                                    text = "${maxReps}",
                                    modifier = Modifier.weight(1.2f),
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedData.isEmpty()) {
                Text("Selecciona ejercicios para ver la gráfica")
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {

                val maxWeight = selectedData.maxOfOrNull { it.second } ?: 0f
                // 🔥 AJUSTAR ESCALA BONITA (redondear)
                val displayMax = ((maxWeight / 10).toInt() + 1) * 10

                val stepSize = 10f // 🔥 escala de 10 en 10

                val displayMaxRounded = ((maxWeight / stepSize).toInt() + 1) * stepSize

                val steps = (displayMaxRounded / stepSize).toInt()
                val spacing = size.width / (selectedData.size.coerceAtLeast(2))
                val leftPadding = 80f
                val topPadding = 40f
                val bottomPadding = 100f

// 🔥 NUEVO BLOQUE (PEGAR AQUÍ EXACTO)
                val chartHeight = size.height - topPadding - bottomPadding

                fun getY(value: Float): Float {
                    return topPadding + chartHeight - (value / displayMaxRounded) * chartHeight
                }

                // 🔥 DIBUJAR EJE Y
                // 🟢 EJE Y (línea vertical)
                drawLine(
                    color = Color.Gray,
                    start = Offset(leftPadding, topPadding),
                    end = Offset(leftPadding, size.height - bottomPadding),
                    strokeWidth = 3f
                )
                for (i in 0..steps) {

                    val value = i * stepSize
                    val y = size.height * 0.8f - (value / displayMax) * (size.height * 0.8f) + 40f

                    // línea horizontal suave
                    drawLine(
                        color = Color.LightGray,
                        start = Offset(leftPadding, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f
                    )

                    // texto (peso)
                    drawIntoCanvas {

                        val paint = Paint().apply {
                            textAlign = Paint.Align.LEFT
                            textSize = 30f
                            color = android.graphics.Color.BLACK
                        }

                        it.nativeCanvas.drawText(
                            "$value",
                            20f,
                            y - 12f,
                            paint   // 🔥 ESTE ES EL QUE FALTABA
                        )
                    }
                }

                selectedData.forEachIndexed { index, point ->

                    val x = leftPadding + spacing * index + spacing / 2
                    val y = getY(point.second)

                    // 🔵 punto
                    drawCircle(
                        color = Color(0xFF4CAF50),
                        radius = 12f,
                        center = Offset(x, y)
                    )

                    // 🔤 texto encima del punto
                    drawIntoCanvas {

                        val paint = Paint().apply {
                            textAlign = Paint.Align.CENTER
                            textSize = 36f
                        }

                        // 🔹 Texto superior (D1, D2, D3)
                        it.nativeCanvas.drawText(
                            "D${index + 1}",
                            x,
                            size.height - 35,
                            paint
                        )

                        // 🔹 Texto inferior (fecha)
                        it.nativeCanvas.drawText(
                            formatDate(point.first),
                            x,
                            size.height - 10,
                            paint
                        )
                    }

                    // 📈 línea
                    if (index > 0) {

                        val prev = selectedData[index - 1]

                        val prevX = leftPadding + spacing * (index - 1) + spacing / 2
                        val prevY = getY(prev.second)

                        drawLine(
                            color = Color(0xFF4CAF50),
                            start = Offset(prevX, prevY),
                            end = Offset(x, y),
                            strokeWidth = 8f
                        )
                    }
                }
            }

            selectedData.forEach {

                Text(
                    text = "Peso max: ${it.second} | Reps max: ${it.third}"
                )
            }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

    }


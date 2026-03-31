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
enum class Trend {
    UP, DOWN, SAME
}

data class AnalysisResult(
    val weightTrend: Trend,
    val repsTrend: Trend,
    val message: String
)

fun analyzeProgress(data: List<Triple<Long, Float, Int>>): AnalysisResult {

    if (data.size < 2) {
        return AnalysisResult(Trend.SAME, Trend.SAME, "No hay suficientes datos")
    }

    val first = data.first()
    val last = data.last()

    val weightTrend = when {
        last.second > first.second -> Trend.UP
        last.second < first.second -> Trend.DOWN
        else -> Trend.SAME
    }

    val repsTrend = when {
        last.third > first.third -> Trend.UP
        last.third < first.third -> Trend.DOWN
        else -> Trend.SAME
    }

    val message = when {

        // 🔥 PROGRESO PERFECTO
        weightTrend == Trend.UP && repsTrend == Trend.UP ->
            "Estás progresando de forma excelente, aumentaste peso y repeticiones.\n" +
                    "Esto indica una mejora real en fuerza y capacidad muscular.\n" +
                    "Mantén este ritmo, pero controla la técnica en cada serie."

        // 💪 FUERZA
        weightTrend == Trend.UP && repsTrend == Trend.SAME ->
            "Estás aumentando el peso correctamente, lo cual es una buena señal de fuerza.\n" +
                    "Mantener las repeticiones con más carga ya es progreso.\n" +
                    "Intenta subir reps progresivamente sin sacrificar ejecución."

        // 📈 RESISTENCIA
        weightTrend == Trend.SAME && repsTrend == Trend.UP ->
            "Estás mejorando tus repeticiones, lo que indica mayor resistencia muscular.\n" +
                    "Tu cuerpo se está adaptando bien al ejercicio actual.\n" +
                    "Es un buen momento para comenzar a subir ligeramente el peso."

        // ⚠️ SOBRECARGA
        weightTrend == Trend.UP && repsTrend == Trend.DOWN ->
            "Subiste el peso, pero perdiste repeticiones en el proceso.\n" +
                    "Esto puede indicar que estás cargando más de lo que puedes controlar.\n" +
                    "Reduce ligeramente el peso y busca estabilidad antes de seguir subiendo."

        // 🔄 AJUSTE
        weightTrend == Trend.DOWN && repsTrend == Trend.UP ->
            "Bajaste el peso y lograste aumentar las repeticiones.\n" +
                    "Esto suele indicar un ajuste positivo en técnica o control.\n" +
                    "Aprovecha esta base para volver a subir peso progresivamente."

        // 🚨 FATIGA
        weightTrend == Trend.DOWN && repsTrend == Trend.DOWN ->
            "Disminuyeron tanto el peso como las repeticiones.\n" +
                    "Esto puede ser señal de fatiga o falta de recuperación.\n" +
                    "Considera descansar mejor o reducir intensidad temporalmente."

        // ⚖️ SIN CAMBIOS
        weightTrend == Trend.SAME && repsTrend == Trend.SAME -> {
            if (data.size >= 3) {
                "Llevas varios entrenamientos sin cambios en peso ni repeticiones.\n" +
                        "Esto indica estancamiento en el progreso.\n" +
                        "Es momento de aumentar carga o repeticiones de forma controlada."
            } else {
                "No hay cambios significativos entre entrenamientos recientes.\n" +
                        "Esto puede ser normal en fases de adaptación.\n" +
                        "En el siguiente entrenamiento intenta exigir un poco más."
            }
        }

        else -> "Análisis no disponible"
    }

    return AnalysisResult(weightTrend, repsTrend, message)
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

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
            ) {

                // 🔥 GRÁFICA PESO
                Canvas(
                    modifier = Modifier
                        .width(300.dp)
                        .height(260.dp)
                ) {

                    val maxWeight = selectedData.maxOfOrNull { it.second } ?: 0f
                    val stepSize = 10f
                    val displayMaxRounded = ((maxWeight / stepSize).toInt() + 1) * stepSize
                    val steps = (displayMaxRounded / stepSize).toInt()

                    val spacing = size.width / (selectedData.size.coerceAtLeast(2))
                    val leftPadding = 80f
                    val topPadding = 40f
                    val bottomPadding = 100f

                    val chartHeight = size.height - topPadding - bottomPadding

                    fun getY(value: Float): Float {
                        return topPadding + chartHeight - (value / displayMaxRounded) * chartHeight
                    }

                    // eje Y
                    drawLine(
                        color = Color.Gray,
                        start = Offset(leftPadding, topPadding),
                        end = Offset(leftPadding, size.height - bottomPadding),
                        strokeWidth = 3f
                    )

                    for (i in 0..steps) {
                        val value = i * stepSize
                        val y = getY(value)

                        drawLine(
                            color = Color.LightGray,
                            start = Offset(leftPadding, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2f
                        )

                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textAlign = Paint.Align.LEFT
                                textSize = 30f
                            }

                            it.nativeCanvas.drawText("$value", 20f, y - 12f, paint)
                        }
                    }

                    selectedData.forEachIndexed { index, point ->

                        val x = leftPadding + spacing * index + spacing / 2
                        val y = getY(point.second)

                        drawCircle(Color(0xFF4CAF50), 12f, Offset(x, y))

                        if (index > 0) {

                            val prev = selectedData[index - 1]
                            val prevX = leftPadding + spacing * (index - 1) + spacing / 2
                            val prevY = getY(prev.second)

                            drawLine(Color(0xFF4CAF50), Offset(prevX, prevY), Offset(x, y), 8f)
                        }
                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textAlign = Paint.Align.CENTER
                                textSize = 28f
                            }

                            val label = "D${selectedDay + 1} ${formatDate(point.first)}"

                            it.nativeCanvas.drawText(
                                label,
                                x,
                                size.height - bottomPadding + 40f,
                                paint
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 🔥 GRÁFICA REPS
                Canvas(
                    modifier = Modifier
                        .width(300.dp)
                        .height(260.dp)
                ) {

                    val maxReps = selectedData.maxOfOrNull { it.third } ?: 0
                    val stepSize = 2f
                    val displayMaxRounded = ((maxReps / stepSize).toInt() + 1) * stepSize
                    val steps = (displayMaxRounded / stepSize).toInt()

                    val spacing = size.width / (selectedData.size.coerceAtLeast(2))
                    val leftPadding = 80f
                    val topPadding = 40f
                    val bottomPadding = 100f

                    val chartHeight = size.height - topPadding - bottomPadding

                    fun getY(value: Float): Float {
                        return topPadding + chartHeight - (value / displayMaxRounded) * chartHeight
                    }

                    drawLine(
                        color = Color.Gray,
                        start = Offset(leftPadding, topPadding),
                        end = Offset(leftPadding, size.height - bottomPadding),
                        strokeWidth = 3f
                    )

                    for (i in 0..steps) {
                        val value = i * stepSize
                        val y = getY(value)

                        drawLine(
                            color = Color.LightGray,
                            start = Offset(leftPadding, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2f
                        )

                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textAlign = Paint.Align.LEFT
                                textSize = 30f
                            }

                            it.nativeCanvas.drawText("$value", 20f, y - 12f, paint)
                        }
                    }

                    selectedData.forEachIndexed { index, point ->

                        val x = leftPadding + spacing * index + spacing / 2
                        val y = getY(point.third.toFloat())

                        drawCircle(Color.Blue, 12f, Offset(x, y))

                        if (index > 0) {
                            val prev = selectedData[index - 1]
                            val prevX = leftPadding + spacing * (index - 1) + spacing / 2
                            val prevY = getY(prev.third.toFloat())

                            drawLine(Color.Blue, Offset(prevX, prevY), Offset(x, y), 8f)
                        }
                        // 🔥 EJE X (FECHAS)
                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textAlign = Paint.Align.CENTER
                                textSize = 28f
                            }

                            val label = "D${selectedDay + 1} ${formatDate(point.first)}"

                            it.nativeCanvas.drawText(
                                label,
                                x,
                                size.height - bottomPadding + 40f,
                                paint
                            )
                        }
                    }

                }
            }
            if (selectedData.size >= 2) {

                val analysis = analyzeProgress(selectedData)

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "🧠 Análisis del entrenamiento",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = analysis.message
                )

                Spacer(modifier = Modifier.height(16.dp))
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


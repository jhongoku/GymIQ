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
    val message: String,
    val score: Int,
    val level: String,
    val insight: String
)

fun analyzeProgress(data: List<Triple<Long, Float, Int>>): AnalysisResult {

    if (data.size < 2) {
        return AnalysisResult(
            Trend.SAME,
            Trend.SAME,
            "No hay suficientes datos",
            0,
            "Sin datos",
            "Entrena al menos dos veces para obtener análisis inteligente."
        )
    }

    // 🔥 ANÁLISIS MULTI-SESIÓN

    val weights = data.map { it.second }
    val reps = data.map { it.third }

// 📊 PROMEDIOS
    val avgWeight = weights.average()
    val avgReps = reps.average()

// 📈 DIFERENCIA TOTAL
    val weightDiff = weights.last() - weights.first()
    val repsDiff = reps.last() - reps.first()

// 📉 DETECCIÓN DE TENDENCIA REAL
    val weightTrend = when {
        weightDiff > 0 -> Trend.UP
        weightDiff < 0 -> Trend.DOWN
        else -> Trend.SAME
    }

    val repsTrend = when {
        repsDiff > 0 -> Trend.UP
        repsDiff < 0 -> Trend.DOWN
        else -> Trend.SAME
    }

// 🔁 CONSISTENCIA (si sube o baja constantemente)
    // 🔁 CONSISTENCIA REAL (peso + reps)
    val isWeightIncreasing = weights.zipWithNext().all { it.second >= it.first }
    val isWeightDecreasing = weights.zipWithNext().all { it.second <= it.first }

    val isRepsIncreasing = reps.zipWithNext().all { it.second >= it.first }
    val isRepsDecreasing = reps.zipWithNext().all { it.second <= it.first }

// 💀 DETECCIÓN CLAVE
    val isRealProgress = isWeightIncreasing && (isRepsIncreasing || reps.last() >= reps.first())
    val isFatigue = isWeightDecreasing && isRepsDecreasing
    val isOverload = isWeightIncreasing && isRepsDecreasing

// 🧠 MENSAJES INTELIGENTES
    val message = when {

        // ⚠️ PRIORIDAD 1 — SOBRECARGA (CRÍTICO)
        isOverload ->
            "Estás aumentando peso pero perdiendo repeticiones.\n" +
                    "Esto indica una sobrecarga progresiva.\n" +
                    "Reduce ligeramente el peso y estabiliza antes de seguir subiendo."

        // 🚨 PRIORIDAD 2 — FATIGA
        isFatigue ->
            "Tu rendimiento está disminuyendo de forma progresiva.\n" +
                    "Esto indica fatiga acumulada.\n" +
                    "Considera descansar o reducir la intensidad temporalmente."

        // 💀 PRIORIDAD 3 — PROGRESO REAL
        isRealProgress ->
            "Estás progresando de forma consistente en las últimas sesiones.\n" +
                    "Tu fuerza está aumentando de manera sólida.\n" +
                    "Sigue así, este es el mejor tipo de progreso."

        // 🚨 ESTANCAMIENTO
        weightTrend == Trend.SAME && repsTrend == Trend.SAME && data.size >= 3 ->
            "No hay cambios en múltiples sesiones.\n" +
                    "Esto indica estancamiento.\n" +
                    "Es momento de variar carga o repeticiones."

        // 💪 PROGRESO GENERAL
        weightTrend == Trend.UP || repsTrend == Trend.UP ->
            "Hay señales de mejora en tu rendimiento.\n" +
                    "Sigue progresando de forma controlada."

        else ->
            "Tu rendimiento se mantiene estable.\n" +
                    "Intenta aumentar ligeramente la intensidad en tu próxima sesión."
    }

    // 🧠 SCORE DE RENDIMIENTO
    var score = 70

    if (isRealProgress) score += 20
    if (isFatigue) score -= 25
    if (isOverload) score -= 15

    if (weightTrend == Trend.UP) score += 5
    if (repsTrend == Trend.UP) score += 5

// límites
    if (score > 100) score = 100
    if (score < 0) score = 0

// 🏷️ NIVEL
    val level = when {
        score >= 85 -> "Excelente"
        score >= 70 -> "Bueno"
        score >= 55 -> "Regular"
        else -> "Bajo"
    }
    // 🧠 INSIGHTS INTELIGENTES
    val insight = when {

        isOverload ->
            "Estás intentando aumentar peso demasiado rápido.\n" +
                    "Primero consolida repeticiones antes de seguir progresando."

        isFatigue ->
            "Tu rendimiento indica fatiga acumulada.\n" +
                    "Podrías beneficiarte de más descanso o una semana ligera."

        isRealProgress ->
            "Tu progreso es sólido y sostenible.\n" +
                    "Este es el enfoque correcto para ganar fuerza a largo plazo."

        weightTrend == Trend.SAME && repsTrend == Trend.SAME ->
            "Tu cuerpo ya se adaptó a este estímulo.\n" +
                    "Necesitas un nuevo desafío para seguir mejorando."

        else ->
            "Tu rendimiento es estable.\n" +
                    "Puedes ajustar ligeramente la intensidad para mejorar."
    }

    return AnalysisResult(weightTrend, repsTrend, message, score, level, insight)
}

// 🔥 NUEVA FUNCIÓN (NO TOCAR LO DEMÁS)
fun calculateWeeklyScore(data: List<Triple<Long, Float, Int>>): Int {

    if (data.isEmpty()) return 0

    val weights = data.map { it.second }
    val reps = data.map { it.third }

    var score = 70

    val weightDiff = weights.last() - weights.first()
    val repsDiff = reps.last() - reps.first()

    if (weightDiff > 0) score += 10
    if (repsDiff > 0) score += 10

    if (weightDiff < 0) score -= 10
    if (repsDiff < 0) score -= 10

    if (score > 100) score = 100
    if (score < 0) score = 0

    return score
}

@Composable
fun ComparisonScreen(
    viewModel: GymViewModel
) {

    val selectedDay = viewModel.selectedDay
    val data = viewModel.getComparisonData(selectedDay)
    val scoreData = viewModel.getScoreHistory(selectedDay)
    // 🔥 DATOS SEMANALES REALES
    val weeklyData = viewModel.getWeeklyAverages(selectedDay)
    // 🔥 CONVERTIR DATOS SEMANALES A FORMATO GRÁFICO
    val weeklyPoints = weeklyData.map {
        it.first.toFloat() to it.second.toFloat()
    }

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

            // 🔥 GRÁFICAS PESO + REPS CON TÍTULO
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
            ) {

                // 🟢 PESO
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Peso",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Canvas(
                        modifier = Modifier
                            .width((selectedData.size * 80).dp)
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

                        drawLine(Color.Gray, Offset(leftPadding, topPadding), Offset(leftPadding, size.height - bottomPadding), 3f)

                        for (i in 0..steps) {
                            val value = i * stepSize
                            val y = getY(value)

                            drawLine(Color.LightGray, Offset(leftPadding, y), Offset(size.width, y), 2f)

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

                                it.nativeCanvas.drawText(
                                    "Sem${index + 1}",
                                    x,
                                    size.height - bottomPadding + 40f,
                                    paint
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(24.dp))

                // 🔵 REPS
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Repeticiones",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Canvas(
                        modifier = Modifier
                            .width((selectedData.size * 80).dp)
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

                        drawLine(Color.Gray, Offset(leftPadding, topPadding), Offset(leftPadding, size.height - bottomPadding), 3f)

                        for (i in 0..steps) {
                            val value = i * stepSize
                            val y = getY(value)

                            drawLine(Color.LightGray, Offset(leftPadding, y), Offset(size.width, y), 2f)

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

                            drawIntoCanvas {
                                val paint = Paint().apply {
                                    textAlign = Paint.Align.CENTER
                                    textSize = 28f
                                }

                                it.nativeCanvas.drawText(
                                    "Sem${index + 1}",
                                    x,
                                    size.height - bottomPadding + 40f,
                                    paint
                                )
                            }
                        }
                    }
                }
            }
            // 🔥 GRÁFICA SEMANAL REAL (PROMEDIOS)
            if (weeklyPoints.size >= 1) {

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Progreso semanal (promedio)",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {

                    val maxScore = 100f
                    val spacing = size.width / (weeklyPoints.size.coerceAtLeast(2))

                    val topPadding = 40f
                    val bottomPadding = 80f
                    val chartHeight = size.height - topPadding - bottomPadding

                    fun getY(value: Float): Float {
                        return topPadding + chartHeight - (value / maxScore) * chartHeight
                    }

                    // eje Y
                    drawLine(
                        color = Color.Gray,
                        start = Offset(60f, topPadding),
                        end = Offset(60f, size.height - bottomPadding),
                        strokeWidth = 3f
                    )

                    // líneas horizontales (0, 50, 100)
                    val steps = listOf(0f, 50f, 100f)

                    steps.forEach { value ->

                        val y = getY(value)

                        drawLine(
                            color = Color.LightGray,
                            start = Offset(60f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2f
                        )

                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textSize = 30f
                            }
                            it.nativeCanvas.drawText("$value", 10f, y - 10f, paint)
                        }
                    }

                    // puntos + línea
                    weeklyPoints.forEachIndexed { index, point ->

                        val x = 60f + spacing * index + spacing / 2
                        val y = getY(point.second)

                        drawCircle(Color(0xFF9C27B0), 10f, Offset(x, y))

                        // etiqueta Sem1, Sem2...
                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textAlign = Paint.Align.CENTER
                                textSize = 28f
                            }

                            val label = "Sem${index + 1}"

                            it.nativeCanvas.drawText(
                                label,
                                x,
                                size.height - bottomPadding + 30f,
                                paint
                            )
                        }

                        // valor
                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textAlign = Paint.Align.CENTER
                                textSize = 26f
                            }

                            it.nativeCanvas.drawText(
                                "${point.second.toInt()}",
                                x,
                                y - 15f,
                                paint
                            )
                        }

                        // línea entre puntos
                        if (index > 0) {
                            val prev = weeklyPoints[index - 1]

                            val prevX = 60f + spacing * (index - 1) + spacing / 2
                            val prevY = getY(prev.second)

                            drawLine(
                                Color(0xFF9C27B0),
                                Offset(prevX, prevY),
                                Offset(x, y),
                                6f
                            )
                        }
                    }
                }
            }
            // 🔥 GRÁFICA DE SCORE
            if (scoreData.size >= 2) {

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Evolución de rendimiento",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {

                    val maxScore = 100f
                    val spacing = size.width / (scoreData.size.coerceAtLeast(2))

                    val topPadding = 40f
                    val bottomPadding = 80f
                    val chartHeight = size.height - topPadding - bottomPadding

                    fun getY(value: Float): Float {
                        return topPadding + chartHeight - (value / maxScore) * chartHeight
                    }

                    // eje Y
                    drawLine(
                        color = Color.Gray,
                        start = Offset(60f, topPadding),
                        end = Offset(60f, size.height - bottomPadding),
                        strokeWidth = 3f
                    )

                    // líneas horizontales (0, 50, 100)
                    val steps = listOf(0f, 50f, 100f)

                    steps.forEach { value ->

                        val y = getY(value)

                        drawLine(
                            color = Color.LightGray,
                            start = Offset(60f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2f
                        )

                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textSize = 30f
                            }
                            it.nativeCanvas.drawText("$value", 10f, y - 10f, paint)
                        }
                    }

                    // puntos y líneas
                    scoreData.forEachIndexed { index, point ->

                        val x = 60f + spacing * index + spacing / 2
                        val y = getY(point.second.toFloat())

                        drawCircle(Color(0xFFFF9800), 10f, Offset(x, y))

                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textAlign = Paint.Align.CENTER
                                textSize = 28f
                            }

                            val label = "Sem${index + 1}"

                            it.nativeCanvas.drawText(
                                label,
                                x,
                                size.height - bottomPadding + 30f,
                                paint
                            )
                        }

                        drawIntoCanvas {
                            val paint = Paint().apply {
                                textAlign = Paint.Align.CENTER
                                textSize = 28f
                            }

                            it.nativeCanvas.drawText(
                                "${point.second}",
                                x,
                                y - 15f,
                                paint
                            )
                        }

                        if (index > 0) {
                            val prev = scoreData[index - 1]

                            val prevX = 60f + spacing * (index - 1) + spacing / 2
                            val prevY = getY(prev.second.toFloat())

                            drawLine(
                                Color(0xFFFF9800),
                                Offset(prevX, prevY),
                                Offset(x, y),
                                6f
                            )
                        }
                    }
                }
            }
            if (selectedData.size >= 2) {

                val analysis = analyzeProgress(selectedData)
                val weeklyScore = calculateWeeklyScore(selectedData)
                val weeklySummary = viewModel.getWeeklySummary(selectedDay)

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Rendimiento: ${analysis.score}/100 (${analysis.level})",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Evolución semanal: $weeklyScore/100",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = analysis.message
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "🧠 Insight:",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = analysis.insight
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "📊 Resumen semanal",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = weeklySummary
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


package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mygymbroapp.GymViewModel
import com.example.mygymbroapp.ui.screens.GymThemeBackground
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


fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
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
fun PremiumLockedCard(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = "🔒 $title",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Disponible en versión premium",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ComparisonScreen(
    viewModel: GymViewModel,
    navController: androidx.navigation.NavController
) {

    val selectedDay = viewModel.selectedDay
    // 🔥 MODO DE VISUALIZACIÓN
    var viewMode by remember { mutableStateOf("SESION") }
    val data = viewModel.getComparisonData(selectedDay)
    val scoreData = viewModel.getScoreHistory(selectedDay)
    // 🔥 DATOS SEMANALES REALES
    val weeklyData = viewModel.getWeeklyAverages(selectedDay)
    // 🔥 CONVERTIR DATOS SEMANALES A FORMATO GRÁFICO
    val weeklyPoints = weeklyData.map {
        it.first.toFloat() to it.second.toFloat()
    }
    // 🔐 MONETIZACIÓN — BLOQUEO FREE VS PREMIUM
    val isPremiumUser = viewModel.isPremiumUser

    val visibleWorkouts = viewModel.workoutHistory
        .filter { it.dayIndex == selectedDay }
        .sortedBy { it.timestamp }
        .let { workouts ->
            if (isPremiumUser) workouts else workouts.takeLast(3)
        }

    val shouldShowPremiumUpgrade = !isPremiumUser

    // 🔥 EJERCICIO SELECCIONADO GLOBALMENTE
    var selectedExerciseName by remember { mutableStateOf<String?>(null) }

    val gymPrimaryColor = Color(0xFFD32F2F)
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

        Text(
            text = "Comparación de entrenamientos",
            style = MaterialTheme.typography.headlineMedium,
            color = primaryTextColor
        )
        Spacer(modifier = Modifier.height(12.dp))

// 🔥 TOGGLE SESIÓN / SEMANA
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(
                onClick = { viewMode = "SESION" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewMode == "SESION") gymSecondaryColor else Color.DarkGray,
                    contentColor = Color.White
                )
            ) {
                Text("Sesión")
            }

            Button(
                onClick = { viewMode = "SEMANA" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewMode == "SEMANA") gymSecondaryColor else Color.DarkGray,
                    contentColor = Color.White
                )
            ) {
                Text("Semana")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Spacer(modifier = Modifier.height(16.dp))

        var expanded by remember { mutableStateOf(false) }

        Box {

            OutlinedButton(
                onClick = { expanded = true },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = gymSecondaryColor,
                    contentColor = Color.White
                )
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

        if (shouldShowPremiumUpgrade) {
            PremiumLockedCard(
                title = "Desbloquea todo con GymIQ Premium",
                description = "Accede a historial ilimitado, análisis avanzado y evolución completa de tus entrenamientos."
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "La activación por compra o suscripción llegará en una próxima actualización.",
                style = MaterialTheme.typography.bodySmall,
                color = primaryTextColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    navController.navigate("premium")
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = gymSecondaryColor,
                    contentColor = Color.White
                )
            ) {
                Text("Ver beneficios premium")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }


        if (visibleWorkouts.size <= 1) {

            Text(
                text = "No hay suficientes datos para comparar",
                color = primaryTextColor
            )

        } else {


            // 🔥 DATOS VISIBLES SEGÚN PLAN
            val workouts = visibleWorkouts

// 🔥 DATOS BASADOS EN EJERCICIO GLOBAL SELECCIONADO
            val selectedData = workouts.mapNotNull { workout ->

                val selectedName = selectedExerciseName ?: return@mapNotNull null

                val exercise = workout.exercises.find {
                    it.name.equals(selectedName, ignoreCase = true)
                } ?: return@mapNotNull null

                var maxWeight = 0f
                var maxReps = 0

                exercise.sets.forEach { set ->
                    if (set.weight > maxWeight) maxWeight = set.weight
                    if (set.reps > maxReps) maxReps = set.reps
                }

                Triple(workout.timestamp, maxWeight, maxReps)
            }

            val bestSession = selectedData.maxWithOrNull(
                compareBy<Triple<Long, Float, Int>> { it.second }
                    .thenBy { it.third }
            )

            val bestWeight = bestSession?.second ?: 0f
            val bestSessionDate = bestSession?.first?.let { formatDate(it) } ?: "--"
            val bestSessionReps = bestSession?.third ?: 0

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
                            .background(Color.White)
                            .padding(8.dp)
                    ) {

                        // 🟡 HEADER DE COLUMNA
                        Text(
                            text = "D${selectedDay + 1} ${formatDate(workout.timestamp)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.Black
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
                                overflow = TextOverflow.Clip,
                                color = Color.Black
                            )

                            Text(
                                text = "Peso",
                                modifier = Modifier.weight(1.2f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                color = Color.Black
                            )

                            Text(
                                text = "Reps",
                                modifier = Modifier.weight(1.2f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                                color = Color.Black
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

                            val isSelected =
                                selectedExerciseName.equals(exercise.name, ignoreCase = true)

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
                                        selected = selectedExerciseName.equals(
                                            exercise.name,
                                            ignoreCase = true
                                        ),
                                        onClick = {
                                            selectedExerciseName =
                                                if (selectedExerciseName.equals(exercise.name, ignoreCase = true)) {
                                                    null
                                                } else {
                                                    exercise.name
                                                }
                                        }
                                    )
                                }

                                // 🏋️ Ejercicio
                                Text(
                                    text = exercise.name,
                                    modifier = Modifier.weight(3f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = Color.Black
                                )

                                // ⚖️ Peso
                                Text(
                                    text = "${maxWeight.toInt()}",
                                    modifier = Modifier.weight(1.2f),
                                    textAlign = TextAlign.Center,
                                    color = Color.Black
                                )

                                // 🔢 Reps
                                Text(
                                    text = "${maxReps}",
                                    modifier = Modifier.weight(1.2f),
                                    textAlign = TextAlign.Center,
                                    color = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            selectedExerciseName?.let { exerciseName ->
                Text(
                    text = "Ejercicio seleccionado: $exerciseName",
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryTextColor
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (selectedData.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Mejor peso",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${bestWeight.toInt()} kg",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Mejor sesión",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bestSessionDate,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Peso ${bestWeight.toInt()} • Reps $bestSessionReps",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (viewMode == "SESION") {

                if (selectedData.isEmpty()) {
                    Text(
                        text = "Selecciona al menos un ejercicio para visualizar tu progreso 💪",
                        color = primaryTextColor
                    )
                }

                if (selectedData.isNotEmpty()) {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = "Peso",
                                    color = Color.Black
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Canvas(
                                    modifier = Modifier
                                        .width(maxOf(300.dp, (selectedData.size * 80).dp))
                                        .height(260.dp)
                                ) {

                                    val maxWeight = selectedData.maxOfOrNull { it.second } ?: 0f
                                    val spacing = size.width / (selectedData.size.coerceAtLeast(2))

                                    val leftPadding = 80f
                                    val topPadding = 40f
                                    val bottomPadding = 80f

                                    val chartHeight = size.height - topPadding - bottomPadding

                                    fun getY(value: Float): Float {
                                        return topPadding + chartHeight - (value / maxWeight.coerceAtLeast(1f)) * chartHeight
                                    }

                                    val steps = 4
                                    val stepValue = maxWeight / steps

                                    for (i in 0..steps) {
                                        val value = stepValue * i
                                        val y = getY(value)

                                        drawLine(
                                            color = Color.LightGray,
                                            start = Offset(leftPadding, y),
                                            end = Offset(size.width, y),
                                            strokeWidth = 2f
                                        )

                                        drawIntoCanvas {
                                            val paint = Paint().apply {
                                                textSize = 26f
                                            }

                                            it.nativeCanvas.drawText(
                                                value.toInt().toString(),
                                                10f,
                                                y,
                                                paint
                                            )
                                        }
                                    }

                                    selectedData.forEachIndexed { index, point ->

                                        val x = leftPadding + spacing * index + spacing / 2
                                        val y = getY(point.second)

                                        drawCircle(Color(0xFF4CAF50), 10f, Offset(x, y))

                                        if (index > 0) {
                                            val prev = selectedData[index - 1]
                                            val prevX = leftPadding + spacing * (index - 1) + spacing / 2
                                            val prevY = getY(prev.second)

                                            drawLine(
                                                Color(0xFF4CAF50),
                                                Offset(prevX, prevY),
                                                Offset(x, y),
                                                6f
                                            )
                                        }

                                        drawIntoCanvas {
                                            val paint = Paint().apply {
                                                textAlign = Paint.Align.CENTER
                                                textSize = 28f
                                            }

                                            it.nativeCanvas.drawText(
                                                formatDate(point.first),
                                                x,
                                                size.height - 20f,
                                                paint
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(24.dp))

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = "Repeticiones",
                                    color = Color.Black
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Canvas(
                                    modifier = Modifier
                                        .width(maxOf(300.dp, (selectedData.size * 80).dp))
                                        .height(260.dp)
                                ) {

                                    val maxReps = selectedData.maxOfOrNull { it.third } ?: 0
                                    val spacing = size.width / (selectedData.size.coerceAtLeast(2))

                                    val leftPadding = 80f
                                    val topPadding = 40f
                                    val bottomPadding = 80f

                                    val chartHeight = size.height - topPadding - bottomPadding

                                    fun getY(value: Float): Float {
                                        return topPadding + chartHeight - (value / maxReps.coerceAtLeast(1).toFloat()) * chartHeight
                                    }

                                    val steps = 5
                                    val stepValue = maxReps / steps.toFloat()

                                    for (i in 0..steps) {
                                        val value = stepValue * i
                                        val y = getY(value)

                                        drawLine(
                                            color = Color.LightGray,
                                            start = Offset(leftPadding, y),
                                            end = Offset(size.width, y),
                                            strokeWidth = 2f
                                        )

                                        drawIntoCanvas {
                                            val paint = Paint().apply {
                                                textSize = 26f
                                            }

                                            it.nativeCanvas.drawText(
                                                value.toInt().toString(),
                                                10f,
                                                y,
                                                paint
                                            )
                                        }
                                    }

                                    selectedData.forEachIndexed { index, point ->

                                        val x = leftPadding + spacing * index + spacing / 2
                                        val y = getY(point.third.toFloat())

                                        drawCircle(Color.Blue, 10f, Offset(x, y))

                                        if (index > 0) {
                                            val prev = selectedData[index - 1]
                                            val prevX = leftPadding + spacing * (index - 1) + spacing / 2
                                            val prevY = getY(prev.third.toFloat())

                                            drawLine(
                                                Color.Blue,
                                                Offset(prevX, prevY),
                                                Offset(x, y),
                                                6f
                                            )
                                        }

                                        drawIntoCanvas {
                                            val paint = Paint().apply {
                                                textAlign = Paint.Align.CENTER
                                                textSize = 28f
                                            }

                                            it.nativeCanvas.drawText(
                                                formatDate(point.first),
                                                x,
                                                size.height - 20f,
                                                paint
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

// 🔥 MODO SEMANA
            if (viewMode == "SEMANA") {

                if (!isPremiumUser) {
                    PremiumLockedCard(
                        title = "Análisis semanal",
                        description = "Actualiza a PREMIUM para desbloquear evolución semanal y análisis extendido."
                    )
                } else {

                    if (weeklyPoints.isEmpty()) {
                        Text(
                            text = "Entrena al menos 3 veces para desbloquear el análisis semanal 💪",
                            color = primaryTextColor
                        )
                    }

                    if (weeklyPoints.size == 1) {
                        Text(
                            text = "Necesitas más semanas para ver evolución 📈",
                            color = primaryTextColor
                        )
                    }

                    if (weeklyPoints.isNotEmpty()) {

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Progreso semanal (promedio)",
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryTextColor
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                                    .padding(12.dp)
                            ) {

                                val maxValue = weeklyPoints.maxOfOrNull { it.second } ?: 0f
                                val spacing = size.width / (weeklyPoints.size.coerceAtLeast(2))

                                val leftPadding = 80f
                                val topPadding = 40f
                                val bottomPadding = 80f

                                val chartHeight = size.height - topPadding - bottomPadding

                                fun getY(value: Float): Float {
                                    return topPadding + chartHeight - (value / maxValue.coerceAtLeast(1f)) * chartHeight
                                }

                                val steps = 4
                                val stepValue = maxValue / steps

                                for (i in 0..steps) {
                                    val value = stepValue * i
                                    val y = getY(value)

                                    drawLine(
                                        color = Color.LightGray,
                                        start = Offset(leftPadding, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 2f
                                    )

                                    drawIntoCanvas {
                                        val paint = Paint().apply {
                                            textSize = 26f
                                        }

                                        it.nativeCanvas.drawText(
                                            value.toInt().toString(),
                                            10f,
                                            y,
                                            paint
                                        )
                                    }
                                }

                                weeklyPoints.forEachIndexed { index, point ->

                                    val x = leftPadding + spacing * index + spacing / 2
                                    val y = getY(point.second)

                                    drawCircle(Color(0xFF9C27B0), 10f, Offset(x, y))

                                    if (index > 0) {
                                        val prev = weeklyPoints[index - 1]
                                        val prevX = leftPadding + spacing * (index - 1) + spacing / 2
                                        val prevY = getY(prev.second)

                                        drawLine(
                                            Color(0xFF9C27B0),
                                            Offset(prevX, prevY),
                                            Offset(x, y),
                                            6f
                                        )
                                    }

                                    drawIntoCanvas {
                                        val paint = Paint().apply {
                                            textAlign = Paint.Align.CENTER
                                            textSize = 28f
                                        }

                                        it.nativeCanvas.drawText(
                                            "Sem${index + 1}",
                                            x,
                                            size.height - 20f,
                                            paint
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isPremiumUser) {
                Spacer(modifier = Modifier.height(16.dp))

                PremiumLockedCard(
                    title = "Análisis inteligente",
                    description = "Actualiza a PREMIUM para desbloquear score, insights y resumen semanal."
                )
            } else {
                if (selectedData.size < 2) {
                    Text(
                        text = "Entrena al menos 2 veces este ejercicio para ver análisis inteligente 🧠",
                        color = primaryTextColor
                    )
                } else if (selectedData.size >= 2) {

                    val analysis = viewModel.analyzeProgress(selectedData)
                    val weeklyScore = calculateWeeklyScore(selectedData)
                    val weeklySummary = viewModel.getWeeklySummary(selectedDay)

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Rendimiento: ${analysis.score}/100 (${analysis.level})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = primaryTextColor
                    )

                    Text(
                        text = "Evolución semanal: $weeklyScore/100",
                        style = MaterialTheme.typography.bodyMedium,
                        color = primaryTextColor
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = analysis.message,
                        color = primaryTextColor
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "🧠 Insight:",
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryTextColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = analysis.insight,
                        color = primaryTextColor
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "📊 Resumen semanal",
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryTextColor
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = weeklySummary,
                        color = primaryTextColor
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            selectedData.forEach {
                Text(
                    text = "Peso max: ${it.second} | Reps max: ${it.third}",
                    color = primaryTextColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
    }
}




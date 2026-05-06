package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.res.painterResource
import com.example.mygymbroapp.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mygymbroapp.GymViewModel
import com.example.mygymbroapp.ui.screens.GymThemeBackground
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ComparisonScreenV2(
    viewModel: GymViewModel,
    navController: NavController
) {
    val gymPrimaryColor = remember(viewModel.userProfile.gymPrimaryColorHex) {
        runCatching {
            Color(android.graphics.Color.parseColor(viewModel.userProfile.gymPrimaryColorHex))
        }.getOrElse { Color(0xFFD32F2F) }
    }

    var selectedDay by remember { mutableStateOf(viewModel.selectedDay) }
    var dayDropdownExpanded by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf("") }
    var exerciseDropdownExpanded by remember { mutableStateOf(false) }

    val workoutsForDay = viewModel.workoutHistory
        .filter { it.dayIndex == selectedDay }
        .sortedBy { it.timestamp }
        .takeLast(4)

    val exerciseNames = workoutsForDay
        .flatMap { it.exercises }
        .map { it.name.trim() }
        .distinct()
        .sorted()

    LaunchedEffect(viewModel.workoutHistory.size) {
        viewModel.selectedDay = selectedDay
    }

    // Resetear ejercicio seleccionado si cambia el día
    LaunchedEffect(selectedDay) {
        selectedExercise = ""
    }

    // Datos de los entrenamientos para el ejercicio seleccionado
    data class SessionData(
        val timestamp: Long,
        val maxWeight: Float,
        val maxReps: Int,
        val totalVolume: Float
    )

    val sessionDataList: List<SessionData> = if (selectedExercise.isBlank()) emptyList()
    else workoutsForDay.mapNotNull { workout ->
        val exercise = workout.exercises.firstOrNull {
            it.name.trim().equals(selectedExercise.trim(), ignoreCase = true)
        } ?: return@mapNotNull null
        val maxWeight = exercise.sets.maxOfOrNull { it.weight } ?: 0f
        val maxReps = exercise.sets.maxOfOrNull { it.reps } ?: 0
        val totalVolume = exercise.sets.sumOf { (it.weight * it.reps).toDouble() }.toFloat()
        SessionData(workout.timestamp, maxWeight, maxReps, totalVolume)
    }

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // ── TÍTULO ────────────────────────────────────────────────────────
        Text(
            text = "Informe de entrenamientos",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // ── DROPDOWN DÍA ─────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Selecciona el día",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    OutlinedButton(
                        onClick = { dayDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFF5F5F5),
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Día ${selectedDay + 1}", fontWeight = FontWeight.Bold)
                    }
                    DropdownMenu(
                        expanded = dayDropdownExpanded,
                        onDismissRequest = { dayDropdownExpanded = false }
                    ) {
                        for (d in 0..6) {
                            DropdownMenuItem(
                                text = { Text("Día ${d + 1}") },
                                onClick = {
                                    selectedDay = d
                                    dayDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // ── DROPDOWN EJERCICIO ────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Selecciona un ejercicio",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (exerciseNames.isEmpty()) {
                    Text(
                        text = "No hay entrenamientos registrados para este día.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                } else {
                    Box {
                        OutlinedButton(
                            onClick = { exerciseDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFFF5F5F5),
                                contentColor = Color.Black
                            )
                        ) {
                            Text(
                                text = if (selectedExercise.isBlank()) "Elige un ejercicio" else selectedExercise,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DropdownMenu(
                            expanded = exerciseDropdownExpanded,
                            onDismissRequest = { exerciseDropdownExpanded = false }
                        ) {
                            exerciseNames.forEach { name ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = {
                                        selectedExercise = name
                                        exerciseDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── TABLA DE ENTRENAMIENTOS ───────────────────────────────────────
        if (selectedExercise.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Evolución de $selectedExercise",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (sessionDataList.isEmpty()) {
                        Text(
                            text = "No hay registros de este ejercicio en el día seleccionado.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    } else {
                        // Tabla horizontal con scroll
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Columna de etiquetas
                            Column(
                                modifier = Modifier.width(80.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Peso máx", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text("Reps máx", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }

                            // Columnas de sesiones
                            sessionDataList.forEach { session ->
                                val weightText = if (session.maxWeight % 1f == 0f)
                                    "${session.maxWeight.toInt()} kg"
                                else
                                    "${session.maxWeight} kg"

                                Column(
                                    modifier = Modifier
                                        .width(100.dp)
                                        .background(Color(0xFFF3F4F6), RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = dateFormat.format(Date(session.timestamp)),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1565C0),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = weightText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${session.maxReps} reps",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE65100),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── GRÁFICAS DE PROGRESIÓN ────────────────────────────────────────
        if (sessionDataList.size >= 2) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Progresión de peso",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    androidx.compose.foundation.Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        val maxWeight = sessionDataList.maxOf { it.maxWeight }
                        val minWeight = sessionDataList.minOf { it.maxWeight }
                        val weightRange = (maxWeight - minWeight).coerceAtLeast(1f)

                        val leftPadding = 60f
                        val topPadding = 20f
                        val bottomPadding = 40f
                        val rightPadding = 20f
                        val chartWidth = size.width - leftPadding - rightPadding
                        val chartHeight = size.height - topPadding - bottomPadding
                        val spacing = chartWidth / (sessionDataList.size - 1).coerceAtLeast(1)

                        // Ejes
                        drawLine(
                            color = androidx.compose.ui.graphics.Color(0xFF333333),
                            start = androidx.compose.ui.geometry.Offset(leftPadding, topPadding),
                            end = androidx.compose.ui.geometry.Offset(leftPadding, size.height - bottomPadding),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = androidx.compose.ui.graphics.Color(0xFF333333),
                            start = androidx.compose.ui.geometry.Offset(leftPadding, size.height - bottomPadding),
                            end = androidx.compose.ui.geometry.Offset(size.width - rightPadding, size.height - bottomPadding),
                            strokeWidth = 3f
                        )

                        // Líneas guía horizontales
                        val steps = 4
                        for (i in 0..steps) {
                            val value = minWeight + (weightRange / steps) * i
                            val y = size.height - bottomPadding - (chartHeight * i / steps)
                            drawLine(
                                color = androidx.compose.ui.graphics.Color(0xFFE0E0E0),
                                start = androidx.compose.ui.geometry.Offset(leftPadding, y),
                                end = androidx.compose.ui.geometry.Offset(size.width - rightPadding, y),
                                strokeWidth = 1f
                            )
                            drawIntoCanvas { canvas ->
                                val paint = android.graphics.Paint().apply {
                                    textSize = 24f
                                    color = android.graphics.Color.GRAY
                                    textAlign = android.graphics.Paint.Align.RIGHT
                                }
                                canvas.nativeCanvas.drawText(
                                    if (value % 1f == 0f) "${value.toInt()}" else "$value",
                                    leftPadding - 6f,
                                    y + 8f,
                                    paint
                                )
                            }
                        }

                        // Puntos y línea
                        sessionDataList.forEachIndexed { index, session ->
                            val x = leftPadding + spacing * index
                            val y = size.height - bottomPadding - ((session.maxWeight - minWeight) / weightRange) * chartHeight

                            if (index > 0) {
                                val prev = sessionDataList[index - 1]
                                val prevX = leftPadding + spacing * (index - 1)
                                val prevY = size.height - bottomPadding - ((prev.maxWeight - minWeight) / weightRange) * chartHeight
                                drawLine(
                                    color = androidx.compose.ui.graphics.Color(0xFF2E7D32),
                                    start = androidx.compose.ui.geometry.Offset(prevX, prevY),
                                    end = androidx.compose.ui.geometry.Offset(x, y),
                                    strokeWidth = 4f
                                )
                            }

                            drawCircle(
                                color = androidx.compose.ui.graphics.Color(0xFF2E7D32),
                                radius = 10f,
                                center = androidx.compose.ui.geometry.Offset(x, y)
                            )

                            // Fecha en eje X
                            drawIntoCanvas { canvas ->
                                val paint = android.graphics.Paint().apply {
                                    textSize = 22f
                                    color = android.graphics.Color.GRAY
                                    textAlign = android.graphics.Paint.Align.CENTER
                                }
                                val shortDate = SimpleDateFormat("dd/MM", Locale.getDefault())
                                    .format(Date(session.timestamp))
                                canvas.nativeCanvas.drawText(
                                    shortDate,
                                    x,
                                    size.height - 8f,
                                    paint
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Progresión de repeticiones",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    androidx.compose.foundation.Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        val maxReps = sessionDataList.maxOf { it.maxReps.toFloat() }
                        val minReps = sessionDataList.minOf { it.maxReps.toFloat() }
                        val repsRange = (maxReps - minReps).coerceAtLeast(1f)

                        val leftPadding = 60f
                        val topPadding = 20f
                        val bottomPadding = 40f
                        val rightPadding = 20f
                        val chartWidth = size.width - leftPadding - rightPadding
                        val chartHeight = size.height - topPadding - bottomPadding
                        val spacing = chartWidth / (sessionDataList.size - 1).coerceAtLeast(1)

                        // Ejes
                        drawLine(
                            color = androidx.compose.ui.graphics.Color(0xFF333333),
                            start = androidx.compose.ui.geometry.Offset(leftPadding, topPadding),
                            end = androidx.compose.ui.geometry.Offset(leftPadding, size.height - bottomPadding),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = androidx.compose.ui.graphics.Color(0xFF333333),
                            start = androidx.compose.ui.geometry.Offset(leftPadding, size.height - bottomPadding),
                            end = androidx.compose.ui.geometry.Offset(size.width - rightPadding, size.height - bottomPadding),
                            strokeWidth = 3f
                        )

                        // Líneas guía horizontales
                        val steps = 4
                        for (i in 0..steps) {
                            val value = minReps + (repsRange / steps) * i
                            val y = size.height - bottomPadding - (chartHeight * i / steps)
                            drawLine(
                                color = androidx.compose.ui.graphics.Color(0xFFE0E0E0),
                                start = androidx.compose.ui.geometry.Offset(leftPadding, y),
                                end = androidx.compose.ui.geometry.Offset(size.width - rightPadding, y),
                                strokeWidth = 1f
                            )
                            drawIntoCanvas { canvas ->
                                val paint = android.graphics.Paint().apply {
                                    textSize = 24f
                                    color = android.graphics.Color.GRAY
                                    textAlign = android.graphics.Paint.Align.RIGHT
                                }
                                canvas.nativeCanvas.drawText(
                                    "${value.toInt()}",
                                    leftPadding - 6f,
                                    y + 8f,
                                    paint
                                )
                            }
                        }

                        // Puntos y línea
                        sessionDataList.forEachIndexed { index, session ->
                            val x = leftPadding + spacing * index
                            val y = size.height - bottomPadding - ((session.maxReps - minReps) / repsRange) * chartHeight

                            if (index > 0) {
                                val prev = sessionDataList[index - 1]
                                val prevX = leftPadding + spacing * (index - 1)
                                val prevY = size.height - bottomPadding - ((prev.maxReps - minReps) / repsRange) * chartHeight
                                drawLine(
                                    color = androidx.compose.ui.graphics.Color(0xFFE65100),
                                    start = androidx.compose.ui.geometry.Offset(prevX, prevY),
                                    end = androidx.compose.ui.geometry.Offset(x, y),
                                    strokeWidth = 4f
                                )
                            }

                            drawCircle(
                                color = androidx.compose.ui.graphics.Color(0xFFE65100),
                                radius = 10f,
                                center = androidx.compose.ui.geometry.Offset(x, y)
                            )

                            // Fecha en eje X
                            drawIntoCanvas { canvas ->
                                val paint = android.graphics.Paint().apply {
                                    textSize = 22f
                                    color = android.graphics.Color.GRAY
                                    textAlign = android.graphics.Paint.Align.CENTER
                                }
                                val shortDate = SimpleDateFormat("dd/MM", Locale.getDefault())
                                    .format(Date(session.timestamp))
                                canvas.nativeCanvas.drawText(
                                    shortDate,
                                    x,
                                    size.height - 8f,
                                    paint
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── SCORE Y PERSONAJE ─────────────────────────────────────────────
        if (sessionDataList.isNotEmpty()) {
            val lastScore = viewModel.workoutHistory
                .filter { it.dayIndex == selectedDay }
                .sortedBy { it.timestamp }
                .lastOrNull()?.score ?: 0

            val userGender = viewModel.userProfile.gender
            val isFemale = userGender == "Mujer"

            val characterImage = when {
                lastScore >= 85 -> if (isFemale) R.drawable.rank_female_4 else R.drawable.rank_male_4
                lastScore >= 70 -> if (isFemale) R.drawable.rank_female_3 else R.drawable.rank_male_3
                lastScore >= 55 -> if (isFemale) R.drawable.rank_female_2 else R.drawable.rank_male_2
                else -> if (isFemale) R.drawable.rank_female_1 else R.drawable.rank_male_1
            }

            val characterTitle = when {
                lastScore >= 85 -> if (isFemale) "¡Eres una Amazona Guerrera! 🏆" else "¡Eres un Bárbaro Legendario! 🏆"
                lastScore >= 70 -> if (isFemale) "¡Amazona en ascenso! 💪" else "¡Bárbaro en ascenso! 💪"
                lastScore >= 55 -> if (isFemale) "¡Amazona con potencial! 🔥" else "¡Bárbaro con potencial! 🔥"
                else -> if (isFemale) "¡Amazona en batalla! ⚔️" else "¡Bárbaro en batalla! ⚔️"
            }

            val characterMessage = when {
                lastScore >= 85 -> if (isFemale)
                    "Tu puntaje es $lastScore. Estás en un punto óptimo — tu fuerza y dedicación te han llevado a la cima. Sigue dominando cada entrenamiento."
                else
                    "Tu puntaje es $lastScore. Has alcanzado el nivel legendario — tu fuerza es imparable. Cada entrenamiento te hace más poderoso."

                lastScore >= 70 -> if (isFemale)
                    "Tu puntaje es $lastScore. Eres una amazona que se está esforzando — sigue así y llegarás a la cima. Tu progreso es sólido y constante."
                else
                    "Tu puntaje es $lastScore. Eres un bárbaro que se está forjando — sigue empujando y alcanzarás la leyenda. Tu progreso es real."

                lastScore >= 55 -> if (isFemale)
                    "Tu puntaje es $lastScore. Puedes dar mucho más de lo que tienes ahora — tu potencial está apenas despertando. No te rindas."
                else
                    "Tu puntaje es $lastScore. Tienes el potencial de un gran bárbaro — solo necesitas más consistencia. Tu mejor versión está por llegar."

                else -> if (isFemale)
                    "Tu puntaje es $lastScore. Has tenido muchas batallas y te pasan factura — no te desanimes. Cada guerrera tuvo un comienzo difícil. Sigue adelante."
                else
                    "Tu puntaje es $lastScore. Has tenido muchas batallas y te pasan factura — no te desanimes. Todo bárbaro legendario comenzó desde abajo. Sigue adelante."
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = characterTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1565C0),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Image(
                        painter = painterResource(id = characterImage),
                        contentDescription = characterTitle,
                        modifier = Modifier
                            .size(220.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = characterMessage,
                        fontSize = 14.sp,
                        color = Color(0xFF333333),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Score: $lastScore / 100",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // ── ANÁLISIS INTELIGENTE ──────────────────────────────────────────
        if (sessionDataList.isNotEmpty()) {
            val userGoal = viewModel.userProfile.goal
            val firstSession = sessionDataList.first()
            val lastSession = sessionDataList.last()
            val weightProgress = lastSession.maxWeight - firstSession.maxWeight
            val repsProgress = lastSession.maxReps - firstSession.maxReps

            val progressionMessage: String = when {
                // Solo un entrenamiento
                sessionDataList.size == 1 -> when (userGoal) {
                    "Hipertrofia" ->
                        "Este es tu primer registro de $selectedExercise. En hipertrofia la clave es la progresión constante — intenta aumentar el peso o las repeticiones en cada sesión para estimular el crecimiento muscular."
                    "Fuerza" ->
                        "Este es tu primer registro de $selectedExercise. Para desarrollar fuerza enfócate en cargas altas con buena técnica. En tu próximo entreno intenta superar el peso actual aunque sea en pequeñas cantidades."
                    "Resistencia" ->
                        "Este es tu primer registro de $selectedExercise. Para mejorar la resistencia trabaja aumentando las repeticiones progresivamente. En tu próximo entreno intenta hacer una o dos repeticiones más."
                    "Recomposición corporal" ->
                        "Este es tu primer registro de $selectedExercise. En recomposición corporal la constancia es clave — intenta progresar en peso o repeticiones en cada sesión para asegurar tu evolución."
                    else ->
                        "Este es tu primer registro de $selectedExercise. Recuerda que en cada entrenamiento debes progresar sea en peso o en repeticiones para asegurar tu evolución. ¡Buen inicio!"
                }

                // Sin progresión en ninguna variable
                weightProgress <= 0f && repsProgress <= 0 -> when (userGoal) {
                    "Hipertrofia" ->
                        "Evidenciamos que no hubo progresión de peso ni repeticiones desde el primer registro. En hipertrofia es importante generar un estímulo progresivo — intenta aumentar aunque sea 2.5kg o una repetición en tu próximo entreno para seguir creciendo."
                    "Fuerza" ->
                        "Evidenciamos que no hubo progresión de peso ni repeticiones. Para desarrollar fuerza el cuerpo necesita estímulos crecientes — en tu próximo entreno intenta superar el peso actual con buena técnica."
                    "Resistencia" ->
                        "Evidenciamos que no hubo progresión de repeticiones ni peso. Para mejorar la resistencia muscular intenta agregar una o dos repeticiones más en tu próximo entreno manteniendo el control del movimiento."
                    "Recomposición corporal" ->
                        "Evidenciamos que no hubo progresión desde el primer registro. En recomposición corporal necesitas progresar para asegurar que tu cuerpo cambia — intenta aumentar el peso o las repeticiones en tu próxima sesión."
                    else ->
                        "Evidenciamos que no hubo progresión de peso o repeticiones desde el primer entreno. Recuerda que la progresión en pesos o repeticiones asegura la evolución de tu entrenamiento. ¡Tú puedes!"
                }

                // Progresión en peso pero no en repeticiones
                weightProgress > 0f && repsProgress <= 0 -> when (userGoal) {
                    "Hipertrofia" ->
                        "¡Muy bien, progresaste en peso! En hipertrofia esto es una excelente señal. Sigue aumentando el peso en pequeñas cantidades para mantener tu evolución. Recuerda que en la pantalla de entrenar hoy puedes registrar tu progreso con el botón de aumentar peso."
                    "Fuerza" ->
                        "¡Excelente progreso en peso! Para fuerza esto es exactamente lo que buscamos. Continúa aumentando la carga de manera controlada con buena técnica. Usa el botón de aumentar peso en la pantalla de entrenar hoy para no perder el seguimiento."
                    "Resistencia" ->
                        "Progresaste en peso, eso es positivo. Para resistencia también es importante aumentar las repeticiones — intenta en tu próximo entreno mantener el peso actual y sumar una o dos repeticiones más para mejorar tu capacidad de trabajo."
                    "Recomposición corporal" ->
                        "¡Bien hecho, aumentaste el peso! En recomposición corporal progresar en carga es importante. Sigue aumentando el peso en pequeñas cantidades y también intenta sumar repeticiones para optimizar tu evolución."
                    else ->
                        "¡Muy bien, progresaste en peso en este entrenamiento! Sigue aumentando el peso en pequeñas cantidades para mantener tu evolución. Recuerda que en la pantalla de entrenar hoy puedes ir registrando tu progreso con el botón de aumentar peso."
                }

                // Progresión en repeticiones pero no en peso
                weightProgress <= 0f && repsProgress > 0 -> when (userGoal) {
                    "Hipertrofia" ->
                        "¡Subiste repeticiones, muy bien! En hipertrofia aumentar las repeticiones es una forma válida de progresar. Cuando llegues a manejar bien el peso actual con estas repeticiones es momento de subir la carga. Usa el botón de aumentar repeticiones en entrenar hoy para registrar tu avance."
                    "Fuerza" ->
                        "Subiste repeticiones, eso es positivo. Para fuerza el objetivo principal es aumentar la carga — cuando domines el peso actual con estas repeticiones intenta subir el peso en tu próximo entreno aunque sea en pequeñas cantidades."
                    "Resistencia" ->
                        "¡Excelente, subiste repeticiones! Para resistencia esto es exactamente lo que buscamos. Sigue aumentando las repeticiones progresivamente para mejorar tu capacidad de trabajo. Registra tu avance en la pantalla de entrenar hoy con el botón de aumentar repeticiones."
                    "Recomposición corporal" ->
                        "¡Muy bien, subiste repeticiones! En recomposición corporal progresar en repeticiones es una señal positiva. Sigue así y cuando domines el peso actual con estas repeticiones intenta subir la carga para continuar transformando tu cuerpo."
                    else ->
                        "¡Veo que subiste repeticiones, muy bien! Recuerda que la manera más segura de progresar es aumentando las repeticiones hasta que manejes bien el peso actual. Registra tu progreso en la pantalla de entrenar hoy con el botón de aumentar repeticiones."
                }

                // Progresión en ambas variables
                else -> when (userGoal) {
                    "Hipertrofia" ->
                        "¡Progreso total! Subiste tanto en peso como en repeticiones — esto es el estímulo ideal para hipertrofia. Tu músculo está recibiendo exactamente el desafío que necesita para crecer. Sigue así y mantén esta progresión constante."
                    "Fuerza" ->
                        "¡Progreso completo! Aumentaste peso y repeticiones — señal de que tu fuerza está creciendo de manera sólida. Este es el camino correcto. Sigue aplicando cargas progresivas con buena técnica para seguir desarrollando tu fuerza."
                    "Resistencia" ->
                        "¡Excelente evolución! Subiste en peso y repeticiones — tu capacidad de trabajo está mejorando notablemente. Sigue aumentando el volumen de entrenamiento para seguir desarrollando tu resistencia muscular."
                    "Recomposición corporal" ->
                        "¡Progreso completo! Aumentaste peso y repeticiones — esto es ideal para la recomposición corporal. Tu cuerpo está respondiendo al entrenamiento de manera óptima. Mantén esta constancia y verás los cambios que buscas."
                    else ->
                        "¡Progreso total! Subiste tanto en peso como en repeticiones. Este es el mejor tipo de progreso — sigue así y mantén esta evolución constante en cada entrenamiento."
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Progresión de entrenamiento",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Resumen numérico
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Peso", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                val weightText = if (lastSession.maxWeight % 1f == 0f)
                                    "${lastSession.maxWeight.toInt()} kg"
                                else "${lastSession.maxWeight} kg"
                                Text(weightText, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2E7D32))
                                if (weightProgress > 0f) {
                                    val progressText = if (weightProgress % 1f == 0f)
                                        "+${weightProgress.toInt()} kg"
                                    else "+$weightProgress kg"
                                    Text(progressText, fontSize = 12.sp, color = Color(0xFF2E7D32))
                                } else if (weightProgress < 0f) {
                                    Text("$weightProgress kg", fontSize = 12.sp, color = Color(0xFFD32F2F))
                                } else {
                                    Text("Sin cambio", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Reps", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${lastSession.maxReps} reps", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFE65100))
                                if (repsProgress > 0) {
                                    Text("+$repsProgress reps", fontSize = 12.sp, color = Color(0xFF2E7D32))
                                } else if (repsProgress < 0) {
                                    Text("$repsProgress reps", fontSize = 12.sp, color = Color(0xFFD32F2F))
                                } else {
                                    Text("Sin cambio", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Volumen total por sesión",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.Gray,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                sessionDataList.forEach { session ->
                                    val shortDate = SimpleDateFormat("dd/MM", Locale.getDefault())
                                        .format(Date(session.timestamp))
                                    val volumeText = if (session.totalVolume % 1f == 0f)
                                        "${session.totalVolume.toInt()} kg"
                                    else "${session.totalVolume} kg"
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(shortDate, fontSize = 11.sp, color = Color.Gray)
                                        Text(
                                            volumeText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1565C0)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mensaje de análisis
                    Text(
                        text = progressionMessage,
                        fontSize = 14.sp,
                        color = Color(0xFF333333),
                        lineHeight = 22.sp
                    )

                    if (userGoal.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Objetivo: $userGoal",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
    }
}

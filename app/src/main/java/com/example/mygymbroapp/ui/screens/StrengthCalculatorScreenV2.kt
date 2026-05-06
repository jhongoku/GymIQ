package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mygymbroapp.GymViewModel
import com.example.mygymbroapp.ui.screens.GymThemeBackground
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import com.example.mygymbroapp.model.SavedRoutine
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrengthCalculatorScreenV2(
    viewModel: GymViewModel
) {
    val gymPrimaryColor = remember(viewModel.userProfile.gymPrimaryColorHex) {
        runCatching {
            Color(android.graphics.Color.parseColor(viewModel.userProfile.gymPrimaryColorHex))
        }.getOrElse { Color(0xFFD32F2F) }
    }

    val naranja = Color(0xFFFF9800)
    val azul = Color(0xFF1565C0)
    val verde = Color(0xFF2E7D32)

    // Estados de selección
    var selectedMuscleGroup by remember { mutableStateOf("") }
    var selectedStation by remember { mutableStateOf("") }
    var selectedWeight by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableStateOf("kg") }
    var selectedReps by remember { mutableStateOf("") }
    var muscleGroupExpanded by remember { mutableStateOf(false) }
    var stationExpanded by remember { mutableStateOf(false) }
    var weightExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var repsExpanded by remember { mutableStateOf(false) }
    var bodyWeight by remember { mutableStateOf("") }
    var roundingFactor by remember { mutableStateOf(2.5f) }

    // Objetivo seleccionado para creador de rutina
    var selectedGoal by remember { mutableStateOf("") }

    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("saved_routines", Context.MODE_PRIVATE) }
    var savedRoutines by remember { mutableStateOf(loadSavedRoutines(sharedPreferences)) }
    var showSavedPanel by remember { mutableStateOf(false) }
    var selectedDayFilter by remember { mutableStateOf(-1) }
    var dayFilterExpanded by remember { mutableStateOf(false) }
    var selectedDayToSave by remember { mutableStateOf(0) }
    var dayToSaveExpanded by remember { mutableStateOf(false) }
    val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
    var showSavedToast by remember { mutableStateOf(false) }
    var routineToDelete by remember { mutableStateOf<com.example.mygymbroapp.model.SavedRoutine?>(null) }

    LaunchedEffect(showSavedToast) {
        if (showSavedToast) {
            delay(3000L)
            showSavedToast = false
        }
    }

    // Cálculo 1RM con Epley
    val weightValue = selectedWeight.toFloatOrNull()
    val repsValue = selectedReps.toIntOrNull()
    val oneRMRaw: Float? = if (weightValue != null && repsValue != null && weightValue > 0f && repsValue > 0) {
        weightValue * (1f + repsValue / 30f)
    } else null
    val oneRM: Float? = oneRMRaw?.let { roundTo(it, roundingFactor) }

    // Porcentajes por objetivo
    val fuerzaWeight = oneRMRaw?.let { roundTo(it * 0.90f, roundingFactor) }
    val fuerzaWeightLow = oneRMRaw?.let { roundTo(it * 0.85f, roundingFactor) }
    val hipertrofiaWeight = oneRMRaw?.let { roundTo(it * 0.72f, roundingFactor) }
    val hipertrofiaWeightLow = oneRMRaw?.let { roundTo(it * 0.65f, roundingFactor) }
    val resistenciaWeight = oneRMRaw?.let { roundTo(it * 0.57f, roundingFactor) }
    val resistenciaWeightLow = oneRMRaw?.let { roundTo(it * 0.50f, roundingFactor) }
    val recomposicionWeight = oneRMRaw?.let { roundTo(it * 0.75f, roundingFactor) }
    val recomposicionWeightLow = oneRMRaw?.let { roundTo(it * 0.70f, roundingFactor) }

    fun formatW(w: Float): String = if (w % 1f == 0f) "${w.toInt()}" else String.format("%.1f", w)

    val repOptions = (1..25).toList()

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
            text = "Calculadora de Fuerza 1RM\ny Creador de Rutinas",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            lineHeight = 30.sp
        )

        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = { showSavedPanel = !showSavedPanel },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (showSavedPanel) azul else Color(0xFF37474F),
                contentColor = Color.White
            )
        ) {
            Text(
                text = if (showSavedPanel) "Ocultar rutinas guardadas" else "Ver rutinas guardadas (${savedRoutines.size})",
                fontWeight = FontWeight.Bold
            )
        }

        if (showSavedPanel) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Rutinas Guardadas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.Black
                    )
                    ExposedDropdownMenuBox(
                        expanded = dayFilterExpanded,
                        onExpandedChange = { dayFilterExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = if (selectedDayFilter == -1) "Todos los días" else dayNames[selectedDayFilter],
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Filtrar por día") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayFilterExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = azul,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = dayFilterExpanded,
                            onDismissRequest = { dayFilterExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todos los días") },
                                onClick = { selectedDayFilter = -1; dayFilterExpanded = false }
                            )
                            dayNames.forEachIndexed { index, name ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = { selectedDayFilter = index; dayFilterExpanded = false }
                                )
                            }
                        }
                    }
                    val filtered = if (selectedDayFilter == -1) savedRoutines else savedRoutines.filter { it.dayIndex == selectedDayFilter }
                    if (filtered.isEmpty()) {
                        Text(
                            text = if (selectedDayFilter == -1) "No hay rutinas guardadas." else "No hay rutinas para ${dayNames[selectedDayFilter]}.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    } else {
                        filtered.forEach { routine ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${dayNames[routine.dayIndex]} — ${routine.station}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color.Black
                                            )
                                            Text(
                                                text = "${routine.muscleGroup} · ${routine.goal.replaceFirstChar { it.uppercase() }} · 1RM: ${formatW(routine.oneRM)} ${routine.unit}",
                                                fontSize = 12.sp,
                                                color = Color(0xFF555555)
                                            )
                                        }
                                        TextButton(
                                            onClick = {
                                                routineToDelete = routine
                                            },
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(
                                                text = "Eliminar rutina",
                                                fontSize = 12.sp,
                                                color = Color(0xFFD32F2F)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(azul, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Text("Sem", modifier = Modifier.width(52.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("Sets", modifier = Modifier.width(42.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                                        Text("Reps", modifier = Modifier.width(46.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                                        Text("Peso", modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                                        Text("Nota", modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                    getWeekData(routine).forEachIndexed { idx, (sets, reps, weight) ->
                                        val weekNum = idx + 1
                                        val isHighlighted = routine.highlightedWeek == weekNum
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    when {
                                                        isHighlighted -> Color(0xFFFFEB3B)
                                                        weekNum % 2 == 0 -> Color(0xFFF0F0F0)
                                                        else -> Color.White
                                                    },
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .clickable {
                                                    val newHighlight = if (isHighlighted) -1 else weekNum
                                                    val updated = savedRoutines.map {
                                                        if (it.id == routine.id) it.copy(highlightedWeek = newHighlight) else it
                                                    }
                                                    saveSavedRoutines(sharedPreferences, updated)
                                                    savedRoutines = updated
                                                }
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Sem $weekNum", modifier = Modifier.width(52.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            Text(sets, modifier = Modifier.width(42.dp), fontSize = 14.sp, textAlign = TextAlign.Center, color = Color.Black, fontWeight = FontWeight.Bold)
                                            Text(reps, modifier = Modifier.width(46.dp), fontSize = 14.sp, textAlign = TextAlign.Center, color = Color.Black, fontWeight = FontWeight.Bold)
                                            Text("$weight ${routine.unit}", modifier = Modifier.weight(1f), fontSize = 14.sp, textAlign = TextAlign.Center, color = azul, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = (routine.notes ?: emptyList()).getOrElse(idx) { "" },
                                                modifier = Modifier.weight(1f),
                                                fontSize = 11.sp,
                                                color = if (isHighlighted) Color(0xFF1A1A1A) else Color(0xFF666666),
                                                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── CARD DE ENTRADA ───────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Grupo muscular
                ExposedDropdownMenuBox(
                    expanded = muscleGroupExpanded,
                    onExpandedChange = { muscleGroupExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedMuscleGroup,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grupo muscular", fontWeight = FontWeight.Bold) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = muscleGroupExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = azul,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = muscleGroupExpanded,
                        onDismissRequest = { muscleGroupExpanded = false }
                    ) {
                        viewModel.muscleStationCatalog.keys.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group) },
                                onClick = {
                                    selectedMuscleGroup = group
                                    selectedStation = ""
                                    muscleGroupExpanded = false
                                }
                            )
                        }
                    }
                }

                // Estación
                ExposedDropdownMenuBox(
                    expanded = stationExpanded && selectedMuscleGroup.isNotEmpty(),
                    onExpandedChange = { if (selectedMuscleGroup.isNotEmpty()) stationExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedStation,
                        onValueChange = {},
                        readOnly = true,
                        enabled = selectedMuscleGroup.isNotEmpty(),
                        label = { Text("Estación", fontWeight = FontWeight.Bold) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stationExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = azul,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = stationExpanded && selectedMuscleGroup.isNotEmpty(),
                        onDismissRequest = { stationExpanded = false }
                    ) {
                        (viewModel.muscleStationCatalog[selectedMuscleGroup] ?: emptyList()).forEach { station ->
                            DropdownMenuItem(
                                text = { Text(station) },
                                onClick = {
                                    selectedStation = station
                                    stationExpanded = false
                                }
                            )
                        }
                    }
                }

                // Peso
                Text("Peso", fontWeight = FontWeight.Bold, color = Color.Black)
                ExposedDropdownMenuBox(
                    expanded = weightExpanded,
                    onExpandedChange = { weightExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedWeight,
                        onValueChange = { selectedWeight = it },
                        readOnly = false,
                        label = { Text("Selecciona o escribe el peso") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = weightExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = azul,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = weightExpanded,
                        onDismissRequest = { weightExpanded = false }
                    ) {
                        weightOptions.forEach { w ->
                            val label = if (w % 1f == 0f) "${w.toInt()}" else "$w"
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedWeight = label
                                    weightExpanded = false
                                }
                            )
                        }
                    }
                }

                // Unidad
                Text("Unidad", fontWeight = FontWeight.Bold, color = Color.Black)
                ExposedDropdownMenuBox(
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedUnit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Unidad") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = azul,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = unitExpanded,
                        onDismissRequest = { unitExpanded = false }
                    ) {
                        listOf("kg", "lb").forEach { unit ->
                            DropdownMenuItem(
                                text = { Text(unit) },
                                onClick = { selectedUnit = unit; unitExpanded = false }
                            )
                        }
                    }
                }

                // Repeticiones
                Text("Repeticiones", fontWeight = FontWeight.Bold, color = Color.Black)
                ExposedDropdownMenuBox(
                    expanded = repsExpanded,
                    onExpandedChange = { repsExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedReps,
                        onValueChange = { selectedReps = it },
                        readOnly = false,
                        label = { Text("Selecciona o escribe las reps") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = repsExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = azul,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = repsExpanded,
                        onDismissRequest = { repsExpanded = false }
                    ) {
                        repOptions.forEach { r ->
                            DropdownMenuItem(
                                text = { Text("$r") },
                                onClick = { selectedReps = "$r"; repsExpanded = false }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Tu peso corporal", fontWeight = FontWeight.Bold, color = Color.Black)
                OutlinedTextField(
                    value = bodyWeight,
                    onValueChange = { bodyWeight = it },
                    label = { Text("Escribe tu peso corporal (kg)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = azul,
                        unfocusedBorderColor = Color.Gray
                    )
                )
            }
        }

        // ── 1RM ESTIMADO ──────────────────────────────────────────────────
        if (oneRM != null) {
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
                        text = "1RM Estimado (Fórmula Epley)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${formatW(oneRM)} $selectedUnit",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = azul,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Basado en ${selectedWeight} $selectedUnit × ${selectedReps} reps",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Redondear a:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(2.5f, 5f).forEach { factor ->
                            Button(
                                onClick = { roundingFactor = factor },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (roundingFactor == factor) azul else Color(0xFFE0E0E0),
                                    contentColor = if (roundingFactor == factor) Color.White else Color.Black
                                )
                            ) {
                                Text(
                                    text = if (factor == 2.5f) "2.5" else "5",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // ── NIVEL DE FUERZA ───────────────────────────────────────────────
            val bodyWeightValue = bodyWeight.toFloatOrNull()
            if (oneRM != null && bodyWeightValue != null && bodyWeightValue > 0f) {
                val ratio = oneRM / bodyWeightValue
                val isFemale = viewModel.userProfile.gender == "Mujer"

                val level = if (isFemale) {
                    when {
                        ratio < 0.3f -> "Principiante"
                        ratio < 0.7f -> "Intermedio"
                        ratio < 1.0f -> "Avanzado"
                        else -> "Élite"
                    }
                } else {
                    when {
                        ratio < 0.5f -> "Principiante"
                        ratio < 1.0f -> "Intermedio"
                        ratio < 1.5f -> "Avanzado"
                        else -> "Élite"
                    }
                }

                val levelColor = when (level) {
                    "Principiante" -> Color(0xFF9E9E9E)
                    "Intermedio" -> Color(0xFF2E7D32)
                    "Avanzado" -> Color(0xFF1565C0)
                    "Élite" -> Color(0xFFD32F2F)
                    else -> Color.Black
                }

                val levelIcon = when (level) {
                    "Principiante" -> "🌱"
                    "Intermedio" -> "💪"
                    "Avanzado" -> "🏆"
                    "Élite" -> "⚡"
                    else -> ""
                }

                val levelMessage = when (level) {
                    "Principiante" -> "Estás comenzando tu camino. Cada entrenamiento te acerca a tu mejor versión — sigue siendo consistente."
                    "Intermedio" -> "Tu fuerza está por encima del promedio. Tienes una base sólida para seguir progresando."
                    "Avanzado" -> "Tu nivel de fuerza es notable. Estás en el grupo de los más fuertes — sigue empujando tus límites."
                    "Élite" -> "Nivel élite. Tu fuerza es excepcional — estás entre los más fuertes de tu categoría."
                    else -> ""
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
                            text = "Tu Nivel de Fuerza",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$levelIcon $level",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = levelColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ratio fuerza/peso: ${String.format("%.2f", ratio)}x",
                            fontSize = 13.sp,
                            color = Color(0xFF555555),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = levelMessage,
                            fontSize = 14.sp,
                            color = Color(0xFF444444),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // ── 4 CARDS DE OBJETIVOS ──────────────────────────────────────
            Text(
                text = "Toca una card para ver tu plan de rutina",
                fontSize = 13.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Card Fuerza
            GoalCard(
                title = "💪 Fuerza",
                isSelected = selectedGoal == "fuerza",
                borderColor = Color(0xFFD32F2F),
                onTap = { selectedGoal = if (selectedGoal == "fuerza") "" else "fuerza" }
            ) {
                GoalCardContent(
                    weightLow = fuerzaWeightLow!!,
                    weightHigh = fuerzaWeight!!,
                    repsRange = "1 — 5",
                    sets = "4 — 6",
                    unit = selectedUnit,
                    formatW = ::formatW,
                    description = "Cargas muy altas para desarrollar fuerza máxima y adaptaciones neuromusculares."
                )
            }

            // Card Hipertrofia
            GoalCard(
                title = "🏋️ Hipertrofia",
                isSelected = selectedGoal == "hipertrofia",
                borderColor = naranja,
                onTap = { selectedGoal = if (selectedGoal == "hipertrofia") "" else "hipertrofia" }
            ) {
                GoalCardContent(
                    weightLow = hipertrofiaWeightLow!!,
                    weightHigh = hipertrofiaWeight!!,
                    repsRange = "6 — 12",
                    sets = "3 — 4",
                    unit = selectedUnit,
                    formatW = ::formatW,
                    description = "Rango óptimo para estimular el crecimiento muscular con volumen moderado-alto."
                )
            }

            // Card Resistencia
            GoalCard(
                title = "🔥 Resistencia",
                isSelected = selectedGoal == "resistencia",
                borderColor = verde,
                onTap = { selectedGoal = if (selectedGoal == "resistencia") "" else "resistencia" }
            ) {
                GoalCardContent(
                    weightLow = resistenciaWeightLow!!,
                    weightHigh = resistenciaWeight!!,
                    repsRange = "15 — 25",
                    sets = "2 — 3",
                    unit = selectedUnit,
                    formatW = ::formatW,
                    description = "Cargas bajas y altas repeticiones para desarrollar resistencia muscular local."
                )
            }

            // Card Recomposición
            GoalCard(
                title = "⚖️ Recomposición Corporal",
                isSelected = selectedGoal == "recomposicion",
                borderColor = azul,
                onTap = { selectedGoal = if (selectedGoal == "recomposicion") "" else "recomposicion" }
            ) {
                GoalCardContent(
                    weightLow = recomposicionWeightLow!!,
                    weightHigh = recomposicionWeight!!,
                    repsRange = "8 — 15",
                    sets = "3 — 4",
                    unit = selectedUnit,
                    formatW = ::formatW,
                    description = "Combina estímulos de fuerza e hipertrofia para perder grasa y ganar músculo simultáneamente."
                )
            }

            // ── CREADOR DE RUTINA ─────────────────────────────────────────
            if (selectedGoal.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Creador de Rutina",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (selectedGoal) {
                                "fuerza" -> "Plan de Fuerza — 4 semanas"
                                "hipertrofia" -> "Plan de Hipertrofia — 6 semanas"
                                "resistencia" -> "Plan de Resistencia — 4 semanas"
                                "recomposicion" -> "Plan de Recomposición — 8 semanas"
                                else -> ""
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = azul,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        when (selectedGoal) {
                            "fuerza" -> FuerzaRoutine(oneRMRaw, selectedUnit, ::formatW, roundingFactor)
                            "hipertrofia" -> HipertrofiaRoutine(oneRMRaw, selectedUnit, ::formatW, roundingFactor)
                            "resistencia" -> ResistenciaRoutine(oneRMRaw, selectedUnit, ::formatW, roundingFactor)
                            "recomposicion" -> RecomposicionRoutine(oneRMRaw, selectedUnit, ::formatW, roundingFactor)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color(0xFFE0E0E0))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Guardar esta rutina",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ExposedDropdownMenuBox(
                            expanded = dayToSaveExpanded,
                            onExpandedChange = { dayToSaveExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = dayNames[selectedDayToSave],
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Día de la semana") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayToSaveExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = azul,
                                    unfocusedBorderColor = Color.Gray
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = dayToSaveExpanded,
                                onDismissRequest = { dayToSaveExpanded = false }
                            ) {
                                dayNames.forEachIndexed { index, name ->
                                    DropdownMenuItem(
                                        text = { Text(name) },
                                        onClick = {
                                            selectedDayToSave = index
                                            dayToSaveExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (oneRMRaw != null) {
                                    val routineNotes = when (selectedGoal) {
                                        "fuerza" -> listOf("Base — técnica", "Aumenta carga", "Alta intensidad", "Pico de fuerza")
                                        "hipertrofia" -> listOf("Adaptación", "Volumen base", "Sube volumen", "Más intensidad", "Consolidación", "Sobrecarga final")
                                        "resistencia" -> listOf("Base resistencia", "Sube sets", "Más carga", "Consolidación")
                                        "recomposicion" -> listOf("Base metabólica", "Sube reps", "Más volumen", "Descarga activa", "Sube intensidad", "Más carga", "Consolidación", "Pico final")
                                        else -> emptyList()
                                    }
                                    val routine = SavedRoutine(
                                        id = UUID.randomUUID().toString(),
                                        dayIndex = selectedDayToSave,
                                        station = selectedStation,
                                        muscleGroup = selectedMuscleGroup,
                                        goal = selectedGoal,
                                        oneRM = oneRMRaw,
                                        unit = selectedUnit,
                                        roundingFactor = roundingFactor,
                                        savedAt = System.currentTimeMillis(),
                                        notes = routineNotes
                                    )
                                    val updated = savedRoutines + routine
                                    saveSavedRoutines(sharedPreferences, updated)
                                    savedRoutines = updated
                                    showSavedToast = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = azul,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Guardar rutina", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
    if (showSavedToast) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .padding(bottom = 32.dp)
                    .background(Color(0xFF2E7D32), RoundedCornerShape(24.dp))
                    .padding(horizontal = 28.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "✓ Rutina guardada exitosamente",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
    routineToDelete?.let { routineBeingDeleted ->
        AlertDialog(
            onDismissRequest = { routineToDelete = null },
            title = {
                Text(
                    text = "¿Eliminar rutina?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas eliminar la rutina de ${routineBeingDeleted.station} — ${
                        when (routineBeingDeleted.goal) {
                            "fuerza" -> "Fuerza"
                            "hipertrofia" -> "Hipertrofia"
                            "resistencia" -> "Resistencia"
                            "recomposicion" -> "Recomposición"
                            else -> routineBeingDeleted.goal
                        }
                    } del Día ${routineBeingDeleted.dayIndex + 1}? Esta acción no se puede deshacer.",
                    fontSize = 15.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = savedRoutines.toMutableList()
                        updated.removeAll { it.id == routineBeingDeleted.id }
                        savedRoutines = updated
                        saveSavedRoutines(sharedPreferences, updated)
                        routineToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = Color.White
                    )
                ) {
                    Text("Sí, eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Button(
                    onClick = { routineToDelete = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1565C0),
                        contentColor = Color.White
                    )
                ) {
                    Text("Cancelar", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
    }
}

@Composable
private fun GoalCard(
    title: String,
    isSelected: Boolean,
    borderColor: Color,
    onTap: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) borderColor else Color.LightGray,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        onClick = onTap
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = borderColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun GoalCardContent(
    weightLow: Float,
    weightHigh: Float,
    repsRange: String,
    sets: String,
    unit: String,
    formatW: (Float) -> String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        GoalStat(label = "Peso", value = "${formatW(weightLow)}–${formatW(weightHigh)} $unit")
        GoalStat(label = "Reps", value = repsRange)
        GoalStat(label = "Sets", value = sets)
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = description, fontSize = 15.sp, color = Color(0xFF444444), lineHeight = 22.sp)
}

@Composable
private fun GoalStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 14.sp, color = Color(0xFF555555), fontWeight = FontWeight.Bold)
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    }
}

@Composable
private fun WeekRow(week: Int, sets: String, reps: String, weight: String, unit: String, note: String = "") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (week % 2 == 0) Color(0xFFF5F5F5) else Color.White,
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Sem $week", modifier = Modifier.width(60.dp), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(sets, modifier = Modifier.width(48.dp), fontSize = 18.sp, textAlign = TextAlign.Center, color = Color.Black, fontWeight = FontWeight.Bold)
        Text(reps, modifier = Modifier.width(56.dp), fontSize = 18.sp, textAlign = TextAlign.Center, color = Color.Black, fontWeight = FontWeight.Bold)
        Text("$weight $unit", modifier = Modifier.weight(1f), fontSize = 18.sp, textAlign = TextAlign.Center, color = Color(0xFF1565C0), fontWeight = FontWeight.Bold)
        if (note.isNotBlank()) {
            Text(note, fontSize = 13.sp, color = Color(0xFF444444), modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun RoutineHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1565C0), RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text("Semana", modifier = Modifier.width(60.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Sets", modifier = Modifier.width(48.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
        Text("Reps", modifier = Modifier.width(56.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
        Text("Peso", modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
        Text("Nota", modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun FuerzaRoutine(oneRM: Float?, unit: String, formatW: (Float) -> String, roundingFactor: Float) {
    if (oneRM == null) return
    val w1 = roundTo(oneRM * 0.80f, roundingFactor)
    val w2 = roundTo(oneRM * 0.85f, roundingFactor)
    val w3 = roundTo(oneRM * 0.90f, roundingFactor)
    val w4 = roundTo(oneRM * 0.95f, roundingFactor)

    Text(
        text = "Progresión lineal de 4 semanas. Cada semana aumentas la intensidad acercándote a tu máximo.",
        fontSize = 15.sp, color = Color(0xFF444444), lineHeight = 20.sp
    )
    Spacer(modifier = Modifier.height(10.dp))
    RoutineHeader()
    Spacer(modifier = Modifier.height(4.dp))
    WeekRow(1, "6", "5", formatW(w1), unit, "Base — técnica")
    WeekRow(2, "5", "4", formatW(w2), unit, "Aumenta carga")
    WeekRow(3, "5", "3", formatW(w3), unit, "Alta intensidad")
    WeekRow(4, "4", "2", formatW(w4), unit, "Pico de fuerza")
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "⚡ Al terminar este bloque de 4 semanas tu cuerpo estará listo para una fase de hipertrofia con mayor carga base.",
        fontSize = 12.sp, color = Color(0xFF1565C0), lineHeight = 18.sp
    )
}

@Composable
private fun HipertrofiaRoutine(oneRM: Float?, unit: String, formatW: (Float) -> String, roundingFactor: Float) {
    if (oneRM == null) return
    val w1 = roundTo(oneRM * 0.65f, roundingFactor)
    val w2 = roundTo(oneRM * 0.70f, roundingFactor)
    val w3 = roundTo(oneRM * 0.72f, roundingFactor)
    val w4 = roundTo(oneRM * 0.75f, roundingFactor)
    val w5 = roundTo(oneRM * 0.78f, roundingFactor)
    val w6 = roundTo(oneRM * 0.80f, roundingFactor)

    Text(
        text = "Progresión de 6 semanas. Volumen alto con aumento gradual de la carga para maximizar el crecimiento muscular.",
        fontSize = 15.sp, color = Color(0xFF444444), lineHeight = 20.sp
    )
    Spacer(modifier = Modifier.height(10.dp))
    RoutineHeader()
    Spacer(modifier = Modifier.height(4.dp))
    WeekRow(1, "3", "12", formatW(w1), unit, "Adaptación")
    WeekRow(2, "3", "10", formatW(w2), unit, "Volumen base")
    WeekRow(3, "4", "10", formatW(w3), unit, "Sube volumen")
    WeekRow(4, "4", "8", formatW(w4), unit, "Más intensidad")
    WeekRow(5, "4", "8", formatW(w5), unit, "Consolidación")
    WeekRow(6, "4", "6", formatW(w6), unit, "Sobrecarga final")
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "💪 Al terminar este bloque de 6 semanas habrás ganado masa muscular. Puedes hacer un bloque de fuerza para consolidar las ganancias.",
        fontSize = 12.sp, color = naranja, lineHeight = 18.sp
    )
}

@Composable
private fun ResistenciaRoutine(oneRM: Float?, unit: String, formatW: (Float) -> String, roundingFactor: Float) {
    if (oneRM == null) return
    val w1 = roundTo(oneRM * 0.50f, roundingFactor)
    val w2 = roundTo(oneRM * 0.55f, roundingFactor)
    val w3 = roundTo(oneRM * 0.58f, roundingFactor)
    val w4 = roundTo(oneRM * 0.62f, roundingFactor)

    Text(
        text = "Progresión de 4 semanas. Alta repetición con cargas controladas para mejorar la resistencia muscular local.",
        fontSize = 15.sp, color = Color(0xFF444444), lineHeight = 20.sp
    )
    Spacer(modifier = Modifier.height(10.dp))
    RoutineHeader()
    Spacer(modifier = Modifier.height(4.dp))
    WeekRow(1, "2", "20", formatW(w1), unit, "Base resistencia")
    WeekRow(2, "3", "18", formatW(w2), unit, "Sube sets")
    WeekRow(3, "3", "15", formatW(w3), unit, "Más carga")
    WeekRow(4, "3", "15", formatW(w4), unit, "Consolidación")
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "🔥 Al terminar este bloque tu resistencia muscular habrá mejorado notablemente. Ideal para pasar a una fase de hipertrofia.",
        fontSize = 12.sp, color = Color(0xFF2E7D32), lineHeight = 18.sp
    )
}

@Composable
private fun RecomposicionRoutine(oneRM: Float?, unit: String, formatW: (Float) -> String, roundingFactor: Float) {
    if (oneRM == null) return
    val w1 = roundTo(oneRM * 0.65f, roundingFactor)
    val w2 = roundTo(oneRM * 0.68f, roundingFactor)
    val w3 = roundTo(oneRM * 0.70f, roundingFactor)
    val w4 = roundTo(oneRM * 0.72f, roundingFactor)
    val w5 = roundTo(oneRM * 0.74f, roundingFactor)
    val w6 = roundTo(oneRM * 0.76f, roundingFactor)
    val w7 = roundTo(oneRM * 0.78f, roundingFactor)
    val w8 = roundTo(oneRM * 0.80f, roundingFactor)

    Text(
        text = "Progresión de 8 semanas dividida en 2 bloques de 4. Combina estímulos de hipertrofia y fuerza para perder grasa y ganar músculo.",
        fontSize = 15.sp, color = Color(0xFF444444), lineHeight = 20.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text("Bloque 1 — Acumulación (sem 1-4)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = azul)
    Spacer(modifier = Modifier.height(6.dp))
    RoutineHeader()
    Spacer(modifier = Modifier.height(4.dp))
    WeekRow(1, "3", "15", formatW(w1), unit, "Base metabólica")
    WeekRow(2, "3", "12", formatW(w2), unit, "Sube reps")
    WeekRow(3, "4", "12", formatW(w3), unit, "Más volumen")
    WeekRow(4, "4", "10", formatW(w4), unit, "Descarga activa")
    Spacer(modifier = Modifier.height(10.dp))
    Text("Bloque 2 — Intensificación (sem 5-8)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
    Spacer(modifier = Modifier.height(6.dp))
    RoutineHeader()
    Spacer(modifier = Modifier.height(4.dp))
    WeekRow(5, "4", "10", formatW(w5), unit, "Sube intensidad")
    WeekRow(6, "4", "8", formatW(w6), unit, "Más carga")
    WeekRow(7, "4", "8", formatW(w7), unit, "Consolidación")
    WeekRow(8, "3", "6", formatW(w8), unit, "Pico final")
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "⚖️ Al completar estas 8 semanas habrás mejorado tu composición corporal. Puedes repetir el ciclo o pasar a un bloque específico de fuerza o hipertrofia.",
        fontSize = 12.sp, color = azul, lineHeight = 18.sp
    )
}

private fun roundTo(value: Float, factor: Float): Float {
    return (kotlin.math.round(value / factor) * factor)
}

private fun loadSavedRoutines(sharedPreferences: android.content.SharedPreferences): List<SavedRoutine> {
    val json = sharedPreferences.getString("saved_routines", null) ?: return emptyList()
    return try {
        val gson = com.google.gson.GsonBuilder().serializeNulls().create()
        val type = object : TypeToken<List<SavedRoutine>>() {}.type
        val result: List<SavedRoutine>? = gson.fromJson(json, type)
        result?.map { routine ->
            routine.copy(
                notes = routine.notes ?: emptyList()
            )
        } ?: emptyList()
    } catch (e: Exception) {
        try {
            sharedPreferences.edit().remove("saved_routines").apply()
        } catch (e2: Exception) { }
        emptyList()
    }
}

private fun saveSavedRoutines(prefs: android.content.SharedPreferences, routines: List<SavedRoutine>) {
    prefs.edit().putString("saved_routines", Gson().toJson(routines)).apply()
}

private fun getWeekData(routine: SavedRoutine): List<Triple<String, String, String>> {
    val rm = routine.oneRM
    val rf = routine.roundingFactor
    val fmt: (Float) -> String = { w -> if (w % 1f == 0f) "${w.toInt()}" else String.format("%.1f", w) }
    return when (routine.goal) {
        "fuerza" -> listOf(
            Triple("6", "5", fmt(roundTo(rm * 0.80f, rf))),
            Triple("5", "4", fmt(roundTo(rm * 0.85f, rf))),
            Triple("5", "3", fmt(roundTo(rm * 0.90f, rf))),
            Triple("4", "2", fmt(roundTo(rm * 0.95f, rf)))
        )
        "hipertrofia" -> listOf(
            Triple("3", "12", fmt(roundTo(rm * 0.65f, rf))),
            Triple("3", "10", fmt(roundTo(rm * 0.70f, rf))),
            Triple("4", "10", fmt(roundTo(rm * 0.72f, rf))),
            Triple("4", "8", fmt(roundTo(rm * 0.75f, rf))),
            Triple("4", "8", fmt(roundTo(rm * 0.78f, rf))),
            Triple("4", "6", fmt(roundTo(rm * 0.80f, rf)))
        )
        "resistencia" -> listOf(
            Triple("2", "20", fmt(roundTo(rm * 0.50f, rf))),
            Triple("3", "18", fmt(roundTo(rm * 0.55f, rf))),
            Triple("3", "15", fmt(roundTo(rm * 0.58f, rf))),
            Triple("3", "15", fmt(roundTo(rm * 0.62f, rf)))
        )
        "recomposicion" -> listOf(
            Triple("3", "15", fmt(roundTo(rm * 0.65f, rf))),
            Triple("3", "12", fmt(roundTo(rm * 0.68f, rf))),
            Triple("4", "12", fmt(roundTo(rm * 0.70f, rf))),
            Triple("4", "10", fmt(roundTo(rm * 0.72f, rf))),
            Triple("4", "10", fmt(roundTo(rm * 0.74f, rf))),
            Triple("4", "8", fmt(roundTo(rm * 0.76f, rf))),
            Triple("4", "8", fmt(roundTo(rm * 0.78f, rf))),
            Triple("3", "6", fmt(roundTo(rm * 0.80f, rf)))
        )
        else -> emptyList()
    }
}

private val naranja = Color(0xFFFF9800)
private val azul = Color(0xFF1565C0)

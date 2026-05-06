package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mygymbroapp.model.SetData
import com.example.mygymbroapp.model.WorkoutData
import androidx.compose.foundation.layout.Spacer
import com.example.mygymbroapp.model.WeeklyPlan
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.mygymbroapp.model.WeekEvent
import com.example.mygymbroapp.model.EventType
import com.example.mygymbroapp.model.Exercise
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import com.example.mygymbroapp.GymViewModel
import com.example.mygymbroapp.ui.screens.GymThemeBackground
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.mygymbroapp.model.CompletedWorkout
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay

val weightOptions = buildList {
    var w = 2.5f
    while (w <= 50f) { add(w); w += 2.5f }
    w = 55f
    while (w <= 200f) { add(w); w += 5f }
    w = 210f
    while (w <= 1000f) { add(w); w += 10f }
}

val repOptions = (1..25).toList()
val setsOptions = (1..8).toList()

val exerciseNameSuggestions: Map<String, Map<String, String>> = mapOf(
    "Pecho" to mapOf(
        "Banco Plano" to "Press de Banca Plano",
        "Banco Inclinado" to "Press de Banca Inclinado",
        "Banco Declinado" to "Press de Banca Declinado",
        "Contractora de pecho" to "Contractora de Pecho",
        "Peso corporal" to "Fondos de Pecho"
    ),
    "Cuello" to mapOf(
        "Lastre" to "Flexión de Cuello con Lastre",
        "Peso corporal" to "Flexión de Cuello"
    ),
    "Deltoides" to mapOf(
        "Polea Multipower" to "Elevación Lateral en Polea",
        "Mancuerna" to "Elevación Lateral con Mancuerna",
        "Barra" to "Press Militar con Barra",
        "Maquina Smith" to "Press de Hombro en Smith",
        "Hammer" to "Press Hammer de Hombro"
    ),
    "Hombro" to mapOf(
        "Polea Multipower" to "Elevación Frontal en Polea",
        "Mancuerna" to "Press de Hombro con Mancuerna",
        "Barra" to "Press Militar con Barra",
        "Maquina Smith" to "Press de Hombro en Smith",
        "Hammer" to "Press Hammer de Hombro"
    ),
    "Biceps" to mapOf(
        "Mancuerna" to "Curl de Bíceps con Mancuerna",
        "Polea Multipower" to "Curl de Bíceps en Polea",
        "Banco Predicador" to "Curl en Banco Predicador",
        "Maquina Predicador" to "Curl en Máquina Predicador"
    ),
    "Triceps" to mapOf(
        "Mancuerna" to "Extensión de Tríceps con Mancuerna",
        "Polea Multipower" to "Jalón de Tríceps en Polea",
        "Maq.Triceps Frontal" to "Tríceps Frontal en Máquina",
        "Maq.triceps Sobre la Cabeza" to "Tríceps Sobre la Cabeza en Máquina"
    ),
    "Antebrazo" to mapOf(
        "Barra" to "Curl de Muñeca con Barra",
        "Mancuerna" to "Curl de Muñeca con Mancuerna"
    ),
    "Abdomen" to mapOf(
        "Ab Wheel" to "Rueda Abdominal",
        "Polea Multipower" to "Crunch en Polea",
        "Maquina Abdominales" to "Crunch en Máquina",
        "Banco Declinado" to "Crunch en Banco Declinado",
        "Balon Suizo" to "Crunch en Balón Suizo",
        "Peso corporal" to "Crunch Abdominal"
    ),
    "Espalda" to mapOf(
        "Hammer" to "Remo en Hammer",
        "Estacion de Dominadas" to "Dominadas",
        "Maq Dominadas Asistidas" to "Dominadas Asistidas",
        "Barra" to "Remo con Barra",
        "Banda Elastica" to "Jalón con Banda Elástica",
        "Peso corporal" to "Dominadas en Peso Corporal"
    ),
    "Gluteo" to mapOf(
        "Hip Thrust" to "Hip Thrust",
        "Maq.Patada de gluteo de pie" to "Patada de Glúteo de Pie",
        "Maq.Patada de gluteo arrodillado" to "Patada de Glúteo Arrodillado",
        "Banco" to "Puente de Glúteo en Banco",
        "Peso Corporal" to "Puente de Glúteo"
    ),
    "Cuadriceps" to mapOf(
        "Sentadilla Pendulo" to "Sentadilla Péndulo",
        "Prensa de 45" to "Prensa 45°",
        "Extensor" to "Extensión de Cuádriceps",
        "Smith" to "Sentadilla en Smith",
        "Haka" to "Sentadilla Haka",
        "Prensa Pendular" to "Prensa Pendular",
        "Prensa Unilateral" to "Prensa Unilateral",
        "Prensa Horizontal" to "Prensa Horizontal"
    ),
    "Abductor" to mapOf(
        "Maquina" to "Abducción en Máquina"
    ),
    "Aductor" to mapOf(
        "Maquina" to "Aducción en Máquina"
    ),
    "Femoral" to mapOf(
        "Estacion Femoral de Pie" to "Curl Femoral de Pie",
        "Estacion Femoral de Sentado" to "Curl Femoral Sentado",
        "Estacion Femoral de Tumbado" to "Curl Femoral Tumbado",
        "Curl Nordico" to "Curl Nórdico"
    ),
    "Gemelos" to mapOf(
        "Elevacion Gemelos de Pie" to "Elevación de Talones de Pie",
        "Elevacion Gemelos de Sentado" to "Elevación de Talones Sentado"
    )
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SetupScreenV2(
    weeklyPlan: WeeklyPlan,
    viewModel: GymViewModel,
    onStartTraining: (WorkoutData) -> Unit
) {
    var selectedDay by remember { mutableStateOf(viewModel.selectedDay) }
    var expandedDay by remember { mutableStateOf<Int?>(null) }
    var deleteRequest by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var insertIndex by remember { mutableStateOf(-1) }
    var selectedMuscleGroup by remember { mutableStateOf("") }
    var selectedStation by remember { mutableStateOf("") }
    var exerciseName by remember { mutableStateOf("") }
    var selectedSets by remember { mutableStateOf(1) }
    var selectedUnit by remember { mutableStateOf("kg") }
    var setWeights by remember { mutableStateOf(List(1) { "" }) }
    var setReps by remember { mutableStateOf(List(1) { "" }) }
    var muscleGroupExpanded by remember { mutableStateOf(false) }
    var stationExpanded by remember { mutableStateOf(false) }
    var setsExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var weightExpandedIndex by remember { mutableStateOf<Int?>(null) }
    var repExpandedIndex by remember { mutableStateOf<Int?>(null) }
    var showExerciseAdded by remember { mutableStateOf(false) }

    val gymPrimaryColor = try {
        Color(android.graphics.Color.parseColor(viewModel.userProfile.gymPrimaryColorHex))
    } catch (e: Exception) {
        Color(android.graphics.Color.parseColor(viewModel.appConfig.defaultPrimaryColorHex))
    }

    LaunchedEffect(selectedSets) {
        setWeights = List(selectedSets) { i -> setWeights.getOrElse(i) { "" } }
        setReps = List(selectedSets) { i -> setReps.getOrElse(i) { "" } }
    }

    LaunchedEffect(selectedMuscleGroup, selectedStation) {
        if (selectedMuscleGroup.isNotBlank() && selectedStation.isNotBlank()) {
            val suggestion = exerciseNameSuggestions[selectedMuscleGroup]?.get(selectedStation)
            if (!suggestion.isNullOrBlank()) {
                exerciseName = suggestion
            }
        }
    }

    LaunchedEffect(showExerciseAdded) {
        if (showExerciseAdded) {
            delay(2000)
            showExerciseAdded = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.selectedDay = 0
    }

    val formatWeight: (Float) -> String = { w -> if (w % 1f == 0f) w.toInt().toString() else w.toString() }

    // Change 7: shared white/black colors for all form controls
    val formColors = TextFieldDefaults.colors(
        focusedContainerColor = Color(0xFFE3F2FD),
        unfocusedContainerColor = Color(0xFFE3F2FD),
        disabledContainerColor = Color.White,
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        disabledTextColor = Color.Black,
        focusedLabelColor = Color.Black,
        unfocusedLabelColor = Color.Black,
        disabledLabelColor = Color.Black,
        cursorColor = Color.Black,
        focusedTrailingIconColor = Color.Black,
        unfocusedTrailingIconColor = Color.Black,
        disabledTrailingIconColor = Color.Black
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
                .padding(horizontal = 16.dp)
                .padding(bottom = 80.dp)
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {

                Text(
                    text = "Rutina Semanal",
                    color = Color.Black,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

        // Change 3: process deleteRequest, reset insertIndex to -1
        deleteRequest?.let { (eventIndex, exerciseIndex) ->
            val event = viewModel.timeline.getOrNull(eventIndex)
            if (event != null && exerciseIndex < event.exercises.size) {
                val newExercises = event.exercises.toMutableList()
                newExercises.removeAt(exerciseIndex)
                viewModel.timeline[eventIndex] = event.copy(exercises = newExercises)
                insertIndex = -1
            }
            deleteRequest = null
        }

        // Accordion: 7 collapsible day sections
        for (dayIndex in 0..6) {
            val eventIndex = viewModel.timeline.indexOfFirst { it.dayIndex == dayIndex }
            val event = if (eventIndex != -1) viewModel.timeline[eventIndex] else null
            val exercises = event?.exercises ?: emptyList()
            val isDayExpanded = expandedDay == dayIndex
            // Change 2: color based on whether day has exercises
            val hasExercises = exercises.isNotEmpty()

            Column(modifier = Modifier.fillMaxWidth()) {

                // Change 2: header color + Change 5/6: centered text
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (hasExercises) Color(0xFFE65100)
                            else Color.Black.copy(alpha = 0.3f)
                        )
                        .then(
                            if (selectedDay == dayIndex)
                                Modifier.border(BorderStroke(2.dp, Color.White))
                            else Modifier
                        )
                        .clickable {
                            if (isDayExpanded) {
                                expandedDay = null
                            } else {
                                expandedDay = dayIndex
                                selectedDay = dayIndex
                                viewModel.selectedDay = dayIndex
                            }
                        }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Día ${dayIndex + 1}",
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp
                    )
                }

                if (isDayExpanded) {
                    if (exercises.isEmpty()) {
                        Text(
                            text = "Sin ejercicios",
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    } else {
                        // Change 5/6: table column headers centered, fontSize 14sp
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.15f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "Ejercicio", color = Color.Black, modifier = Modifier.weight(2f), textAlign = TextAlign.Center, fontSize = 14.sp)
                            Text(text = "Sets",      color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 14.sp)
                            Text(text = "Peso",      color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 14.sp)
                            Text(text = "Reps",      color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 14.sp)
                        }

                        exercises.forEachIndexed { exerciseIndex, exercise ->
                            val isUniform = exercise.sets.isNotEmpty() &&
                                exercise.sets.map { it.weight }.distinct().size <= 1 &&
                                exercise.sets.map { it.reps }.distinct().size <= 1

                            if (isUniform) {
                                val set = exercise.sets.first()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = {
                                                selectedDay = dayIndex
                                                viewModel.selectedDay = dayIndex
                                                selectedMuscleGroup = exercise.muscleGroup
                                                selectedStation = exercise.station
                                                exerciseName = exercise.name
                                                selectedSets = exercise.sets.size.coerceAtLeast(1)
                                                setWeights = exercise.sets.map { it.weight.toString() }
                                                setReps = exercise.sets.map { it.reps.toString() }
                                                insertIndex = exerciseIndex
                                            },
                                            onLongClick = {
                                                if (eventIndex != -1) {
                                                    deleteRequest = Pair(eventIndex, exerciseIndex)
                                                }
                                            }
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = exercise.name,
                                        color = Color.Black,
                                        modifier = Modifier.weight(2f),
                                        textAlign = TextAlign.Center,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(text = "${exercise.sets.size}", color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 16.sp)
                                    Text(text = "${set.weight}",         color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 16.sp)
                                    Text(text = "${set.reps}",           color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 16.sp)
                                }
                            } else {
                                // Change 4: non-uniform sets — only first row shows name
                                exercise.sets.forEachIndexed { setIndex, set ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .combinedClickable(
                                                onClick = {
                                                    selectedDay = dayIndex
                                                    viewModel.selectedDay = dayIndex
                                                    selectedMuscleGroup = exercise.muscleGroup
                                                    selectedStation = exercise.station
                                                    exerciseName = exercise.name
                                                    selectedSets = exercise.sets.size.coerceAtLeast(1)
                                                    setWeights = exercise.sets.map { it.weight.toString() }
                                                    setReps = exercise.sets.map { it.reps.toString() }
                                                    insertIndex = exerciseIndex
                                                },
                                                onLongClick = {
                                                    if (eventIndex != -1) {
                                                        deleteRequest = Pair(eventIndex, exerciseIndex)
                                                    }
                                                }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (setIndex == 0) exercise.name else "",
                                            color = Color.Black,
                                            modifier = Modifier.weight(2f),
                                            textAlign = TextAlign.Center,
                                            fontSize = 16.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(text = "1",             color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 16.sp)
                                        Text(text = "${set.weight}", color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 16.sp)
                                        Text(text = "${set.reps}",   color = Color.Black, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

            } // close Column inside Card
        } // close Card

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Registrar ejercicio",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

        // Dropdown Grupo muscular — Change 7: white bg / black text
        ExposedDropdownMenuBox(
            expanded = muscleGroupExpanded,
            onExpandedChange = { muscleGroupExpanded = it }
        ) {
            TextField(
                value = selectedMuscleGroup,
                onValueChange = {},
                readOnly = true,
                label = { Text("Grupo muscular", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = muscleGroupExpanded) },
                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                colors = formColors,
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = muscleGroupExpanded,
                onDismissRequest = { muscleGroupExpanded = false }
            ) {
                viewModel.muscleStationCatalog.keys.forEach { group ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = group,
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        onClick = {
                            selectedMuscleGroup = group
                            selectedStation = ""
                            muscleGroupExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // Dropdown Estación — Change 7
        ExposedDropdownMenuBox(
            expanded = stationExpanded && selectedMuscleGroup.isNotEmpty(),
            onExpandedChange = { if (selectedMuscleGroup.isNotEmpty()) stationExpanded = it }
        ) {
            TextField(
                value = selectedStation,
                onValueChange = {},
                readOnly = true,
                enabled = selectedMuscleGroup.isNotEmpty(),
                label = { Text("Estación", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = stationExpanded && selectedMuscleGroup.isNotEmpty()
                    )
                },
                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                colors = formColors,
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = stationExpanded && selectedMuscleGroup.isNotEmpty(),
                onDismissRequest = { stationExpanded = false }
            ) {
                (viewModel.muscleStationCatalog[selectedMuscleGroup] ?: emptyList()).forEach { station ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = station,
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        onClick = {
                            selectedStation = station
                            stationExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // TextField nombre formal — Change 7
        TextField(
            value = exerciseName,
            onValueChange = { exerciseName = it },
            label = { Text("Nombre formal del ejercicio", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
            colors = formColors,
            modifier = Modifier.fillMaxWidth()
        )

        // Dropdown Sets — Change 7
        ExposedDropdownMenuBox(
            expanded = setsExpanded,
            onExpandedChange = { setsExpanded = it }
        ) {
            TextField(
                value = "$selectedSets",
                onValueChange = {},
                readOnly = true,
                label = { Text("Sets", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = setsExpanded) },
                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                colors = formColors,
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = setsExpanded,
                onDismissRequest = { setsExpanded = false }
            ) {
                setsOptions.forEach { n ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "$n",
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        onClick = {
                            selectedSets = n
                            setsExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // Entradas por set — Change 7 for peso/reps
        for (index in 0 until selectedSets) {
            Text(
                text = "Set ${index + 1}",
                color = Color.Black,
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Dropdown editable Peso
                ExposedDropdownMenuBox(
                    expanded = weightExpandedIndex == index,
                    onExpandedChange = { open -> weightExpandedIndex = if (open) index else null },
                    modifier = Modifier.weight(1f)
                ) {
                    TextField(
                        value = setWeights.getOrElse(index) { "" },
                        onValueChange = { newVal ->
                            setWeights = setWeights.toMutableList().also { list ->
                                if (index < list.size) list[index] = newVal
                            }
                        },
                        readOnly = false,
                        label = { Text("Peso", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = weightExpandedIndex == index)
                        },
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                        colors = formColors,
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = weightExpandedIndex == index,
                        onDismissRequest = { weightExpandedIndex = null }
                    ) {
                        weightOptions.forEach { w ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = formatWeight(w),
                                        textAlign = TextAlign.Center,
                                        fontSize = 16.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                onClick = {
                                    setWeights = setWeights.toMutableList().also { list ->
                                        if (index < list.size) list[index] = formatWeight(w)
                                    }
                                    weightExpandedIndex = null
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }

                // Dropdown editable Reps
                ExposedDropdownMenuBox(
                    expanded = repExpandedIndex == index,
                    onExpandedChange = { open -> repExpandedIndex = if (open) index else null },
                    modifier = Modifier.weight(1f)
                ) {
                    TextField(
                        value = setReps.getOrElse(index) { "" },
                        onValueChange = { newVal ->
                            setReps = setReps.toMutableList().also { list ->
                                if (index < list.size) list[index] = newVal
                            }
                        },
                        readOnly = false,
                        label = { Text("Reps", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = repExpandedIndex == index)
                        },
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                        colors = formColors,
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = repExpandedIndex == index,
                        onDismissRequest = { repExpandedIndex = null }
                    ) {
                        repOptions.forEach { r ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "$r",
                                        textAlign = TextAlign.Center,
                                        fontSize = 16.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                onClick = {
                                    setReps = setReps.toMutableList().also { list ->
                                        if (index < list.size) list[index] = "$r"
                                    }
                                    repExpandedIndex = null
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
            }
        }

        // Dropdown Unidad — Change 7
        ExposedDropdownMenuBox(
            expanded = unitExpanded,
            onExpandedChange = { unitExpanded = it }
        ) {
            TextField(
                value = selectedUnit,
                onValueChange = {},
                readOnly = true,
                label = { Text("Unidad", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                colors = formColors,
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = unitExpanded,
                onDismissRequest = { unitExpanded = false }
            ) {
                listOf("kg", "lb").forEach { unit ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = unit,
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        onClick = {
                            selectedUnit = unit
                            unitExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (showExerciseAdded) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "✅ Ejercicio agregado",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFF2E7D32),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp),
                textAlign = TextAlign.Center
            )
        }

        // Change 3: insertIndex = -1 on reset so next exercise appends
        Button(
            onClick = {
                val workoutSets = List(selectedSets) { i ->
                    SetData(
                        weight = setWeights.getOrElse(i) { "" }.toFloatOrNull() ?: 0f,
                        reps = setReps.getOrElse(i) { "" }.toIntOrNull() ?: 0
                    )
                }
                viewModel.addOrUpdateEvent(
                    selectedDay = selectedDay,
                    exerciseName = exerciseName,
                    workoutSets = workoutSets,
                    insertIndex = insertIndex,
                    muscleGroup = selectedMuscleGroup,
                    station = selectedStation
                )
                expandedDay = selectedDay
                showExerciseAdded = true
                selectedMuscleGroup = ""
                selectedStation = ""
                exerciseName = ""
                selectedSets = 1
                setWeights = List(1) { "" }
                setReps = List(1) { "" }
                selectedUnit = "kg"
                insertIndex = -1
                viewModel.selectedDay = selectedDay
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Agregar ejercicio", textAlign = TextAlign.Center, fontSize = 16.sp)
        }

        Button(
            onClick = {
                viewModel.startWorkoutFromEvent(selectedDay)
                onStartTraining(WorkoutData("", emptyList()))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Comenzar entrenamiento", textAlign = TextAlign.Center, fontSize = 16.sp)
        }

            } // close Column inside Card
        } // close Card
    }
    }
}

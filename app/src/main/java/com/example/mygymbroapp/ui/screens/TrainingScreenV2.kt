package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mygymbroapp.GymViewModel
import com.example.mygymbroapp.RestTimerService
import com.example.mygymbroapp.ui.screens.GymThemeBackground
import com.example.mygymbroapp.model.SetData
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.fillMaxHeight
import kotlinx.coroutines.launch
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.shape.CircleShape
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat

private fun getLastSessionData(
    viewModel: GymViewModel,
    exerciseName: String
): Pair<Float, Int>? {
    if (exerciseName.isBlank()) return null
    val normalized = exerciseName.trim().lowercase()
    val lastWorkout = viewModel.workoutHistory
        .sortedByDescending { it.timestamp }
        .firstOrNull { workout ->
            workout.exercises.any { it.name.trim().lowercase() == normalized }
        } ?: return null
    val exercise = lastWorkout.exercises.firstOrNull {
        it.name.trim().lowercase() == normalized
    } ?: return null
    val maxWeight = exercise.sets.maxOfOrNull { it.weight } ?: return null
    val maxReps = exercise.sets.maxOfOrNull { it.reps } ?: return null
    return Pair(maxWeight, maxReps)
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreenV2(
    viewModel: GymViewModel,
    navController: NavController
) {
    val scrollState = rememberScrollState()
    val gymPrimaryColor = remember(viewModel.userProfile.gymPrimaryColorHex) {
        runCatching {
            Color(android.graphics.Color.parseColor(viewModel.userProfile.gymPrimaryColorHex))
        }.getOrElse { Color(0xFFD32F2F) }
    }

    val naranja = Color(0xFFFF9800)
    val azul = Color(0xFF1565C0)

    var selectedDay by remember { mutableStateOf(viewModel.selectedDay) }
    var dayLocked by remember { mutableStateOf(false) }
    var dayDropdownExpanded by remember { mutableStateOf(false) }

    val exercisesForDay: List<com.example.mygymbroapp.model.Exercise> = remember(selectedDay, viewModel.timeline.size) {
        viewModel.timeline.find { it.dayIndex == selectedDay }?.exercises ?: emptyList()
    }

    var currentExerciseIndex by remember { mutableStateOf(0) }
    var currentSetIndex by remember { mutableStateOf(0) }

    var liveSets: List<SetData> by remember(currentExerciseIndex, exercisesForDay.size) {
        mutableStateOf(
            exercisesForDay.getOrNull(currentExerciseIndex)?.sets?.map { SetData(it.weight, it.reps) } ?: emptyList()
        )
    }

    var showConfirmNextSet by remember { mutableStateOf(false) }
    var showConfirmFinishExercise by remember { mutableStateOf(false) }
    var showFinishTraining by remember { mutableStateOf(false) }
    var showMuscleGroupInfo by remember { mutableStateOf(false) }
    var nextMuscleGroupName by remember { mutableStateOf("") }
    var showUnlockDayDialog by remember { mutableStateOf(false) }
    var reorderableExercises by remember(selectedDay, exercisesForDay.size) {
        mutableStateOf(exercisesForDay.toMutableList())
    }

    LaunchedEffect(selectedDay, exercisesForDay.size) {
        reorderableExercises = exercisesForDay.toMutableList()
    }
    var totalVolume by remember { mutableStateOf(0f) }
    var restTimeLeft by remember { mutableStateOf(0) }
    var restIsRunning by remember { mutableStateOf(false) }
    var restFinished by remember { mutableStateOf(false) }
    var blinkOn by remember { mutableStateOf(false) }
    var exerciseElapsedSeconds by remember { mutableStateOf(0) }
    var exerciseTimerRunning by remember { mutableStateOf(false) }
    var trainingStarted by remember { mutableStateOf(false) }
    var pulseScale by remember { mutableStateOf(1f) }
    var pulseGrowing by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    val context = LocalContext.current

    var restMinutes by remember { mutableStateOf(3) }

    fun startRestTimer(seconds: Int) {
        try {
            val stopIntent = Intent(context, RestTimerService::class.java).apply {
                action = RestTimerService.ACTION_STOP
            }
            context.stopService(stopIntent)
        } catch (e: Exception) { }

        restTimeLeft = seconds
        restIsRunning = true
        restFinished = false

        try {
            val startIntent = Intent(context, RestTimerService::class.java).apply {
                action = RestTimerService.ACTION_START
                putExtra(RestTimerService.EXTRA_SECONDS, seconds)
            }
            ContextCompat.startForegroundService(context, startIntent)
        } catch (e: Exception) { }
    }

    LaunchedEffect(showMuscleGroupInfo) {
        if (showMuscleGroupInfo) {
            delay(2000L)
            showMuscleGroupInfo = false
        }
    }

    LaunchedEffect(restFinished) {
        if (restFinished) {
            while (true) {
                blinkOn = true
                delay(500L)
                blinkOn = false
                delay(500L)
            }
        } else {
            blinkOn = false
        }
    }

    // Escuchar eventos del RestTimerService
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    RestTimerService.ACTION_TIMER_TICK -> {
                        val timeLeft = intent.getIntExtra(RestTimerService.EXTRA_TIME_LEFT, 0)
                        restTimeLeft = timeLeft
                        restIsRunning = true
                        restFinished = false
                    }
                    RestTimerService.ACTION_TIMER_FINISHED -> {
                        restTimeLeft = 0
                        restIsRunning = false
                        restFinished = true
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(RestTimerService.ACTION_TIMER_TICK)
            addAction(RestTimerService.ACTION_TIMER_FINISHED)
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (e: Exception) { }
        }
    }

    // Detener el servicio cuando el usuario sale de la pantalla
    DisposableEffect(Unit) {
        onDispose {
            try {
                val stopIntent = Intent(context, RestTimerService::class.java).apply {
                    action = RestTimerService.ACTION_STOP
                }
                context.stopService(stopIntent)
            } catch (e: Exception) { }
        }
    }

    LaunchedEffect(exerciseTimerRunning) {
        while (exerciseTimerRunning) {
            delay(1000L)
            exerciseElapsedSeconds++
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(80L)
            if (exerciseTimerRunning) {
                if (pulseGrowing) {
                    pulseScale += 0.08f
                    if (pulseScale >= 1.5f) pulseGrowing = false
                } else {
                    pulseScale -= 0.08f
                    if (pulseScale <= 1.0f) pulseGrowing = true
                }
            } else {
                pulseScale = 1f
            }
        }
    }

    LaunchedEffect(restFinished) {
        if (restFinished && trainingStarted) {
            exerciseElapsedSeconds = 0
            exerciseTimerRunning = true
        }
    }

    val currentExercise = reorderableExercises.getOrNull(currentExerciseIndex)
    val currentSet: SetData? = liveSets.getOrNull(currentSetIndex)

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
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

        // ── DÍA ──────────────────────────────────────────────────────────
        Text(
            text = "¿Qué día entrenas hoy?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box {
                OutlinedButton(
                    onClick = { if (!dayLocked) dayDropdownExpanded = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (dayLocked) Color.Black else Color(0xFFF5F5F5),
                        contentColor = if (dayLocked) Color.White else Color.Black
                    )
                ) {
                    Text(
                        text = "Día ${selectedDay + 1}${if (dayLocked) " 🔒" else ""}",
                        fontWeight = FontWeight.Bold
                    )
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
                                viewModel.selectedDay = d
                                currentExerciseIndex = 0
                                currentSetIndex = 0
                                dayDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            if (dayLocked) {
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🔒 Día bloqueado durante el entreno. Al finalizar podrás consultar tus rutinas.",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = { showUnlockDayDialog = true },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "Desbloquear",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // ── TABLA DE EJERCICIOS ───────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Header
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("", modifier = Modifier.width(20.dp))
                    Text("Ejercicio", modifier = Modifier.weight(3f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Set", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Text("Peso", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Text("Reps", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (reorderableExercises.isEmpty()) {
                    Text("No hay ejercicios para este día", color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))
                }

                val reorderableState = rememberReorderableLazyListState(
                    lazyListState = lazyListState,
                    onMove = { from, to ->
                        val fromIndex = from.index
                        val toIndex = to.index
                        if (fromIndex >= currentExerciseIndex && toIndex >= currentExerciseIndex) {
                            val updated = reorderableExercises.toMutableList()
                            val item = updated.removeAt(fromIndex)
                            updated.add(toIndex, item)
                            reorderableExercises = updated
                        }
                    }
                )

                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    userScrollEnabled = true
                ) {
                    itemsIndexed(
                        items = reorderableExercises,
                        key = { _, exercise -> exercise.name + exercise.muscleGroup }
                    ) { exIndex, exercise ->
                        ReorderableItem(reorderableState, key = exercise.name + exercise.muscleGroup) { isDragging ->
                            val isDraggingColor = Color(0xFFFFF9C4)
                            val canDrag = exIndex >= currentExerciseIndex && !dayLocked

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isDragging) isDraggingColor else Color.Transparent
                                    )
                            ) {
                                exercise.sets.forEachIndexed { setIndex, set ->
                                    val rowColor: Color = when {
                                        exIndex < currentExerciseIndex -> Color(0xFFE0E0E0)
                                        exIndex == currentExerciseIndex -> when {
                                            setIndex < currentSetIndex -> Color(0xFFE0E0E0)
                                            setIndex == currentSetIndex -> {
                                                if (restFinished && blinkOn) Color(0xFFFFEB3B)
                                                else Color(0xFF00E676)
                                            }
                                            else -> Color.White
                                        }
                                        else -> Color.White
                                    }

                                    val weightText = if (set.weight % 1f == 0f)
                                        "${set.weight.toInt()}" else "${set.weight}"

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                            .background(rowColor, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (setIndex == 0) {
                                            Text(
                                                text = if (canDrag) "☰" else "",
                                                modifier = Modifier
                                                    .width(20.dp)
                                                    .then(
                                                        if (canDrag) Modifier.draggableHandle()
                                                        else Modifier
                                                    ),
                                                fontSize = 13.sp,
                                                color = Color.Gray,
                                                textAlign = TextAlign.Center
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.width(20.dp))
                                        }

                                        Text(
                                            text = if (setIndex == 0) exercise.name else "",
                                            modifier = Modifier.weight(3f),
                                            fontSize = 13.sp,
                                            fontWeight = if (setIndex == 0) FontWeight.Bold
                                                        else FontWeight.Normal,
                                            maxLines = 2,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            lineHeight = 16.sp,
                                            color = Color.Black
                                        )
                                        Text(
                                            "${setIndex + 1}",
                                            modifier = Modifier.weight(1f),
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center,
                                            color = Color.Black
                                        )
                                        Text(
                                            weightText,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center,
                                            color = Color.Black
                                        )
                                        Text(
                                            "${set.reps}",
                                            modifier = Modifier.weight(1f),
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center,
                                            color = Color.Black
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }

        // ── SERIE ACTUAL ──────────────────────────────────────────────────
        if (currentExercise != null && liveSets.isNotEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Serie actual", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(
                        text = currentExercise.name,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val lastSession = currentExercise?.name?.let { getLastSessionData(viewModel, it) }
                    if (lastSession != null) {
                        val lastWeight = if (lastSession.first % 1f == 0f) "${lastSession.first.toInt()}" else "${lastSession.first}"
                        val lastReps = lastSession.second
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF3F4F6), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📋 Última vez: ",
                                fontSize = 12.sp,
                                color = Color(0xFF555555)
                            )
                            Text(
                                text = "${lastWeight}kg × ${lastReps} reps",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF333333)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💪 Volumen del día: ",
                            fontSize = 13.sp,
                            color = Color(0xFF333333)
                        )
                        Text(
                            text = if (totalVolume % 1f == 0f) "${totalVolume.toInt()} kg" else "$totalVolume kg",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Set + indicadores
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Set", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${currentSetIndex + 1}", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.width(16.dp))
                        val indicatorSize = when {
                            liveSets.size <= 4 -> 40.dp
                            liveSets.size <= 6 -> 30.dp
                            else -> 22.dp
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (idx in liveSets.indices) {
                                val boxColor: Color = when {
                                    idx < currentSetIndex -> Color.Black
                                    idx == currentSetIndex -> Color(0xFF00E676)
                                    else -> Color(0xFFBDBDBD)
                                }
                                Box(modifier = Modifier.size(indicatorSize).background(boxColor, RoundedCornerShape(6.dp)))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Reps
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reps", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.width(20.dp))
                        Text("${currentSet?.reps ?: 0}", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.width(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val updated = liveSets.toMutableList()
                                    updated[currentSetIndex] = SetData(updated[currentSetIndex].weight, updated[currentSetIndex].reps + 1)
                                    liveSets = updated
                                },
                                modifier = Modifier.width(160.dp).height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = naranja, contentColor = Color.Black)
                            ) { Text("Subir Reps", fontWeight = FontWeight.Bold) }
                            Button(
                                onClick = {
                                    val updated = liveSets.toMutableList()
                                    val newReps = (updated[currentSetIndex].reps - 1).coerceAtLeast(1)
                                    updated[currentSetIndex] = SetData(updated[currentSetIndex].weight, newReps)
                                    liveSets = updated
                                },
                                modifier = Modifier.width(160.dp).height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = naranja, contentColor = Color.Black)
                            ) { Text("Bajar Reps", fontWeight = FontWeight.Bold) }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Peso
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Peso", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.width(20.dp))
                        Text(
                            text = if ((currentSet?.weight ?: 0f) % 1f == 0f) "${(currentSet?.weight ?: 0f).toInt()}" else "${currentSet?.weight ?: 0f}",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val updated = liveSets.toMutableList()
                                    updated[currentSetIndex] = SetData(updated[currentSetIndex].weight + 2.5f, updated[currentSetIndex].reps)
                                    liveSets = updated
                                },
                                modifier = Modifier.width(160.dp).height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = naranja, contentColor = Color.Black)
                            ) { Text("Subir Peso", fontWeight = FontWeight.Bold) }
                            Button(
                                onClick = {
                                    val updated = liveSets.toMutableList()
                                    val newW = (updated[currentSetIndex].weight - 2.5f).coerceAtLeast(0f)
                                    updated[currentSetIndex] = SetData(newW, updated[currentSetIndex].reps)
                                    liveSets = updated
                                },
                                modifier = Modifier.width(160.dp).height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = naranja, contentColor = Color.Black)
                            ) { Text("Bajar Peso", fontWeight = FontWeight.Bold) }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val updated = liveSets.toMutableList()
                                val last = updated.last()
                                updated.add(SetData(last.weight, last.reps))
                                liveSets = updated
                            },
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, naranja),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = naranja
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text("+ Agregar set", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                val isLastExercise = currentExerciseIndex >= reorderableExercises.size - 1
                                if (isLastExercise) {
                                    showFinishTraining = true
                                } else {
                                    val nextEx = reorderableExercises.getOrNull(currentExerciseIndex + 1)
                                    nextMuscleGroupName = nextEx?.muscleGroup?.ifBlank { nextEx.name } ?: ""
                                    currentExerciseIndex++
                                    currentSetIndex = 0
                                    dayLocked = true
                                    showMuscleGroupInfo = true
                                }
                            },
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFD32F2F)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color(0xFFD32F2F)
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text("− Eliminar set", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!trainingStarted) {
                        Button(
                            onClick = {
                                trainingStarted = true
                                exerciseElapsedSeconds = 0
                                exerciseTimerRunning = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2E7D32),
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Para iniciar entrenamiento pulse aquí",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        val exMM = exerciseElapsedSeconds / 60
                        val exSS = exerciseElapsedSeconds % 60
                        val exTimeStr = "$exMM:${exSS.toString().padStart(2, '0')}"

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF3E0), RoundedCornerShape(10.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Ejercitando:",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF333333),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = currentExercise?.name ?: "",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD85A30),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .scale(pulseScale)
                                        .background(Color(0xFFD85A30), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = exTimeStr,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF333333)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "en curso",
                                    fontSize = 13.sp,
                                    color = Color(0xFF777777)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Para terminar de entrenar pulse el botón Completar serie",
                                fontSize = 12.sp,
                                color = Color(0xFF777777),
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            exerciseTimerRunning = false
                            exerciseElapsedSeconds = 0
                            try {
                                val stopIntent = Intent(context, RestTimerService::class.java).apply {
                                    action = RestTimerService.ACTION_STOP
                                }
                                context.stopService(stopIntent)
                            } catch (e: Exception) { }
                            restIsRunning = false
                            restFinished = false
                            coroutineScope.launch {
                                lazyListState.animateScrollToItem(currentExerciseIndex)
                                delay(300L)
                                scrollState.animateScrollTo(0)
                            }
                            dayLocked = true
                            val isLastSet = currentSetIndex >= liveSets.size - 1
                            if (isLastSet) {
                                showConfirmFinishExercise = true
                            } else {
                                showConfirmNextSet = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .then(
                                if (restFinished)
                                    Modifier.border(4.dp, Color(0xFFFF9800), RoundedCornerShape(28.dp))
                                else
                                    Modifier
                            ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32),
                            contentColor = if (restFinished) Color(0xFFFF9800) else Color.White
                        ),
                    ) { Text("Completar serie", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                }
            }

            // ── DESCANSO ─────────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Temporizador automático
                    if (restIsRunning || restFinished) {
                        val totalSeconds = restMinutes * 60
                        val progress = if (restIsRunning) restTimeLeft.toFloat() / totalSeconds.toFloat() else 0f

                        val minutes = restTimeLeft / 60
                        val seconds = restTimeLeft % 60

                        Text(
                            text = if (restFinished) "✅ Descanso terminado" else "⏱ Descansando...",
                            fontSize = if (restFinished) 22.sp else 26.sp,
                            color = if (restFinished) Color(0xFF2E7D32) else Color(0xFF1565C0),
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(24.dp),
                            color = if (restFinished) Color(0xFF2E7D32) else azul,
                            trackColor = Color(0xFFE0E0E0)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (restFinished) "Listo para continuar 💪" else "$minutes:${seconds.toString().padStart(2, '0')}",
                            fontSize = if (restFinished) 28.sp else 56.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (restFinished) Color(0xFF2E7D32) else Color(0xFF1565C0)
                        )

                        if (restFinished) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    try {
                                        val stopIntent = Intent(context, RestTimerService::class.java).apply {
                                            action = RestTimerService.ACTION_STOP
                                        }
                                        context.stopService(stopIntent)
                                    } catch (e: Exception) { }
                                    restIsRunning = false
                                    restFinished = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFD32F2F),
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = "Detener alarma",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Botón temporizador manual
                    Button(
                        onClick = { startRestTimer(restMinutes * 60) },
                        enabled = restFinished || (!restIsRunning && restTimeLeft == 0),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = azul,
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF90A4AE),
                            disabledContentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (restIsRunning) "Descansando..." else "Temporizador de descanso",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (m in 1..5) {
                            Button(
                                onClick = {
                                    restMinutes = m
                                    if (restIsRunning || restFinished) {
                                        startRestTimer(m * 60)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (restMinutes == m) azul else Color.Gray,
                                    contentColor = Color.White
                                )
                            ) { Text("${m}m") }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
    }

    // ── DIÁLOGOS ──────────────────────────────────────────────────────────

    if (showConfirmNextSet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showConfirmNextSet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "¿Listo para el siguiente set?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Set ${currentSetIndex + 2} del ejercicio\n${currentExercise?.name ?: ""}",
                    fontSize = 16.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        showConfirmNextSet = false
                        val set = liveSets.getOrNull(currentSetIndex)
                        if (set != null) totalVolume += set.weight * set.reps
                        currentSetIndex++
                        startRestTimer(restMinutes * 60)
                        coroutineScope.launch {
                            delay(300L)
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800),
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        "Descansa un poco, hidratate y sigue entrenando fuerte 😄😤💪",
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
                Button(
                    onClick = { showConfirmNextSet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1565C0),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        "Paremos un poco 😓😰",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }

    if (showConfirmFinishExercise) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showConfirmFinishExercise = false },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "¿Terminar ejercicio?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "¿Confirmas terminar\n${currentExercise?.name ?: ""}?",
                    fontSize = 16.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        showConfirmFinishExercise = false
                        val set = liveSets.getOrNull(currentSetIndex)
                        if (set != null) totalVolume += set.weight * set.reps
                        val isLastExercise = currentExerciseIndex >= reorderableExercises.size - 1
                        if (!isLastExercise) {
                            startRestTimer(restMinutes * 60)
                            coroutineScope.launch {
                                delay(300L)
                                scrollState.animateScrollTo(scrollState.maxValue)
                            }
                        }
                        if (isLastExercise) {
                            showFinishTraining = true
                        } else {
                            val nextEx = reorderableExercises.getOrNull(currentExerciseIndex + 1)
                            nextMuscleGroupName = nextEx?.muscleGroup?.ifBlank { nextEx.name } ?: ""
                            currentExerciseIndex++
                            currentSetIndex = 0
                            showMuscleGroupInfo = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800),
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        "Descansa un poco, hidratate y sigue entrenando fuerte 😄😤💪",
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
                Button(
                    onClick = { showConfirmFinishExercise = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1565C0),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        "Paremos un poco 😓😰",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }

    if (showMuscleGroupInfo && nextMuscleGroupName.isNotBlank()) {
        AlertDialog(
            onDismissRequest = { showMuscleGroupInfo = false },
            confirmButton = {},
            text = {
                Text(
                    "Iniciamos con\n$nextMuscleGroupName",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    }

    if (showFinishTraining) {
        AlertDialog(
            onDismissRequest = { showFinishTraining = false },
            confirmButton = {
                Button(
                    onClick = { showFinishTraining = false; viewModel.moveToNextStep(); navController.navigate("finish") },
                    colors = ButtonDefaults.buttonColors(containerColor = naranja, contentColor = Color.Black)
                ) { Text("Finalizar entrenamiento", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Button(
                    onClick = { showFinishTraining = false },
                    colors = ButtonDefaults.buttonColors(containerColor = azul, contentColor = Color.White)
                ) { Text("Quiero descansar 😰", fontWeight = FontWeight.Bold) }
            },
            title = { Text("¿Finalizar entrenamiento?", fontWeight = FontWeight.Bold) },
            text = { Text("Has completado todos los ejercicios del día. ¿Deseas finalizar?", fontSize = 16.sp) }
        )
    }

    if (showUnlockDayDialog) {
        AlertDialog(
            onDismissRequest = { showUnlockDayDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        showUnlockDayDialog = false
                        dayLocked = false
                        currentExerciseIndex = 0
                        currentSetIndex = 0
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = Color.White
                    )
                ) { Text("Sí, desbloquear", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Button(
                    onClick = { showUnlockDayDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = naranja,
                        contentColor = Color.Black
                    )
                ) { Text("Cancelar", fontWeight = FontWeight.Bold) }
            },
            title = { Text("¿Desbloquear día?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Si cambias de día perderás el progreso del entreno actual. ¿Deseas continuar?",
                    fontSize = 15.sp
                )
            }
        )
    }
}

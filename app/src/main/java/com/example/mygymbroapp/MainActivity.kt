package com.example.mygymbroapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mygymbroapp.ui.theme.MyGymBroAppTheme
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Spacer
import com.example.mygymbroapp.model.SetData
import com.example.mygymbroapp.model.WorkoutData



class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyGymBroAppTheme {

                val navController = rememberNavController()

                var workoutData by remember { mutableStateOf<WorkoutData?>(null) }

                var currentSetIndex by remember { mutableStateOf(0) }

                NavHost(
                    navController = navController,
                    startDestination = "setup"
                ) {

                    composable("setup") {
                        SetupScreen(
                            onStartTraining = { workout ->
                                workoutData = workout
                                currentSetIndex = 0
                                navController.navigate("training")
                            }
                        )
                    }

                    composable("training") {
                        workoutData?.let { workout ->
                            TrainingScreen(
                                workout = workout,
                                navController = navController,
                                currentSetIndex = currentSetIndex,
                                onNextSet = { currentSetIndex++ }
                            )
                        }
                    }

                    composable("rest/{seconds}") { backStackEntry ->

                        val seconds = backStackEntry.arguments
                            ?.getString("seconds")
                            ?.toIntOrNull() ?: 180

                        RestScreen(
                            restSeconds = seconds
                        ) {

                            if (currentSetIndex < workoutData!!.sets.lastIndex) {
                                currentSetIndex++
                                navController.popBackStack()
                            } else {
                                navController.navigate("finish")
                            }

                        }
                    }

                    composable("finish") {
                        FinishScreen(navController)
                    }
                }

            }
        }
    }
        @Composable
        fun SetupScreen(
            onStartTraining: (WorkoutData) -> Unit
        ) {
            var exerciseName by remember { mutableStateOf("") }
            var series by remember { mutableStateOf(1) }
            val weights = remember { mutableStateListOf<String>() }
            val repetitions = remember { mutableStateListOf<String>() }

            LaunchedEffect(series) {

                while (weights.size < series) {
                    weights.add("")
                    repetitions.add("")
                }

                while (weights.size > series) {
                    weights.removeAt(weights.lastIndex)
                    repetitions.removeAt(repetitions.lastIndex)
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Gym Bro Tracker")

                Text("\u00BFQu\u00E9 ejercicio est\u00E1s haciendo?")

                TextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("\u00BFCu\u00E1ntas series?")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 1..6) {
                        Button(
                            onClick = { series = i },
                            colors = ButtonDefaults.buttonColors(
                                containerColor =
                                    if (series == i) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    }
                            )
                        ) {
                            Text("$i")
                        }
                    }
                }

                Text("Series seleccionadas: $series")

                if (weights.size < series) {
                    repeat(series - weights.size) {
                        weights.add("")
                        repetitions.add("")
                    }
                }

                for (index in 0 until series) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Serie ${index + 1}")

                        TextField(
                            value = weights[index],
                            onValueChange = { weights[index] = it },
                            label = { Text("Peso") },
                            modifier = Modifier.weight(1f)
                        )

                        TextField(
                            value = repetitions[index],
                            onValueChange = { repetitions[index] = it },
                            label = { Text("Repeticiones") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Button(
                    onClick = {
                        val workout = WorkoutData(
                            exercise = exerciseName,
                            sets = List(series) { index ->
                                SetData(
                                    weight = weights[index].toFloatOrNull() ?: 0f,
                                    reps = repetitions[index].toIntOrNull() ?: 0
                                )
                            }
                        )
                        onStartTraining(workout)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Comenzar entrenamiento")
                }
            }
        }

        @Composable
        fun TrainingScreen(
            workout: WorkoutData,
            navController: androidx.navigation.NavController,
            currentSetIndex: Int,
            onNextSet: () -> Unit
        ) {
            var restMinutes by remember { mutableStateOf(3) }

            val currentSet = workout.sets.getOrNull(currentSetIndex)

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                Text("Ejercicio: ${workout.exercise}")

                // CIRCULOS DE PROGRESO
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    for (i in 0 until workout.sets.size) {

                        val color =
                            when {
                                i < currentSetIndex -> MaterialTheme.colorScheme.primary
                                i == currentSetIndex -> androidx.compose.ui.graphics.Color.Green
                                else -> androidx.compose.ui.graphics.Color.LightGray
                            }

                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(color, androidx.compose.foundation.shape.CircleShape)
                        )
                    }
                }

                Text("Serie actual: ${currentSetIndex + 1} / ${workout.sets.size}")

                Text("Peso objetivo: ${currentSet?.weight ?: 0f}")
                Text("Repeticiones objetivo: ${currentSet?.reps ?: 0}")

                Text("Descanso")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    for (i in 1..5) {

                        Button(
                            onClick = { restMinutes = i },
                            colors = ButtonDefaults.buttonColors(
                                containerColor =
                                    if (restMinutes == i)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text("${i}m")
                        }
                    }
                }

                Button(
                    onClick = {

                        val seconds = restMinutes * 60

                        navController.navigate("rest/$seconds")

                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar descanso (${restMinutes}m)")
                }
            }
        }

        @Composable
        fun RestScreen(
            restSeconds: Int,
            onRestFinished: () -> Unit
        ) {

            var timeLeft by remember { mutableStateOf(restSeconds) }

            val progress = timeLeft.toFloat() / restSeconds

            LaunchedEffect(Unit) {

                while (timeLeft > 0) {
                    delay(1000)
                    timeLeft--
                }

                onRestFinished()
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Canvas(
                            modifier = Modifier.size(260.dp)
                        ) {

                            val stroke = 18.dp.toPx()

                            drawCircle(
                                color = Color.DarkGray,
                                style = Stroke(stroke)
                            )

                            drawArc(
                                color = Color(0xFF39FF14),
                                startAngle = -90f,
                                sweepAngle = 360 * progress,
                                useCenter = false,
                                style = Stroke(
                                    stroke,
                                    cap = StrokeCap.Round
                                )
                            )
                        }

                        Text(
                            text = "${timeLeft / 60}:${
                                (timeLeft % 60).toString().padStart(2, '0')
                            }",
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }

                    Spacer(modifier = Modifier.size(40.dp))

                    Button(
                        onClick = { onRestFinished() }
                    ) {
                        Text("Terminar descanso")
                    }

                }
            }
        }

        @Composable
        fun FinishScreen(
            navController: androidx.navigation.NavController
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Entrenamiento completado 💪",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.size(30.dp))

                Button(
                    onClick = {
                        navController.navigate("setup")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ingresar nuevo ejercicio")
                }

                Spacer(modifier = Modifier.size(16.dp))

                Button(
                    onClick = {
                        navController.popBackStack("setup", false)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Terminar entrenamiento")
                }

            }
        }
    }
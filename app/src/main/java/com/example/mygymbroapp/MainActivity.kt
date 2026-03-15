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

    data class SetData(
        val weight: Float,
        val reps: Int
    )

    data class WorkoutData(
        val exercise: String,
        val sets: List<SetData>
    )

    class MainActivity : ComponentActivity() {

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)

            setContent {
                MyGymBroAppTheme {
                    val navController = rememberNavController()
                    var workoutData by remember { mutableStateOf<WorkoutData?>(null) }

                    NavHost(
                        navController = navController,
                        startDestination = "setup"
                    ) {
                        composable("setup") {
                            SetupScreen(
                                onStartTraining = { workout ->
                                    workoutData = workout
                                    navController.navigate("training")
                                }
                            )
                        }

                        composable("training") {
                            workoutData?.let { workout ->
                                TrainingScreen(workout = workout)
                            }
                        }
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
    fun TrainingScreen(workout: WorkoutData) {
        var currentSetIndex by remember { mutableStateOf(0) }
        val currentSet = workout.sets.getOrNull(currentSetIndex)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ejercicio: ${workout.exercise}")
            Text("Serie actual: ${currentSetIndex + 1} / ${workout.sets.size}")
            Text("Peso objetivo: ${currentSet?.weight ?: 0f}")
            Text("Repeticiones objetivo: ${currentSet?.reps ?: 0}")

            Button(
                onClick = {
                    if (currentSetIndex < workout.sets.lastIndex) {
                        currentSetIndex += 1
                    }
                }
            ) {
                Text("Iniciar descanso")
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun SetupPreview() {
        MyGymBroAppTheme {
            SetupScreen(
                onStartTraining = {}
            )
        }
    }

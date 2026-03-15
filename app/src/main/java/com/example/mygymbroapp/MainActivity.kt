package com.example.mygymbroapp

import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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

                NavHost(
                    navController = navController,
                    startDestination = "setup"
                ) {

                    composable("setup") {
                        SetupScreen(navController)
                    }

                    composable(
                        route = "workout/{exerciseName}/{series}",
                        arguments = listOf(
                            navArgument("exerciseName") { type = NavType.StringType },
                            navArgument("series") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        WorkoutScreen(
                            exerciseName = backStackEntry.arguments?.getString("exerciseName").orEmpty(),
                            series = backStackEntry.arguments?.getInt("series") ?: 0
                        )
                    }

                }
            }
        }
    }
}

@Composable
fun WorkoutScreen(exerciseName: String, series: Int) {

    val weights = remember(series) { mutableStateListOf(*Array(series) { "" }) }
    val repetitions = remember(series) { mutableStateListOf(*Array(series) { "" }) }

    Column {

        Text("Ejercicio: $exerciseName")
        Text("Series: $series")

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

                val sets = mutableListOf<SetData>()

                for (i in 0 until series) {

                    val weight = weights[i].toFloatOrNull() ?: 0f
                    val reps = repetitions[i].toIntOrNull() ?: 0

                    sets.add(SetData(weight, reps))
                }

                val workout = WorkoutData(
                    exercise = exerciseName,
                    sets = sets
                )

                println(workout)

            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar entrenamiento")
        }

    }
}




@Composable
fun SetupScreen(navController: NavHostController) {

    var exerciseName by remember { mutableStateOf("") }
    var series by remember { mutableStateOf(1) }

    Column {

        Text("Gym Bro Tracker")

        Text("¿Qué ejercicio estás haciendo?")

        TextField(
            value = exerciseName,
            onValueChange = { exerciseName = it }
        )

        Text("¿Cuántas series?")

        Row {
            for (i in 1..6) {
                Button(
                    onClick = { series = i },
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (series == i)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("$i")
                }
            }
        }

        Text("Series seleccionadas: $series")
        Button(
            onClick = {
                val encodedExerciseName = Uri.encode(exerciseName)
                navController.navigate("workout/$encodedExerciseName/$series")
            }
        ) {
            Text("Comenzar entrenamiento")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SetupPreview() {

    val navController = rememberNavController()

    MyGymBroAppTheme {
        SetupScreen(navController)
    }
}

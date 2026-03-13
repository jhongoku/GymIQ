package com.example.mygymbroapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mygymbroapp.ui.theme.MyGymBroAppTheme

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

                    composable("workout") {
                        WorkoutScreen()
                    }

                }
            }
        }
    }
}

@Composable
fun WorkoutScreen() {
    Column {
        Text("Pantalla de entrenamiento")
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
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
import com.example.mygymbroapp.ui.screens.SetupScreen
import com.example.mygymbroapp.ui.screens.HomeScreen
import com.example.mygymbroapp.ui.screens.TrainingScreen
import com.example.mygymbroapp.ui.screens.RestScreen
import com.example.mygymbroapp.ui.screens.FinishScreen
import com.example.mygymbroapp.model.WeeklyPlan
import com.example.mygymbroapp.model.WeekEvent
import com.example.mygymbroapp.model.EventType
import androidx.compose.runtime.mutableStateListOf
import com.example.mygymbroapp.ui.screens.ComparisonScreen



class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyGymBroAppTheme {

                val navController = rememberNavController()
                val viewModel: GymViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

                var workoutData by remember { mutableStateOf<WorkoutData?>(null) }

                var currentSetIndex by remember { mutableStateOf(0) }
                val weeklyPlan = remember { WeeklyPlan() }


                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onStartSetup = {
                                navController.navigate("setup") // ✅ CORRECTO
                            },
                            onStartTraining = {
                                viewModel.startWorkoutFromEvent(viewModel.selectedDay)

                                navController.navigate("training") {
                                    popUpTo("home") { inclusive = false }
                                }
                            },
                            onViewProgress = {
                                navController.navigate("comparison")
                            }
                        )
                    }

                    composable(route = "setup") {
                        SetupScreen(
                            weeklyPlan = weeklyPlan,
                            viewModel = viewModel,
                            onStartTraining = { workout ->

                                viewModel.setWorkout(workout)

                                // 🔥 NUEVO: activar sistema moderno
                                viewModel.startWorkoutFromEvent(viewModel.selectedDay)

                                navController.navigate("training")
                            }
                        )
                    }

                    composable("training") {
                        viewModel.currentWorkout?.let { workout ->
                            TrainingScreen(
                                viewModel = viewModel,
                                navController = navController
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

                            val hasNext = viewModel.moveToNextStep()

                            if (hasNext) {
                                navController.popBackStack()
                            } else {
                                navController.navigate("finish")
                            }

                        }
                    }

                    composable("finish") {
                        FinishScreen(navController)
                    }
                    composable("comparison") {
                        ComparisonScreen(viewModel)
                    }
                }

            }
        }
    }
}




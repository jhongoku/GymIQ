package com.example.mygymbroapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mygymbroapp.model.WeeklyPlan
import com.example.mygymbroapp.ui.screens.ComparisonScreen
import com.example.mygymbroapp.ui.screens.FinishScreen
import com.example.mygymbroapp.ui.screens.HomeScreen
import com.example.mygymbroapp.ui.screens.RestScreen
import com.example.mygymbroapp.ui.screens.SetupScreen
import com.example.mygymbroapp.ui.screens.TrainingScreen
import com.example.mygymbroapp.ui.theme.MyGymBroAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyGymBroAppTheme {

                val navController = rememberNavController()
                val viewModel: GymViewModel = viewModel()
                val weeklyPlan = remember { WeeklyPlan() }

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onStartSetup = {
                                navController.navigate("setup")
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

                    composable("setup") {
                        SetupScreen(
                            weeklyPlan = weeklyPlan,
                            viewModel = viewModel,
                            onStartTraining = { workout ->
                                viewModel.setWorkout(workout)
                                viewModel.startWorkoutFromEvent(viewModel.selectedDay)
                                navController.navigate("training")
                            }
                        )
                    }

                    composable("training") {
                        viewModel.currentWorkout?.let {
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




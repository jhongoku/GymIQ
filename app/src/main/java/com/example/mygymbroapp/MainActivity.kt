package com.example.mygymbroapp

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mygymbroapp.model.WeeklyPlan
import com.example.mygymbroapp.ui.screens.ComparisonScreen
import com.example.mygymbroapp.ui.screens.FinishScreen
import com.example.mygymbroapp.ui.screens.HomeScreen
import com.example.mygymbroapp.ui.screens.PremiumScreen
import com.example.mygymbroapp.ui.screens.RestScreen
import com.example.mygymbroapp.ui.screens.SetupScreen
import com.example.mygymbroapp.ui.screens.StrengthCalculatorScreen
import com.example.mygymbroapp.ui.screens.SplashScreen
import com.example.mygymbroapp.ui.screens.TrainingScreen
import com.example.mygymbroapp.ui.screens.CommunityScreen
import com.example.mygymbroapp.ui.screens.OnboardingScreen
import com.example.mygymbroapp.ui.screens.ProfileScreen
import com.example.mygymbroapp.ui.theme.MyGymBroAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyGymBroAppTheme {

                val navController = rememberNavController()
                val viewModel: GymViewModel = viewModel()
                LaunchedEffect(Unit) {
                    viewModel.activatePremium()
                }


                val sharedPreferences = remember {
                    getSharedPreferences("user_profile_prefs", Context.MODE_PRIVATE)
                }

                val savedIdNumber = sharedPreferences.getString("idNumber", "") ?: ""
                val savedName = sharedPreferences.getString("name", "") ?: ""
                val savedNickname = sharedPreferences.getString("nickname", "") ?: ""
                val savedImageUri = sharedPreferences.getString("imageUri", null)
                val savedBodyWeight = sharedPreferences.getString("bodyWeight", "") ?: ""
                val savedHeight = sharedPreferences.getString("height", "") ?: ""
                val savedGoal = sharedPreferences.getString("goal", "") ?: ""
                val savedGymId = sharedPreferences.getString("gymId", "") ?: ""
                val savedGymName = sharedPreferences.getString("gymName", "") ?: ""
                val savedGymPrimaryColorHex = sharedPreferences.getString("gymPrimaryColorHex", "") ?: ""
                val savedGymLogoUrl = sharedPreferences.getString("gymLogoUrl", "") ?: ""

                // 🔥 FASE 6.6: Leer las rutinas guardadas en la memoria local
                val savedAssignedRoutineId = sharedPreferences.getString("assignedRoutineId", "") ?: ""
                val savedAssignedRoutineName = sharedPreferences.getString("assignedRoutineName", "") ?: ""

                val savedUpdatedAt = if (sharedPreferences.contains("updatedAt")) {
                    sharedPreferences.getLong("updatedAt", 0L)
                } else {
                    0L
                }
                val savedTimelineJson = sharedPreferences.getString("timeline_json", "") ?: ""
                val savedWorkoutHistoryJson = sharedPreferences.getString("workout_history_json", "") ?: ""
                val firebaseDebugTestDone = sharedPreferences.getBoolean("firebase_debug_test_done", false)
                val isProfileReady = remember { mutableStateOf(false) }
                val isOnboardingDone = remember {
                    mutableStateOf(sharedPreferences.getString("gymId", "").isNullOrBlank().not())
                }

                LaunchedEffect(Unit) {
                    viewModel.loadUserProfile(
                        idNumber = savedIdNumber,
                        name = savedName,
                        nickname = savedNickname,
                        imageUri = savedImageUri,
                        bodyWeight = savedBodyWeight,
                        height = savedHeight,
                        goal = savedGoal,
                        gymId = savedGymId,
                        gymName = savedGymName,
                        gymPrimaryColorHex = savedGymPrimaryColorHex,
                        gymLogoUrl = savedGymLogoUrl,
                        assignedRoutineId = savedAssignedRoutineId,
                        assignedRoutineName = savedAssignedRoutineName,
                        updatedAt = savedUpdatedAt
                    )
                    viewModel.loadCurrentUserAccessData {
                        println(viewModel.getCurrentAccessSummary())
                    }

                    // 🔥 ASIGNACIÓN LOCAL DE GIMNASIO (FASE 6.4)
                    val accessGymId = viewModel.userGymId.orEmpty()

                    val safeGymId = when {
                        viewModel.userProfile.gymId.isNotBlank() -> viewModel.userProfile.gymId
                        accessGymId.isNotBlank() -> accessGymId
                        else -> viewModel.userProfile.gymId.ifBlank { viewModel.userGymId.orEmpty() }
                    }

                    val safeGymName = if (viewModel.userProfile.gymName.isNotBlank()) {
                        viewModel.userProfile.gymName
                    } else {
                        viewModel.getCurrentAppGymName()
                    }

                    val safeGymPrimaryColorHex = if (viewModel.userProfile.gymPrimaryColorHex.isNotBlank()) {
                        viewModel.userProfile.gymPrimaryColorHex
                    } else {
                        viewModel.getCurrentAppGymPrimaryColorHex()
                    }

                    if (
                        viewModel.userProfile.gymId.isBlank() ||
                        viewModel.userProfile.gymName.isBlank() ||
                        viewModel.userProfile.gymPrimaryColorHex.isBlank()
                    ) {
                        viewModel.updateUserProfile(
                            idNumber = viewModel.userProfile.idNumber,
                            name = viewModel.userProfile.name,
                            nickname = viewModel.userProfile.nickname,
                            imageUri = viewModel.userProfile.imageUri,
                            bodyWeight = viewModel.userProfile.bodyWeight,
                            height = viewModel.userProfile.height,
                            goal = viewModel.userProfile.goal,
                            gymId = safeGymId,
                            gymName = safeGymName,
                            gymPrimaryColorHex = safeGymPrimaryColorHex,
                            // 🔥 FASE 6.6: Los parámetros que faltaban
                            assignedRoutineId = viewModel.userProfile.assignedRoutineId,
                            assignedRoutineName = viewModel.userProfile.assignedRoutineName,
                            updatedAt = viewModel.userProfile.updatedAt
                        )

                        sharedPreferences.edit()
                            .putString("gymId", safeGymId)
                            .putString("gymName", safeGymName)
                            .putString("gymPrimaryColorHex", safeGymPrimaryColorHex)
                            .apply()
                    }

                    viewModel.onLogoutRequested = {
                        sharedPreferences.edit()
                            .remove("idNumber")
                            .remove("name")
                            .remove("nickname")
                            .remove("imageUri")
                            .remove("bodyWeight")
                            .remove("height")
                            .remove("goal")
                            .remove("assignedRoutineId")
                            .remove("assignedRoutineName")
                            .remove("updatedAt")
                            .apply()
                    }
                    isProfileReady.value = true
                    if (viewModel.userProfile.idNumber.isNotBlank()) {
                        viewModel.loadUserProfileFromFirestore(
                            idNumber = viewModel.userProfile.idNumber,
                            sharedPreferences = sharedPreferences
                        )
                    }

                    if (!firebaseDebugTestDone) {
                        viewModel.debugWriteTestToFirestore()

                        sharedPreferences.edit()
                            .putBoolean("firebase_debug_test_done", true)
                            .apply()
                    }
                }

                val hasLoadedData = remember { mutableStateOf(false) }

                if (!hasLoadedData.value) {
                    viewModel.importTimelineFromJson(savedTimelineJson)
                    viewModel.importWorkoutHistoryFromJson(savedWorkoutHistoryJson)
                    hasLoadedData.value = true
                }

                val weeklyPlan = remember { WeeklyPlan() }
                LaunchedEffect(Unit) {
                    snapshotFlow { viewModel.exportTimelineToJson() }
                        .collect { timelineJson ->
                            sharedPreferences.edit()
                                .putString("timeline_json", timelineJson)
                                .apply()
                        }
                }

                LaunchedEffect(Unit) {
                    snapshotFlow { viewModel.exportWorkoutHistoryToJson() }
                        .collect { workoutHistoryJson ->
                            sharedPreferences.edit()
                                .putString("workout_history_json", workoutHistoryJson)
                                .apply()
                        }
                }

                NavHost(
                    navController = navController,
                    startDestination = if (isOnboardingDone.value) "splash" else "onboarding"
                ) {
                    composable("onboarding") {
                        OnboardingScreen(
                            viewModel = viewModel,
                            onGymConfirmed = { gymId, gymName, gymPrimaryColorHex, gymLogoUrl ->
                                sharedPreferences.edit()
                                    .putString("gymId", gymId)
                                    .putString("gymName", gymName)
                                    .putString("gymPrimaryColorHex", gymPrimaryColorHex)
                                    .putString("gymLogoUrl", gymLogoUrl)
                                    .apply()

                                viewModel.updateUserProfile(
                                    idNumber = viewModel.userProfile.idNumber,
                                    name = viewModel.userProfile.name,
                                    nickname = viewModel.userProfile.nickname,
                                    imageUri = viewModel.userProfile.imageUri,
                                    bodyWeight = viewModel.userProfile.bodyWeight,
                                    height = viewModel.userProfile.height,
                                    goal = viewModel.userProfile.goal,
                                    gymId = gymId,
                                    gymName = gymName,
                                    gymPrimaryColorHex = gymPrimaryColorHex,
                                    gymLogoUrl = gymLogoUrl,
                                    assignedRoutineId = viewModel.userProfile.assignedRoutineId,
                                    assignedRoutineName = viewModel.userProfile.assignedRoutineName,
                                    updatedAt = System.currentTimeMillis()
                                )

                                isOnboardingDone.value = true
                                navController.navigate("splash") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("splash") {
                        if (isProfileReady.value) {
                            SplashScreen(
                                viewModel = viewModel,
                                onSplashFinished = {
                                    navController.navigate("home") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onStartSetup = {
                                navController.navigate("setup")
                            },
                            onStartTraining = {
                                if (!viewModel.canStartTrainingInCurrentApp()) {
                                    println("ACCESS BLOCKED: entrenamiento bloqueado por gymId no permitido")
                                    return@HomeScreen
                                }

                                viewModel.startWorkoutFromEvent(viewModel.selectedDay)

                                navController.navigate("training") {
                                    popUpTo("home") { inclusive = false }
                                }
                            },
                            onViewProgress = {
                                navController.navigate("comparison")
                            },
                            onOpenProfile = {
                                navController.navigate("profile")
                            },
                            onOpenStrengthCalculator = {
                                navController.navigate("strength_calculator")
                            },
                            onOpenCommunity = {
                                navController.navigate("community")
                            }
                        )
                    }

                    composable("setup") {
                        SetupScreen(
                            weeklyPlan = weeklyPlan,
                            viewModel = viewModel,
                            onStartTraining = {
                                navController.navigate("training")
                            }
                        )
                    }

                    composable("training") {
                        viewModel.activeWorkout?.let {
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
                            navController.popBackStack()
                        }
                    }

                    composable("finish") {
                        FinishScreen(navController)
                    }

                    composable("comparison") {
                        ComparisonScreen(
                            viewModel = viewModel,
                            navController = navController
                        )
                    }
                    composable("strength_calculator") {
                        StrengthCalculatorScreen()
                    }
                    composable("profile") {
                        ProfileScreen(
                            viewModel = viewModel,
                            onSave = {
                                val shouldForceCurrentGym = viewModel.shouldForceCurrentAppGymOnProfileSave()

                                if (shouldForceCurrentGym) {
                                    viewModel.updateUserProfile(
                                        idNumber = viewModel.userProfile.idNumber,
                                        name = viewModel.userProfile.name,
                                        nickname = viewModel.userProfile.nickname,
                                        imageUri = viewModel.userProfile.imageUri,
                                        bodyWeight = viewModel.userProfile.bodyWeight,
                                        height = viewModel.userProfile.height,
                                        goal = viewModel.userProfile.goal,
                                        gymId = viewModel.userProfile.gymId,
                                        gymName = viewModel.getCurrentAppGymName(),
                                        gymPrimaryColorHex = viewModel.getCurrentAppGymPrimaryColorHex(),
                                        // 🔥 FASE 6.6: Mantener la rutina al guardar
                                        assignedRoutineId = viewModel.userProfile.assignedRoutineId,
                                        assignedRoutineName = viewModel.userProfile.assignedRoutineName,
                                        updatedAt = viewModel.userProfile.updatedAt
                                    )
                                }

                                viewModel.saveUserProfileToFirestore()

                                sharedPreferences.edit()
                                    .putString("idNumber", viewModel.userProfile.idNumber)
                                    .putString("name", viewModel.userProfile.name)
                                    .putString("nickname", viewModel.userProfile.nickname)
                                    .putString("imageUri", viewModel.userProfile.imageUri)
                                    .putString("bodyWeight", viewModel.userProfile.bodyWeight)
                                    .putString("height", viewModel.userProfile.height)
                                    .putString("goal", viewModel.userProfile.goal)
                                    .putString("gymId", viewModel.userProfile.gymId)
                                    .putString("gymName", viewModel.userProfile.gymName)
                                    .putString("gymPrimaryColorHex", viewModel.userProfile.gymPrimaryColorHex)
                                    // 🔥 FASE 6.6: Mantener la rutina en SharedPreferences
                                    .putString("assignedRoutineId", viewModel.userProfile.assignedRoutineId)
                                    .putString("assignedRoutineName", viewModel.userProfile.assignedRoutineName)
                                    .putLong("updatedAt", viewModel.userProfile.updatedAt)
                                    .apply()

                                navController.popBackStack()
                            }
                        )
                    }
                    composable("community") {
                        CommunityScreen(
                            viewModel = viewModel,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("premium") {
                        PremiumScreen(
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}




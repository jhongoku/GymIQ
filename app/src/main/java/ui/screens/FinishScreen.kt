package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun FinishScreen(
    navController: NavController
) {

    val gymPrimaryColor = Color(0xFFD32F2F)
    val gymSecondaryColor = Color.Black
    val primaryTextColor = Color.White

    val finishButtonColors = ButtonDefaults.buttonColors(
        containerColor = gymSecondaryColor,
        contentColor = Color.White
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gymPrimaryColor)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Entrenamiento completado 💪",
            style = MaterialTheme.typography.headlineMedium,
            color = primaryTextColor
        )

        Spacer(modifier = Modifier.size(30.dp))

        Button(
            onClick = {
                navController.navigate("setup")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = finishButtonColors
        ) {
            Text("Ingresar nuevo ejercicio")
        }

        Spacer(modifier = Modifier.size(16.dp))

        Button(
            onClick = {
                navController.navigate("home") {
                    popUpTo("home") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = finishButtonColors
        ) {
            Text("Terminar entrenamiento")
        }

    }
}
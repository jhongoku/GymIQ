package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun FinishScreen(
    navController: NavController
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
                navController.navigate("home") {
                    popUpTo("home") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Terminar entrenamiento")
        }

    }
}
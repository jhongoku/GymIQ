package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mygymbroapp.GymViewModel

@Composable
fun HomeScreen(
    viewModel: GymViewModel = viewModel(),
    onStartSetup: () -> Unit,
    onStartTraining: () -> Unit,
    onViewProgress: () -> Unit,
    onOpenProfile: () -> Unit
) {

    val config = viewModel.appConfig

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // 🔥 LOGO DINÁMICO
        Image(
            painter = painterResource(id = config.logoRes),
            contentDescription = "Logo",
            modifier = Modifier.size(120.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🔥 NOMBRE DINÁMICO
        Text(text = config.appName)

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onOpenProfile() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Perfil")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN 1
        Button(
            onClick = { onStartSetup() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar rutina")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN 2
        Button(
            onClick = { onStartTraining() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Entrenar hoy")
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                onViewProgress()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver progreso")
        }
    }
}
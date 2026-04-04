package com.example.mygymbroapp.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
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
    val profile = viewModel.userProfile
    val hasProfileData = profile.idNumber.isNotBlank() ||
            profile.name.isNotBlank() ||
            profile.nickname.isNotBlank()

    val context = LocalContext.current

    val profileBitmap = remember(profile.imageUri) {
        profile.imageUri?.let { uriString ->
            try {
                context.contentResolver.openInputStream(Uri.parse(uriString))?.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (profileBitmap != null) {
            Image(
                bitmap = profileBitmap,
                contentDescription = "Avatar de perfil",
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        profile.nickname.isNotBlank() -> profile.nickname.take(1).uppercase()
                        profile.name.isNotBlank() -> profile.name.take(1).uppercase()
                        else -> "?"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (profile.nickname.isNotBlank()) {
            Text(text = profile.nickname)
        } else {
            Text(text = "Perfil de usuario")
        }
        val isProfileComplete = profile.nickname.isNotBlank() &&
                profile.idNumber.isNotBlank()

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isProfileComplete) {
                "Perfil completo"
            } else {
                "Perfil incompleto"
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (hasProfileData) {
            if (profile.idNumber.isNotBlank()) {
                val lastDigits = if (profile.idNumber.length >= 4) {
                    profile.idNumber.takeLast(4)
                } else {
                    profile.idNumber
                }

                Text(text = "****$lastDigits")
            }
        } else {
            Text(text = "Aún no has configurado tu perfil")
        }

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
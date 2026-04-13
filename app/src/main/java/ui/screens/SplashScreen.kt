package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import android.graphics.Color.parseColor
import com.example.mygymbroapp.GymViewModel
import com.example.mygymbroapp.R
import kotlinx.coroutines.delay
import com.example.mygymbroapp.model.AppConfig

private fun parseHexColorOrFallback(colorHex: String, fallback: Color): Color {
    return try {
        if (colorHex.isBlank()) {
            fallback
        } else {
            Color(parseColor(colorHex))
        }
    } catch (e: IllegalArgumentException) {
        fallback
    }
}
@Composable
fun SplashScreen(
    viewModel: GymViewModel,
    onSplashFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1800)
        onSplashFinished()
    }

    val profile by androidx.compose.runtime.remember { androidx.compose.runtime.derivedStateOf { viewModel.userProfile } }
    val appConfig = AppConfig()

    val gymNameToShow = if (profile.gymName.isNotBlank()) {
        profile.gymName
    } else {
        appConfig.appName
    }

    val subtitleToShow = if (profile.gymName.isNotBlank()) {
        "Powered by GymIQ"
    } else {
        "Tu asistente de entrenamiento"
    }

    val splashBackgroundColor = parseHexColorOrFallback(
        colorHex = profile.gymPrimaryColorHex,
        fallback = parseHexColorOrFallback(
            colorHex = appConfig.defaultPrimaryColorHex,
            fallback = Color.Black
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(splashBackgroundColor),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val logoResToShow = if (profile.gymId == "gym_iron_001") {
            R.drawable.logo_gym_iron
        } else {
            appConfig.defaultLogoRes
        }

        Image(
            painter = painterResource(id = logoResToShow),
            contentDescription = "Logo GymIQ",
            modifier = Modifier.size(180.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = gymNameToShow,
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitleToShow,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Preparando tu sesión...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
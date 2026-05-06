package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.Image
import coil.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.mygymbroapp.ui.screens.GymThemeBackground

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
    val profile by androidx.compose.runtime.remember { androidx.compose.runtime.derivedStateOf { viewModel.userProfile } }
    val appConfig = AppConfig()

    val gymNameToShow = if (profile.gymName.isNotBlank()) {
        profile.gymName
    } else {
        appConfig.appName
    }

    val subtitleToShow = if (profile.gymName.isNotBlank()) {
        "${profile.gymName} Powered by GymIQ"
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

    val logoUrlToShow = if (profile.gymLogoUrl.isNotBlank()) {
        profile.gymLogoUrl
    } else null

    var logoLoaded by remember { mutableStateOf(logoUrlToShow == null) }

    LaunchedEffect(Unit) {
        delay(5000)
        onSplashFinished()
    }

    LaunchedEffect(logoLoaded) {
        if (logoLoaded) {
            delay(1800)
            onSplashFinished()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GymThemeBackground(
            primaryColor = viewModel.userProfile.gymPrimaryColorHex,
            secondaryColor = viewModel.userProfile.gymSecondaryColorHex,
            tertiaryColor = viewModel.userProfile.gymTertiaryColorHex,
            themeStyle = viewModel.userProfile.gymThemeStyle
        )
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        if (logoUrlToShow != null) {
            AsyncImage(
                model = logoUrlToShow,
                contentDescription = "Logo del gimnasio",
                modifier = Modifier.size(180.dp),
                contentScale = ContentScale.Fit,
                onSuccess = { logoLoaded = true },
                onError = { logoLoaded = true }
            )
        }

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
}
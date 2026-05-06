package com.example.mygymbroapp.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mygymbroapp.GymViewModel
import android.graphics.Color.parseColor

private fun parseGymColorOrDefault(colorHex: String): Color {
    return try {
        if (colorHex.isBlank()) {
            Color(0xFFD32F2F)
        } else {
            Color(parseColor(colorHex))
        }
    } catch (e: Exception) {
        Color(0xFFD32F2F)
    }
}
@Composable
fun HomeScreen(
    viewModel: GymViewModel = viewModel(),
    onStartSetup: () -> Unit,
    onStartTraining: () -> Unit,
    onViewProgress: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenStrengthCalculator: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenSetupV2: () -> Unit,
    onOpenTrainingV2: () -> Unit,
    onOpenComparisonV2: () -> Unit,
    onOpenStrengthCalculatorV2: () -> Unit,
) {

    val config = viewModel.appConfig
    val profile = viewModel.userProfile
    val gymColor = parseGymColorOrDefault(profile.gymPrimaryColorHex)
    val membershipEndDate = profile.membershipEndDate
    val isMembershipExpired = if (membershipEndDate != null && membershipEndDate > 0L) {
        val now = System.currentTimeMillis()
        membershipEndDate < now
    } else false

    if (isMembershipExpired) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(gymColor)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🔒",
                fontSize = 64.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Membresía vencida",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Tu membresía ha vencido. Comunícate con tu gimnasio para renovarla y continuar entrenando.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = profile.gymName.ifBlank { "Tu gimnasio" },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
        return
    }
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

    Box(modifier = Modifier.fillMaxSize()) {
        GymThemeBackground(
            primaryColor = profile.gymPrimaryColorHex,
            secondaryColor = profile.gymSecondaryColorHex,
            tertiaryColor = profile.gymTertiaryColorHex,
            themeStyle = profile.gymThemeStyle
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Spacer(modifier = Modifier.height(32.dp))

        if (profileBitmap != null) {
            Image(
                bitmap = profileBitmap,
                contentDescription = "Avatar de perfil",
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        profile.nickname.isNotBlank() -> profile.nickname.take(1).uppercase()
                        profile.name.isNotBlank() -> profile.name.take(1).uppercase()
                        else -> "?"
                    },
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (profile.nickname.isNotBlank()) {
            Text(
                text = profile.nickname,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        } else {
            Text(
                text = "Perfil de usuario",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }

        val rankDisplay = getRankDisplay(profile.rank)
        if (rankDisplay.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = rankDisplay,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }

        val membershipEndDate = profile.membershipEndDate
        val membershipBannerText: String? = if (membershipEndDate != null && membershipEndDate > 0L) {
            val now = System.currentTimeMillis()
            val diffMillis = membershipEndDate - now
            val diffDays = (diffMillis / (1000 * 60 * 60 * 24)).toInt()
            when {
                diffDays < 0 -> null
                diffDays == 0 -> "⚠️ Tu membresía vence hoy. Habla con tu gimnasio para renovar."
                diffDays <= 5 -> "⚠️ Tu membresía vence en $diffDays días. Habla con tu gimnasio para renovar."
                else -> null
            }
        } else null
        val rankWarningText = when (profile.rankWarning) {
            "week1" -> "⚠️ Tu rango está en peligro, entrena esta semana"
            "week2" -> "🔻 Has bajado de rango, reactiva tu llama"
            "month1" -> "❄️ Tu fuego se está apagando, vuelve a entrenar"
            else -> null
        }
        if (membershipBannerText != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = membershipBannerText,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFFF9800),
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        if (rankWarningText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = rankWarningText,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFF9800)
            )
        }

        val isProfileComplete = profile.nickname.isNotBlank() &&
                profile.idNumber.isNotBlank()

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isProfileComplete) {
                "Perfil completo"
            } else {
                "Perfil incompleto"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (hasProfileData) {
            if (profile.idNumber.isNotBlank()) {
                val lastDigits = if (profile.idNumber.length >= 4) {
                    profile.idNumber.takeLast(4)
                } else {
                    profile.idNumber
                }

                Text(
                    text = "****$lastDigits",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        } else {
            Text(
                text = "Aún no has configurado tu perfil",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(36.dp))
        val goal = profile.goal

        val recommendationText = when (goal) {
            "Hipertrofia" -> "💪 Hoy enfócate en volumen progresivo"
            "Fuerza" -> "🏋️ Hoy prioriza cargas altas y técnica"
            "Resistencia" -> "🔥 Mantén repeticiones altas y ritmo constante"
            "Recomposición corporal" -> "⚖️ Equilibra fuerza y constancia hoy"
            else -> null
        }

        if (recommendationText != null) {
            Text(
                text = "Recomendación del día",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = recommendationText,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
        Button(
            onClick = { onOpenProfile() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Perfil")
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { onStartSetup() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Ingresar rutina")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onOpenSetupV2() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6A1B9A),
                contentColor = Color.White
            )
        ) {
            Text("🧪 Probar Setup V2")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onOpenTrainingV2() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0),
                contentColor = Color.White
            )
        ) {
            Text("🧪 Probar Training V2")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onOpenComparisonV2() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00695C),
                contentColor = Color.White
            )
        ) {
            Text("🧪 Probar Comparison V2")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onOpenStrengthCalculatorV2() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6A1B9A),
                contentColor = Color.White
            )
        ) {
            Text("🧪 Probar Calculadora V2")
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { onStartTraining() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Entrenar hoy")
        }
        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                onViewProgress()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Ver progreso")
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { onOpenStrengthCalculator() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Calculadora 1RM")
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { onOpenCommunity() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("🏆 Comunidad")
        }

        Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PremiumScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "GymIQ Premium",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Lleva tu progreso al siguiente nivel con historial completo, análisis avanzados y una vista más profunda de tu evolución.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Beneficios premium",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "• Historial ilimitado de entrenamientos")
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "• Comparación completa de progreso")
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "• Análisis semanal avanzado")
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "• Insights inteligentes de evolución")
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "• Más funciones premium próximamente")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Disponibilidad",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "La activación de GymIQ Premium por compra o suscripción todavía no está habilitada en esta versión."
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Estamos dejando lista la base para habilitar esta función en una próxima actualización."
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Disponible próximamente")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
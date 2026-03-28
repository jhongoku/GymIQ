package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mygymbroapp.GymViewModel
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import android.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.nativeCanvas
fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

@Composable
fun ComparisonScreen(
    viewModel: GymViewModel
) {

    val selectedDay = viewModel.selectedDay
    val data = viewModel.getComparisonData(selectedDay)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Comparación de entrenamientos",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Día seleccionado: ${selectedDay + 1}")

        Spacer(modifier = Modifier.height(16.dp))

        if (data.size <= 1) {

            Text("No hay suficientes datos para comparar")

        } else {

            Spacer(modifier = Modifier.height(24.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {

                val maxWeight = data.maxOf { it.maxWeight }
                val spacing = size.width / (data.size.coerceAtLeast(2))

                data.forEachIndexed { index, point ->

                    val x = spacing * index + spacing / 2
                    val chartHeight = size.height * 0.8f
                    val y = chartHeight - (point.maxWeight / maxWeight) * chartHeight + 40f

                    // 🔵 punto
                    drawCircle(
                        color = Color(0xFF4CAF50),
                        radius = 12f,
                        center = Offset(x, y)
                    )

                    // 🔤 texto encima del punto
                    drawIntoCanvas {

                        val paint = Paint().apply {
                            textAlign = Paint.Align.CENTER
                            textSize = 28f
                        }

                        // 🔹 Texto superior (D1, D2, D3)
                        it.nativeCanvas.drawText(
                            "D${index + 1}",
                            x,
                            size.height - 35,
                            paint
                        )

                        // 🔹 Texto inferior (fecha)
                        it.nativeCanvas.drawText(
                            formatDate(point.date),
                            x,
                            size.height - 10,
                            paint
                        )
                    }

                    // 📈 línea
                    if (index > 0) {

                        val prev = data[index - 1]

                        val prevX = spacing * (index - 1) + spacing / 2
                        val prevY = chartHeight - (prev.maxWeight / maxWeight) * chartHeight + 40f

                        drawLine(
                            color = Color(0xFF4CAF50),
                            start = Offset(prevX, prevY),
                            end = Offset(x, y),
                            strokeWidth = 8f
                        )
                    }
                }
            }

            data.forEach {

                Text(
                    text = "Peso max: ${it.maxWeight} | Reps max: ${it.maxReps}"
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

    }
}
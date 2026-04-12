package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.ui.platform.LocalContext
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.DisposableEffect

@Composable
fun RestScreen(
    restSeconds: Int,
    onRestFinished: () -> Unit
) {

    var timeLeft by remember { mutableStateOf(restSeconds) }
    val context = LocalContext.current
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    val toneGenerator = remember {
        ToneGenerator(AudioManager.STREAM_ALARM, 100)
    }
    var hasFinished by remember { mutableStateOf(false) }

    val gymPrimaryColor = Color(0xFFD32F2F)
    val primaryTextColor = Color.White
    val primaryButtonColor = Color.Black



    DisposableEffect(Unit) {
        onDispose {
            toneGenerator.release()
        }
    }

    val progress = timeLeft.toFloat() / restSeconds

    LaunchedEffect(Unit) {

        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }

        if (!hasFinished) {
            hasFinished = true

            vibrator?.let {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    it.vibrate(
                        VibrationEffect.createOneShot(
                            700,
                            VibrationEffect.DEFAULT_AMPLITUDE
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(700)
                }
            }

            toneGenerator.startTone(
                ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,
                500
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gymPrimaryColor),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                contentAlignment = Alignment.Center
            ) {

                Canvas(
                    modifier = Modifier.size(260.dp)
                ) {

                    val stroke = 18.dp.toPx()

                    drawCircle(
                        color = Color.DarkGray,
                        style = Stroke(stroke)
                    )

                    drawArc(
                        color = Color(0xFF39FF14),
                        startAngle = -90f,
                        sweepAngle = 360 * progress,
                        useCenter = false,
                        style = Stroke(
                            stroke,
                            cap = StrokeCap.Round
                        )
                    )
                }

                Text(
                    text = "${timeLeft / 60}:${
                        (timeLeft % 60).toString().padStart(2, '0')
                    }",
                    style = MaterialTheme.typography.headlineLarge,
                    color = primaryTextColor
                )
            }
            if (hasFinished) {
                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Listo para continuar",
                    style = MaterialTheme.typography.titleLarge,
                    color = primaryTextColor // blanco
                )
            }

            Spacer(modifier = Modifier.size(40.dp))

            Button(
                onClick = { onRestFinished() },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = primaryButtonColor,
                    contentColor = Color.White
                )
            ) {
                Text(if (hasFinished) "Volver al entrenamiento" else "Terminar descanso")
            }

        }
    }
}
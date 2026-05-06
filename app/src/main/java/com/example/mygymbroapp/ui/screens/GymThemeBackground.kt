package com.example.mygymbroapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import android.graphics.Color.parseColor
import kotlin.math.cos
import kotlin.math.sin

fun parseColorSafe(hex: String, fallback: Color = Color(0xFF809DF5)): Color {
    return try {
        if (hex.isBlank()) fallback
        else Color(parseColor(hex))
    } catch (e: Exception) { fallback }
}

fun Color.lighten(amount: Float): Color {
    return Color(
        red = (red + (1f - red) * amount).coerceIn(0f, 1f),
        green = (green + (1f - green) * amount).coerceIn(0f, 1f),
        blue = (blue + (1f - blue) * amount).coerceIn(0f, 1f),
        alpha = alpha
    )
}

fun mixColors(a: Color, b: Color, t: Float): Color {
    return Color(
        red = (a.red + (b.red - a.red) * t).coerceIn(0f, 1f),
        green = (a.green + (b.green - a.green) * t).coerceIn(0f, 1f),
        blue = (a.blue + (b.blue - a.blue) * t).coerceIn(0f, 1f),
        alpha = 1f
    )
}

@Composable
fun GymThemeBackground(
    primaryColor: String,
    secondaryColor: String,
    tertiaryColor: String,
    themeStyle: String,
    modifier: Modifier = Modifier
) {
    val c1 = parseColorSafe(primaryColor)
    val c2 = parseColorSafe(secondaryColor)
    val c3 = parseColorSafe(tertiaryColor)

    Canvas(modifier = modifier.fillMaxSize()) {
        when (themeStyle) {
            "aurora" -> drawAurora(c1, c2, c3)
            "breath" -> drawBreath(c1, c2, c3)
            "dusk" -> drawDusk(c1, c2, c3)
            "mist" -> drawMist(c1, c2, c3)
            "gradH" -> drawGradH(c1, c2, c3)
            "plasma" -> drawPlasma(c1, c2, c3)
            "vortex" -> drawVortex(c1, c2, c3)
            "lava" -> drawLava(c1, c2, c3)
            else -> drawRect(brush = Brush.verticalGradient(listOf(c1, c2)))
        }
    }
}

private fun DrawScope.drawAurora(c1: Color, c2: Color, c3: Color) {
    drawRect(brush = Brush.verticalGradient(listOf(c3.lighten(0.55f), c3.lighten(0.35f))))
    drawCircle(brush = Brush.radialGradient(listOf(c1.copy(alpha = 0.55f), Color.Transparent), center = Offset(size.width * 0.2f, size.height * 0.35f), radius = size.width * 0.55f))
    drawCircle(brush = Brush.radialGradient(listOf(c2.copy(alpha = 0.45f), Color.Transparent), center = Offset(size.width * 0.65f, size.height * 0.6f), radius = size.width * 0.48f))
    drawCircle(brush = Brush.radialGradient(listOf(c3.copy(alpha = 0.35f), Color.Transparent), center = Offset(size.width * 0.85f, size.height * 0.25f), radius = size.width * 0.4f))
}

private fun DrawScope.drawBreath(c1: Color, c2: Color, c3: Color) {
    drawRect(brush = Brush.radialGradient(listOf(c2.lighten(0.55f), c1.lighten(0.3f), c3.lighten(0.15f)), center = Offset(size.width * 0.5f, size.height * 0.5f), radius = size.width * 0.8f))
    for (i in 1..5) {
        drawCircle(color = c2.copy(alpha = 0.08f), radius = i * size.width * 0.13f, center = Offset(size.width * 0.5f, size.height * 0.5f), style = Stroke(width = 10f))
    }
}

private fun DrawScope.drawDusk(c1: Color, c2: Color, c3: Color) {
    drawRect(brush = Brush.verticalGradient(listOf(c1, mixColors(c1, c2, 0.5f), c2.lighten(0.3f), c3.lighten(0.4f))))
    drawCircle(brush = Brush.radialGradient(listOf(c3.copy(alpha = 0.45f), Color.Transparent), center = Offset(size.width * 0.5f, size.height * 0.78f), radius = size.height * 0.32f))
}

private fun DrawScope.drawMist(c1: Color, c2: Color, c3: Color) {
    drawRect(color = c1.lighten(0.55f))
    val colors = listOf(c1, c2, c3)
    listOf(0.75f, 0.5f, 0.28f).forEachIndexed { i, y ->
        drawRect(brush = Brush.verticalGradient(
            listOf(Color.Transparent, colors[i].copy(alpha = 0.28f), Color.Transparent),
            startY = size.height * (y - 0.12f), endY = size.height * (y + 0.23f)
        ))
    }
}

private fun DrawScope.drawGradH(c1: Color, c2: Color, c3: Color) {
    drawRect(brush = Brush.horizontalGradient(listOf(c1, c2, c3)))
}

private fun DrawScope.drawPlasma(c1: Color, c2: Color, c3: Color) {
    drawRect(brush = Brush.radialGradient(listOf(c2, c1, c3), center = Offset(size.width * 0.5f, size.height * 0.5f), radius = size.width * 0.7f))
    listOf(Offset(0.2f, 0.3f), Offset(0.75f, 0.65f), Offset(0.5f, 0.15f)).forEach { (cx, cy) ->
        drawCircle(brush = Brush.radialGradient(listOf(c2.copy(alpha = 0.4f), Color.Transparent), center = Offset(size.width * cx, size.height * cy), radius = size.width * 0.3f))
    }
}

private fun DrawScope.drawVortex(c1: Color, c2: Color, c3: Color) {
    drawRect(brush = Brush.radialGradient(listOf(c2, c1, c3), center = Offset(size.width * 0.5f, size.height * 0.5f), radius = size.width * 0.8f))
    val cx = size.width * 0.5f; val cy = size.height * 0.5f
    for (i in 0..13) {
        val a = i * (Math.PI / 7).toFloat()
        val path = Path().apply {
            moveTo(cx, cy)
            arcTo(Rect(cx - size.width * 0.6f, cy - size.width * 0.6f, cx + size.width * 0.6f, cy + size.width * 0.6f), Math.toDegrees(a.toDouble()).toFloat(), 18f, false)
        }
        drawPath(path, color = c2.copy(alpha = 0.25f), style = Stroke(width = 2.5f))
    }
}

private fun DrawScope.drawLava(c1: Color, c2: Color, c3: Color) {
    drawRect(brush = Brush.verticalGradient(listOf(c3, c1, mixColors(c1, c2, 0.4f))))
    listOf(0.12f, 0.31f, 0.5f, 0.69f, 0.88f).forEachIndexed { i, cx ->
        val cy = 0.4f + sin(i * 1.3f) * 0.28f
        drawCircle(brush = Brush.radialGradient(listOf(c2.copy(alpha = 0.65f), Color.Transparent), center = Offset(size.width * cx, size.height * cy), radius = size.height * 0.28f))
    }
}

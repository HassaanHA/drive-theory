package com.drivetheory.app.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * The Home title: a little side-view car that drives across the top bar on a dashed road, over and over,
 * slowly changing colour, with turning wheels and small exhaust puffs. All motion is read in the draw phase,
 * so it redraws without recomposing. Screen readers hear [description] (the app name).
 */
@Composable
fun DrivingCarTitle(description: String, modifier: Modifier = Modifier) {
    val road = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val motion = rememberInfiniteTransition(label = "drivingCar")
    val lap by motion.animateFloat(0f, 1f, infiniteRepeatable(tween(6_500, easing = LinearEasing)), label = "carLap")
    val hue by motion.animateFloat(0f, 360f, infiniteRepeatable(tween(9_000, easing = LinearEasing)), label = "carHue")
    val wheel by motion.animateFloat(0f, 360f, infiniteRepeatable(tween(520, easing = LinearEasing)), label = "carWheels")
    val puff by motion.animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "carPuffs")
    val dash by motion.animateFloat(0f, 1f, infiniteRepeatable(tween(1_400, easing = LinearEasing)), label = "roadDash")
    val bob by motion.animateFloat(0f, 1f, infiniteRepeatable(tween(380), RepeatMode.Reverse), label = "carBob")

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .semantics { contentDescription = description },
    ) {
        val carW = 46.dp.toPx()
        val carH = 24.dp.toPx()
        val roadY = size.height - 3.dp.toPx()

        // Road: dashes slide backwards so the car seems to move faster.
        val dashLen = 10.dp.toPx()
        val gap = 8.dp.toPx()
        val period = dashLen + gap
        var x = -period + (1f - dash) * period
        while (x < size.width) {
            drawLine(road, Offset(x, roadY), Offset(x + dashLen, roadY), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            x += period
        }

        val carX = -carW + lap * (size.width + carW * 2)
        val carY = roadY - carH - 1.dp.toPx() - bob * 0.8.dp.toPx()
        val body = Color.hsv(hue, 0.62f, 0.93f)

        // Exhaust puffs behind the car.
        repeat(3) { i ->
            val phase = (puff + i / 3f) % 1f
            drawCircle(
                color = road.copy(alpha = (1f - phase) * 0.5f),
                radius = 2.dp.toPx() + phase * 3.dp.toPx(),
                center = Offset(carX - phase * 16.dp.toPx(), carY + carH * 0.66f - phase * 6.dp.toPx()),
            )
        }

        translate(carX, carY) { drawCar(carW, carH, body, wheel) }
    }
}

private fun DrawScope.drawCar(w: Float, h: Float, body: Color, wheelAngle: Float) {
    val window = Color.White.copy(alpha = 0.85f)
    // Cabin.
    drawPath(
        Path().apply {
            moveTo(w * 0.16f, h * 0.42f)
            lineTo(w * 0.30f, h * 0.06f)
            lineTo(w * 0.64f, h * 0.06f)
            lineTo(w * 0.82f, h * 0.42f)
            close()
        },
        color = body,
    )
    // Windows.
    drawPath(
        Path().apply {
            moveTo(w * 0.25f, h * 0.40f)
            lineTo(w * 0.34f, h * 0.15f)
            lineTo(w * 0.47f, h * 0.15f)
            lineTo(w * 0.47f, h * 0.40f)
            close()
        },
        color = window,
    )
    drawPath(
        Path().apply {
            moveTo(w * 0.52f, h * 0.40f)
            lineTo(w * 0.52f, h * 0.15f)
            lineTo(w * 0.61f, h * 0.15f)
            lineTo(w * 0.73f, h * 0.40f)
            close()
        },
        color = window,
    )
    // Body.
    drawRoundRect(
        color = body,
        topLeft = Offset(0f, h * 0.38f),
        size = Size(w, h * 0.42f),
        cornerRadius = CornerRadius(h * 0.22f),
    )
    // Lights.
    drawRoundRect(
        color = Color(0xFFFFE082),
        topLeft = Offset(w * 0.90f, h * 0.47f),
        size = Size(w * 0.09f, h * 0.12f),
        cornerRadius = CornerRadius(h * 0.06f),
    )
    drawRoundRect(
        color = Color(0xFFE53935),
        topLeft = Offset(w * 0.01f, h * 0.47f),
        size = Size(w * 0.06f, h * 0.12f),
        cornerRadius = CornerRadius(h * 0.06f),
    )
    // Wheels with turning spokes.
    listOf(w * 0.25f, w * 0.75f).forEach { cx ->
        val center = Offset(cx, h * 0.80f)
        val r = h * 0.19f
        drawCircle(Color(0xFF263238), radius = r, center = center)
        drawCircle(Color(0xFFB0BEC5), radius = r * 0.45f, center = center)
        rotate(wheelAngle, pivot = center) {
            repeat(3) { i ->
                val a = i * (2 * PI / 3).toFloat()
                drawLine(
                    color = Color(0xFF263238),
                    start = center,
                    end = Offset(center.x + r * 0.45f * kotlin.math.cos(a), center.y + r * 0.45f * sin(a)),
                    strokeWidth = r * 0.18f,
                )
            }
        }
    }
}

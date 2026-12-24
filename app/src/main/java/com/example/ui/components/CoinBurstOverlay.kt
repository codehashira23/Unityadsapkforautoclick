package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentMagenta
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldRich
import com.example.ui.theme.StatusReady
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class BurstParticle(
    val angleRad: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
    val isCoin: Boolean,
    val spinSpeed: Float
)

@Composable
fun CoinBurstOverlay(
    burstTrigger: Int,
    modifier: Modifier = Modifier
) {
    if (burstTrigger <= 0) return

    val progress = remember(burstTrigger) { Animatable(0f) }
    val particles = remember(burstTrigger) {
        val random = Random(burstTrigger * 7919)
        val palette = listOf(GoldBright, GoldRich, AccentViolet, AccentCyan, AccentMagenta, StatusReady)
        List(44) { index ->
            BurstParticle(
                angleRad = (index * (360f / 44f) + random.nextFloat() * 14f) * (Math.PI.toFloat() / 180f),
                speed = 180f + random.nextFloat() * 440f,
                radius = 5f + random.nextFloat() * 7f,
                color = if (index % 2 == 0) palette[index % 2] else palette[random.nextInt(palette.size)],
                isCoin = index % 3 == 0,
                spinSpeed = (random.nextFloat() - 0.5f) * 420f
            )
        }
    }

    LaunchedEffect(burstTrigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1250, easing = LinearOutSlowInEasing)
        )
    }

    val t = progress.value
    if (t <= 0f || t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width * 0.5f, size.height * 0.25f)
        val alpha = (1f - t).coerceIn(0f, 1f)
        val gravity = 520f * t * t

        particles.forEach { p ->
            val distance = p.speed * t
            val x = origin.x + cos(p.angleRad) * distance
            val y = origin.y + sin(p.angleRad) * distance + gravity

            if (p.isCoin) {
                drawCircle(
                    color = GoldRich.copy(alpha = alpha),
                    radius = p.radius * 1.25f,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = GoldBright.copy(alpha = alpha),
                    radius = p.radius * 0.85f,
                    center = Offset(x - p.radius * 0.15f, y - p.radius * 0.15f)
                )
            } else {
                rotate(degrees = p.spinSpeed * t, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - p.radius, y - p.radius * 0.5f),
                        size = Size(p.radius * 2f, p.radius)
                    )
                }
            }
        }
    }
}

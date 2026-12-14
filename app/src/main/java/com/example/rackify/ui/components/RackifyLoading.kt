package com.example.rackify.ui.logo

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.util.lerp
import kotlin.math.max

private const val LoadingView = 1024f
private const val LoadingPeriod = 1.5f
private const val DimLevel = 0.18f
private val InOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

private class LoadingPart(data: String, colorValue: Long) {
    val path: Path = PathParser().parsePathString(data).toPath()
    val color = Color(colorValue)
    private val bounds = path.getBounds()
    val center: Offset = bounds.center
    val size: Float = max(bounds.width, bounds.height)
}

private class LoadingParts {
    private val all = RackifyLoadingPathData.PATHS.mapIndexed { i, d ->
        LoadingPart(d, RackifyLoadingPathData.COLORS[i])
    }
    val base = all.subList(0, 6)
    val leds = all.subList(6, 9)
    val slots = all.subList(9, 12)
}

@Composable
fun RackifyLoading(modifier: Modifier = Modifier) {
    val parts = remember { LoadingParts() }
    val transition = rememberInfiniteTransition(label = "rackifyLoading")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = LoadingPeriod,
        animationSpec = infiniteRepeatable(
            tween((LoadingPeriod * 1000).toInt(), easing = LinearEasing)
        ),
        label = "rackifyLoadingTime"
    )

    Canvas(modifier.aspectRatio(1f)) {
        val k = size.width / LoadingView
        scale(k, Offset.Zero) { drawLoading(parts, time) }
    }
}

private fun ledLevel(t: Float, delay: Float): Float {
    var phase = ((t - delay) % LoadingPeriod) / LoadingPeriod
    if (phase < 0f) phase += 1f
    return when {
        phase < 0.15f -> lerp(DimLevel, 1f, InOut.transform(phase / 0.15f))
        phase < 0.45f -> 1f
        phase < 0.6f -> lerp(1f, DimLevel, InOut.transform((phase - 0.45f) / 0.15f))
        else -> DimLevel
    }
}

private fun DrawScope.drawLoadingLed(led: LoadingPart, level: Float) {
    val glow = ((level - DimLevel) / (1f - DimLevel)).coerceIn(0f, 1f)
    if (glow > 0f) {
        val r = led.size * (0.7f + 0.7f * glow)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    led.color.copy(alpha = (0.6f * glow).coerceAtMost(0.9f)),
                    Color.Transparent
                ),
                center = led.center,
                radius = r
            ),
            radius = r,
            center = led.center
        )
    }
    drawPath(led.path, led.color, alpha = level)
}

private fun DrawScope.drawLoading(parts: LoadingParts, t: Float) {
    parts.base.forEach { drawPath(it.path, it.color) }
    parts.leds.forEachIndexed { i, led ->
        drawLoadingLed(led, ledLevel(t, 0.25f * i))
    }
    parts.slots.forEach { drawPath(it.path, it.color) }
}

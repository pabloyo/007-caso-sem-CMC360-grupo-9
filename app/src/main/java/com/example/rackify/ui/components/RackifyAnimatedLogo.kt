package com.example.rackify.ui.logo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.util.lerp
import kotlin.math.abs
import kotlin.math.max

private const val ViewW = 652f
private const val ViewH = 1024f
private const val TotalSeconds = 2.4f

private val Pop = CubicBezierEasing(0.2f, 1.5f, 0.4f, 1f)
private val Out = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)
private val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)

private val OrangeColor = Color(0xFFFC8300)
private val DarkColor = Color(0xFF1E1E1E)
private val WhiteColor = Color(0xFFF5F5F5)
private val UnitColor = Color(0xFF2A2A2A)
private val RedColor = Color(0xFFFF453A)
private val GreenColor = Color(0xFF32D74B)
private val TaglineColor = Color(0xFFFF6B00)

private class Part(data: String, val color: Color) {
    val path: Path = PathParser().parsePathString(data).toPath()
    private val bounds = path.getBounds()
    val center: Offset = bounds.center
    val size: Float = max(bounds.width, bounds.height)
}

private class LogoParts {
    val cube = Part(RackifyPathData.CUBE, OrangeColor)
    val face = Part(RackifyPathData.FACE, DarkColor)
    val rMark = Part(RackifyPathData.R_MARK, WhiteColor)
    val units = RackifyPathData.UNITS.map { Part(it, UnitColor) }
    val leds = RackifyPathData.LEDS.mapIndexed { i, d -> Part(d, if (i == 0) RedColor else GreenColor) }
    val slots = RackifyPathData.SLOTS.map { Part(it, DarkColor) }
    val word = RackifyPathData.WORD.map { Part(it, WhiteColor) }
    val tagline = RackifyPathData.TAGLINE.map { Part(it, TaglineColor) }
}

@Composable
fun RackifyAnimatedLogo(modifier: Modifier = Modifier, animate: Boolean = true) {
    val parts = remember { LogoParts() }
    var finished by rememberSaveable { mutableStateOf(!animate) }
    val time = remember { Animatable(if (finished) TotalSeconds else 0f) }

    LaunchedEffect(Unit) {
        if (!finished) {
            time.animateTo(
                TotalSeconds,
                tween((TotalSeconds * 1000).toInt(), easing = LinearEasing)
            )
            finished = true
        }
    }

    Canvas(modifier.aspectRatio(ViewW / ViewH)) {
        val k = size.width / ViewW
        scale(k, Offset.Zero) { drawLogo(parts, time.value) }
    }
}

private fun seg(t: Float, start: Float, duration: Float, easing: Easing): Float =
    easing.transform(((t - start) / duration).coerceIn(0f, 1f))

private fun DrawScope.drawPart(
    part: Part,
    alpha: Float,
    dx: Float = 0f,
    dy: Float = 0f,
    sc: Float = 1f
) {
    if (alpha <= 0f) return
    withTransform({
        translate(dx, dy)
        scale(sc, sc, part.center)
    }) {
        drawPath(part.path, part.color, alpha = alpha.coerceIn(0f, 1f))
    }
}

private fun DrawScope.drawLed(led: Part, t: Float, start: Float, pulses: Boolean) {
    val p = ((t - start) / 0.3f).coerceIn(0f, 1f)
    if (p <= 0f) return
    var sc = if (p < 0.6f) {
        lerp(0f, 1.4f, EaseOut.transform(p / 0.6f))
    } else {
        lerp(1.4f, 1f, EaseOut.transform((p - 0.6f) / 0.4f))
    }
    val gp = ((t - start - 0.3f) / 0.9f).coerceIn(0f, 1f)
    var glow = if (gp < 0.4f) gp / 0.4f else lerp(1f, 0.35f, (gp - 0.4f) / 0.6f)
    if (pulses) {
        val pp = ((t - 1.9f) / 0.5f).coerceIn(0f, 1f)
        val tri = 1f - abs(2f * pp - 1f)
        sc *= 1f + 0.35f * tri
        glow += 0.6f * tri
    }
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
    drawPart(led, (p / 0.6f).coerceIn(0f, 1f), sc = sc)
}

private fun DrawScope.drawLogo(parts: LogoParts, t: Float) {
    val cubeP = seg(t, 0f, 0.55f, Pop)
    drawPart(parts.cube, cubeP, sc = lerp(0.2f, 1f, cubeP))

    drawPart(parts.face, seg(t, 0.3f, 0.3f, EaseOut))

    val rP = seg(t, 0.6f, 0.4f, Out)
    drawPart(parts.rMark, rP, lerp(25.4f, 0f, rP), lerp(-16f, 0f, rP))

    parts.units.forEachIndexed { i, unit ->
        val s = seg(t, 0.35f + 0.1f * i, 0.4f, Out)
        drawPart(unit, s, lerp(-70.7f, 0f, s), lerp(-28.3f, 0f, s))
    }

    parts.leds.forEachIndexed { i, led ->
        drawLed(led, t, 0.95f + 0.1f * i, i == parts.leds.lastIndex)
    }

    parts.slots.forEachIndexed { i, slot ->
        val s = seg(t, 0.35f + 0.1f * i, 0.4f, Out)
        drawPart(slot, s, lerp(-70.7f, 0f, s), lerp(-28.3f, 0f, s))
    }

    parts.word.forEachIndexed { i, letter ->
        val s = seg(t, 1.15f + 0.05f * i, 0.4f, Out)
        drawPart(letter, s, dy = lerp(37f, 0f, s))
    }

    parts.tagline.forEachIndexed { i, letter ->
        val s = seg(t, 1.6f + 0.025f * i, 0.25f, EaseOut)
        drawPart(letter, s, dy = lerp(12f, 0f, s))
    }
}

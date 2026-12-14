package com.example.rackify.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rackify.ui.theme.JetBrainsMono
import com.example.rackify.ui.theme.RackifyBlack
import com.example.rackify.ui.theme.RackifyDarkGray
import com.example.rackify.ui.theme.RackifyGreen
import com.example.rackify.ui.theme.RackifyOrange
import com.example.rackify.ui.theme.RackifyTheme

// Línea de tiempo (en segundos). Para acelerar o frenar todo, ajusta solo TotalSeconds
// y los tiempos de abajo proporcionalmente.
private const val TotalSeconds = 2.0f

private val UnitStart = floatArrayOf(0.06f, 0.24f, 0.42f)   // entrada de cada unidad
private const val UnitDuration = 0.24f

private val LedStart = floatArrayOf(0.72f, 0.90f, 1.08f)    // LED: gris -> naranja
private const val LedToOrange = 0.12f                        // duración gris -> naranja
private const val LedHoldOrange = 0.30f                      // inicio del paso naranja -> verde
private const val LedToGreen = 0.18f                         // duración naranja -> verde

private const val TextStart = 1.50f
private const val TextEnd = 1.90f

private val OutEase = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)

private val LedOff = Color(0xFF3A3A3A)
private val UnitStroke = Color(0xFF4A4A4A)
private val SlotColor = Color(0xFF4A4A4A)

private fun seg(t: Float, start: Float, end: Float, easing: Easing = OutEase): Float {
    if (t <= start) return 0f
    if (t >= end) return 1f
    return easing.transform((t - start) / (end - start))
}

@Composable
fun RackifyAccountCreated(
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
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

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(width = 220.dp, height = 140.dp)) {
            drawRack(time.value)
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "CUENTA CREADA",
            color = RackifyGreen,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 2.sp,
            modifier = Modifier.graphicsLayer {
                val p = seg(time.value, TextStart, TextEnd)
                alpha = p
                translationY = (1f - p) * 8.dp.toPx()
            }
        )
    }
}

private fun DrawScope.drawRack(t: Float) {
    val unitW = 150.dp.toPx()
    val unitH = 38.dp.toPx()
    val gap = 10.dp.toPx()
    val left = (size.width - unitW) / 2f
    val corner = CornerRadius(8.dp.toPx())

    for (i in 0..2) {
        val p = seg(t, UnitStart[i], UnitStart[i] + UnitDuration)
        if (p <= 0f) continue

        val x = left - (1f - p) * 36.dp.toPx()
        val top = i * (unitH + gap)

        drawRoundRect(
            color = RackifyDarkGray.copy(alpha = p),
            topLeft = Offset(x, top),
            size = Size(unitW, unitH),
            cornerRadius = corner
        )
        drawRoundRect(
            color = UnitStroke.copy(alpha = p),
            topLeft = Offset(x, top),
            size = Size(unitW, unitH),
            cornerRadius = corner,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawRoundRect(
            color = SlotColor.copy(alpha = p),
            topLeft = Offset(x + 15.dp.toPx(), top + (unitH - 5.dp.toPx()) / 2f),
            size = Size(56.dp.toPx(), 5.dp.toPx()),
            cornerRadius = CornerRadius(2.5.dp.toPx())
        )

        val start = LedStart[i]
        val lit = seg(t, start, start + LedToOrange, LinearEasing)
        val green = seg(t, start + LedHoldOrange, start + LedHoldOrange + LedToGreen, LinearEasing)
        val ledColor = lerp(lerp(LedOff, RackifyOrange, lit), RackifyGreen, green)
        val center = Offset(x + unitW - 20.dp.toPx(), top + unitH / 2f)

        if (lit > 0f) {
            val r = 14.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ledColor.copy(alpha = 0.45f * lit), Color.Transparent),
                    center = center,
                    radius = r
                ),
                radius = r,
                center = center
            )
        }
        drawCircle(color = ledColor.copy(alpha = p), radius = 6.dp.toPx(), center = center)
    }
}

@Preview(showBackground = true)
@Composable
fun RackifyAccountCreatedPreview() {
    RackifyTheme {
        Box(
            modifier = Modifier.fillMaxSize().background(RackifyBlack),
            contentAlignment = Alignment.Center
        ) {
            RackifyAccountCreated()
        }
    }
}

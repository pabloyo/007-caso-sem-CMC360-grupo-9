package com.example.rackify.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.rackify.ui.theme.JetBrainsMono
import com.example.rackify.ui.theme.RackifyDarkGray
import com.example.rackify.ui.theme.RackifyLightGray
import com.example.rackify.ui.theme.RackifyOrange

private const val LedPeriod = 1.6f
private const val LedDim = 0.15f
private val LedEase = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private val DotColor = Color(0xFF3B3B3B)
private val GhostLine = Color(0xFF5A5A5A)
private val GhostBar = Color(0xFF4A4A4A)
private val TitleColor = Color(0xFFC4C4C4)

@Composable
fun RackifyScanFrame(bitmap: Bitmap?, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(RackifyDarkGray),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Escaneo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, RackifyOrange, shape)
            )
        } else {
            ScanPlaceholder()
        }
    }
}

@Composable
private fun ScanPlaceholder() {
    val transition = rememberInfiniteTransition(label = "scanPlaceholder")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = LedPeriod,
        animationSpec = infiniteRepeatable(
            tween((LedPeriod * 1000).toInt(), easing = LinearEasing)
        ),
        label = "scanPlaceholderTime"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawDots()
            drawCorners()
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(width = 96.dp, height = 104.dp)) {
                drawGhostRack(time)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "AÚN NO HAY FOTO",
                color = TitleColor,
                fontSize = 12.sp,
                letterSpacing = 2.sp,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Toca ESCANEAR para tomarla",
                color = RackifyLightGray,
                fontSize = 11.sp,
                fontFamily = JetBrainsMono,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun DrawScope.drawDots() {
    val step = 18.dp.toPx()
    val radius = 1.3.dp.toPx()
    var y = step / 2f
    while (y < size.height) {
        var x = step / 2f
        while (x < size.width) {
            drawCircle(DotColor, radius, Offset(x, y))
            x += step
        }
        y += step
    }
}

private fun DrawScope.drawCorners() {
    val margin = 10.dp.toPx()
    val length = 26.dp.toPx()
    val radius = 11.dp.toPx()
    val stroke = 4.dp.toPx()
    drawCorner(margin, margin, 1f, 1f, length, radius, stroke)
    drawCorner(size.width - margin, margin, -1f, 1f, length, radius, stroke)
    drawCorner(margin, size.height - margin, 1f, -1f, length, radius, stroke)
    drawCorner(size.width - margin, size.height - margin, -1f, -1f, length, radius, stroke)
}

private fun DrawScope.drawCorner(
    cx: Float,
    cy: Float,
    sx: Float,
    sy: Float,
    length: Float,
    radius: Float,
    stroke: Float
) {
    val start = when {
        sx > 0 && sy > 0 -> 180f
        sx < 0 && sy > 0 -> 270f
        sx > 0 && sy < 0 -> 90f
        else -> 0f
    }
    drawArc(
        color = RackifyOrange,
        startAngle = start,
        sweepAngle = 90f,
        useCenter = false,
        topLeft = Offset(
            if (sx > 0) cx else cx - 2 * radius,
            if (sy > 0) cy else cy - 2 * radius
        ),
        size = Size(2 * radius, 2 * radius),
        style = Stroke(width = stroke, cap = StrokeCap.Round)
    )
    drawLine(
        RackifyOrange,
        Offset(cx, cy + sy * radius),
        Offset(cx, cy + sy * length),
        stroke,
        StrokeCap.Round
    )
    drawLine(
        RackifyOrange,
        Offset(cx + sx * radius, cy),
        Offset(cx + sx * length, cy),
        stroke,
        StrokeCap.Round
    )
}

private fun ledLevel(t: Float, delay: Float): Float {
    var phase = ((t - delay) % LedPeriod) / LedPeriod
    if (phase < 0f) phase += 1f
    return when {
        phase < 0.35f -> lerp(LedDim, 1f, LedEase.transform(phase / 0.35f))
        phase < 0.55f -> 1f
        else -> lerp(1f, LedDim, LedEase.transform((phase - 0.55f) / 0.45f))
    }
}

private fun DrawScope.drawGhostRack(t: Float) {
    val strokeWidth = 2.dp.toPx()
    val dashed = Stroke(
        width = strokeWidth,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
    )
    val unitHeight = size.height * 0.28f
    val gap = (size.height - 3 * unitHeight) / 2f
    for (i in 0..2) {
        val top = i * (unitHeight + gap)
        drawRoundRect(
            color = GhostLine,
            topLeft = Offset(strokeWidth / 2f, top + strokeWidth / 2f),
            size = Size(size.width - strokeWidth, unitHeight - strokeWidth),
            cornerRadius = CornerRadius(7.dp.toPx()),
            style = dashed
        )
        drawRoundRect(
            color = GhostBar,
            topLeft = Offset(size.width * 0.17f, top + unitHeight * 0.44f),
            size = Size(size.width * 0.38f, 4.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        val center = Offset(size.width * 0.8f, top + unitHeight / 2f)
        val level = ledLevel(t, 0.35f * i)
        val glow = ((level - LedDim) / (1f - LedDim)).coerceIn(0f, 1f)
        if (glow > 0f) {
            val r = 12.dp.toPx() * (0.6f + 0.6f * glow)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        RackifyOrange.copy(alpha = 0.55f * glow),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r
                ),
                radius = r,
                center = center
            )
        }
        drawCircle(RackifyOrange, 4.dp.toPx(), center, alpha = level)
    }
}

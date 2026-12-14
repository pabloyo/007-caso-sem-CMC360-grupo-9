package com.example.rackify.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.rackify.ui.theme.JetBrainsMono
import com.example.rackify.ui.theme.RackifyBlack
import com.example.rackify.ui.theme.RackifyDarkGray
import com.example.rackify.ui.theme.RackifyGreen
import com.example.rackify.ui.theme.RackifyOrange

private val InitialColor = Color(0xFFD6D6D6)
private val TrackColor = Color(0xFF3A3A3A)

@Composable
fun RackifyProfileAvatar(initial: String, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "profileAvatar")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "profileAvatarRotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "profileAvatarPulse"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val ringRadius = s * 0.465f
            val ringStroke = s * 0.03f
            val ringTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)
            val ringSize = Size(ringRadius * 2f, ringRadius * 2f)

            drawCircle(RackifyDarkGray, s * 0.376f, center)
            drawCircle(TrackColor, ringRadius, center, style = Stroke(width = s * 0.012f))
            drawArc(
                color = RackifyOrange,
                startAngle = rotation,
                sweepAngle = 65f,
                useCenter = false,
                topLeft = ringTopLeft,
                size = ringSize,
                style = Stroke(width = ringStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = RackifyOrange,
                startAngle = rotation + 116f,
                sweepAngle = 29f,
                useCenter = false,
                topLeft = ringTopLeft,
                size = ringSize,
                style = Stroke(width = ringStroke, cap = StrokeCap.Round)
            )

            val dot = Offset(s * 0.859f, s * 0.847f)
            drawCircle(
                color = RackifyGreen.copy(alpha = 0.55f * (1f - pulse)),
                radius = s * 0.059f + s * 0.053f * pulse,
                center = dot
            )
            drawCircle(RackifyBlack, s * 0.059f, dot)
            drawCircle(RackifyGreen, s * 0.035f, dot)
        }
        Text(
            text = initial,
            color = InitialColor,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 60.sp
        )
    }
}

package com.ajithvgiri.bell.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect

@Composable
fun BellApp(ringEvents: Flow<Unit>, onRing: () -> Unit) {
    var ringCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(ringEvents) {
        ringEvents.collect { ringCount++ }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                BellVisual(ringCount)
                Text(
                    text = "Hand Bell",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(top = 24.dp),
                )
                Text(
                    text = "Shake or tap to ring",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
                )
                Button(onClick = onRing) {
                    Text("Ring bell", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
expect fun BellVisual(ringCount: Int)

@Composable
internal fun CanvasBellVisual(ringCount: Int) {
    val motion = remember { Animatable(0f) }

    LaunchedEffect(ringCount) {
        if (ringCount == 0) return@LaunchedEffect
        motion.snapTo(0f)
        motion.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 900
                0f at 0
                -1f at 70
                0.78f at 190
                -0.58f at 330
                0.38f at 480
                -0.18f at 640
                0f at 900
            },
        )
    }

    Box(
        modifier = Modifier
            .size(220.dp)
            .graphicsLayer {
                val intensity = kotlin.math.abs(motion.value)
                cameraDistance = 2_400f
                rotationZ = motion.value * 12f
                rotationY = motion.value * 18f
                rotationX = intensity * 3f
                translationX = motion.value * 7f
                translationY = motion.value * 2f - intensity * 3f
                scaleX = 1f + intensity * .03f
                scaleY = 1f - intensity * .025f
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(190.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val intensity = kotlin.math.abs(motion.value)
            val clapperX = center.x - motion.value * size.width * .11f

            // Glow and a soft cast shadow make the bell read as a physical object.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x35FFD54F), Color.Transparent),
                    center = Offset(center.x, size.height * .45f),
                    radius = size.width * (.56f + intensity * .06f),
                ),
                radius = size.width * .56f,
                center = Offset(center.x, size.height * .45f),
            )
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55000000), Color.Transparent),
                    center = Offset(center.x, size.height * .87f),
                    radius = size.width * .4f,
                ),
                topLeft = Offset(size.width * .12f, size.height * .78f),
                size = Size(size.width * .76f, size.height * .18f),
            )

            // Raised handbell handle. The highlight shifts with the press so
            // it feels attached to the bell rather than floating above it.
            val handleShift = motion.value * 3f
            drawLine(
                color = Color(0xFF6B3F00),
                start = Offset(size.width * .39f, size.height * .28f + handleShift),
                end = Offset(size.width * .39f, size.height * .12f + handleShift),
                strokeWidth = 18f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFFFFD54F),
                start = Offset(size.width * .39f, size.height * .27f + handleShift),
                end = Offset(size.width * .39f, size.height * .12f + handleShift),
                strokeWidth = 11f,
                cap = StrokeCap.Round,
            )
            drawArc(
                color = Color(0xFF8D5A00),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width * .31f, size.height * .02f + handleShift),
                size = Size(size.width * .38f, size.height * .22f),
                style = Stroke(width = 18f, cap = StrokeCap.Round),
            )
            drawArc(
                color = Color(0xFFFFE082),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width * .31f, size.height * .02f + handleShift),
                size = Size(size.width * .38f, size.height * .22f),
                style = Stroke(width = 10f, cap = StrokeCap.Round),
            )

            val body = Path().apply {
                moveTo(size.width * .18f, size.height * .72f)
                quadraticTo(
                    size.width * .25f,
                    size.height * .48f,
                    size.width * .38f,
                    size.height * .3f,
                )
                quadraticTo(
                    center.x,
                    size.height * .21f,
                    size.width * .62f,
                    size.height * .3f,
                )
                quadraticTo(
                    size.width * .75f,
                    size.height * .48f,
                    size.width * .82f,
                    size.height * .72f,
                )
                quadraticTo(
                    center.x,
                    size.height * .85f,
                    size.width * .18f,
                    size.height * .72f,
                )
                close()
            }

            drawPath(
                path = body,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF8D5A00),
                        Color(0xFFFFD54F),
                        Color(0xFFFFB300),
                        Color(0xFF7A4A00),
                    ),
                    start = Offset(size.width * .12f, 0f),
                    end = Offset(size.width * .88f, 0f),
                ),
            )
            drawPath(
                path = body,
                color = Color(0xAA5D3900),
                style = Stroke(width = 3f),
            )

            // Curved highlight and top reflection sell the 3D metal surface.
            drawArc(
                color = Color(0x99FFF8C4),
                startAngle = 205f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(size.width * .25f, size.height * .2f),
                size = Size(size.width * .28f, size.height * .5f),
                style = Stroke(width = 5f, cap = StrokeCap.Round),
            )
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFE082), Color(0xFF8D5A00)),
                    start = Offset(0f, size.height * .7f),
                    end = Offset(0f, size.height * .82f),
                ),
                topLeft = Offset(size.width * .12f, size.height * .64f),
                size = Size(size.width * .76f, size.height * .2f),
            )
            drawOval(
                color = Color(0xFF4D2B00),
                topLeft = Offset(size.width * .2f, size.height * .675f),
                size = Size(size.width * .6f, size.height * .1f),
            )
            drawArc(
                color = Color(0xFFFFE082),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width * .14f, size.height * .62f),
                size = Size(size.width * .72f, size.height * .2f),
                style = Stroke(width = 7f, cap = StrokeCap.Round),
            )

            // Crown, chain, and clapper follow the body's motion with extra sway.
            drawCircle(Color(0xFFFFD54F), 10f, Offset(center.x, size.height * .13f))
            drawCircle(Color(0xFF7A4A00), 6f, Offset(center.x, size.height * .13f))
            drawLine(
                color = Color(0xFFB77900),
                start = Offset(center.x, size.height * .16f),
                end = Offset(center.x, size.height * .27f),
                strokeWidth = 5f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFF6B3F00),
                start = Offset(center.x, size.height * .66f),
                end = Offset(clapperX, size.height * .86f),
                strokeWidth = 4f,
                cap = StrokeCap.Round,
            )
            drawCircle(Color(0xFF6B3F00), 14f, Offset(clapperX, size.height * .88f))
            drawCircle(Color(0xFFFFD54F), 9f, Offset(clapperX - 2f, size.height * .865f))
        }
    }
}

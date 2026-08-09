package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun RadialGauge(
    score: Int,
    maxScore: Int = 100,
    modifier: Modifier = Modifier
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(score) {
        animatedProgress.animateTo(
            targetValue = score.toFloat() / maxScore.toFloat(),
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val radius = diameter / 2f
            val topLeftOffset = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)

            // Background Circle Track
            drawArc(
                color = SurfaceContainerHigh,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeftOffset,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Glowing Foreground Arc
            val sweepAngle = 270f * animatedProgress.value
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(AccentNeonBlue, LuminousPrimary, PrimaryContainer)
                ),
                startAngle = 135f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeftOffset,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = OnSurface
            )
            Text(
                text = "/$maxScore",
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariant
            )
        }
    }
}

@Composable
fun SparklineChart(
    points: List<Float> = listOf(35f, 25f, 30f, 15f, 20f, 5f, 10f),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        if (points.size < 2) return@Canvas

        val width = size.width
        val height = size.height
        val minVal = points.minOrNull() ?: 0f
        val maxVal = points.maxOrNull() ?: 100f
        val range = (maxVal - minVal).takeIf { it > 0 } ?: 1f

        val stepX = width / (points.size - 1)

        val scaledPoints: List<Offset> = points.mapIndexed { index: Int, valY: Float ->
            val x = index * stepX
            val y = height - ((valY - minVal) / range * (height * 0.7f) + height * 0.15f)
            Offset(x, y)
        }

        val path = Path()
        path.moveTo(scaledPoints.first().x, scaledPoints.first().y)

        for (i in 0 until scaledPoints.size - 1) {
            val p1 = scaledPoints[i]
            val p2 = scaledPoints[i + 1]
            val controlPoint1 = Offset(p1.x + stepX / 2f, p1.y)
            val controlPoint2 = Offset(p1.x + stepX / 2f, p2.y)
            path.cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p2.x, p2.y)
        }

        // Draw glowing line
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(PrimaryContainer, AccentNeonBlue, LuminousPrimary)
            ),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw glowing data point dots
        scaledPoints.forEachIndexed { idx: Int, point: Offset ->
            if (idx == 3 || idx == 5) {
                drawCircle(
                    color = LuminousPrimary,
                    radius = 5.dp.toPx(),
                    center = point
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.dp.toPx(),
                    center = point
                )
            }
        }
    }
}

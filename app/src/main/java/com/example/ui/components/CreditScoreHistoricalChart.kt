package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class MonthlyCreditScoreData(
    val month: String,
    val fullMonth: String,
    val score: Int,
    val delta: Int,
    val keyFactor: String
)

@Composable
fun CreditScoreHistoricalChart(
    modifier: Modifier = Modifier,
    initialSelectedMonthIndex: Int = 5 // Defaults to August (latest)
) {
    val historyData = remember {
        listOf(
            MonthlyCreditScoreData("Mar", "March 2026", 725, 0, "Initial telemetry baseline established"),
            MonthlyCreditScoreData("Apr", "April 2026", 738, 13, "On-time mortgage & auto loan payments"),
            MonthlyCreditScoreData("May", "May 2026", 745, 7, "Credit card utilization reduced to 18%"),
            MonthlyCreditScoreData("Jun", "June 2026", 752, 7, "Crossed 750 Prime Tier threshold"),
            MonthlyCreditScoreData("Jul", "July 2026", 766, 14, "Zero late payments across 12 accounts"),
            MonthlyCreditScoreData("Aug", "August 2026", 780, 14, "Credit utilization dropped to 14%")
        )
    }

    var selectedIndex by remember { mutableStateOf(initialSelectedMonthIndex) }
    val selectedData = historyData.getOrNull(selectedIndex) ?: historyData.last()

    // Line drawing animation state
    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(20.dp))
            .testTag("credit_score_historical_chart_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header: Title & 6-Month Net Delta Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        AccentNeonBlue.copy(alpha = 0.4f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = "Historical Line Chart",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "CREDIT TRAJECTORY",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "6-Month Score History",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = AccentGreenMatch.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AccentGreenMatch.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = AccentGreenMatch,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+55 PTS (6M)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = AccentGreenMatch
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tooltip Highlight Box for Selected Month
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("selected_month_tooltip"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = selectedData.fullMonth.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${selectedData.score}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (selectedData.delta > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "(+${selectedData.delta} pts)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AccentGreenMatch
                                )
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "DRIVER & EVENT",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = selectedData.keyFactor,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.widthIn(max = 180.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Line Chart Canvas Area
            val gridLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            val lineColor = MaterialTheme.colorScheme.primary
            val pointFillColor = AccentNeonBlue
            val targetLineColor = AccentGreenMatch

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .testTag("credit_score_line_chart")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(historyData) {
                            detectTapGestures { offset ->
                                val width = size.width
                                val stepX = width / (historyData.size - 1)
                                val tappedIndex = (offset.x / stepX).coerceIn(0f, (historyData.size - 1).toFloat()).toInt()
                                selectedIndex = tappedIndex
                            }
                        }
                ) {
                    val chartWidth = size.width
                    val chartHeight = size.height - 30.dp.toPx() // Reserve space for bottom X labels
                    val paddingBottom = 25.dp.toPx()

                    val minScore = 700f
                    val maxScore = 800f
                    val range = maxScore - minScore

                    fun getX(index: Int): Float = (chartWidth / (historyData.size - 1)) * index
                    fun getY(score: Int): Float {
                        val normalized = (score - minScore) / range
                        return chartHeight - (normalized * (chartHeight - paddingBottom))
                    }

                    // Draw Horizontal Grid Lines & Y-Axis Labels
                    val yTicks = listOf(700, 725, 750, 775, 800)
                    yTicks.forEach { tick ->
                        val y = getY(tick)
                        drawLine(
                            color = gridLineColor,
                            start = Offset(0f, y),
                            end = Offset(chartWidth, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Benchmark Target Line at 750 ("Prime Tier")
                    val targetY = getY(750)
                    drawLine(
                        color = targetLineColor.copy(alpha = 0.6f),
                        start = Offset(0f, targetY),
                        end = Offset(chartWidth, targetY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    // Compute smooth path points
                    val points = historyData.mapIndexed { index, data ->
                        Offset(getX(index), getY(data.score))
                    }

                    if (points.isNotEmpty()) {
                        val progress = animationProgress.value

                        // Fill Area under Line
                        val fillPath = Path().apply {
                            moveTo(points[0].x, chartHeight)
                            lineTo(points[0].x, points[0].y)

                            for (i in 0 until points.size - 1) {
                                val current = points[i]
                                val next = points[i + 1]
                                val currentXWithProgress = current.x + (next.x - current.x) * progress
                                if (currentXWithProgress <= current.x) break

                                val endX = minOf(next.x, current.x + (next.x - current.x) * progress)
                                val endY = current.y + (next.y - current.y) * progress

                                val controlX1 = current.x + (endX - current.x) / 2f
                                val controlY1 = current.y
                                val controlX2 = current.x + (endX - current.x) / 2f
                                val controlY2 = endY

                                cubicTo(controlX1, controlY1, controlX2, controlY2, endX, endY)
                            }

                            val lastX = points[0].x + (points.last().x - points[0].x) * progress
                            lineTo(lastX, chartHeight)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    lineColor.copy(alpha = 0.35f),
                                    lineColor.copy(alpha = 0.02f)
                                ),
                                startY = 0f,
                                endY = chartHeight
                            )
                        )

                        // Line Stroke
                        val linePath = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 0 until points.size - 1) {
                                val current = points[i]
                                val next = points[i + 1]
                                val controlX1 = current.x + (next.x - current.x) / 2f
                                val controlY1 = current.y
                                val controlX2 = current.x + (next.x - current.x) / 2f
                                val controlY2 = next.y

                                cubicTo(controlX1, controlY1, controlX2, controlY2, next.x, next.y)
                            }
                        }

                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw Data Point Nodes
                        points.forEachIndexed { index, point ->
                            val isSelected = index == selectedIndex

                            // Outer Selection Ring
                            if (isSelected) {
                                drawCircle(
                                    color = pointFillColor.copy(alpha = 0.3f),
                                    radius = 12.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = pointFillColor,
                                    radius = 7.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 3.5.dp.toPx(),
                                    center = point
                                )
                            } else {
                                drawCircle(
                                    color = lineColor,
                                    radius = 5.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 2.5.dp.toPx(),
                                    center = point
                                )
                            }
                        }
                    }
                }
            }

            // Month Labels Row below Canvas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                historyData.forEachIndexed { index, item ->
                    val isSelected = index == selectedIndex
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        modifier = Modifier
                            .clickable { selectedIndex = index }
                            .testTag("chart_month_point_$index")
                    ) {
                        Text(
                            text = item.month,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Historical Stats Summary Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricSummaryBox(title = "6M Start", value = "725")
                VerticalDivider(modifier = Modifier.height(24.dp), color = OutlineVariant)
                MetricSummaryBox(title = "6M Peak", value = "780")
                VerticalDivider(modifier = Modifier.height(24.dp), color = OutlineVariant)
                MetricSummaryBox(title = "Avg Monthly Gain", value = "+9.2 pts")
            }
        }
    }
}

@Composable
private fun MetricSummaryBox(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.8.sp),
            color = MaterialTheme.colorScheme.outline
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

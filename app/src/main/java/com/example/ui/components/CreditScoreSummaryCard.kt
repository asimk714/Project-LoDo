package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.launch

data class CreditFactor(
    val name: String,
    val value: String,
    val impact: String, // "High Impact", "Medium Impact", "Low Impact"
    val rating: String, // "Exceptional", "Good", "Fair"
    val percentage: Float, // 0.0 to 1.0 for progress
    val color: Color
)

@Composable
fun CreditScoreSummaryCard(
    currentScore: Int = 780,
    maxScore: Int = 850,
    scoreCategory: String = "Exceptional",
    scoreDelta: Int = 14,
    lastUpdated: String = "Aug 9, 2026",
    modifier: Modifier = Modifier,
    onRefreshClick: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val factors = remember {
        listOf(
            CreditFactor("Payment History", "99% On-Time", "High Impact", "Exceptional", 0.99f, AccentGreenMatch),
            CreditFactor("Credit Utilization", "14% Used", "High Impact", "Exceptional", 0.86f, AccentGreenMatch),
            CreditFactor("Credit History Age", "6 yrs 4 mos", "Medium Impact", "Good", 0.72f, LuminousPrimary),
            CreditFactor("Total Accounts", "12 Active", "Low Impact", "Good", 0.75f, LuminousPrimary),
            CreditFactor("Hard Inquiries", "1 in 12 mos", "Low Impact", "Exceptional", 0.90f, AccentGreenMatch)
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(20.dp))
            .testTag("credit_score_summary_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Credit Score Icon",
                            tint = LuminousPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CREDIT STANDING",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
                            color = LuminousSecondary
                        )
                        Text(
                            text = "Credit Score Summary",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = OnSurface
                        )
                    }
                }

                IconButton(
                    onClick = {
                        isRefreshing = true
                        onRefreshClick()
                        scope.launch {
                            kotlinx.coroutines.delay(1000)
                            isRefreshing = false
                        }
                    },
                    modifier = Modifier.testTag("refresh_credit_score_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Score",
                        tint = if (isRefreshing) AccentNeonBlue else OnSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Visualizer Row with Circular Progress Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Circular Progress Indicator Gauge
                CircularCreditScoreIndicator(
                    score = currentScore,
                    maxScore = maxScore,
                    modifier = Modifier.testTag("circular_progress_indicator")
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Score Details & Badge
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    // Rating Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AccentGreenMatch.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AccentGreenMatch.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("credit_standing_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(AccentGreenMatch)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = scoreCategory.uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = AccentGreenMatch
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Trend Indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropUp,
                            contentDescription = "Increased",
                            tint = AccentGreenMatch,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "+$scoreDelta pts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AccentGreenMatch
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "vs last month",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Updated $lastUpdated",
                        style = MaterialTheme.typography.labelSmall,
                        color = Outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Divider(color = OutlineVariant.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(12.dp))

            // Factors Breakdown Toggle Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = !expanded }
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = LuminousPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Key Score Drivers (${factors.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = OnSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (expanded) "Hide Details" else "View Details",
                        style = MaterialTheme.typography.labelMedium,
                        color = LuminousPrimary
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = LuminousPrimary
                    )
                }
            }

            // Expanded Breakdown Section
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    factors.forEach { factor ->
                        CreditFactorRow(factor = factor)
                    }
                }
            }
        }
    }
}

@Composable
fun CircularCreditScoreIndicator(
    score: Int,
    maxScore: Int = 850,
    modifier: Modifier = Modifier
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(score) {
        val target = (score.toFloat() - 300f) / (maxScore - 300).toFloat() // Scale score 300..850
        animatedProgress.animateTo(
            targetValue = target.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier.size(150.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeftOffset = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)

            // Background circular arc track (300 degrees)
            drawArc(
                color = SurfaceContainerHigh,
                startAngle = 120f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = topLeftOffset,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Glowing Foreground Arc
            val sweepAngle = 300f * animatedProgress.value
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to PrimaryContainer,
                    0.5f to AccentNeonBlue,
                    1.0f to AccentGreenMatch
                ),
                startAngle = 120f,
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
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = OnSurface,
                modifier = Modifier.testTag("credit_score_text")
            )
            Text(
                text = "OUT OF $maxScore",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = OnSurfaceVariant
            )
        }
    }
}

@Composable
fun CreditFactorRow(factor: CreditFactor) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceContainerLow)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = factor.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = OnSurface
            )
            Text(
                text = factor.value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = factor.color
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Linear Progress Bar for Factor Score
        LinearProgressIndicator(
            progress = { factor.percentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = factor.color,
            trackColor = SurfaceContainerHigh
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = factor.impact,
                style = MaterialTheme.typography.labelSmall,
                color = Outline
            )
            Text(
                text = factor.rating,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = factor.color
            )
        }
    }
}

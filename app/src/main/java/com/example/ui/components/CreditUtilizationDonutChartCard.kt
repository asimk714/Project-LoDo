package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.atan2

data class CreditSpendingCategory(
    val id: String,
    val name: String,
    val amountFormatted: String,
    val percentage: Float, // 0.0f to 100.0f
    val color: Color,
    val description: String
)

val DEFAULT_SPENDING_CATEGORIES = listOf(
    CreditSpendingCategory(
        id = "WC",
        name = "Working Capital",
        amountFormatted = "₹18,50,000",
        percentage = 37.0f,
        color = AccentNeonBlue,
        description = "Short-term operational cash flow & vendor invoice payments"
    ),
    CreditSpendingCategory(
        id = "FACT",
        name = "Invoice Factoring",
        amountFormatted = "₹12,50,000",
        percentage = 25.0f,
        color = LuminousPrimary,
        description = "Receivables discounting against verified B2B buyer invoices"
    ),
    CreditSpendingCategory(
        id = "CAPEX",
        name = "Equipment & Machinery",
        amountFormatted = "₹9,00,000",
        percentage = 18.0f,
        color = LuminousTertiary,
        description = "Solar panel & automated manufacturing machinery expansion"
    ),
    CreditSpendingCategory(
        id = "FEES",
        name = "Processing & Taxes",
        amountFormatted = "₹2,50,000",
        percentage = 5.0f,
        color = AccentOrangeWarning,
        description = "GST portal filing, stamp duty & e-KYC bureau verification"
    ),
    CreditSpendingCategory(
        id = "AVAIL",
        name = "Available Credit",
        amountFormatted = "₹7,50,000",
        percentage = 15.0f,
        color = AccentGreenMatch,
        description = "Unutilized credit limit available for immediate drawdown"
    )
)

/**
 * Donut chart component visualizing credit utilization & spending categories in real-time.
 * Uses Jetpack Compose Canvas for vector arc rendering, theme color scheme support, and category drill-downs.
 */
@Composable
fun CreditUtilizationDonutChartCard(
    categories: List<CreditSpendingCategory> = DEFAULT_SPENDING_CATEGORIES,
    totalLimitFormatted: String = "₹50,00,000",
    totalUtilizedFormatted: String = "₹42,50,000",
    utilizationPercentage: Float = 85.0f,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<CreditSpendingCategory?>(null) }
    
    // Animation progress for donut arc drawing
    val animationProgress = remember { Animatable(0f) }
    
    LaunchedEffect(categories) {
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp))
            .testTag("credit_utilization_donut_chart_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Credit Line Breakdown",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Real-Time Spending Categories",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$utilizationPercentage% Utilized",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Donut Chart Canvas & Center Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .testTag("donut_chart_canvas_container"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(160.dp)
                            .pointerInput(categories) {
                                detectTapGestures { offset ->
                                    val centerX = size.width / 2f
                                    val centerY = size.height / 2f
                                    val dx = offset.x - centerX
                                    val dy = offset.y - centerY
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    if (angle < 0) angle += 360f

                                    // Map angle (-90 offset start) to category slice
                                    var currentAngle = 270f // start at top (-90 deg = 270 deg)
                                    val total = categories.sumOf { it.percentage.toDouble() }.toFloat()

                                    for (cat in categories) {
                                        val sweepAngle = (cat.percentage / total) * 360f
                                        val start = currentAngle % 360f
                                        val end = (currentAngle + sweepAngle) % 360f

                                        val isInRange = if (start < end) {
                                            angle >= start && angle <= end
                                        } else {
                                            angle >= start || angle <= end
                                        }

                                        if (isInRange) {
                                            selectedCategory = if (selectedCategory == cat) null else cat
                                            break
                                        }
                                        currentAngle += sweepAngle
                                    }
                                }
                            }
                    ) {
                        val strokeWidth = 26.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                        val arcSize = Size(diameter, diameter)

                        var startAngle = -90f
                        val totalPercentage = categories.sumOf { it.percentage.toDouble() }.toFloat()

                        categories.forEach { cat ->
                            val sweepAngle = ((cat.percentage / totalPercentage) * 360f) * animationProgress.value
                            val isSelected = selectedCategory == cat
                            
                            drawArc(
                                color = if (selectedCategory == null || isSelected) cat.color else cat.color.copy(alpha = 0.35f),
                                startAngle = startAngle,
                                sweepAngle = sweepAngle - 2f, // 2deg gap between slices
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (isSelected) strokeWidth + 6.dp.toPx() else strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            )
                            startAngle += sweepAngle
                        }
                    }

                    // Donut Inner Hole Text Display
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (selectedCategory != null) {
                            Text(
                                text = selectedCategory!!.name,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = selectedCategory!!.color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = selectedCategory!!.amountFormatted,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${selectedCategory!!.percentage}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Total Limit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = totalLimitFormatted,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Used $totalUtilizedFormatted",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                // Quick Legend List beside Donut
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 12.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedCategory = if (isSelected) null else cat }
                                .background(
                                    if (isSelected) cat.color.copy(alpha = 0.15f) else Color.Transparent
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(cat.color)
                            )
                            Column {
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${cat.amountFormatted} (${cat.percentage.toInt()}%)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = OutlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Active category description box or tip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = selectedCategory?.color ?: MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = selectedCategory?.description
                            ?: "Tap any segment or category above to view detailed loan allocation and interest breakdown.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

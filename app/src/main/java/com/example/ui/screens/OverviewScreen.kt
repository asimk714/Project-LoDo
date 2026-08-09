package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.components.CreditScoreHistoricalChart
import com.example.ui.components.CreditScoreSummaryCard
import com.example.ui.components.RadialGauge
import com.example.ui.components.SparklineChart
import com.example.ui.theme.*

@Composable
fun OverviewScreen(
    userProfile: UserProfile?,
    timeRangeFilter: String,
    onTimeRangeChange: (String) -> Unit
) {
    val score = userProfile?.eligibilityScore ?: 92

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("overview_screen"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.headlineLarge,
                    color = LuminousPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Real-time financial telemetry and eligibility metrics.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceVariant
                )
            }
        }

        // Credit Score Summary Card with Circular Progress Indicator
        item {
            CreditScoreSummaryCard(
                currentScore = 780,
                maxScore = 850,
                scoreCategory = userProfile?.scoreStatus ?: "Exceptional",
                scoreDelta = 14
            )
        }

        // 6-Month Historical Credit Score Trajectory Line Chart
        item {
            CreditScoreHistoricalChart()
        }

        // Hero Score Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp))
                    .testTag("eligibility_score_card"),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "OVERALL ELIGIBILITY SCORE",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                        color = LuminousSecondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = userProfile?.scoreStatus ?: "Exceptional",
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp),
                        color = LuminousPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Radial Gauge Canvas
                    RadialGauge(score = score)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Your composite profile indicates high readiness for premium credit facilities. Maintained across 3 rolling quarters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { /* View score details */ },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryContainer,
                            contentColor = OnPrimaryContainer
                        )
                    ) {
                        Text(
                            text = "VIEW DETAILS",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Facility Status Section
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "FACILITY STATUS",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                    color = LuminousSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FacilityItemRow(
                    title = "Personal",
                    subtitle = "Up to ${userProfile?.personalFacilityLimit ?: "$50k"}",
                    status = userProfile?.personalFacilityStatus ?: "APPROVED",
                    icon = Icons.Default.Person
                )

                Spacer(modifier = Modifier.height(8.dp))

                FacilityItemRow(
                    title = "Business",
                    subtitle = "Up to ${userProfile?.businessFacilityLimit ?: "$250k"}",
                    status = userProfile?.businessFacilityStatus ?: "PENDING",
                    icon = Icons.Default.Domain
                )

                Spacer(modifier = Modifier.height(8.dp))

                FacilityItemRow(
                    title = "SME Line",
                    subtitle = "Evaluation",
                    status = userProfile?.smeLineStatus ?: "LOCKED",
                    icon = Icons.Default.Storefront
                )
            }
        }

        // Auction Performance - Bid Velocity Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "AUCTION PERFORMANCE",
                                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                                color = LuminousSecondary
                            )
                            Text(
                                text = "Bid Velocity",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Filter Toggles
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterChipBtn("1D", timeRangeFilter == "1D") { onTimeRangeChange("1D") }
                            FilterChipBtn("1W", timeRangeFilter == "1W") { onTimeRangeChange("1W") }
                            FilterChipBtn("1M", timeRangeFilter == "1M") { onTimeRangeChange("1M") }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sparkline Chart
                    SparklineChart(
                        points = when (timeRangeFilter) {
                            "1D" -> listOf(10f, 20f, 15f, 40f, 30f, 50f)
                            "1M" -> listOf(50f, 40f, 60f, 30f, 70f, 85f)
                            else -> listOf(35f, 25f, 30f, 15f, 20f, 5f, 10f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )
                }
            }
        }

        // Recent Yield Card & Live Insights
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Yield Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "RECENT YIELD",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
                            color = LuminousSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$4,290.50",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Monospace),
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = LuminousPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "+12.4% this week",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LuminousPrimary
                            )
                        }
                    }
                }
            }
        }

        // Live Insights Feed
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE INSIGHTS",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                            color = LuminousSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LuminousPrimary)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    InsightRow("SME tranche availability increased", "Just now", LuminousPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    InsightRow("Rate threshold adjusted", "2m ago", LuminousTertiary)
                    Spacer(modifier = Modifier.height(8.dp))
                    InsightRow("New block auction scheduled", "15m ago", LuminousSecondary)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
private fun FacilityItemRow(
    title: String,
    subtitle: String,
    status: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PrimaryContainer.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = LuminousPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(4.dp),
                color = when (status) {
                    "APPROVED" -> LuminousPrimary.copy(alpha = 0.2f)
                    "PENDING" -> SurfaceContainerHighest
                    else -> SurfaceContainerHighest
                }
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelMedium,
                    color = when (status) {
                        "APPROVED" -> LuminousPrimary
                        "PENDING" -> OnSurfaceVariant
                        else -> Outline
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterChipBtn(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isSelected) LuminousPrimary else SurfaceContainerHighest,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) OnPrimary else OnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun InsightRow(
    title: String,
    time: String,
    dotColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
        }

        Text(
            text = time,
            style = MaterialTheme.typography.labelMedium,
            color = OnSurface
        )
    }
}

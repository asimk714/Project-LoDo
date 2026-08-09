package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityItem
import com.example.data.CreditIntent
import com.example.data.UserProfile
import com.example.ui.ScreenTab
import com.example.ui.components.CreditScoreSummaryCard
import com.example.ui.components.CreditUtilizationDonutChartCard
import com.example.ui.components.FinancialTransactionsCard
import com.example.ui.theme.*

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.*
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * SwipeRefreshLayout wrapper for DashboardScreen enabling pull-to-refresh functionality
 * to sync real-time credit line telemetry & transaction history.
 */
@Composable
fun DashboardScreen(
    intents: List<CreditIntent>,
    activities: List<ActivityItem>,
    userProfile: UserProfile? = null,
    onShowNotification: (String) -> Unit = {},
    onSelectIntent: (String) -> Unit,
    onNavigateTo: (ScreenTab) -> Unit
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var lastRefreshedTime by remember { mutableStateOf("Just now") }
    var showRefreshSuccessBanner by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun triggerRefresh() {
        if (!isRefreshing) {
            coroutineScope.launch {
                isRefreshing = true
                showRefreshSuccessBanner = false
                delay(1200) // Simulate fetching latest credit lines & transactions from server
                isRefreshing = false
                lastRefreshedTime = "Just now"
                showRefreshSuccessBanner = true
                delay(3000)
                showRefreshSuccessBanner = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount > 45f && !isRefreshing) {
                        triggerRefresh()
                    }
                }
            }
            .testTag("dashboard_swipe_refresh_wrapper")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pull-To-Refresh Active Indicator Banner
            item {
                AnimatedVisibility(
                    visible = isRefreshing || showRefreshSuccessBanner,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("swipe_refresh_status_banner"),
                        color = if (showRefreshSuccessBanner) AccentGreenMatch.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = if (showRefreshSuccessBanner) AccentGreenMatch else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Syncing credit lines & transaction ledger...",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = AccentGreenMatch,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Telemetry & Transactions Updated ($lastRefreshedTime) ✓",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = AccentGreenMatch
                                    )
                                }
                            }

                            if (isRefreshing) {
                                Text(
                                    text = "Pull to Refresh",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Welcome Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Good morning, Alex.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = LuminousPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Here is an overview of your active financial requests.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = OnSurfaceVariant
                        )
                    }

                    // Swipe / Manual Refresh Trigger Icon
                    IconButton(
                        onClick = { triggerRefresh() },
                        modifier = Modifier.testTag("dashboard_manual_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Swipe Refresh Telemetry",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

        // Credit Score Summary Card with Circular Progress Indicator
        item {
            CreditScoreSummaryCard(
                currentScore = 780,
                maxScore = 850,
                scoreCategory = "Exceptional",
                scoreDelta = 14
            )
        }

        // Credit Utilization & Real-time Spending Category Donut Chart
        item {
            CreditUtilizationDonutChartCard(
                totalLimitFormatted = "₹50,00,000",
                totalUtilizedFormatted = "₹42,50,000",
                utilizationPercentage = 85.0f
            )
        }

        // Active Auction Card
        val activeAuction = intents.find { it.status == "Active Auction" } ?: intents.firstOrNull()
        if (activeAuction != null) {
            item {
                ActiveAuctionCard(
                    intent = activeAuction,
                    onClick = { onSelectIntent(activeAuction.id) }
                )
            }
        }

        // Draft Intent Card
        val draftIntent = intents.find { it.status == "Draft" }
        if (draftIntent != null) {
            item {
                DraftIntentCard(
                    intent = draftIntent,
                    onResumeClick = { onNavigateTo(ScreenTab.INTENT) }
                )
            }
        }

        // 6 Credit Lines & DigiLocker Onboarding Quick Access Tile
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp))
                    .clickable { onNavigateTo(ScreenTab.ONBOARDING_CREDIT_LINES) }
                    .testTag("dashboard_credit_lines_banner"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        AccentNeonBlue
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Credit Lines",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "6 Credit Lines Available",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AccentGreenMatch.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "₹100 Fee",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AccentGreenMatch,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Apply with instant DigiLocker e-KYC & ₹100 processing fee.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.ArrowForward,
                        contentDescription = "View Lines",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Scheme Eligibility Banner Tile
        item {
            SchemeEligibilityTile(
                onClick = { onNavigateTo(ScreenTab.SCHEME_FINDER) }
            )
        }

        // Last 5 Financial Transactions & Application Status Updates
        item {
            FinancialTransactionsCard(
                userProfile = userProfile,
                onShowNotification = onShowNotification
            )
        }

        // Recent Activity Feed
        item {
            RecentActivityFeed(activities = activities)
        }

        // Bottom spacing for navigation bar
        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}
}

@Composable
private fun ActiveAuctionCard(
    intent: CreditIntent,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("active_auction_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            tint = LuminousPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = intent.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = LuminousPrimary
                        )
                    }
                    Text(
                        text = intent.purpose,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = LuminousTertiary.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LuminousTertiary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Gavel,
                            contentDescription = null,
                            tint = LuminousTertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Active Auction",
                            style = MaterialTheme.typography.labelMedium,
                            color = LuminousTertiary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grid Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Requested Amount",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = "${intent.currencySymbol}5,00,000",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                        color = LuminousPrimary
                    )
                }

                Column {
                    Text(
                        text = "Best Offer APR",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = "${intent.bestOfferApr}%",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                        color = PrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = OutlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${intent.lendersCount} Lenders participating",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "View Bids",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuminousSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Outlined.ArrowForward,
                        contentDescription = "View Bids",
                        tint = LuminousSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DraftIntentCard(
    intent: CreditIntent,
    onResumeClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp))
            .testTag("draft_intent_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = Outline,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = intent.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = LuminousPrimary
                        )
                    }
                    Text(
                        text = intent.purpose,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Outline.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = Outline,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Draft",
                            style = MaterialTheme.typography.labelMedium,
                            color = Outline
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { (intent.progressPercent / 100f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = LuminousPrimary,
                trackColor = SurfaceContainerHighest
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Application ${intent.progressPercent}% complete. ${intent.description}",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Button(
                    onClick = onResumeClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryContainer,
                        contentColor = OnPrimaryContainer
                    ),
                    modifier = Modifier.testTag("resume_application_button")
                ) {
                    Text(
                        text = "Resume Application",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SchemeEligibilityTile(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("scheme_eligibility_tile"),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(PrimaryContainer, LuminousPrimary, SurfaceContainerHighest)
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = null,
                        tint = OnPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Scheme Eligibility",
                        style = MaterialTheme.typography.titleLarge,
                        color = OnPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Check if you qualify for government-backed lending schemes or subsidies.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnPrimaryContainer.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Check Now",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = OnPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentActivityFeed(activities: List<ActivityItem>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp))
            .testTag("recent_activity_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Recent Activity",
                style = MaterialTheme.typography.titleLarge,
                color = LuminousPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            activities.forEachIndexed { index, activity ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Circle Icon
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh)
                            .border(1.dp, OutlineVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val icon = when (activity.iconType) {
                            "gavel" -> Icons.Outlined.Gavel
                            "check" -> Icons.Outlined.CheckCircle
                            else -> Icons.Outlined.Description
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = LuminousPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activity.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurface,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = activity.subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = OnSurfaceVariant
                        )
                    }
                }

                if (index < activities.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

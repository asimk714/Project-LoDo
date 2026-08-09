package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.data.AuctionBid
import com.example.data.CreditIntent
import com.example.ui.ScreenTab
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AuctionsScreen(
    intent: CreditIntent?,
    bids: List<AuctionBid>,
    selectedBidIds: Set<String>,
    onToggleBidCompare: (String) -> Unit,
    onCompareClick: () -> Unit,
    onAcceptBid: (String, String) -> Unit,
    onBackToIntent: () -> Unit
) {
    // Ticking countdown timer logic
    var secondsLeft by remember { mutableStateOf(intent?.timeRemainingSeconds ?: 9808L) }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }

    val hours = secondsLeft / 3600
    val minutes = (secondsLeft % 3600) / 60
    val secs = secondsLeft % 60
    val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, secs)

    var showAllBids by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("auctions_screen"),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header / Back navigation
            item {
                Row(
                    modifier = Modifier
                        .clickable { onBackToIntent() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Back to Intent",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurfaceVariant
                    )
                }
            }

            // Title & Timer Box
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = intent?.title ?: "Personal Loan",
                                style = MaterialTheme.typography.headlineLarge,
                                color = LuminousPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = LuminousPrimary.copy(alpha = 0.15f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, LuminousPrimary.copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(LuminousPrimary)
                                        )
                                        Text(
                                            text = "Live Auction",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = LuminousPrimary
                                        )
                                    }
                                }

                                Text(
                                    text = "Intent ID: #${intent?.id ?: "PL-8492"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceVariant
                                )
                            }
                        }

                        // Countdown Timer Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = "Timer",
                                    tint = PrimaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "TIME REMAINING",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                                        color = OnSurfaceVariant
                                    )
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = LuminousPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Intent Details Bento Box Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoStatBox(
                        title = "Requested Amount",
                        value = "${intent?.currencySymbol ?: "$"}${intent?.requestedAmount?.toInt() ?: 45000}",
                        modifier = Modifier.weight(1f)
                    )
                    BentoStatBox(
                        title = "Term Length",
                        value = "${intent?.tenureMonths ?: 60} Months",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoStatBox(
                        title = "Purpose",
                        value = intent?.purpose ?: "Home Reno",
                        modifier = Modifier.weight(1f)
                    )
                    BentoStatBox(
                        title = "Credit Score Range",
                        value = intent?.creditScoreRange ?: "720 - 749",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Live Bids Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Live Bids",
                            style = MaterialTheme.typography.headlineMedium,
                            color = LuminousPrimary
                        )
                        Surface(
                            shape = CircleShape,
                            color = PrimaryContainer,
                            modifier = Modifier.padding(2.dp)
                        ) {
                            Text(
                                text = "${bids.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = OnPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FilterList,
                            contentDescription = "Filter",
                            tint = LuminousPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Filter",
                            style = MaterialTheme.typography.labelLarge,
                            color = LuminousPrimary
                        )
                    }
                }
            }

            // Bids List
            val visibleBids = if (showAllBids) bids else bids.take(3)
            items(visibleBids) { bid ->
                BidCard(
                    bid = bid,
                    isSelectedForCompare = selectedBidIds.contains(bid.id),
                    onToggleCompare = { onToggleBidCompare(bid.id) },
                    onAccept = { onAcceptBid(bid.intentId, bid.id) }
                )
            }

            if (bids.size > 3) {
                item {
                    OutlinedButton(
                        onClick = { showAllBids = !showAllBids },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurfaceVariant)
                    ) {
                        Text(
                            text = if (showAllBids) "Show Top 3 Bids" else "View ${bids.size - 3} Remaining Bids",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Sticky Bottom Compare Bar
        if (selectedBidIds.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("compare_action_bar"),
                shape = RoundedCornerShape(24.dp),
                color = PrimaryContainer,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedBidIds.size} Selected for Comparison",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = onCompareClick,
                        enabled = selectedBidIds.size >= 1,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkSurface,
                            contentColor = LuminousPrimary
                        ),
                        modifier = Modifier.testTag("compare_offers_button")
                    ) {
                        Text(
                            text = "Compare Offers",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoStatBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.SansSerif),
                color = LuminousPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BidCard(
    bid: AuctionBid,
    isSelectedForCompare: Boolean,
    onToggleCompare: () -> Unit,
    onAccept: () -> Unit
) {
    val isWinning = bid.tag == "Current Best" || bid.tag == "Best Value"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isWinning) 2.dp else 1.dp,
                color = if (isWinning) LuminousTertiary else OutlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .testTag("bid_card_${bid.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isWinning) SurfaceContainer else SurfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Logo, Name, Compare Checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHighest)
                            .border(1.dp, OutlineVariant, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bid.lenderLogoCode,
                            style = MaterialTheme.typography.titleMedium,
                            color = LuminousPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column {
                        Text(
                            text = bid.lenderName,
                            style = MaterialTheme.typography.titleLarge,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = bid.tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isWinning) LuminousTertiary else OnSurfaceVariant
                        )
                    }
                }

                // Checkbox for comparison
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onToggleCompare() }
                ) {
                    Text(
                        text = "Compare",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant
                    )
                    Checkbox(
                        checked = isSelectedForCompare,
                        onCheckedChange = { onToggleCompare() },
                        colors = CheckboxDefaults.colors(checkedColor = LuminousPrimary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = OutlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Grid Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "APR", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                    Text(
                        text = "${bid.apr}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isWinning) LuminousTertiary else OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(text = "Monthly Pmt", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                    Text(
                        text = "$${String.format("%.2f", bid.monthlyPayment)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(text = "Total Interest", style = MaterialTheme.typography.labelMedium, color = OnSurfaceVariant)
                    Text(
                        text = "$${String.format("%.2f", bid.totalInterest)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Accept Button
            Button(
                onClick = onAccept,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accept_offer_button_${bid.id}"),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (bid.isAccepted) LuminousTertiary else PrimaryContainer,
                    contentColor = OnPrimaryContainer
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (bid.isAccepted) "Offer Accepted ✓" else "Accept Offer",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (!bid.isAccepted) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

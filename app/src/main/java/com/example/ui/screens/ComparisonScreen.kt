package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.ArrowBack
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
import com.example.data.AuctionBid
import com.example.ui.theme.*

@Composable
fun ComparisonScreen(
    bidsToCompare: List<AuctionBid>,
    onAcceptBid: (String, String) -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("comparison_screen"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar Navigation
        item {
            Row(
                modifier = Modifier
                    .clickable { onBack() }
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
                    text = "Back to Bids",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceVariant
                )
            }
        }

        // Header Title
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "Lender Comparison",
                    style = MaterialTheme.typography.headlineLarge,
                    color = LuminousPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Review and select the best offer for your $500,000 commercial loan request.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceVariant
                )
            }
        }

        // List of Comparison Cards
        items(bidsToCompare) { bid ->
            LenderComparisonCard(
                bid = bid,
                onAccept = { onAcceptBid(bid.intentId, bid.id) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
private fun LenderComparisonCard(
    bid: AuctionBid,
    onAccept: () -> Unit
) {
    val isBestValue = bid.tag == "Best Value" || bid.tag == "Current Best"
    val isLowestCost = bid.tag == "Lowest Cost"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isBestValue) 2.dp else 1.dp,
                color = if (isBestValue) LuminousPrimary else OutlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .testTag("comparison_card_${bid.id}"),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
    ) {
        Column {
            // Highlight Badge Top Bar
            if (isBestValue) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = PrimaryContainer
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "BEST VALUE",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            ),
                            color = OnPrimaryContainer
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Lender Logo & Name
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHighest)
                            .border(1.dp, OutlineVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bid.lenderLogoCode,
                            style = MaterialTheme.typography.headlineMedium,
                            color = LuminousPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = bid.lenderName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceContainerHighest
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (bid.tag.contains("Pending")) Icons.Default.Pending else Icons.Default.Verified,
                                contentDescription = null,
                                tint = LuminousTertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (bid.tag.contains("Pending")) "Pending Final Review" else "Pre-Approved",
                                style = MaterialTheme.typography.labelMedium,
                                color = LuminousTertiary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = OutlineVariant, thickness = 1.dp)

                // Comparison Table Rows
                MetricRow("Annual Interest Rate (APR)", "${bid.apr}%", isHighlight = isBestValue)
                Divider(color = OutlineVariant, thickness = 1.dp)

                MetricRow("Processing Fees", bid.processingFees)
                Divider(color = OutlineVariant, thickness = 1.dp)

                MetricRow("Total Interest Payable", "$${String.format("%.2f", bid.totalInterest)}")
                Divider(color = OutlineVariant, thickness = 1.dp)

                MetricRow("Monthly EMI", "$${String.format("%.2f", bid.monthlyPayment)}")
                Divider(color = OutlineVariant, thickness = 1.dp)

                MetricRow("Upfront Costs", bid.upfrontCosts, isLowestCost = isLowestCost)
                Divider(color = OutlineVariant, thickness = 1.dp)

                MetricRow("Total Repayment Amount", "$${String.format("%.2f", bid.totalRepayment)}")

                Spacer(modifier = Modifier.height(16.dp))

                // Accept Offer Button
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("accept_comparison_bid_${bid.id}"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBestValue) PrimaryContainer else SurfaceContainerHigh,
                        contentColor = if (isBestValue) OnPrimaryContainer else LuminousPrimary
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (bid.isAccepted) "Accepted ✓" else "Accept Offer",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (isBestValue && !bid.isAccepted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    value: String,
    isHighlight: Boolean = false,
    isLowestCost: Boolean = false
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isLowestCost) PrimaryContainer.copy(alpha = 0.15f) else Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariant
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isLowestCost) {
                    Surface(shape = RoundedCornerShape(4.dp), color = PrimaryContainer) {
                        Text(
                            text = "LOWEST COST",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                            color = OnPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                    color = if (isHighlight) LuminousPrimary else OnSurface,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

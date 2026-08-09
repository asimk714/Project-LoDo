package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.services.AiTagResult
import com.example.services.AiTransactionCategorizerService
import com.example.ui.theme.*
import kotlinx.coroutines.launch

data class TransactionOrUpdateItem(
    val id: String,
    val title: String,
    val category: String,
    val type: String, // "TRANSACTION" or "STATUS_UPDATE"
    val amountOrValue: String,
    val isPositive: Boolean?, // true = green (+), false = red (-), null = neutral
    val status: String,
    val statusColor: Color,
    val timestamp: String,
    val icon: ImageVector,
    val referenceId: String,
    val paymentModeOrChannel: String,
    val description: String
)

val LAST_5_TRANSACTIONS_AND_UPDATES = listOf(
    TransactionOrUpdateItem(
        id = "TXN-100-98421",
        title = "Working Capital e-KYC Fee",
        category = "Processing & Fees",
        type = "TRANSACTION",
        amountOrValue = "-₹100.00",
        isPositive = false,
        status = "Completed",
        statusColor = AccentGreenMatch,
        timestamp = "Today, 10:42 AM",
        icon = Icons.Outlined.ReceiptLong,
        referenceId = "UPI/6291/001928",
        paymentModeOrChannel = "DigiLocker / UPI Gateway",
        description = "One-time processing fee paid for automated DigiLocker Aadhaar & GSTIN e-KYC verification."
    ),
    TransactionOrUpdateItem(
        id = "BID-APEX-8821",
        title = "Apex Financial Bid Received",
        category = "Operations & Supplies",
        type = "STATUS_UPDATE",
        amountOrValue = "6.25% APR",
        isPositive = null,
        status = "Active Bid",
        statusColor = LuminousTertiary,
        timestamp = "Yesterday, 04:15 PM",
        icon = Icons.Outlined.Gavel,
        referenceId = "AUCTION-PL-1092",
        paymentModeOrChannel = "Direct Auction Floor",
        description = "Apex Financial submitted a competitive bid with 6.25% APR for your $500k Solar Expansion request."
    ),
    TransactionOrUpdateItem(
        id = "CR-EXP-7720",
        title = "Experian Bureau Score Sync",
        category = "Processing & Fees",
        type = "STATUS_UPDATE",
        amountOrValue = "780 (+14 pts)",
        isPositive = true,
        status = "Verified",
        statusColor = AccentNeonBlue,
        timestamp = "07 Aug 2026, 11:30 AM",
        icon = Icons.Outlined.Verified,
        referenceId = "EXP-2026-9921",
        paymentModeOrChannel = "Automated Bureau Telemetry",
        description = "Experian credit profile updated successfully reflecting improved debt-service ratio."
    ),
    TransactionOrUpdateItem(
        id = "SCH-CGTMSE-002",
        title = "CGTMSE Scheme Subsidy",
        category = "Utilities & Bills",
        type = "STATUS_UPDATE",
        amountOrValue = "Up to ₹2.0 Cr",
        isPositive = null,
        status = "In Review",
        statusColor = AccentOrangeWarning,
        timestamp = "05 Aug 2026, 02:20 PM",
        icon = Icons.Outlined.Shield,
        referenceId = "SCH-CGTMSE-883",
        paymentModeOrChannel = "MSME Portal Integration",
        description = "Application submitted for 85% credit guarantee coverage under MSME CGTMSE Scheme."
    ),
    TransactionOrUpdateItem(
        id = "TXN-INV-88219",
        title = "Receivables Advance Disbursal",
        category = "Income & Disbursal",
        type = "TRANSACTION",
        amountOrValue = "+₹8,50,000",
        isPositive = true,
        status = "Disbursed",
        statusColor = AccentGreenMatch,
        timestamp = "02 Aug 2026, 09:10 AM",
        icon = Icons.Outlined.AccountBalance,
        referenceId = "NEFT-HDFC-99120",
        paymentModeOrChannel = "HDFC Corporate Direct Credit",
        description = "88% cash advance against verified B2B Invoice #INV-2026-88 credited to primary business current account."
    )
)

/**
 * Transparency Ledger Card with AI-Powered Transaction Auto-Categorization & PDF Report export
 */
@Composable
fun FinancialTransactionsCard(
    items: List<TransactionOrUpdateItem> = LAST_5_TRANSACTIONS_AND_UPDATES,
    userProfile: com.example.data.UserProfile? = null,
    onShowNotification: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "TRANSACTIONS", "UPDATES"
    var selectedItemForDetails by remember { mutableStateOf<TransactionOrUpdateItem?>(null) }
    var showPdfSummaryDialog by remember { mutableStateOf(false) }
    var showAiCategorizationDialog by remember { mutableStateOf(false) }

    // AI Categorization map (item ID -> AiTagResult)
    var aiTagsMap by remember { mutableStateOf<Map<String, AiTagResult>>(emptyMap()) }
    var isCategorizingByAi by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Auto-run AI categorization on initial display
    LaunchedEffect(items) {
        aiTagsMap = AiTransactionCategorizerService.batchCategorize(items)
    }

    val filteredItems = remember(selectedFilter, items) {
        when (selectedFilter) {
            "TRANSACTIONS" -> items.filter { it.type == "TRANSACTION" }
            "UPDATES" -> items.filter { it.type == "STATUS_UPDATE" }
            else -> items.take(5)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp))
            .testTag("financial_transactions_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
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
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Transparency Ledger",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Transactions & AI Tagged Categories",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // AI Categorize Button / Status Badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LuminousTertiary.copy(alpha = 0.15f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            coroutineScope.launch {
                                isCategorizingByAi = true
                                aiTagsMap = AiTransactionCategorizerService.batchCategorize(items)
                                isCategorizingByAi = false
                                showAiCategorizationDialog = true
                            }
                        }
                        .testTag("run_ai_categorization_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isCategorizingByAi) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.5.dp,
                                color = LuminousTertiary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = LuminousTertiary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = "AI Auto-Tagged",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LuminousTertiary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "ALL",
                    onClick = { selectedFilter = "ALL" },
                    label = { Text("All (${items.take(5).size})", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedFilter == "TRANSACTIONS",
                    onClick = { selectedFilter = "TRANSACTIONS" },
                    label = { Text("Payments (${items.count { it.type == "TRANSACTION" }})", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedFilter == "UPDATES",
                    onClick = { selectedFilter = "UPDATES" },
                    label = { Text("Updates (${items.count { it.type == "STATUS_UPDATE" }})", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = OutlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Vertical List of Transactions / Updates with AI Tags
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                filteredItems.forEachIndexed { index, item ->
                    val aiTag = aiTagsMap[item.id]
                    TransactionItemRow(
                        item = item,
                        aiTag = aiTag,
                        onClick = { selectedItemForDetails = item }
                    )

                    if (index < filteredItems.size - 1) {
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.5f), thickness = 0.5.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = OutlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Action Row (AI Insights + PDF Export)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showAiCategorizationDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_categorization_insights_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = LuminousTertiary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Categorizer", fontSize = 11.sp)
                }

                Button(
                    onClick = { showPdfSummaryDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("generate_pdf_summary_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF Report", fontSize = 11.sp)
                }
            }
        }
    }

    // PDF Summary Dialog
    if (showPdfSummaryDialog) {
        PdfSummaryDialog(
            userProfile = userProfile,
            onDismiss = { showPdfSummaryDialog = false },
            onShowNotification = onShowNotification
        )
    }

    // AI Categorization Analysis Dialog
    if (showAiCategorizationDialog) {
        AlertDialog(
            onDismissRequest = { showAiCategorizationDialog = false },
            modifier = Modifier.testTag("ai_categorization_dialog"),
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(LuminousTertiary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = LuminousTertiary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "AI Transaction Auto-Tagging",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Gemini NLP service analyzed your transaction history and classified expenses into verified financial categories (Food, Transport, Utilities, Fees, Operations).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "AUTOMATED TAGGING BREAKDOWN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )

                            items.take(5).forEach { txn ->
                                val tag = aiTagsMap[txn.id]
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = txn.title,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = tag?.aiReasoning ?: "Classified via pattern matching",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.outline,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AccentNeonBlue.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = tag?.categoryTag ?: "Auto-Tagged",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = AccentNeonBlue,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showAiCategorizationDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    // Modal Details Dialog
    if (selectedItemForDetails != null) {
        val detail = selectedItemForDetails!!
        val aiTag = aiTagsMap[detail.id]
        AlertDialog(
            onDismissRequest = { selectedItemForDetails = null },
            modifier = Modifier.testTag("transaction_detail_dialog"),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(detail.statusColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = detail.icon,
                        contentDescription = null,
                        tint = detail.statusColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = {
                Text(
                    text = detail.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = detail.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (aiTag != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "AI Tag: ${aiTag.categoryTag} (${aiTag.confidenceScore}% confidence)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DetailRow("Reference ID", detail.referenceId)
                            DetailRow("Category", aiTag?.categoryTag ?: detail.category)
                            DetailRow("Channel / Mode", detail.paymentModeOrChannel)
                            DetailRow("Value / Amount", detail.amountOrValue)
                            DetailRow("Timestamp", detail.timestamp)
                            DetailRow("Audit Status", detail.status)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedItemForDetails = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun TransactionItemRow(
    item: TransactionOrUpdateItem,
    aiTag: AiTagResult?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("transaction_item_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Icon Circle
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(item.statusColor.copy(alpha = 0.15f))
                .border(1.dp, item.statusColor.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = item.statusColor,
                modifier = Modifier.size(20.dp)
            )
        }

        // Title, Category & AI Tag Column
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // AI Tag Chip
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(9.dp)
                        )
                        Text(
                            text = aiTag?.categoryTag ?: item.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Text("•", style = MaterialTheme.typography.labelSmall, color = Outline)
                Text(
                    text = item.timestamp,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        // Amount & Status Badge Column
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val amountColor = when (item.isPositive) {
                true -> AccentGreenMatch
                false -> Color(0xFFF87171) // Light red
                null -> MaterialTheme.colorScheme.onSurface
            }

            Text(
                text = item.amountOrValue,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                ),
                color = amountColor
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = item.statusColor.copy(alpha = 0.15f)
            ) {
                Text(
                    text = item.status,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = item.statusColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
    }
}

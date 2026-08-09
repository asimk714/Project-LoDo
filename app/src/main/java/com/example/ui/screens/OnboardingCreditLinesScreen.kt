package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.components.SuccessStateAnimation
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class CreditLineOption(
    val id: String,
    val title: String,
    val category: String,
    val maxLimit: String,
    val interestRate: String,
    val tenure: String,
    val badgeText: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val description: String,
    val keyFeatures: List<String>
)

val SIX_CREDIT_LINES = listOf(
    CreditLineOption(
        id = "cl_working_capital",
        title = "Working Capital Facility",
        category = "Revolving Business Credit",
        maxLimit = "₹50,00,000",
        interestRate = "8.5% p.a.",
        tenure = "12 - 36 Months",
        badgeText = "Most Popular",
        icon = Icons.Outlined.AccountBalanceWallet,
        description = "Flexible revolving line designed for operational cash flow, inventory stocking, and day-to-day vendor obligations.",
        keyFeatures = listOf("Pay interest only on funds drawn", "Zero prepayment penalties", "Automatic collateral-free limit enhancements")
    ),
    CreditLineOption(
        id = "cl_equipment_finance",
        title = "Equipment & Machinery Finance",
        category = "Capital Expenditure",
        maxLimit = "₹25,00,000",
        interestRate = "9.2% p.a.",
        tenure = "24 - 60 Months",
        badgeText = "Low Interest",
        icon = Icons.Outlined.PrecisionManufacturing,
        description = "Targeted financing for purchasing heavy machinery, automation tools, and commercial technology equipment.",
        keyFeatures = listOf("Up to 90% equipment LTV financing", "Customized seasonal EMI options", "Tax depreciation benefits applicable")
    ),
    CreditLineOption(
        id = "cl_invoice_discounting",
        title = "Invoice Discounting & Factoring",
        category = "Receivables Financing",
        maxLimit = "₹15,00,000",
        interestRate = "0.75% / month",
        tenure = "30 - 90 Days",
        badgeText = "Instant Disbursal",
        icon = Icons.Outlined.ReceiptLong,
        description = "Convert outstanding corporate B2B unpaid invoices into immediate cash within 24 hours.",
        keyFeatures = listOf("Up to 88% instant advance rate", "Non-recourse option available", "Direct integration with GST Portal")
    ),
    CreditLineOption(
        id = "cl_revolving_line",
        title = "Revolving Business Credit Line",
        category = "Flexible Credit Line",
        maxLimit = "₹10,00,000",
        interestRate = "9.8% p.a.",
        tenure = "Flexi 12 Months",
        badgeText = "Pre-Approved",
        icon = Icons.Outlined.Autorenew,
        description = "Standing pre-approved credit reservoir that replenishes automatically as you repay drawn balances.",
        keyFeatures = listOf("24/7 instant wallet withdrawal", "No hidden commitment fees", "Minimal quarterly renewal documentation")
    ),
    CreditLineOption(
        id = "cl_export_credit",
        title = "Export & Trade Credit Line",
        category = "International Trade",
        maxLimit = "₹30,00,000",
        interestRate = "7.9% p.a.",
        tenure = "6 - 18 Months",
        badgeText = "Export Special",
        icon = Icons.Outlined.Public,
        description = "Pre-shipment and post-shipment export credit facility tailored for registered MSME exporters.",
        keyFeatures = listOf("Multi-currency support (USD, EUR, INR)", "ECGC insurance cover support", "Subsidized interest rate scheme eligible")
    ),
    CreditLineOption(
        id = "cl_emergency_overdraft",
        title = "Emergency Business Overdraft",
        category = "Liquidity Buffer",
        maxLimit = "₹5,00,000",
        interestRate = "10.5% p.a.",
        tenure = "Pay-per-day",
        badgeText = "24x7 Ready",
        icon = Icons.Outlined.FlashOn,
        description = "Instant emergency overdraft facility linked to your primary current account for urgent payroll or operational spikes.",
        keyFeatures = listOf("100% digital instant activation", "Calculated daily, billed monthly", "No minimum usage condition")
    )
)

enum class OnboardingStep {
    CATALOG_SELECT,
    BASIC_INFO,
    DOCUMENT_VERIFICATION,
    PAYMENT_100_RS,
    SUCCESS_CONFIRMATION
}

@Composable
fun OnboardingCreditLinesScreen(
    userProfile: UserProfile?,
    onShowNotification: (String) -> Unit = {},
    onNavigateHome: () -> Unit = {}
) {
    var currentStep by remember { mutableStateOf(OnboardingStep.CATALOG_SELECT) }
    var selectedCreditLine by remember { mutableStateOf(SIX_CREDIT_LINES.first()) }

    // User Form State
    var fullName by remember { mutableStateOf(userProfile?.name ?: "Alex Vance") }
    var panNumber by remember { mutableStateOf("ABCDE1234F") }
    var gstinNumber by remember { mutableStateOf("27AAAAA0000A1Z5") }
    var turnover by remember { mutableStateOf("₹50L - ₹2Cr") }
    var mobileNumber by remember { mutableStateOf("+91 98765 43210") }

    // DigiLocker / Verification State
    var isDigiLockerConnected by remember { mutableStateOf(false) }
    var isDigiLockerModalOpen by remember { mutableStateOf(false) }
    var digiLockerAadhaarInput by remember { mutableStateOf("") }
    var isVerifyingDigiLocker by remember { mutableStateOf(false) }
    var isDocumentUploaded by remember { mutableStateOf(false) }
    var uploadedFileName by remember { mutableStateOf<String?>(null) }

    // Payment State
    var selectedPaymentMethod by remember { mutableStateOf("UPI") } // "UPI", "CARD", "NETBANKING"
    var isPaymentProcessing by remember { mutableStateOf(false) }
    var paymentReceiptId by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("onboarding_credit_lines_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Screen Top Header / Step Indicator
            OnboardingHeaderStepBar(
                currentStep = currentStep,
                onStepClick = { step ->
                    if (step.ordinal < currentStep.ordinal) {
                        currentStep = step
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Content according to current step
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                label = "onboarding_step_transition"
            ) { step ->
                when (step) {
                    OnboardingStep.CATALOG_SELECT -> {
                        CreditLinesCatalogStep(
                            creditLines = SIX_CREDIT_LINES,
                            selectedLine = selectedCreditLine,
                            onSelectLine = { selectedCreditLine = it },
                            onStartOnboarding = { line ->
                                selectedCreditLine = line
                                currentStep = OnboardingStep.BASIC_INFO
                            }
                        )
                    }

                    OnboardingStep.BASIC_INFO -> {
                        BasicInfoStep(
                            selectedLine = selectedCreditLine,
                            fullName = fullName,
                            onFullNameChange = { fullName = it },
                            panNumber = panNumber,
                            onPanChange = { panNumber = it },
                            gstinNumber = gstinNumber,
                            onGstinChange = { gstinNumber = it },
                            turnover = turnover,
                            onTurnoverChange = { turnover = it },
                            mobileNumber = mobileNumber,
                            onMobileChange = { mobileNumber = it },
                            onNext = { currentStep = OnboardingStep.DOCUMENT_VERIFICATION },
                            onBack = { currentStep = OnboardingStep.CATALOG_SELECT }
                        )
                    }

                    OnboardingStep.DOCUMENT_VERIFICATION -> {
                        DocumentVerificationStep(
                            isDigiLockerConnected = isDigiLockerConnected,
                            onConnectDigiLockerClick = { isDigiLockerModalOpen = true },
                            isDocumentUploaded = isDocumentUploaded,
                            uploadedFileName = uploadedFileName,
                            onSimulateUpload = { fileName ->
                                uploadedFileName = fileName
                                isDocumentUploaded = true
                                onShowNotification("Uploaded $fileName successfully.")
                            },
                            onNext = {
                                if (!isDigiLockerConnected && !isDocumentUploaded) {
                                    onShowNotification("Please connect DigiLocker or upload a verification document to proceed.")
                                } else {
                                    currentStep = OnboardingStep.PAYMENT_100_RS
                                }
                            },
                            onBack = { currentStep = OnboardingStep.BASIC_INFO }
                        )
                    }

                    OnboardingStep.PAYMENT_100_RS -> {
                        PaymentStep(
                            amount = 100,
                            selectedMethod = selectedPaymentMethod,
                            onSelectMethod = { selectedPaymentMethod = it },
                            isProcessing = isPaymentProcessing,
                            onPay = {
                                scope.launch {
                                    isPaymentProcessing = true
                                    delay(1500)
                                    isPaymentProcessing = false
                                    paymentReceiptId = "TXN-100-${(10000..99999).random()}"
                                    onShowNotification("Payment of ₹100 successful!")
                                    currentStep = OnboardingStep.SUCCESS_CONFIRMATION
                                }
                            },
                            onBack = { currentStep = OnboardingStep.DOCUMENT_VERIFICATION }
                        )
                    }

                    OnboardingStep.SUCCESS_CONFIRMATION -> {
                        OnboardingSuccessStep(
                            selectedLine = selectedCreditLine,
                            receiptId = paymentReceiptId ?: "TXN-100-98421",
                            isDigiLockerUsed = isDigiLockerConnected,
                            onGoHome = onNavigateHome
                        )
                    }
                }
            }
        }

        // DigiLocker Interactive Connect Modal Dialog
        if (isDigiLockerModalOpen) {
            AlertDialog(
                onDismissRequest = { isDigiLockerModalOpen = false },
                modifier = Modifier.testTag("digilocker_dialog"),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = "DigiLocker",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = {
                    Text(
                        text = "Connect DigiLocker e-KYC",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Instantly fetch and authenticate your Aadhaar, PAN card, and GST registration directly from Ministry of Electronics & IT (MeitY).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = digiLockerAadhaarInput,
                            onValueChange = { if (it.length <= 12) digiLockerAadhaarInput = it },
                            label = { Text("Enter 12-Digit Aadhaar Number") },
                            placeholder = { Text("e.g. 5432 9876 1234") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("digilocker_aadhaar_input")
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AccentGreenMatch.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = AccentGreenMatch,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "256-Bit Encrypted Direct MeitY Gateway",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentGreenMatch,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (isVerifyingDigiLocker) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Verifying with DigiLocker...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                isVerifyingDigiLocker = true
                                delay(1600)
                                isVerifyingDigiLocker = false
                                isDigiLockerConnected = true
                                isDigiLockerModalOpen = false
                                onShowNotification("DigiLocker connected & Aadhaar e-KYC verified!")
                            }
                        },
                        enabled = digiLockerAadhaarInput.length >= 4 && !isVerifyingDigiLocker,
                        modifier = Modifier.testTag("digilocker_submit_btn")
                    ) {
                        Text("Authenticate & Import")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { isDigiLockerModalOpen = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Step Header Component
// ---------------------------------------------------------------------------
@Composable
private fun OnboardingHeaderStepBar(
    currentStep: OnboardingStep,
    onStepClick: (OnboardingStep) -> Unit
) {
    val steps = listOf(
        Triple(OnboardingStep.CATALOG_SELECT, "Lines", "6 Options"),
        Triple(OnboardingStep.BASIC_INFO, "Details", "Basic Info"),
        Triple(OnboardingStep.DOCUMENT_VERIFICATION, "Verify", "DigiLocker"),
        Triple(OnboardingStep.PAYMENT_100_RS, "Payment", "₹100 Fee"),
        Triple(OnboardingStep.SUCCESS_CONFIRMATION, "Complete", "Approved")
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, (step, title, sub) ->
                val isCompleted = step.ordinal < currentStep.ordinal
                val isCurrent = step == currentStep

                val circleBg = when {
                    isCompleted -> AccentGreenMatch
                    isCurrent -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(enabled = isCompleted, onClickLabel = "Jump to step $title") { onStepClick(step) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(circleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (index < steps.size - 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Step 1: Catalog View of 6 Credit Lines
// ---------------------------------------------------------------------------
@Composable
private fun CreditLinesCatalogStep(
    creditLines: List<CreditLineOption>,
    selectedLine: CreditLineOption,
    onSelectLine: (CreditLineOption) -> Unit,
    onStartOnboarding: (CreditLineOption) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("catalog_step_list"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Select Credit Line & Start Onboarding",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Choose from 6 specialized credit facilities tailored for corporate & MSME growth.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(creditLines) { line ->
            CreditLineCardItem(
                line = line,
                isSelected = line.id == selectedLine.id,
                onSelect = { onSelectLine(line) },
                onApplyNow = { onStartOnboarding(line) }
            )
        }
    }
}

@Composable
private fun CreditLineCardItem(
    line: CreditLineOption,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onApplyNow: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else OutlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onSelect)
            .testTag("credit_line_item_${line.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
            else MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Top Row: Title, Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = line.icon,
                            contentDescription = line.title,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column {
                        Text(
                            text = line.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = line.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = LuminousPrimary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = line.badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LuminousPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = line.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Metrics Row: Limit, Rate, Tenure
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("MAX LIMIT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Text(line.maxLimit, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.onSurface)
                }
                Column {
                    Text("INTEREST RATE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Text(line.interestRate, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AccentGreenMatch)
                }
                Column {
                    Text("TENURE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Text(line.tenure, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Key features list
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                line.keyFeatures.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = AccentGreenMatch,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = feature,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onApplyNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_line_btn_${line.id}"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Start Onboarding for ${line.title}")
                    Icon(
                        imageVector = Icons.Outlined.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Step 2: Basic Info Form
// ---------------------------------------------------------------------------
@Composable
private fun BasicInfoStep(
    selectedLine: CreditLineOption,
    fullName: String,
    onFullNameChange: (String) -> Unit,
    panNumber: String,
    onPanChange: (String) -> Unit,
    gstinNumber: String,
    onGstinChange: (String) -> Unit,
    turnover: String,
    onTurnoverChange: (String) -> Unit,
    mobileNumber: String,
    onMobileChange: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("basic_info_step"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = selectedLine.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Applying for: ${selectedLine.title}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Limit: ${selectedLine.maxLimit} • Rate: ${selectedLine.interestRate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Applicant & Business Details",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        item {
            OutlinedTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                label = { Text("Primary Applicant / Director Name") },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = panNumber,
                    onValueChange = { onPanChange(it.uppercase()) },
                    label = { Text("PAN Number") },
                    leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("onboarding_pan_input")
                )

                OutlinedTextField(
                    value = gstinNumber,
                    onValueChange = { onGstinChange(it.uppercase()) },
                    label = { Text("GSTIN (Optional)") },
                    leadingIcon = { Icon(Icons.Outlined.Business, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("onboarding_gstin_input")
                )
            }
        }

        item {
            OutlinedTextField(
                value = mobileNumber,
                onValueChange = onMobileChange,
                label = { Text("Aadhaar-linked Mobile Number") },
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                trailingIcon = {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentGreenMatch.copy(alpha = 0.2f),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = "OTP Verified ✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentGreenMatch,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_mobile_input")
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Annual Business Turnover Range",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val turnoverOptions = listOf("Below ₹10L", "₹10L - ₹50L", "₹50L - ₹2Cr", "₹2Cr - ₹10Cr", "Above ₹10Cr")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    turnoverOptions.take(3).forEach { option ->
                        FilterChip(
                            selected = turnover == option,
                            onClick = { onTurnoverChange(option) },
                            label = { Text(option, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }

                Button(
                    onClick = onNext,
                    enabled = fullName.isNotBlank() && panNumber.length >= 10,
                    modifier = Modifier
                        .weight(2f)
                        .testTag("basic_info_next_btn")
                ) {
                    Text("Proceed to Document Verification")
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Step 3: Document Verification & DigiLocker
// ---------------------------------------------------------------------------
@Composable
private fun DocumentVerificationStep(
    isDigiLockerConnected: Boolean,
    onConnectDigiLockerClick: () -> Unit,
    isDocumentUploaded: Boolean,
    uploadedFileName: String?,
    onSimulateUpload: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("document_verification_step"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Document Verification & e-KYC",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Connect DigiLocker for instant automated verification or upload your documents manually.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // DigiLocker Connection Tile
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.5.dp,
                        color = if (isDigiLockerConnected) AccentGreenMatch else MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .testTag("digilocker_card"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDigiLockerConnected) AccentGreenMatch.copy(alpha = 0.1f)
                    else MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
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
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDigiLockerConnected) AccentGreenMatch
                                        else MaterialTheme.colorScheme.primary
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDigiLockerConnected) Icons.Default.Check else Icons.Outlined.VerifiedUser,
                                    contentDescription = "DigiLocker",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "DigiLocker Instant e-KYC",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isDigiLockerConnected) "Aadhaar, PAN & GST Verified ✓" else "Recommended • Instant 1-Click Approval",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDigiLockerConnected) AccentGreenMatch else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isDigiLockerConnected) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AccentGreenMatch.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "CONNECTED",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AccentGreenMatch,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isDigiLockerConnected) {
                        Text(
                            text = "✓ Aadhaar Card verified via MeitY Gateway\n✓ PAN Card matched with Income Tax Dept\n✓ GSTIN registration active",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text(
                            text = "Authenticate securely via Government of India's DigiLocker to auto-fetch Aadhaar, PAN, and GST certificates without manual upload.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onConnectDigiLockerClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("connect_digilocker_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("Connect DigiLocker")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Divider(modifier = Modifier.weight(1f), color = OutlineVariant)
                Text("OR MANUAL UPLOAD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                Divider(modifier = Modifier.weight(1f), color = OutlineVariant)
            }
        }

        // Manual Upload Box
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudUpload,
                        contentDescription = "Upload Document",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Upload Financial Statements / Bank Passbook",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "PDF, JPG, or PNG up to 10MB (6-month bank statement or GST return)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isDocumentUploaded) {
                        SuccessStateAnimation(
                            title = "Document Upload Complete!",
                            subtitle = "Uploaded: ${uploadedFileName ?: "Bank_Statement_6M.pdf"}",
                            badgeSize = 64.dp,
                            showDetailsCard = false
                        )
                    } else {
                        OutlinedButton(
                            onClick = { onSimulateUpload("Bank_Statement_6M.pdf") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upload_doc_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.AttachFile, contentDescription = null)
                                Text("Select File (Simulate Upload)")
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }

                Button(
                    onClick = onNext,
                    enabled = isDigiLockerConnected || isDocumentUploaded,
                    modifier = Modifier
                        .weight(2f)
                        .testTag("doc_verify_next_btn")
                ) {
                    Text("Proceed to Payment (₹100)")
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Step 4: Payment of ₹100
// ---------------------------------------------------------------------------
@Composable
private fun PaymentStep(
    amount: Int = 100,
    selectedMethod: String,
    onSelectMethod: (String) -> Unit,
    isProcessing: Boolean,
    onPay: () -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_step"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Application Processing Fee",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "A nominal non-refundable ₹100 fee is required for document verification and instant risk engine scoring.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Fee Summary Box
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "PAYMENT SUMMARY",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.outline
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Credit Line Onboarding & KYC Fee", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("₹100.00", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("DigiLocker Verification Charge", style = MaterialTheme.typography.bodySmall, color = AccentGreenMatch)
                        Text("FREE", style = MaterialTheme.typography.bodySmall, color = AccentGreenMatch)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("GST (18% Included)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹15.25", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Amount Payable",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "₹100.00",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Payment Method Options
        item {
            Text(
                text = "Select Payment Method",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        val methods = listOf(
            Triple("UPI", "UPI / GPay / PhonePe / Paytm", Icons.Outlined.QrCodeScanner),
            Triple("CARD", "Debit / Credit Card", Icons.Outlined.CreditCard),
            Triple("NETBANKING", "NetBanking (HDFC, SBI, ICICI)", Icons.Outlined.AccountBalance)
        )

        items(methods) { (id, title, icon) ->
            val isSelected = selectedMethod == id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else OutlineVariant,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(onClickLabel = "Select payment method $title") { onSelectMethod(id) }
                    .testTag("pay_method_$id"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSelectMethod(id) }
                    )
                    Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    enabled = !isProcessing,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }

                Button(
                    onClick = onPay,
                    enabled = !isProcessing,
                    modifier = Modifier
                        .weight(2f)
                        .testTag("pay_100_btn")
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Processing ₹100...")
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = null)
                            Text("Pay ₹100 & Submit")
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Step 5: Success & Confirmation
// ---------------------------------------------------------------------------
@Composable
private fun OnboardingSuccessStep(
    selectedLine: CreditLineOption,
    receiptId: String,
    isDigiLockerUsed: Boolean,
    onGoHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("onboarding_success_step"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SuccessStateAnimation(
            title = "Payment & Application Completed!",
            subtitle = "Your request for ${selectedLine.title} (${selectedLine.maxLimit}) has been submitted for instant AI scoring.",
            badgeSize = 90.dp,
            showDetailsCard = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Payment Receipt ID:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                Text(receiptId, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Processing Fee Paid:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                Text("₹100.00 ✓", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = AccentGreenMatch)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Verification Mode:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                Text(if (isDigiLockerUsed) "DigiLocker e-KYC Verified ✓" else "Document Upload Completed ✓", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = AccentGreenMatch)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Expected Approval:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                Text("< 2 Hours", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onGoHome,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_go_home_btn")
        ) {
            Text("Back to Dashboard")
        }
    }
}

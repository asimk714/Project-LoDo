package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.LoDoViewModel
import com.example.ui.ScreenTab
import com.example.ui.components.AiAssistantGuideSheet
import com.example.ui.components.LoDoBottomNavBar
import com.example.ui.components.LoDoTopAppBar
import com.example.ui.components.NotificationPanelSheet
import com.example.ui.screens.*
import com.example.ui.theme.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private val viewModel: LoDoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            LoDoTheme(darkTheme = isDarkTheme) {
                val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
                val intents by viewModel.creditIntents.collectAsStateWithLifecycle()
                val selectedIntentId by viewModel.selectedIntentId.collectAsStateWithLifecycle()
                val schemes by viewModel.schemes.collectAsStateWithLifecycle()
                val activities by viewModel.activities.collectAsStateWithLifecycle()
                val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
                val selectedBidIds by viewModel.selectedBidIdsForCompare.collectAsStateWithLifecycle()
                val timeRangeFilter by viewModel.timeRangeFilter.collectAsStateWithLifecycle()

                val isMsme by viewModel.isMsme.collectAsStateWithLifecycle()
                val turnover by viewModel.annualTurnover.collectAsStateWithLifecycle()
                val sector by viewModel.industrySector.collectAsStateWithLifecycle()
                val yearsInOp by viewModel.yearsInOp.collectAsStateWithLifecycle()
                val notificationMsg by viewModel.notificationMessage.collectAsStateWithLifecycle()
                val notifications by viewModel.notifications.collectAsStateWithLifecycle()
                val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()

                val activeIntent = intents.find { it.id == selectedIntentId } ?: intents.firstOrNull()
                val bidsFlow = remember(activeIntent?.id) {
                    activeIntent?.id?.let { viewModel.getBidsForIntent(it) }
                }
                val bids by (bidsFlow?.collectAsStateWithLifecycle(initialValue = emptyList())
                    ?: remember { mutableStateOf(emptyList()) })

                val snackbarHostState = remember { SnackbarHostState() }
                var showAiAssistant by remember { mutableStateOf(false) }
                var showNotificationsPanel by remember { mutableStateOf(false) }

                LaunchedEffect(notificationMsg) {
                    notificationMsg?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearNotification()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        LoDoTopAppBar(
                            currentTab = currentTab,
                            onTabSelected = { tab -> viewModel.navigateTo(tab) },
                            unreadNotificationCount = unreadCount,
                            onNotificationClick = {
                                showNotificationsPanel = true
                            },
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = { viewModel.toggleTheme() }
                        )
                    },
                    bottomBar = {
                        LoDoBottomNavBar(
                            currentTab = currentTab,
                            onTabSelected = { tab -> viewModel.navigateTo(tab) }
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { showAiAssistant = true },
                            containerColor = PrimaryContainer,
                            contentColor = OnPrimaryContainer,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("open_ai_assistant_fab")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Assistant Guide",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_transition"
                        ) { tab ->
                            when (tab) {
                                ScreenTab.DASHBOARD -> {
                                    DashboardScreen(
                                        intents = intents,
                                        activities = activities,
                                        userProfile = userProfile,
                                        onShowNotification = { msg -> viewModel.showNotification(msg) },
                                        onSelectIntent = { intentId -> viewModel.selectIntent(intentId) },
                                        onNavigateTo = { targetTab -> viewModel.navigateTo(targetTab) }
                                    )
                                }

                                ScreenTab.AUCTIONS -> {
                                    AuctionsScreen(
                                        intent = activeIntent,
                                        bids = bids,
                                        selectedBidIds = selectedBidIds,
                                        onToggleBidCompare = { bidId -> viewModel.toggleBidForComparison(bidId) },
                                        onCompareClick = { viewModel.openComparisonView() },
                                        onAcceptBid = { intentId, bidId -> viewModel.acceptBid(intentId, bidId) },
                                        onBackToIntent = { viewModel.navigateTo(ScreenTab.DASHBOARD) }
                                    )
                                }

                                ScreenTab.INTENT -> {
                                    NewIntentScreen(
                                        onCreateIntent = { title, purpose, amount, tenure, desc ->
                                            viewModel.createIntent(title, purpose, amount, tenure, desc)
                                        },
                                        onSaveDraft = {
                                            viewModel.showNotification("Draft saved to workspace.")
                                        }
                                    )
                                }

                                ScreenTab.SCHEME_FINDER -> {
                                    SchemeFinderScreen(
                                        schemes = schemes,
                                        isMsme = isMsme,
                                        turnover = turnover,
                                        sector = sector,
                                        yearsInOp = yearsInOp,
                                        onMsmeChange = { viewModel.setMsmeOption(it) },
                                        onTurnoverChange = { viewModel.setTurnover(it) },
                                        onSectorChange = { viewModel.setSector(it) },
                                        onYearsChange = { viewModel.setYearsInOp(it) },
                                        onSchemeSelect = { scheme -> viewModel.selectSchemeDetail(scheme) }
                                    )
                                }

                                ScreenTab.OVERVIEW -> {
                                    OverviewScreen(
                                        userProfile = userProfile,
                                        timeRangeFilter = timeRangeFilter,
                                        onTimeRangeChange = { filter -> viewModel.setTimeRangeFilter(filter) }
                                    )
                                }

                                ScreenTab.LENDER_COMPARISON -> {
                                    val bidsToCompare = bids.filter { selectedBidIds.contains(it.id) }
                                        .ifEmpty { bids.take(3) }
                                    ComparisonScreen(
                                        bidsToCompare = bidsToCompare,
                                        onAcceptBid = { intentId, bidId -> viewModel.acceptBid(intentId, bidId) },
                                        onBack = { viewModel.navigateTo(ScreenTab.AUCTIONS) }
                                    )
                                }

                                ScreenTab.ONBOARDING_CREDIT_LINES -> {
                                    OnboardingCreditLinesScreen(
                                        userProfile = userProfile,
                                        onShowNotification = { msg -> viewModel.showNotification(msg) },
                                        onNavigateHome = { viewModel.navigateTo(ScreenTab.DASHBOARD) }
                                    )
                                }

                                ScreenTab.PROFILE -> {
                                    ProfileScreen(
                                        userProfile = userProfile,
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = { viewModel.toggleTheme() },
                                        onShowNotification = { msg -> viewModel.showNotification(msg) }
                                    )
                                }
                            }
                        }

                        // AI Assistant Guide Sheet Modal
                        AiAssistantGuideSheet(
                            isOpen = showAiAssistant,
                            onDismiss = { showAiAssistant = false },
                            onNavigateToTab = { targetTab -> viewModel.navigateTo(targetTab) }
                        )

                        // Notification Panel Sheet Modal
                        NotificationPanelSheet(
                            isOpen = showNotificationsPanel,
                            notifications = notifications,
                            unreadCount = unreadCount,
                            onDismiss = { showNotificationsPanel = false },
                            onMarkAsRead = { id -> viewModel.markNotificationAsRead(id) },
                            onMarkAllAsRead = { viewModel.markAllNotificationsAsRead() },
                            onDeleteNotification = { id -> viewModel.deleteNotification(id) },
                            onSimulateAlert = { viewModel.simulateRealTimeAlert() },
                            onNavigateToTab = { targetTab -> viewModel.navigateTo(targetTab) }
                        )
                    }
                }
            }
        }
    }
}

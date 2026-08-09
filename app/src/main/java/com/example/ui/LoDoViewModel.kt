package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ScreenTab {
    DASHBOARD,
    AUCTIONS,
    INTENT,
    SCHEME_FINDER,
    OVERVIEW,
    PROFILE,
    LENDER_COMPARISON,
    ONBOARDING_CREDIT_LINES
}

class LoDoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LoDoRepository

    val creditIntents: StateFlow<List<CreditIntent>>
    val schemes: StateFlow<List<Scheme>>
    val activities: StateFlow<List<ActivityItem>>
    val userProfile: StateFlow<UserProfile?>

    // Navigation and UI State
    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _currentTab = MutableStateFlow(ScreenTab.DASHBOARD)
    val currentTab: StateFlow<ScreenTab> = _currentTab.asStateFlow()

    private val _selectedIntentId = MutableStateFlow<String?>("PL-8492")
    val selectedIntentId: StateFlow<String?> = _selectedIntentId.asStateFlow()

    private val _selectedBidIdsForCompare = MutableStateFlow<Set<String>>(emptySet())
    val selectedBidIdsForCompare: StateFlow<Set<String>> = _selectedBidIdsForCompare.asStateFlow()

    private val _timeRangeFilter = MutableStateFlow("1W")
    val timeRangeFilter: StateFlow<String> = _timeRangeFilter.asStateFlow()

    // Questionnaire State
    private val _isMsme = MutableStateFlow(true)
    val isMsme: StateFlow<Boolean> = _isMsme.asStateFlow()

    private val _annualTurnover = MutableStateFlow("1_to_5cr")
    val annualTurnover: StateFlow<String> = _annualTurnover.asStateFlow()

    private val _industrySector = MutableStateFlow("manufacturing")
    val industrySector: StateFlow<String> = _industrySector.asStateFlow()

    private val _yearsInOp = MutableStateFlow("4")
    val yearsInOp: StateFlow<String> = _yearsInOp.asStateFlow()

    private val _selectedSchemeDetail = MutableStateFlow<Scheme?>(null)
    val selectedSchemeDetail: StateFlow<Scheme?> = _selectedSchemeDetail.asStateFlow()

    private val _notificationMessage = MutableStateFlow<String?>(null)
    val notificationMessage: StateFlow<String?> = _notificationMessage.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(
        listOf(
            NotificationItem(
                id = "notif-1",
                title = "Credit Score Rating Upgraded",
                message = "Your credit score increased by +14 points to 780 (Exceptional). You qualify for tier-1 institutional APR discounts!",
                type = "CREDIT_SCORE",
                timestamp = "10m ago",
                isRead = false,
                scoreDelta = 14,
                newScore = 780
            ),
            NotificationItem(
                id = "notif-2",
                title = "New Competitive Bid: Capital One",
                message = "Capital One placed a new bid of 6.45% APR on your $500k Personal Loan request (#PL-8492).",
                type = "LOAN_OFFER",
                timestamp = "25m ago",
                isRead = false,
                offerApr = 6.45,
                lenderName = "Capital One",
                intentId = "PL-8492"
            ),
            NotificationItem(
                id = "notif-3",
                title = "Pre-Approved Business Facility: SoFi",
                message = "SoFi submitted a proposal with 6.99% APR with $150 processing fees on #PL-8492.",
                type = "LOAN_OFFER",
                timestamp = "1h ago",
                isRead = false,
                offerApr = 6.99,
                lenderName = "SoFi",
                intentId = "PL-8492"
            ),
            NotificationItem(
                id = "notif-4",
                title = "Bureau Data Sync Verified",
                message = "99% on-time payment track record confirmed by credit telemetry sync.",
                type = "CREDIT_SCORE",
                timestamp = "3h ago",
                isRead = true,
                scoreDelta = 5,
                newScore = 780
            ),
            NotificationItem(
                id = "notif-5",
                title = "Reverse Auction Milestone",
                message = "3 institutional lenders have actively submitted bids for Intent #PL-8492.",
                type = "AUCTION_UPDATE",
                timestamp = "5h ago",
                isRead = true,
                intentId = "PL-8492"
            )
        )
    )
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    val unreadNotificationCount: StateFlow<Int> = _notifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        3
    )

    init {
        val db = AppDatabase.getDatabase(application)
        repository = LoDoRepository(db.lodoDao())

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        creditIntents = repository.creditIntents.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        schemes = repository.schemes.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        activities = repository.activities.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        userProfile = repository.userProfile.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )
    }

    fun getBidsForIntent(intentId: String): Flow<List<AuctionBid>> {
        return repository.getBidsForIntent(intentId)
    }

    fun navigateTo(tab: ScreenTab) {
        _currentTab.value = tab
    }

    fun selectIntent(intentId: String) {
        _selectedIntentId.value = intentId
        _selectedBidIdsForCompare.value = emptySet()
        _currentTab.value = ScreenTab.AUCTIONS
    }

    fun toggleBidForComparison(bidId: String) {
        val current = _selectedBidIdsForCompare.value.toMutableSet()
        if (current.contains(bidId)) {
            current.remove(bidId)
        } else {
            current.add(bidId)
        }
        _selectedBidIdsForCompare.value = current
    }

    fun openComparisonView() {
        _currentTab.value = ScreenTab.LENDER_COMPARISON
    }

    fun setTimeRangeFilter(filter: String) {
        _timeRangeFilter.value = filter
    }

    fun setMsmeOption(isMsme: Boolean) {
        _isMsme.value = isMsme
    }

    fun setTurnover(turnover: String) {
        _annualTurnover.value = turnover
    }

    fun setSector(sector: String) {
        _industrySector.value = sector
    }

    fun setYearsInOp(years: String) {
        _yearsInOp.value = years
    }

    fun selectSchemeDetail(scheme: Scheme?) {
        _selectedSchemeDetail.value = scheme
    }

    fun createIntent(
        title: String,
        purpose: String,
        amount: Double,
        tenureMonths: Int,
        description: String
    ) {
        viewModelScope.launch {
            val newId = repository.createNewIntent(
                title = title,
                purpose = purpose,
                amount = amount,
                tenureMonths = tenureMonths,
                description = description
            )
            _selectedIntentId.value = newId
            _currentTab.value = ScreenTab.AUCTIONS
            showNotification("Credit Intent created successfully!")
        }
    }

    fun acceptBid(intentId: String, bidId: String) {
        viewModelScope.launch {
            repository.acceptBid(intentId, bidId)
            showNotification("Offer accepted! Lender notified.")
        }
    }

    fun markNotificationAsRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }

    fun markAllNotificationsAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
        showNotification("All alerts marked as read")
    }

    fun deleteNotification(id: String) {
        _notifications.value = _notifications.value.filter { it.id != id }
    }

    fun simulateRealTimeAlert() {
        val alertTypes = listOf("CREDIT_SCORE", "LOAN_OFFER")
        val chosenType = alertTypes.random()
        val randomId = "notif-${System.currentTimeMillis().toString().takeLast(5)}"

        val newAlert = if (chosenType == "CREDIT_SCORE") {
            val delta = listOf(5, 8, 12, 15).random()
            NotificationItem(
                id = randomId,
                title = "Real-time Alert: Score Surge",
                message = "Credit score updated! Boosted by +$delta points due to low utilization.",
                type = "CREDIT_SCORE",
                timestamp = "Just now",
                isRead = false,
                scoreDelta = delta,
                newScore = 780 + delta
            )
        } else {
            val lenders = listOf("Apex Financial", "Horizon Capital", "Sentinel Bank", "Chase Business")
            val lender = lenders.random()
            val apr = listOf(5.85, 6.10, 6.25, 6.45, 6.70, 6.95).random()
            NotificationItem(
                id = randomId,
                title = "New Loan Offer: $lender",
                message = "$lender submitted a new competitive rate of $apr% APR for your active auction!",
                type = "LOAN_OFFER",
                timestamp = "Just now",
                isRead = false,
                offerApr = apr,
                lenderName = lender,
                intentId = "PL-8492"
            )
        }

        _notifications.value = listOf(newAlert) + _notifications.value
        showNotification("⚡ Real-time Alert: ${newAlert.title}")
    }

    fun toggleTheme() {
        val newTheme = !_isDarkTheme.value
        _isDarkTheme.value = newTheme
        showNotification(if (newTheme) "Switched to Dark Mode" else "Switched to Light Mode")
    }

    fun showNotification(msg: String) {
        _notificationMessage.value = msg
    }

    fun clearNotification() {
        _notificationMessage.value = null
    }
}

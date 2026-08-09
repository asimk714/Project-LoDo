package com.example.data

import kotlinx.coroutines.flow.Flow

class LoDoRepository(private val dao: LoDoDao) {

    val creditIntents: Flow<List<CreditIntent>> = dao.getAllCreditIntents()
    val schemes: Flow<List<Scheme>> = dao.getAllSchemes()
    val activities: Flow<List<ActivityItem>> = dao.getRecentActivities()
    val userProfile: Flow<UserProfile?> = dao.getUserProfile()

    fun getBidsForIntent(intentId: String): Flow<List<AuctionBid>> = dao.getBidsForIntent(intentId)
    fun getCreditIntentById(intentId: String): Flow<CreditIntent?> = dao.getCreditIntentById(intentId)

    suspend fun createNewIntent(
        title: String,
        purpose: String,
        amount: Double,
        tenureMonths: Int,
        description: String
    ): String {
        val id = "PL-${(1000..9999).random()}"
        val intent = CreditIntent(
            id = id,
            title = title,
            purpose = purpose,
            requestedAmount = amount,
            currencySymbol = "$",
            status = "Active Auction",
            bestOfferApr = 6.25,
            lendersCount = 3,
            tenureMonths = tenureMonths,
            description = description,
            timeRemainingSeconds = 9808L
        )
        dao.insertCreditIntent(intent)

        // Seed default bids for this newly created intent
        val sampleBids = listOf(
            AuctionBid(
                id = "${id}-bid-1",
                intentId = id,
                lenderName = "Apex Financial",
                lenderLogoCode = "APEX",
                apr = 6.25,
                monthlyPayment = amount * 0.0097,
                totalInterest = amount * 0.164,
                processingFees = "$2,500 (0.5%)",
                upfrontCosts = "$2,500",
                totalRepayment = amount * 1.164,
                tag = "Best Value"
            ),
            AuctionBid(
                id = "${id}-bid-2",
                intentId = id,
                lenderName = "Horizon Capital",
                lenderLogoCode = "HORIZON",
                apr = 6.80,
                monthlyPayment = amount * 0.01,
                totalInterest = amount * 0.20,
                processingFees = "$1,500 (0.3%)",
                upfrontCosts = "$1,500",
                totalRepayment = amount * 1.20,
                tag = "Pending Final Review"
            ),
            AuctionBid(
                id = "${id}-bid-3",
                intentId = id,
                lenderName = "Sentinel Bank",
                lenderLogoCode = "SENTINEL",
                apr = 7.10,
                monthlyPayment = amount * 0.0103,
                totalInterest = amount * 0.23,
                processingFees = "$0 (Waived)",
                upfrontCosts = "$0",
                totalRepayment = amount * 1.23,
                tag = "Lowest Cost"
            )
        )
        dao.insertBids(sampleBids)

        // Add activity entry
        dao.insertActivity(
            ActivityItem(
                title = "Created intent for $title",
                subtitle = "Just now • Auction live with 3 lenders",
                timeAgo = "Just now",
                iconType = "gavel"
            )
        )

        return id
    }

    suspend fun acceptBid(intentId: String, bidId: String) {
        dao.acceptBid(intentId, bidId)
        dao.insertActivity(
            ActivityItem(
                title = "Accepted loan offer for #$intentId",
                subtitle = "Offer finalized with lender",
                timeAgo = "Just now",
                iconType = "check"
            )
        )
    }

    suspend fun updateUserProfile(profile: UserProfile) {
        dao.updateUserProfile(profile)
    }

    suspend fun seedInitialDataIfEmpty() {
        // Check if profile exists, if not seed all initial data matching mockups
        val initialProfile = UserProfile()
        dao.updateUserProfile(initialProfile)

        // Seed Initial Credit Intents matching HTML mockups
        val initialIntents = listOf(
            CreditIntent(
                id = "PL-8492",
                title = "Personal Loan",
                purpose = "Home Renovation",
                requestedAmount = 500000.0,
                currencySymbol = "₹",
                status = "Active Auction",
                bestOfferApr = 10.5,
                lendersCount = 3,
                creditScoreRange = "720 - 749",
                tenureMonths = 60,
                timeRemainingSeconds = 9808L
            ),
            CreditIntent(
                id = "BE-1042",
                title = "Business Expansion",
                purpose = "Equipment Purchase",
                requestedAmount = 250000.0,
                currencySymbol = "$",
                status = "Draft",
                bestOfferApr = 0.0,
                lendersCount = 0,
                progressPercent = 40,
                description = "Missing financial statements."
            )
        )

        for (intent in initialIntents) {
            dao.insertCreditIntent(intent)
        }

        // Seed Bids for PL-8492
        val plBids = listOf(
            AuctionBid(
                id = "bid-c1",
                intentId = "PL-8492",
                lenderName = "Capital One",
                lenderLogoCode = "C1",
                apr = 6.45,
                monthlyPayment = 879.32,
                totalInterest = 7759.20,
                processingFees = "$225 (0.5%)",
                upfrontCosts = "$225",
                totalRepayment = 52759.20,
                tag = "Current Best"
            ),
            AuctionBid(
                id = "bid-sf",
                intentId = "PL-8492",
                lenderName = "SoFi",
                lenderLogoCode = "SF",
                apr = 6.99,
                monthlyPayment = 890.66,
                totalInterest = 8439.60,
                processingFees = "$150 (0.3%)",
                upfrontCosts = "$150",
                totalRepayment = 53439.60,
                tag = "Standard Terms"
            ),
            AuctionBid(
                id = "bid-wf",
                intentId = "PL-8492",
                lenderName = "Wells Fargo",
                lenderLogoCode = "WF",
                apr = 7.25,
                monthlyPayment = 896.16,
                totalInterest = 8769.60,
                processingFees = "$0 (Waived)",
                upfrontCosts = "$0",
                totalRepayment = 53769.60,
                tag = "Pre-qualified"
            ),
            AuctionBid(
                id = "bid-apex",
                intentId = "PL-8492",
                lenderName = "Apex Financial",
                lenderLogoCode = "APEX",
                apr = 6.25,
                monthlyPayment = 4850.32,
                totalInterest = 82038.40,
                processingFees = "$2,500 (0.5%)",
                upfrontCosts = "$2,500",
                totalRepayment = 582038.40,
                tag = "Best Value"
            ),
            AuctionBid(
                id = "bid-horizon",
                intentId = "PL-8492",
                lenderName = "Horizon Capital",
                lenderLogoCode = "HORIZON",
                apr = 6.80,
                monthlyPayment = 5012.15,
                totalInterest = 101458.00,
                processingFees = "$1,500 (0.3%)",
                upfrontCosts = "$1,500",
                totalRepayment = 601458.00,
                tag = "Pending Final Review"
            ),
            AuctionBid(
                id = "bid-sentinel",
                intentId = "PL-8492",
                lenderName = "Sentinel Bank",
                lenderLogoCode = "SENTINEL",
                apr = 7.10,
                monthlyPayment = 5150.80,
                totalInterest = 118096.00,
                processingFees = "$0 (Waived)",
                upfrontCosts = "$0",
                totalRepayment = 618096.00,
                tag = "Lowest Cost"
            )
        )
        dao.insertBids(plBids)

        // Seed Schemes
        val initialSchemes = listOf(
            Scheme(
                id = "scheme-1",
                code = "CGTMSE",
                name = "Credit Guarantee Fund Trust for Micro and Small Enterprises",
                matchLevel = "High Match",
                maxGuaranteeOrSubsidy = "₹5 Crore",
                coverageOrCost = "Up to 85%",
                iconType = "bank",
                minTurnover = "1_to_5cr",
                maxTurnover = "over_5cr",
                isMsmeOnly = true
            ),
            Scheme(
                id = "scheme-2",
                code = "PMEGP",
                name = "Prime Minister's Employment Generation Programme",
                matchLevel = "Medium Match",
                maxGuaranteeOrSubsidy = "35%",
                coverageOrCost = "Up to ₹50L",
                iconType = "factory",
                minTurnover = "under_1cr",
                maxTurnover = "1_to_5cr",
                isMsmeOnly = false
            ),
            Scheme(
                id = "scheme-3",
                code = "PMMY",
                name = "Pradhan Mantri MUDRA Yojana (Tarun Scheme)",
                matchLevel = "High Match",
                maxGuaranteeOrSubsidy = "₹10 Lakhs",
                coverageOrCost = "No Collateral",
                iconType = "bank",
                minTurnover = "under_1cr",
                maxTurnover = "1_to_5cr",
                isMsmeOnly = true
            )
        )
        dao.insertSchemes(initialSchemes)

        // Seed Activities
        val initialActivities = listOf(
            ActivityItem(
                title = "New bid received for Personal Loan",
                subtitle = "Just now • HDFC Bank offered 10.5% APR",
                timeAgo = "Just now",
                iconType = "gavel"
            ),
            ActivityItem(
                title = "Identity Verification complete",
                subtitle = "2 hours ago",
                timeAgo = "2h ago",
                iconType = "check"
            ),
            ActivityItem(
                title = "Draft created for Business Expansion",
                subtitle = "Yesterday, 4:30 PM",
                timeAgo = "Yesterday",
                iconType = "draft"
            )
        )
        dao.insertActivities(initialActivities)
    }
}

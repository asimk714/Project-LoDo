package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "credit_intents")
data class CreditIntent(
    @PrimaryKey val id: String,
    val title: String,
    val purpose: String,
    val requestedAmount: Double,
    val currencySymbol: String = "$",
    val status: String, // "Active Auction", "Draft", "Approved", "Completed"
    val bestOfferApr: Double,
    val lendersCount: Int,
    val progressPercent: Int = 100, // For draft applications
    val tenureMonths: Int = 36,
    val creditScoreRange: String = "720 - 749",
    val description: String = "",
    val timeRemainingSeconds: Long = 9808L, // ~2h 43m
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "auction_bids")
data class AuctionBid(
    @PrimaryKey val id: String,
    val intentId: String,
    val lenderName: String,
    val lenderLogoCode: String, // "C1", "SF", "WF", "APEX", "HORIZON", "SENTINEL"
    val apr: Double,
    val monthlyPayment: Double,
    val totalInterest: Double,
    val processingFees: String,
    val upfrontCosts: String,
    val totalRepayment: Double,
    val tag: String, // "Current Best", "Best Value", "Lowest Cost", "Pre-Approved", "Pending Final Review"
    val isAccepted: Boolean = false
)

@Entity(tableName = "schemes")
data class Scheme(
    @PrimaryKey val id: String,
    val code: String,
    val name: String,
    val matchLevel: String, // "High Match", "Medium Match"
    val maxGuaranteeOrSubsidy: String,
    val coverageOrCost: String,
    val iconType: String, // "bank", "factory"
    val minTurnover: String,
    val maxTurnover: String,
    val isMsmeOnly: Boolean
)

@Entity(tableName = "recent_activities")
data class ActivityItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subtitle: String,
    val timeAgo: String,
    val iconType: String // "gavel", "check", "draft"
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alex Vance",
    val eligibilityScore: Int = 92,
    val scoreStatus: String = "Exceptional",
    val isMsme: Boolean = true,
    val annualTurnover: String = "1_to_5cr",
    val industrySector: String = "manufacturing",
    val yearsInOperation: Int = 4,
    val personalFacilityLimit: String = "$50k",
    val personalFacilityStatus: String = "APPROVED",
    val businessFacilityLimit: String = "$250k",
    val businessFacilityStatus: String = "PENDING",
    val smeLineStatus: String = "LOCKED"
)

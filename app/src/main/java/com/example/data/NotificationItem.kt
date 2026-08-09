package com.example.data

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val type: String, // "CREDIT_SCORE", "LOAN_OFFER", "AUCTION_UPDATE", "SCHEME_ALERT"
    val timestamp: String,
    val isRead: Boolean = false,
    val scoreDelta: Int? = null,
    val newScore: Int? = null,
    val offerApr: Double? = null,
    val lenderName: String? = null,
    val intentId: String? = null
)

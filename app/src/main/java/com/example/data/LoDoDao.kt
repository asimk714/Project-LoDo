package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LoDoDao {
    @Query("SELECT * FROM credit_intents ORDER BY createdAt DESC")
    fun getAllCreditIntents(): Flow<List<CreditIntent>>

    @Query("SELECT * FROM credit_intents WHERE id = :id LIMIT 1")
    fun getCreditIntentById(id: String): Flow<CreditIntent?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreditIntent(intent: CreditIntent)

    @Update
    suspend fun updateCreditIntent(intent: CreditIntent)

    @Query("SELECT * FROM auction_bids WHERE intentId = :intentId ORDER BY apr ASC")
    fun getBidsForIntent(intentId: String): Flow<List<AuctionBid>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBids(bids: List<AuctionBid>)

    @Query("UPDATE auction_bids SET isAccepted = (id = :bidId) WHERE intentId = :intentId")
    suspend fun acceptBid(intentId: String, bidId: String)

    @Query("SELECT * FROM schemes")
    fun getAllSchemes(): Flow<List<Scheme>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchemes(schemes: List<Scheme>)

    @Query("SELECT * FROM recent_activities ORDER BY id DESC")
    fun getRecentActivities(): Flow<List<ActivityItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<ActivityItem>)

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateUserProfile(profile: UserProfile)
}

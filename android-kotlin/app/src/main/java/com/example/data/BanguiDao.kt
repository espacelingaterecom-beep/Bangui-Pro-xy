package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BanguiDao {
    // Session
    @Query("SELECT * FROM session WHERE id = 1")
    fun observeSession(): Flow<SessionEntity?>

    @Query("SELECT * FROM session WHERE id = 1")
    suspend fun getSessionOnce(): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: SessionEntity)

    // Artisans (providers)
    @Query("SELECT * FROM providers ORDER BY isUserOwned ASC, name ASC")
    fun observeArtisans(): Flow<List<ArtisanEntity>>

    @Query("SELECT * FROM providers WHERE id = :id")
    suspend fun getArtisanById(id: String): ArtisanEntity?

    @Query("SELECT COUNT(*) FROM providers")
    suspend fun countArtisans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArtisan(artisan: ArtisanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtisans(artisans: List<ArtisanEntity>)

    @Query("UPDATE providers SET isAvailable = :available WHERE id = :id")
    suspend fun updateArtisanAvailability(id: String, available: Boolean)

    @Query("UPDATE providers SET validationStatus = :status, isValidated = :validated WHERE id = :id")
    suspend fun updateArtisanValidation(id: String, status: String, validated: Boolean)

    @Query("UPDATE providers SET subscriptionTier = :tier, subscriptionExpiresAt = :expiresAt, isCertified = :certified WHERE id = :id")
    suspend fun updateArtisanSubscription(id: String, tier: String, expiresAt: Long?, certified: Boolean)

    @Query("UPDATE providers SET ratingAvg = :avg, reviewCount = :count WHERE id = :id")
    suspend fun updateArtisanRating(id: String, avg: Double, count: Int)

    // Missions
    @Query("SELECT * FROM missions ORDER BY createdAt DESC")
    fun observeMissions(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions WHERE id = :id")
    suspend fun getMissionById(id: String): MissionEntity?

    @Query("SELECT * FROM missions WHERE statusCode = 0 AND expiresAt <= :now")
    suspend fun getExpiredPendingMissions(now: Long): List<MissionEntity>

    @Query("SELECT COUNT(*) FROM missions")
    suspend fun countMissions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(mission: MissionEntity)

    @Update
    suspend fun updateMission(mission: MissionEntity)

    // Messages
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("UPDATE messages SET isRead = 1 WHERE missionId = :missionId AND senderRole != :readerRole AND isRead = 0")
    suspend fun markMessagesRead(missionId: String, readerRole: String)

    @Query("UPDATE messages SET offerStateKey = :stateKey WHERE id = :messageId")
    suspend fun updateOfferState(messageId: String, stateKey: String)

    // Reviews
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeAllReviews(): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE id = :id")
    suspend fun getReviewById(id: String): ReviewEntity?

    @Query("SELECT * FROM reviews WHERE artisanId = :artisanId AND isHidden = 0")
    suspend fun getVisibleReviewsForArtisan(artisanId: String): List<ReviewEntity>

    @Query("SELECT * FROM reviews WHERE artisanId = :artisanId AND isSample = 0 AND isHidden = 0")
    suspend fun getVisibleRealReviewsForArtisan(artisanId: String): List<ReviewEntity>

    @Query("SELECT COUNT(*) FROM reviews")
    suspend fun countReviews(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ReviewEntity>)

    @Query("UPDATE reviews SET isFlagged = :flagged, flagReason = :reason WHERE id = :id")
    suspend fun updateReviewFlag(id: String, flagged: Boolean, reason: String?)

    @Query("UPDATE reviews SET isHidden = :hidden WHERE id = :id")
    suspend fun updateReviewHidden(id: String, hidden: Boolean)

    // Favorites
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT COUNT(*) FROM favorites WHERE artisanId = :artisanId")
    suspend fun isFavorite(artisanId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE artisanId = :artisanId")
    suspend fun deleteFavorite(artisanId: String)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE targetRole = :role AND isRead = 0")
    suspend fun markAllNotificationsReadForRole(role: String)

    // After-work photos on missions
    @Query("UPDATE missions SET afterPhotoPathsCsv = :csv WHERE id = :missionId")
    suspend fun updateMissionAfterPhotos(missionId: String, csv: String)

    // Offline Pending Actions Queue
    @Query("SELECT * FROM pending_actions ORDER BY createdAt DESC LIMIT 50")
    fun observePendingActions(): Flow<List<PendingActionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingAction(action: PendingActionEntity)

    @Query("UPDATE pending_actions SET status = 'synced', syncedAt = :syncedAt WHERE status = 'pending'")
    suspend fun markAllPendingActionsSynced(syncedAt: Long)

    @Query("DELETE FROM pending_actions WHERE status = 'synced'")
    suspend fun clearSyncedPendingActions()

    // Social Feed: Need Posts
    @Query("SELECT * FROM need_posts ORDER BY createdAt DESC")
    fun observeNeedPosts(): Flow<List<NeedPostEntity>>

    @Query("SELECT * FROM need_posts WHERE id = :id")
    suspend fun getNeedPostById(id: String): NeedPostEntity?

    @Query("SELECT COUNT(*) FROM need_posts")
    suspend fun countNeedPosts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNeedPost(post: NeedPostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNeedPosts(posts: List<NeedPostEntity>)

    @Query("UPDATE need_posts SET isLikedByMe = :liked, likesCount = :count WHERE id = :postId")
    suspend fun updateNeedPostLike(postId: String, liked: Boolean, count: Int)

    @Query("UPDATE need_posts SET status = :status, assignedMissionId = :missionId WHERE id = :postId")
    suspend fun updateNeedPostStatus(postId: String, status: String, missionId: String?)

    // Social Feed: Artisan Applications / Subscriptions
    @Query("SELECT * FROM need_applications ORDER BY createdAt DESC")
    fun observeNeedApplications(): Flow<List<NeedApplicationEntity>>

    @Query("SELECT * FROM need_applications WHERE id = :id")
    suspend fun getNeedApplicationById(id: String): NeedApplicationEntity?

    @Query("SELECT COUNT(*) FROM need_applications")
    suspend fun countNeedApplications(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNeedApplication(app: NeedApplicationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNeedApplications(apps: List<NeedApplicationEntity>)

    @Query("UPDATE need_applications SET status = :status WHERE id = :appId")
    suspend fun updateNeedApplicationStatus(appId: String, status: String)

    @Query("UPDATE need_applications SET status = 'declined' WHERE postId = :postId AND id != :acceptedAppId AND status = 'pending'")
    suspend fun declineOtherApplications(postId: String, acceptedAppId: String)
}

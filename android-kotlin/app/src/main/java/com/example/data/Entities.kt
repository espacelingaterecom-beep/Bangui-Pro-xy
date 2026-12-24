package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "session")
data class SessionEntity(
    @PrimaryKey val id: Int = 1,
    val isLoggedIn: Boolean = false,
    val phone: String = "",
    val activeRole: String = UserRole.CLIENT.key,
    val clientName: String = "",
    val clientQuartier: String = "",
    val clientRepere: String = "",
    val clientFrequentNeed: String = "",
    val myArtisanId: String? = null,
    val languageCode: String = AppLanguage.FRENCH.code,
    val themeMode: String = ThemeMode.SYSTEM.key,
)

@Entity(tableName = "providers")
data class ArtisanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val trade: String,
    val quartier: String,
    val ratingAvg: Double,
    val reviewCount: Int,
    val baseRateFcfa: Int,
    val bio: String = "",
    val isAvailable: Boolean = true,
    val isValidated: Boolean = true,
    val isUserOwned: Boolean = false,
    val photoPathsCsv: String = "",
    val validationStatus: String = ValidationStatus.APPROVED.key,
    val phone: String = "",
    // v4 detailed Artisan registration fields
    val birthYear: Int? = null,
    val workshopAddress: String = "",
    val idDocumentType: String = "",
    val idDocumentNumber: String = "",
    val idDocumentPhotoPath: String = "",
    val yearsExperience: Int = 0,
    val specialtiesCsv: String = "",
    val coveredQuartiersCsv: String = "",
    val workingDaysCsv: String = "Lun|Mar|Mer|Jeu|Ven|Sam",
    val workingHoursStart: String = "07:30",
    val workingHoursEnd: String = "18:00",
    val acceptsUrgent: Boolean = false,
    val diagnosticFeeFcfa: Int = 0,
    val urgentSurchargeFcfa: Int = 0,
    val acceptedPaymentMethodsCsv: String = "Orange Money|Moov Money|Espèces",
    val orangeMoneyNumber: String = "",
    val moovMoneyNumber: String = "",
    // v6: Paid visibility subscription & certification badge
    val subscriptionTier: String = SubscriptionTier.FREE.key,
    val subscriptionExpiresAt: Long? = null,
    val isCertified: Boolean = false,
) {
    val effectiveTier: SubscriptionTier
        get() {
            val tier = SubscriptionTier.fromKey(subscriptionTier)
            if (tier == SubscriptionTier.FREE) return SubscriptionTier.FREE
            val exp = subscriptionExpiresAt
            return if (exp == null || exp > System.currentTimeMillis()) tier else SubscriptionTier.FREE
        }

    val hasActiveBoost: Boolean
        get() = effectiveTier == SubscriptionTier.BOOST || effectiveTier == SubscriptionTier.CERTIFIED

    val hasActiveCertification: Boolean
        get() = isCertified && effectiveTier == SubscriptionTier.CERTIFIED

    val photoPaths: List<String>
        get() = photoPathsCsv.split('|').filter { it.isNotBlank() }

    val specialties: List<String>
        get() = specialtiesCsv.split('|').filter { it.isNotBlank() }

    val coveredQuartiers: List<String>
        get() = coveredQuartiersCsv.split('|').filter { it.isNotBlank() }.ifEmpty {
            if (quartier.isNotBlank()) listOf(quartier) else emptyList()
        }

    val workingDays: List<String>
        get() = workingDaysCsv.split('|').filter { it.isNotBlank() }

    val acceptedPaymentMethods: List<String>
        get() = acceptedPaymentMethodsCsv.split('|').filter { it.isNotBlank() }

    val validation: ValidationStatus
        get() = ValidationStatus.fromKey(validationStatus)
}

data class ArtisanProfileInput(
    val name: String,
    val phone: String,
    val birthYear: Int?,
    val workshopAddress: String,
    val idDocumentType: String,
    val idDocumentNumber: String,
    val idDocumentPhotoPath: String,
    val trade: String,
    val yearsExperience: Int,
    val specialties: List<String>,
    val quartier: String,
    val coveredQuartiers: List<String>,
    val bio: String,
    val workingDays: List<String>,
    val workingHoursStart: String,
    val workingHoursEnd: String,
    val acceptsUrgent: Boolean,
    val baseRateFcfa: Int,
    val diagnosticFeeFcfa: Int,
    val urgentSurchargeFcfa: Int,
    val acceptedPaymentMethods: List<String>,
    val orangeMoneyNumber: String,
    val moovMoneyNumber: String,
    val photoPaths: List<String>,
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val clientName: String,
    val artisanId: String,
    val artisanName: String,
    val artisanTrade: String,
    val artisanBaseRateFcfa: Int,
    val description: String,
    val scheduledDateTime: String,
    val quartier: String,
    val repere: String,
    val urgency: String,
    val budgetFcfa: Int? = null,
    val agreedPriceFcfa: Int? = null,
    val statusCode: Int = MissionStatus.EN_ATTENTE.code,
    val photoPathsCsv: String = "",
    val paymentMethod: String? = null,
    val paymentRef: String? = null,
    val paymentConfirmedDate: String? = null,
    val paymentRejected: Boolean = false,
    val rating: Int? = null,
    val reviewComment: String? = null,
    val isMine: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + BanguiReference.MISSION_EXPIRATION_MS,
    val afterPhotoPathsCsv: String = "",
) {
    val status: MissionStatus
        get() = MissionStatus.fromCode(statusCode)

    val effectivePriceFcfa: Int
        get() = agreedPriceFcfa ?: artisanBaseRateFcfa

    val photoPaths: List<String>
        get() = photoPathsCsv.split('|').filter { it.isNotBlank() }

    val afterPhotoPaths: List<String>
        get() = afterPhotoPathsCsv.split('|').filter { it.isNotBlank() }
}

@Entity(tableName = "messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val missionId: String,
    val senderRole: String,
    val typeKey: String,
    val content: String,
    val offerAmountFcfa: Int? = null,
    val offerStateKey: String? = null,
    val isRead: Boolean = false,
    val timeLabel: String,
    val timestamp: Long = System.currentTimeMillis(),
) {
    val type: MessageType
        get() = MessageType.fromKey(typeKey)

    val offerState: OfferState?
        get() = OfferState.fromKey(offerStateKey)
}

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val artisanId: String,
    val missionId: String? = null,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val isFlagged: Boolean = false,
    val flagReason: String? = null,
    val isHidden: Boolean = false,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val artisanId: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val targetRole: String,
    val typeKey: String,
    val title: String,
    val body: String,
    val relatedMissionId: String? = null,
    val relatedArtisanId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "pending_actions")
data class PendingActionEntity(
    @PrimaryKey val id: String,
    val actionType: String,
    val summary: String,
    val relatedMissionId: String? = null,
    val status: String = "pending",
    val createdAt: Long = System.currentTimeMillis(),
    val syncedAt: Long? = null,
) {
    val isSynced: Boolean
        get() = status == "synced"
}

@Entity(tableName = "need_posts")
data class NeedPostEntity(
    @PrimaryKey val id: String,
    val authorName: String,
    val authorQuartier: String,
    val authorRepere: String = "",
    val trade: String,
    val title: String,
    val description: String,
    val budgetFcfa: Int? = null,
    val urgency: String = "Cette semaine",
    val photoPathsCsv: String = "",
    val isMine: Boolean = false,
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val status: String = "open", // "open" | "assigned"
    val assignedMissionId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val photoPaths: List<String>
        get() = photoPathsCsv.split('|').filter { it.isNotBlank() }

    val isOpen: Boolean
        get() = status == "open"
}

@Entity(tableName = "need_applications")
data class NeedApplicationEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val artisanId: String,
    val artisanName: String,
    val artisanTrade: String,
    val artisanQuartier: String,
    val artisanRating: Double = 0.0,
    val proposedPriceFcfa: Int,
    val message: String,
    val status: String = "pending", // "pending" | "accepted" | "declined"
    val createdAt: Long = System.currentTimeMillis(),
)

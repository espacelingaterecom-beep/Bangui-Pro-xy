package com.example.data

import android.content.Context
import android.net.Uri
import com.example.util.LocalNotificationHelper
import com.example.util.NetworkMonitor
import com.example.util.NetworkState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

class BanguiRepository(
    private val context: Context,
    private val dao: BanguiDao,
) {
    val sessionFlow: Flow<SessionEntity?> = dao.observeSession()
    val artisansFlow: Flow<List<ArtisanEntity>> = dao.observeArtisans()
    val missionsFlow: Flow<List<MissionEntity>> = dao.observeMissions()
    val allMessagesFlow: Flow<List<ChatMessageEntity>> = dao.observeAllMessages()
    val allReviewsFlow: Flow<List<ReviewEntity>> = dao.observeAllReviews()
    val favoritesFlow: Flow<List<FavoriteEntity>> = dao.observeFavorites()
    val notificationsFlow: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val pendingActionsFlow: Flow<List<PendingActionEntity>> = dao.observePendingActions()
    val needPostsFlow: Flow<List<NeedPostEntity>> = dao.observeNeedPosts()
    val needApplicationsFlow: Flow<List<NeedApplicationEntity>> = dao.observeNeedApplications()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getSessionOnce() == null) {
            dao.upsertSession(SessionEntity())
        }
        if (dao.countArtisans() == 0) {
            val seedArtisans = listOf(
                ArtisanEntity(
                    id = "art-jp",
                    name = "Jean-Paul Yangou",
                    trade = "Plombier",
                    quartier = "Gobongo",
                    ratingAvg = 4.6,
                    reviewCount = 2,
                    baseRateFcfa = 8000,
                    bio = "Installation sanitaire, recherche de fuites et débouchage rapide sur Gobongo et Miskine.",
                    isAvailable = true,
                    isValidated = true,
                    validationStatus = ValidationStatus.APPROVED.key,
                    phone = "+236 75 10 24 81",
                    workshopAddress = "Près du marché Gobongo",
                    idDocumentType = "CNI",
                    idDocumentNumber = "CF-2019-44821",
                    yearsExperience = 9,
                    specialtiesCsv = "Fuites|Sanitaires|Débouchage",
                    coveredQuartiersCsv = "Gobongo|Miskine|Centre-ville",
                    acceptsUrgent = true,
                    diagnosticFeeFcfa = 2500,
                    urgentSurchargeFcfa = 3000,
                    orangeMoneyNumber = "+236 75 10 24 81",
                    moovMoneyNumber = "+236 72 10 24 81",
                    subscriptionTier = SubscriptionTier.BOOST.key,
                    subscriptionExpiresAt = System.currentTimeMillis() + 18L * 24L * 60L * 60L * 1000L,
                    isCertified = false,
                ),
                ArtisanEntity(
                    id = "art-alice",
                    name = "Alice Ngakola",
                    trade = "Électricienne",
                    quartier = "Bimbo",
                    ratingAvg = 4.8,
                    reviewCount = 2,
                    baseRateFcfa = 10000,
                    bio = "Câblage domestique, tableaux électriques, panneaux solaires et dépannage 220V.",
                    isAvailable = true,
                    isValidated = true,
                    validationStatus = ValidationStatus.APPROVED.key,
                    phone = "+236 72 44 18 09",
                    workshopAddress = "Avenue de France, Bimbo",
                    idDocumentType = "CNI",
                    idDocumentNumber = "CF-2020-31904",
                    yearsExperience = 7,
                    specialtiesCsv = "Câblage 220V|Solaire|Tableaux",
                    coveredQuartiersCsv = "Bimbo|PK5|Centre-ville",
                    acceptsUrgent = true,
                    diagnosticFeeFcfa = 3000,
                    urgentSurchargeFcfa = 3500,
                    orangeMoneyNumber = "+236 75 44 18 09",
                    moovMoneyNumber = "+236 72 44 18 09",
                    subscriptionTier = SubscriptionTier.CERTIFIED.key,
                    subscriptionExpiresAt = System.currentTimeMillis() + 25L * 24L * 60L * 60L * 1000L,
                    isCertified = true,
                ),
                ArtisanEntity(
                    id = "art-moise",
                    name = "Moïse Doko",
                    trade = "Maçon",
                    quartier = "Bégoua",
                    ratingAvg = 4.3,
                    reviewCount = 2,
                    baseRateFcfa = 15000,
                    bio = "Construction de murs, dalles béton, enduits propres et rénovation de clôtures.",
                    isAvailable = true,
                    isValidated = true,
                    validationStatus = ValidationStatus.APPROVED.key,
                    phone = "+236 75 88 31 54",
                    workshopAddress = "PK9, route de Boali",
                    idDocumentType = "Carte électorale",
                    idDocumentNumber = "EL-2021-88012",
                    yearsExperience = 12,
                    specialtiesCsv = "Murs|Dalles béton|Clôtures",
                    coveredQuartiersCsv = "Bégoua|Gobongo|Combattant",
                    acceptsUrgent = false,
                    diagnosticFeeFcfa = 3000,
                    urgentSurchargeFcfa = 0,
                    acceptedPaymentMethodsCsv = "Orange Money|Espèces",
                    orangeMoneyNumber = "+236 75 88 31 54",
                ),
                ArtisanEntity(
                    id = "art-felicite",
                    name = "Félicité Zoua",
                    trade = "Coiffeuse",
                    quartier = "Miskine",
                    ratingAvg = 4.9,
                    reviewCount = 2,
                    baseRateFcfa = 4000,
                    bio = "Tresses africaines, nattes collées, soins capillaires et coiffure à domicile.",
                    isAvailable = true,
                    isValidated = true,
                    validationStatus = ValidationStatus.APPROVED.key,
                    phone = "+236 72 63 05 72",
                    workshopAddress = "Rue de Miskine, face pharmacie",
                    idDocumentType = "CNI",
                    idDocumentNumber = "CF-2022-17450",
                    yearsExperience = 6,
                    specialtiesCsv = "Tresses|Nattes collées|Domicile",
                    coveredQuartiersCsv = "Miskine|PK5|Gobongo|Centre-ville",
                    acceptsUrgent = false,
                    diagnosticFeeFcfa = 0,
                    urgentSurchargeFcfa = 1500,
                    acceptedPaymentMethodsCsv = "Moov Money|Espèces",
                    moovMoneyNumber = "+236 72 63 05 72",
                    subscriptionTier = SubscriptionTier.CERTIFIED.key,
                    subscriptionExpiresAt = System.currentTimeMillis() + 21L * 24L * 60L * 60L * 1000L,
                    isCertified = true,
                ),
                ArtisanEntity(
                    id = "art-patrick",
                    name = "Patrick Ouanga",
                    trade = "Mécanicien",
                    quartier = "Gobongo",
                    ratingAvg = 4.2,
                    reviewCount = 2,
                    baseRateFcfa = 9000,
                    bio = "Entretien auto & moto, vidange, freins, diagnostic batterie et dépannage sur place.",
                    isAvailable = true,
                    isValidated = true,
                    validationStatus = ValidationStatus.APPROVED.key,
                    phone = "+236 75 29 46 11",
                    workshopAddress = "Garage Ouanga, rond-point Gobongo",
                    idDocumentType = "Permis de conduire",
                    idDocumentNumber = "PC-2018-55210",
                    yearsExperience = 10,
                    specialtiesCsv = "Vidange|Freins|Auto & Moto",
                    coveredQuartiersCsv = "Gobongo|Combattant|Bégoua|Miskine",
                    acceptsUrgent = true,
                    diagnosticFeeFcfa = 2500,
                    urgentSurchargeFcfa = 4000,
                    orangeMoneyNumber = "+236 75 29 46 11",
                    moovMoneyNumber = "+236 72 29 46 11",
                ),
            )
            dao.insertArtisans(seedArtisans)
        }
        if (dao.countMissions() == 0) {
            val now = System.currentTimeMillis()
            val dayMs = 24L * 60L * 60L * 1000L
            val dateFmt = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
            dao.upsertMission(
                MissionEntity(
                    id = "BP-1000",
                    clientName = "Nina K.",
                    artisanId = "art-jp",
                    artisanName = "Jean-Paul Yangou",
                    artisanTrade = "Plombier",
                    artisanBaseRateFcfa = 8000,
                    description = "Fuite sous l’évier",
                    scheduledDateTime = "Demain, 10 h 00",
                    quartier = "Gobongo",
                    repere = "Près du rond-point de Gobongo",
                    urgency = "Urgent",
                    budgetFcfa = 10000,
                    statusCode = MissionStatus.EN_ATTENTE.code,
                    isMine = false,
                    createdAt = now - 3600_000L,
                    expiresAt = now - 3600_000L + BanguiReference.MISSION_EXPIRATION_MS,
                )
            )
            dao.upsertMission(
                MissionEntity(
                    id = "BP-0991",
                    clientName = "Arnaud M.",
                    artisanId = "art-jp",
                    artisanName = "Jean-Paul Yangou",
                    artisanTrade = "Plombier",
                    artisanBaseRateFcfa = 8000,
                    agreedPriceFcfa = 12000,
                    description = "Remplacement robinet cuisine",
                    scheduledDateTime = "Semaine dernière",
                    quartier = "Miskine",
                    repere = "Derrière le marché",
                    urgency = "Cette semaine",
                    statusCode = MissionStatus.TERMINEE.code,
                    paymentMethod = "Orange Money",
                    paymentRef = "OM-48120",
                    paymentConfirmedDate = dateFmt.format(Date(now - 3L * dayMs)),
                    rating = 5,
                    isMine = false,
                    createdAt = now - 3L * dayMs,
                    expiresAt = now - 2L * dayMs,
                )
            )
            dao.upsertMission(
                MissionEntity(
                    id = "BP-0992",
                    clientName = "Clarisse B.",
                    artisanId = "art-alice",
                    artisanName = "Alice Ngakola",
                    artisanTrade = "Électricienne",
                    artisanBaseRateFcfa = 10000,
                    agreedPriceFcfa = 15000,
                    description = "Installation disjoncteur solaire",
                    scheduledDateTime = "Il y a 10 jours",
                    quartier = "Centre-ville",
                    repere = "Avenue Boganda",
                    urgency = "Urgent",
                    statusCode = MissionStatus.TERMINEE.code,
                    paymentMethod = "Moov Money",
                    paymentRef = "MV-92014",
                    paymentConfirmedDate = dateFmt.format(Date(now - 10L * dayMs)),
                    rating = 5,
                    isMine = false,
                    createdAt = now - 10L * dayMs,
                    expiresAt = now - 9L * dayMs,
                )
            )
            dao.upsertMission(
                MissionEntity(
                    id = "BP-0993",
                    clientName = "Olivier G.",
                    artisanId = "art-patrick",
                    artisanName = "Patrick Ouanga",
                    artisanTrade = "Mécanicien",
                    artisanBaseRateFcfa = 9000,
                    agreedPriceFcfa = 9000,
                    description = "Révision freins & vidange",
                    scheduledDateTime = "Il y a 18 jours",
                    quartier = "PK5",
                    repere = "Station PK5",
                    urgency = "Pas urgent",
                    statusCode = MissionStatus.TERMINEE.code,
                    paymentMethod = "Espèces",
                    paymentConfirmedDate = dateFmt.format(Date(now - 18L * dayMs)),
                    rating = 4,
                    isMine = false,
                    createdAt = now - 18L * dayMs,
                    expiresAt = now - 17L * dayMs,
                )
            )
        }
        if (dao.countReviews() == 0) {
            val sampleReviews = listOf(
                ReviewEntity("rev-s1", "art-jp", null, "Mireille", 5, "Travail soigné et prix respecté.", isSample = true),
                ReviewEntity("rev-s2", "art-jp", null, "Hervé", 4, "Un peu de retard, mais bon résultat.", isSample = true),
                ReviewEntity("rev-s3", "art-alice", null, "Mireille", 5, "Travail soigné et prix respecté.", isSample = true),
                ReviewEntity("rev-s4", "art-alice", null, "Hervé", 4, "Un peu de retard, mais bon résultat.", isSample = true),
                ReviewEntity("rev-s5", "art-moise", null, "Mireille", 5, "Travail soigné et prix respecté.", isSample = true),
                ReviewEntity("rev-s6", "art-moise", null, "Hervé", 4, "Un peu de retard, mais bon résultat.", isSample = true),
                ReviewEntity("rev-s7", "art-felicite", null, "Mireille", 5, "Travail soigné et prix respecté.", isSample = true),
                ReviewEntity("rev-s8", "art-felicite", null, "Hervé", 4, "Un peu de retard, mais bon résultat.", isSample = true),
                ReviewEntity("rev-s9", "art-patrick", null, "Mireille", 5, "Travail soigné et prix respecté.", isSample = true),
                ReviewEntity("rev-s10", "art-patrick", null, "Hervé", 4, "Un peu de retard, mais bon résultat.", isSample = true),
            )
            dao.insertReviews(sampleReviews)
        }
        if (dao.countNeedPosts() == 0) {
            val now = System.currentTimeMillis()
            val hr = 3_600_000L
            dao.insertNeedPosts(
                listOf(
                    NeedPostEntity(
                        id = "POST-101",
                        authorName = "Sandrine K.",
                        authorQuartier = "Miskine",
                        authorRepere = "Près de la pharmacie Miskine",
                        trade = "Plombier",
                        title = "Fuite sous l’évier de cuisine",
                        description = "Le tuyau sous l’évier coule depuis ce matin. Je cherche un plombier sérieux pour réparer ou remplacer le siphon rapidement.",
                        budgetFcfa = 9000,
                        urgency = "Urgent",
                        likesCount = 4,
                        createdAt = now - 2 * hr,
                    ),
                    NeedPostEntity(
                        id = "POST-102",
                        authorName = "Hervé M.",
                        authorQuartier = "Centre-ville",
                        authorRepere = "Avenue Boganda",
                        trade = "Électricienne",
                        title = "Installer 2 prises + disjoncteur",
                        description = "Ajout de deux prises sécurisées dans le salon et vérification du tableau pour éviter les coupures le soir.",
                        budgetFcfa = 14000,
                        urgency = "Cette semaine",
                        likesCount = 6,
                        createdAt = now - 5 * hr,
                    ),
                    NeedPostEntity(
                        id = "POST-103",
                        authorName = "Béatrice N.",
                        authorQuartier = "Gobongo",
                        authorRepere = "Derrière le marché Gobongo",
                        trade = "Maçon",
                        title = "Réparation muret de clôture",
                        description = "Quelques parpaings à remonter et crépir sur environ 3 mètres après la pluie.",
                        budgetFcfa = 25000,
                        urgency = "Pas urgent",
                        likesCount = 3,
                        createdAt = now - 14 * hr,
                    ),
                    NeedPostEntity(
                        id = "POST-104",
                        authorName = "Cédric Y.",
                        authorQuartier = "Bimbo",
                        authorRepere = "Rond-point Bimbo",
                        trade = "Mécanicien",
                        title = "Dépannage scooter qui cale",
                        description = "Le moteur démarre mais cale après 2 minutes. Besoin d’un diagnostic batterie / bougie sur place.",
                        budgetFcfa = 10000,
                        urgency = "Urgent",
                        likesCount = 5,
                        createdAt = now - 20 * hr,
                    ),
                )
            )
            dao.insertNeedApplications(
                listOf(
                    NeedApplicationEntity(
                        id = "APP-101",
                        postId = "POST-101",
                        artisanId = "art-jp",
                        artisanName = "Jean-Paul Yangou",
                        artisanTrade = "Plombier",
                        artisanQuartier = "Gobongo",
                        artisanRating = 4.6,
                        proposedPriceFcfa = 8500,
                        message = "Disponible cet après-midi avec les joints et un siphon neuf.",
                        createdAt = now - hr,
                    ),
                    NeedApplicationEntity(
                        id = "APP-102",
                        postId = "POST-102",
                        artisanId = "art-alice",
                        artisanName = "Alice Ngakola",
                        artisanTrade = "Électricienne",
                        artisanQuartier = "Bimbo",
                        artisanRating = 4.8,
                        proposedPriceFcfa = 13500,
                        message = "Je peux passer demain matin vérifier votre tableau et poser les prises.",
                        createdAt = now - 3 * hr,
                    ),
                )
            )
        }
        checkAndExpireMissions()
    }

    suspend fun checkAndExpireMissions() = withContext(Dispatchers.IO) {
        val expired = dao.getExpiredPendingMissions(System.currentTimeMillis())
        expired.forEach { mission ->
            dao.updateMission(mission.copy(statusCode = MissionStatus.EXPIREE.code))
            pushNotification(
                targetRole = UserRole.CLIENT,
                typeKey = "mission_expired",
                title = "Mission ${mission.id} expirée",
                body = "Sans réponse de ${mission.artisanName} sous 24 h.",
                missionId = mission.id,
                pushSystem = true,
            )
            pushNotification(
                targetRole = UserRole.ARTISAN,
                typeKey = "mission_expired",
                title = "Demande ${mission.id} expirée",
                body = "Le délai de réponse de 24 h est dépassé.",
                missionId = mission.id,
                pushSystem = false,
            )
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        val current = dao.getSessionOnce() ?: SessionEntity()
        dao.upsertSession(current.copy(languageCode = language.code))
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        val current = dao.getSessionOnce() ?: SessionEntity()
        dao.upsertSession(current.copy(themeMode = mode.key))
    }

    suspend fun login(phone: String, role: UserRole) {
        val current = dao.getSessionOnce() ?: SessionEntity()
        dao.upsertSession(
            current.copy(
                isLoggedIn = true,
                phone = phone,
                activeRole = role.key,
            )
        )
    }

    suspend fun logout() {
        val current = dao.getSessionOnce() ?: SessionEntity()
        dao.upsertSession(current.copy(isLoggedIn = false))
    }

    suspend fun switchRole(role: UserRole) {
        val current = dao.getSessionOnce() ?: SessionEntity()
        dao.upsertSession(current.copy(activeRole = role.key))
    }

    suspend fun saveClientProfile(
        name: String,
        quartier: String,
        repere: String,
        frequentNeed: String,
    ) {
        val current = dao.getSessionOnce() ?: SessionEntity()
        dao.upsertSession(
            current.copy(
                clientName = name.trim(),
                clientQuartier = quartier,
                clientRepere = repere.trim(),
                clientFrequentNeed = frequentNeed,
            )
        )
    }

    suspend fun saveArtisanProfile(input: ArtisanProfileInput): String {
        val current = dao.getSessionOnce() ?: SessionEntity()
        val artisanId = current.myArtisanId ?: "art-me"
        val existing = dao.getArtisanById(artisanId)
        val isNew = existing == null
        val validationStatus = existing?.validationStatus ?: ValidationStatus.PENDING.key
        val isValidated = existing?.isValidated ?: false
        val normalizedZones = (listOf(input.quartier) + input.coveredQuartiers)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        val artisan = ArtisanEntity(
            id = artisanId,
            name = input.name.trim(),
            trade = input.trade,
            quartier = input.quartier,
            ratingAvg = existing?.ratingAvg ?: 0.0,
            reviewCount = existing?.reviewCount ?: 0,
            baseRateFcfa = input.baseRateFcfa,
            bio = input.bio.trim(),
            isAvailable = existing?.isAvailable ?: true,
            isValidated = isValidated,
            isUserOwned = true,
            photoPathsCsv = input.photoPaths.take(3).joinToString("|"),
            validationStatus = validationStatus,
            phone = input.phone.trim().ifBlank { existing?.phone ?: current.phone },
            birthYear = input.birthYear,
            workshopAddress = input.workshopAddress.trim(),
            idDocumentType = input.idDocumentType.trim(),
            idDocumentNumber = input.idDocumentNumber.trim(),
            idDocumentPhotoPath = input.idDocumentPhotoPath.ifBlank { existing?.idDocumentPhotoPath.orEmpty() },
            yearsExperience = input.yearsExperience.coerceAtLeast(0),
            specialtiesCsv = input.specialties.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString("|"),
            coveredQuartiersCsv = normalizedZones.joinToString("|"),
            workingDaysCsv = input.workingDays.ifEmpty { listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam") }.joinToString("|"),
            workingHoursStart = input.workingHoursStart.trim().ifBlank { "07:30" },
            workingHoursEnd = input.workingHoursEnd.trim().ifBlank { "18:00" },
            acceptsUrgent = input.acceptsUrgent,
            diagnosticFeeFcfa = input.diagnosticFeeFcfa.coerceAtLeast(0),
            urgentSurchargeFcfa = input.urgentSurchargeFcfa.coerceAtLeast(0),
            acceptedPaymentMethodsCsv = input.acceptedPaymentMethods.ifEmpty { listOf("Espèces") }.joinToString("|"),
            orangeMoneyNumber = input.orangeMoneyNumber.trim(),
            moovMoneyNumber = input.moovMoneyNumber.trim(),
            subscriptionTier = existing?.subscriptionTier ?: SubscriptionTier.FREE.key,
            subscriptionExpiresAt = existing?.subscriptionExpiresAt,
            isCertified = existing?.isCertified ?: false,
        )
        dao.upsertArtisan(artisan)
        dao.upsertSession(current.copy(myArtisanId = artisanId))
        enqueueIfOffline(
            "artisan_profile",
            if (isNew) "Inscription artisan envoyée (${artisan.name})" else "Dossier artisan mis à jour (${artisan.name})",
        )
        if (isNew) {
            pushNotification(
                targetRole = UserRole.ADMIN,
                typeKey = "artisan_pending",
                title = "Nouvel artisan à valider",
                body = "${artisan.name} (${artisan.trade}, ${artisan.quartier}) · ${artisan.idDocumentType}",
                artisanId = artisanId,
                pushSystem = true,
            )
        }
        return artisanId
    }

    suspend fun toggleArtisanAvailability(artisanId: String, available: Boolean) {
        dao.updateArtisanAvailability(artisanId, available)
    }

    suspend fun setArtisanValidation(artisanId: String, status: ValidationStatus) {
        val artisan = dao.getArtisanById(artisanId) ?: return
        val approved = status == ValidationStatus.APPROVED
        dao.updateArtisanValidation(artisanId, status.key, approved)
        pushNotification(
            targetRole = UserRole.ARTISAN,
            typeKey = "validation_update",
            title = if (approved) "Profil artisan validé" else "Profil artisan suspendu",
            body = if (approved) {
                "${artisan.name} est désormais visible dans l’annuaire client."
            } else {
                "${artisan.name} a été retiré temporairement de l’annuaire."
            },
            artisanId = artisanId,
            pushSystem = true,
        )
    }

    suspend fun activateArtisanSubscription(
        artisanId: String,
        tier: SubscriptionTier,
        paymentMethod: String,
        paymentRef: String,
    ) {
        val artisan = dao.getArtisanById(artisanId) ?: return
        val expiresAt = if (tier == SubscriptionTier.FREE) {
            null
        } else {
            System.currentTimeMillis() + BanguiReference.SUBSCRIPTION_DURATION_MS
        }
        val certified = tier == SubscriptionTier.CERTIFIED
        dao.updateArtisanSubscription(artisanId, tier.key, expiresAt, certified)
        enqueueIfOffline("subscription", "Abonnement ${tier.label} activé ($paymentMethod)")
        pushNotification(
            targetRole = UserRole.ARTISAN,
            typeKey = "payment_confirmed",
            title = "Abonnement ${tier.label} activé !",
            body = if (certified) {
                "Votre badge Certifié Pro est actif et votre profil est mis en avant."
            } else {
                "Votre profil est désormais mis en avant dans les recherches et le fil."
            },
            artisanId = artisanId,
            pushSystem = true,
        )
        pushNotification(
            targetRole = UserRole.ADMIN,
            typeKey = "payment_declared",
            title = "Abonnement ${tier.label} (${artisan.name})",
            body = "${tier.monthlyPriceFcfa} FCFA · $paymentMethod · Réf. $paymentRef",
            artisanId = artisanId,
            pushSystem = false,
        )
    }

    suspend fun setArtisanSubscriptionByAdmin(artisanId: String, tier: SubscriptionTier) {
        val artisan = dao.getArtisanById(artisanId) ?: return
        val expiresAt = if (tier == SubscriptionTier.FREE) {
            null
        } else {
            System.currentTimeMillis() + BanguiReference.SUBSCRIPTION_DURATION_MS
        }
        val certified = tier == SubscriptionTier.CERTIFIED
        dao.updateArtisanSubscription(artisanId, tier.key, expiresAt, certified)
        pushNotification(
            targetRole = UserRole.ARTISAN,
            typeKey = "validation_update",
            title = "Statut visibilité : ${tier.label}",
            body = "${artisan.name} est maintenant au niveau ${tier.label}.",
            artisanId = artisanId,
            pushSystem = true,
        )
    }

    suspend fun toggleFavorite(artisanId: String) {
        if (dao.isFavorite(artisanId) > 0) {
            dao.deleteFavorite(artisanId)
        } else {
            dao.insertFavorite(FavoriteEntity(artisanId))
        }
    }

    suspend fun createMission(
        clientName: String,
        artisan: ArtisanEntity,
        description: String,
        scheduledDateTime: String,
        quartier: String,
        repere: String,
        urgency: String,
        budgetFcfa: Int?,
        photoPaths: List<String>,
    ): MissionEntity {
        val count = dao.countMissions()
        val id = "BP-${1001 + count}"
        val now = System.currentTimeMillis()
        val mission = MissionEntity(
            id = id,
            clientName = clientName.trim(),
            artisanId = artisan.id,
            artisanName = artisan.name,
            artisanTrade = artisan.trade,
            artisanBaseRateFcfa = artisan.baseRateFcfa,
            description = description.trim(),
            scheduledDateTime = scheduledDateTime,
            quartier = quartier,
            repere = repere.trim(),
            urgency = urgency,
            budgetFcfa = budgetFcfa,
            statusCode = MissionStatus.EN_ATTENTE.code,
            photoPathsCsv = photoPaths.take(3).joinToString("|"),
            isMine = true,
            createdAt = now,
            expiresAt = now + BanguiReference.MISSION_EXPIRATION_MS,
        )
        dao.upsertMission(mission)
        enqueueIfOffline("mission", "Demande $id envoyée à ${artisan.name}", id)
        pushNotification(
            targetRole = UserRole.ARTISAN,
            typeKey = "mission_new",
            title = "Nouvelle mission $id",
            body = "$clientName — ${mission.description} ($quartier)",
            missionId = id,
            pushSystem = true,
        )
        return mission
    }

    suspend fun updateMissionStatus(missionId: String, newStatus: MissionStatus) {
        val mission = dao.getMissionById(missionId) ?: return
        dao.updateMission(mission.copy(statusCode = newStatus.code))
        val target = if (newStatus == MissionStatus.ANNULEE) UserRole.ARTISAN else UserRole.CLIENT
        pushNotification(
            targetRole = target,
            typeKey = "mission_status",
            title = "Mission $missionId : ${newStatus.label}",
            body = "${mission.artisanName} — ${mission.description}",
            missionId = missionId,
            pushSystem = true,
        )
    }

    suspend fun declarePayment(missionId: String, method: String, reference: String) {
        val mission = dao.getMissionById(missionId) ?: return
        dao.updateMission(
            mission.copy(
                paymentMethod = method,
                paymentRef = reference.trim().ifBlank { null },
                paymentRejected = false,
            )
        )
        enqueueIfOffline("payment", "Paiement $method déclaré ($missionId)", missionId)
        pushNotification(
            targetRole = UserRole.ARTISAN,
            typeKey = "payment_declared",
            title = "Paiement déclaré ($missionId)",
            body = "${mission.clientName} a déclaré ${mission.effectivePriceFcfa} FCFA via $method.",
            missionId = missionId,
            pushSystem = true,
        )
        pushNotification(
            targetRole = UserRole.ADMIN,
            typeKey = "payment_declared",
            title = "Paiement à suivre ($missionId)",
            body = "$method · ${mission.effectivePriceFcfa} FCFA",
            missionId = missionId,
            pushSystem = false,
        )
    }

    suspend fun confirmPayment(missionId: String) {
        val mission = dao.getMissionById(missionId) ?: return
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())
        dao.updateMission(
            mission.copy(
                paymentConfirmedDate = dateStr,
                paymentRejected = false,
            )
        )
        pushNotification(
            targetRole = UserRole.CLIENT,
            typeKey = "payment_confirmed",
            title = "Reçu $missionId disponible",
            body = "${mission.artisanName} a confirmé votre paiement.",
            missionId = missionId,
            pushSystem = true,
        )
    }

    suspend fun rejectPayment(missionId: String) {
        val mission = dao.getMissionById(missionId) ?: return
        dao.updateMission(
            mission.copy(
                paymentMethod = null,
                paymentRef = null,
                paymentRejected = true,
            )
        )
        pushNotification(
            targetRole = UserRole.CLIENT,
            typeKey = "payment_rejected",
            title = "Paiement non reçu ($missionId)",
            body = "Vérifiez votre référence Mobile Money et redéclarez.",
            missionId = missionId,
            pushSystem = true,
        )
    }

    suspend fun submitReview(missionId: String, rating: Int, comment: String) {
        val mission = dao.getMissionById(missionId) ?: return
        val trimmedComment = comment.trim().ifBlank { "Avis laissé après la mission." }
        dao.updateMission(
            mission.copy(
                rating = rating,
                reviewComment = trimmedComment,
            )
        )
        dao.insertReview(
            ReviewEntity(
                id = "rev-${UUID.randomUUID()}",
                artisanId = mission.artisanId,
                missionId = mission.id,
                authorName = mission.clientName,
                rating = rating,
                comment = trimmedComment,
                isSample = false,
            )
        )
        recalculateArtisanRating(mission.artisanId)
    }

    suspend fun flagReview(reviewId: String, reason: String) {
        val review = dao.getReviewById(reviewId) ?: return
        dao.updateReviewFlag(reviewId, flagged = true, reason = reason)
        pushNotification(
            targetRole = UserRole.ADMIN,
            typeKey = "review_flagged",
            title = "Avis signalé à modérer",
            body = "Avis de ${review.authorName} : $reason",
            artisanId = review.artisanId,
            pushSystem = true,
        )
    }

    suspend fun setReviewHidden(reviewId: String, hidden: Boolean) {
        val review = dao.getReviewById(reviewId) ?: return
        dao.updateReviewHidden(reviewId, hidden)
        if (!hidden) {
            dao.updateReviewFlag(reviewId, flagged = false, reason = null)
        }
        recalculateArtisanRating(review.artisanId)
    }

    private suspend fun recalculateArtisanRating(artisanId: String) {
        val artisan = dao.getArtisanById(artisanId) ?: return
        if (artisan.isUserOwned) {
            val realVisible = dao.getVisibleRealReviewsForArtisan(artisanId)
            val avg = if (realVisible.isEmpty()) 0.0 else (realVisible.map { it.rating }.average() * 10.0).roundToInt() / 10.0
            dao.updateArtisanRating(artisanId, avg, realVisible.size)
        } else {
            val allVisible = dao.getVisibleReviewsForArtisan(artisanId)
            val avg = if (allVisible.isEmpty()) 0.0 else (allVisible.map { it.rating }.average() * 10.0).roundToInt() / 10.0
            dao.updateArtisanRating(artisanId, avg, allVisible.size)
        }
    }

    suspend fun sendTextMessage(missionId: String, senderRole: UserRole, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        dao.insertMessage(
            ChatMessageEntity(
                id = "msg-${UUID.randomUUID()}",
                missionId = missionId,
                senderRole = senderRole.key,
                typeKey = MessageType.TEXT.key,
                content = trimmed,
                timeLabel = currentTimeLabel(),
            )
        )
        enqueueIfOffline("message", "Message ($missionId) : ${trimmed.take(36)}", missionId)
        val recipient = if (senderRole == UserRole.CLIENT) UserRole.ARTISAN else UserRole.CLIENT
        pushNotification(
            targetRole = recipient,
            typeKey = "chat_message",
            title = "Nouveau message ($missionId)",
            body = trimmed,
            missionId = missionId,
            pushSystem = true,
        )
    }

    suspend fun sendImageMessage(missionId: String, senderRole: UserRole, localPath: String) {
        dao.insertMessage(
            ChatMessageEntity(
                id = "msg-${UUID.randomUUID()}",
                missionId = missionId,
                senderRole = senderRole.key,
                typeKey = MessageType.IMAGE.key,
                content = localPath,
                timeLabel = currentTimeLabel(),
            )
        )
        val recipient = if (senderRole == UserRole.CLIENT) UserRole.ARTISAN else UserRole.CLIENT
        pushNotification(
            targetRole = recipient,
            typeKey = "chat_message",
            title = "Photo reçue ($missionId)",
            body = "Une nouvelle photo a été envoyée dans la conversation.",
            missionId = missionId,
            pushSystem = true,
        )
    }

    suspend fun sendPriceOffer(missionId: String, amountFcfa: Int) {
        if (amountFcfa <= 0) return
        dao.insertMessage(
            ChatMessageEntity(
                id = "msg-${UUID.randomUUID()}",
                missionId = missionId,
                senderRole = UserRole.ARTISAN.key,
                typeKey = MessageType.OFFER.key,
                content = "Proposition de prix",
                offerAmountFcfa = amountFcfa,
                offerStateKey = OfferState.PENDING.key,
                timeLabel = currentTimeLabel(),
            )
        )
        pushNotification(
            targetRole = UserRole.CLIENT,
            typeKey = "price_offer",
            title = "Proposition de prix ($missionId)",
            body = "Nouvelle offre reçue : $amountFcfa FCFA.",
            missionId = missionId,
            pushSystem = true,
        )
    }

    suspend fun respondToOffer(missionId: String, messageId: String, accept: Boolean, amountFcfa: Int) {
        val state = if (accept) OfferState.ACCEPTED else OfferState.REFUSED
        dao.updateOfferState(messageId, state.key)
        if (accept) {
            val mission = dao.getMissionById(missionId)
            if (mission != null) {
                dao.updateMission(mission.copy(agreedPriceFcfa = amountFcfa))
            }
        }
        sendTextMessage(
            missionId = missionId,
            senderRole = UserRole.CLIENT,
            text = if (accept) "Prix accepté." else "Prix refusé.",
        )
    }

    suspend fun markMissionMessagesRead(missionId: String, readerRole: UserRole) {
        dao.markMessagesRead(missionId, readerRole.key)
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun markAllNotificationsRead(role: UserRole) {
        dao.markAllNotificationsReadForRole(role.key)
    }

    suspend fun addMissionAfterPhotos(missionId: String, paths: List<String>) {
        val mission = dao.getMissionById(missionId) ?: return
        val combined = (mission.afterPhotoPaths + paths).distinct().take(3)
        dao.updateMissionAfterPhotos(missionId, combined.joinToString("|"))
        enqueueIfOffline("photo", "Photo après travaux ajoutée ($missionId)", missionId)
    }

    private suspend fun enqueueIfOffline(actionType: String, summary: String, missionId: String? = null) {
        if (NetworkMonitor.currentState(context) != NetworkState.ONLINE) {
            dao.insertPendingAction(
                PendingActionEntity(
                    id = "queue-${UUID.randomUUID()}",
                    actionType = actionType,
                    summary = summary,
                    relatedMissionId = missionId,
                    status = "pending",
                )
            )
        }
    }

    suspend fun syncPendingActions() {
        dao.markAllPendingActionsSynced(System.currentTimeMillis())
    }

    suspend fun clearSyncedPendingActions() {
        dao.clearSyncedPendingActions()
    }

    suspend fun createNeedPost(
        authorName: String,
        authorQuartier: String,
        authorRepere: String,
        trade: String,
        title: String,
        description: String,
        budgetFcfa: Int?,
        urgency: String,
        photoPaths: List<String>,
    ): NeedPostEntity {
        val count = dao.countNeedPosts()
        val id = "POST-${105 + count}"
        val post = NeedPostEntity(
            id = id,
            authorName = authorName.trim().ifBlank { "Client Bangui" },
            authorQuartier = authorQuartier.ifBlank { "Centre-ville" },
            authorRepere = authorRepere.trim(),
            trade = trade,
            title = title.trim(),
            description = description.trim(),
            budgetFcfa = budgetFcfa?.takeIf { it > 0 },
            urgency = urgency,
            photoPathsCsv = photoPaths.take(3).joinToString("|"),
            isMine = true,
            likesCount = 0,
            isLikedByMe = false,
            status = "open",
        )
        dao.upsertNeedPost(post)
        enqueueIfOffline("need_post", "Besoin publié : ${post.title}", id)
        pushNotification(
            targetRole = UserRole.ARTISAN,
            typeKey = "mission_new",
            title = "Nouveau besoin · $trade ($authorQuartier)",
            body = post.title,
            pushSystem = true,
        )
        return post
    }

    suspend fun toggleNeedPostLike(postId: String) {
        val post = dao.getNeedPostById(postId) ?: return
        val nextLiked = !post.isLikedByMe
        val nextCount = (post.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        dao.updateNeedPostLike(postId, nextLiked, nextCount)
    }

    suspend fun applyToNeedPost(
        post: NeedPostEntity,
        artisan: ArtisanEntity,
        proposedPriceFcfa: Int,
        message: String,
    ): NeedApplicationEntity {
        val app = NeedApplicationEntity(
            id = "APP-${UUID.randomUUID().toString().take(8)}",
            postId = post.id,
            artisanId = artisan.id,
            artisanName = artisan.name,
            artisanTrade = artisan.trade,
            artisanQuartier = artisan.quartier,
            artisanRating = artisan.ratingAvg,
            proposedPriceFcfa = proposedPriceFcfa.coerceAtLeast(500),
            message = message.trim().ifBlank { "Disponible pour intervenir selon votre horaire." },
            status = "pending",
        )
        dao.upsertNeedApplication(app)
        enqueueIfOffline("application", "Candidature envoyée sur ${post.title}", post.id)
        pushNotification(
            targetRole = UserRole.CLIENT,
            typeKey = "price_offer",
            title = "${artisan.name} s’est proposé !",
            body = "${post.title} · Offre : ${app.proposedPriceFcfa} FCFA",
            pushSystem = true,
        )
        return app
    }

    suspend fun acceptNeedApplication(applicationId: String): MissionEntity? {
        val app = dao.getNeedApplicationById(applicationId) ?: return null
        val post = dao.getNeedPostById(app.postId) ?: return null
        val count = dao.countMissions()
        val missionId = "BP-${1001 + count}"
        val now = System.currentTimeMillis()
        val mission = MissionEntity(
            id = missionId,
            clientName = post.authorName,
            artisanId = app.artisanId,
            artisanName = app.artisanName,
            artisanTrade = app.artisanTrade,
            artisanBaseRateFcfa = app.proposedPriceFcfa,
            agreedPriceFcfa = app.proposedPriceFcfa,
            description = "${post.title} — ${post.description}",
            scheduledDateTime = "À convenir dans le chat",
            quartier = post.authorQuartier,
            repere = post.authorRepere,
            urgency = post.urgency,
            budgetFcfa = post.budgetFcfa,
            statusCode = MissionStatus.ACCEPTEE.code,
            photoPathsCsv = post.photoPathsCsv,
            isMine = true,
            createdAt = now,
            expiresAt = now + BanguiReference.MISSION_EXPIRATION_MS,
        )
        dao.upsertMission(mission)
        dao.updateNeedApplicationStatus(app.id, "accepted")
        dao.declineOtherApplications(post.id, app.id)
        dao.updateNeedPostStatus(post.id, "assigned", missionId)
        pushNotification(
            targetRole = UserRole.ARTISAN,
            typeKey = "mission_status",
            title = "Candidature retenue ! ($missionId)",
            body = "${post.authorName} vous a choisi pour « ${post.title} ».",
            missionId = missionId,
            pushSystem = true,
        )
        return mission
    }

    private suspend fun pushNotification(
        targetRole: UserRole,
        typeKey: String,
        title: String,
        body: String,
        missionId: String? = null,
        artisanId: String? = null,
        pushSystem: Boolean = true,
    ) {
        dao.insertNotification(
            NotificationEntity(
                id = "notif-${UUID.randomUUID()}",
                targetRole = targetRole.key,
                typeKey = typeKey,
                title = title,
                body = body,
                relatedMissionId = missionId,
                relatedArtisanId = artisanId,
                isRead = false,
            )
        )
        if (pushSystem && targetRole != UserRole.ADMIN) {
            LocalNotificationHelper.showAlert(
                context = context,
                title = title,
                body = body,
                typeKey = typeKey,
                targetRole = targetRole.key,
                missionId = missionId,
            )
        }
    }

    suspend fun copyPhotoToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
            val dest = File(photosDir, "photo_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            dest.absolutePath
        }.getOrNull()
    }

    private fun currentTimeLabel(): String =
        SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date())
}

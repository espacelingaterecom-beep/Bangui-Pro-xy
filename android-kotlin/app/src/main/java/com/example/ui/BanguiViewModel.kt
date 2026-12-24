package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.ArtisanEntity
import com.example.data.ArtisanProfileInput
import com.example.data.BanguiDatabase
import com.example.data.BanguiReference
import com.example.data.BanguiRepository
import com.example.data.ChatMessageEntity
import com.example.data.FavoriteEntity
import com.example.data.MissionEntity
import com.example.data.MissionStatus
import com.example.data.NeedApplicationEntity
import com.example.data.NeedPostEntity
import com.example.data.NotificationEntity
import com.example.data.PendingActionEntity
import com.example.data.ReviewEntity
import com.example.data.SessionEntity
import com.example.data.SortMode
import com.example.data.SubscriptionTier
import com.example.data.ThemeMode
import com.example.data.UserRole
import com.example.data.ValidationStatus
import com.example.util.NetworkMonitor
import com.example.util.NetworkState
import com.example.util.PushPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppRoute {
    data object Portal : AppRoute
    data class RoleLogin(val role: UserRole) : AppRoute
    data object ClientSignup : AppRoute
    data object ClientFeed : AppRoute
    data object Directory : AppRoute
    data class ArtisanDetail(val artisanId: String) : AppRoute
    data class MissionRequest(val artisanId: String) : AppRoute
    data object ClientMissions : AppRoute
    data class MissionDetail(val missionId: String) : AppRoute
    data object ArtisanSignup : AppRoute
    data object ArtisanFeed : AppRoute
    data object ArtisanJobs : AppRoute
    data object AdminDashboard : AppRoute
    data object Notifications : AppRoute
    data object Inbox : AppRoute
    data class Chat(val missionId: String, val returnTo: AppRoute) : AppRoute
}

data class DirectoryFilters(
    val maxPriceFcfa: Int? = null,
    val minRating: Double = 0.0,
    val favoritesOnly: Boolean = false,
) {
    val activeCount: Int
        get() = listOf(maxPriceFcfa != null, minRating > 0.0, favoritesOnly).count { it }
}

data class BanguiUiState(
    val isReady: Boolean = false,
    val session: SessionEntity = SessionEntity(),
    val artisans: List<ArtisanEntity> = emptyList(),
    val missions: List<MissionEntity> = emptyList(),
    val messages: List<ChatMessageEntity> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val notifications: List<NotificationEntity> = emptyList(),
    val pendingActions: List<PendingActionEntity> = emptyList(),
    val needPosts: List<NeedPostEntity> = emptyList(),
    val needApplications: List<NeedApplicationEntity> = emptyList(),
    val networkState: NetworkState = NetworkState.ONLINE,
    val route: AppRoute = AppRoute.Portal,
    val previousRouteBeforeNotifs: AppRoute = AppRoute.Directory,
    val searchQuery: String = "",
    val selectedTrade: String = "",
    val sortMode: SortMode = SortMode.DISTANCE,
    val filters: DirectoryFilters = DirectoryFilters(),
    val selectedMapArtisanId: String? = null,
    val isOtpSent: Boolean = false,
    val pendingPhoneDigits: String = "",
    val feedbackMessage: String? = null,
) {
    val activeRole: UserRole
        get() = UserRole.fromKey(session.activeRole)

    val language: AppLanguage
        get() = AppLanguage.fromCode(session.languageCode)

    val themeMode: ThemeMode
        get() = ThemeMode.fromKey(session.themeMode)

    val pendingUnsyncedCount: Int
        get() = pendingActions.count { !it.isSynced }

    val myArtisan: ArtisanEntity?
        get() = session.myArtisanId?.let { id -> artisans.firstOrNull { it.id == id } }

    val hasClientProfile: Boolean
        get() = session.clientName.isNotBlank() && session.clientQuartier.isNotBlank()

    fun isFavorite(artisanId: String): Boolean = artisanId in favoriteIds

    fun distanceFor(artisan: ArtisanEntity): Double {
        val origin = session.clientQuartier.ifBlank { "Miskine" }
        return BanguiReference.distanceKm(origin, artisan.quartier)
    }

    val filteredArtisans: List<ArtisanEntity>
        get() {
            val q = BanguiReference.normalizeForSearch(searchQuery)
            val userQuartier = session.clientQuartier.ifBlank { "Miskine" }
            return artisans
                .filter { it.isAvailable && it.validation == ValidationStatus.APPROVED }
                .filter { selectedTrade.isBlank() || it.trade == selectedTrade }
                .filter { !filters.favoritesOnly || it.id in favoriteIds }
                .filter { filters.maxPriceFcfa == null || it.baseRateFcfa <= filters.maxPriceFcfa }
                .filter { filters.minRating <= 0.0 || it.ratingAvg >= filters.minRating }
                .filter {
                    if (q.isEmpty()) true
                    else {
                        val sectorLabel = BanguiReference.sectorForTrade(it.trade)?.label.orEmpty()
                        BanguiReference.normalizeForSearch(it.name).contains(q) ||
                            BanguiReference.normalizeForSearch(it.trade).contains(q) ||
                            BanguiReference.normalizeForSearch(it.quartier).contains(q) ||
                            BanguiReference.normalizeForSearch(sectorLabel).contains(q) ||
                            it.specialties.any { s -> BanguiReference.normalizeForSearch(s).contains(q) } ||
                            BanguiReference.normalizeForSearch(BanguiReference.categoryLabelFor(it.trade)).contains(q)
                    }
                }
                .sortedByDescending { artisan ->
                    BanguiReference.artisanRankingScore(artisan, userQuartier, sortMode)
                }
        }

    val clientMissions: List<MissionEntity>
        get() = missions.filter { it.isMine }

    fun missionsForRole(role: UserRole): List<MissionEntity> =
        if (role == UserRole.CLIENT) clientMissions else missions

    fun unreadCountForMission(missionId: String, role: UserRole): Int =
        if (role == UserRole.ADMIN) 0
        else messages.count { it.missionId == missionId && it.senderRole != role.key && !it.isRead }

    fun totalUnreadForRole(role: UserRole): Int {
        if (role == UserRole.ADMIN) return 0
        val ids = missionsForRole(role).map { it.id }.toSet()
        return messages.count { it.missionId in ids && it.senderRole != role.key && !it.isRead }
    }

    val adminPendingCount: Int
        get() = artisans.count { it.validation == ValidationStatus.PENDING } +
            reviews.count { it.isFlagged && !it.isHidden }

    fun notificationsForRole(role: UserRole): List<NotificationEntity> =
        notifications.filter { it.targetRole == role.key }

    fun unreadNotificationsForRole(role: UserRole): Int =
        notifications.count { it.targetRole == role.key && !it.isRead }

    fun messagesForMission(missionId: String): List<ChatMessageEntity> =
        messages.filter { it.missionId == missionId }

    fun applicationsForPost(postId: String): List<NeedApplicationEntity> {
        val post = needPosts.firstOrNull { it.id == postId }
        val postQuartier = post?.authorQuartier ?: session.clientQuartier.ifBlank { "Miskine" }
        return needApplications
            .filter { it.postId == postId }
            .sortedByDescending { app ->
                val artisan = artisans.firstOrNull { it.id == app.artisanId }
                val tierBonus = when (artisan?.effectiveTier) {
                    SubscriptionTier.CERTIFIED -> 1000.0
                    SubscriptionTier.BOOST -> 500.0
                    else -> 0.0
                }
                val ratingBonus = (artisan?.ratingAvg ?: app.artisanRating) * 15.0
                val dist = BanguiReference.distanceKm(postQuartier, app.artisanQuartier)
                val proxBonus = kotlin.math.max(0.0, 25.0 - dist * 3.0)
                val acceptedBonus = if (app.status == "accepted") 2000.0 else 0.0
                acceptedBonus + tierBonus + ratingBonus + proxBonus
            }
    }

    fun artisanForId(artisanId: String): ArtisanEntity? =
        artisans.firstOrNull { it.id == artisanId }

    fun rankedOpenNeedsForArtisan(artisan: ArtisanEntity): List<NeedPostEntity> =
        needPosts
            .filter { it.isOpen }
            .sortedByDescending { BanguiReference.needPostMatchScore(it, artisan) }

    fun reviewsForArtisan(artisanId: String): List<ReviewEntity> {
        val artisan = artisans.firstOrNull { it.id == artisanId }
        val real = reviews.filter { it.artisanId == artisanId && !it.isSample && !it.isHidden }
        return if (artisan?.isUserOwned == true) {
            real
        } else {
            real + reviews.filter { it.artisanId == artisanId && it.isSample && !it.isHidden }
        }
    }
}

private data class LocalNavState(
    val isReady: Boolean = false,
    val route: AppRoute = AppRoute.Portal,
    val previousRouteBeforeNotifs: AppRoute = AppRoute.Directory,
    val lastPublicRouteBeforeAdmin: AppRoute = AppRoute.Directory,
    val isAdminModeActive: Boolean = false,
    val searchQuery: String = "",
    val selectedTrade: String = "",
    val sortMode: SortMode = SortMode.DISTANCE,
    val filters: DirectoryFilters = DirectoryFilters(),
    val selectedMapArtisanId: String? = null,
    val isOtpSent: Boolean = false,
    val pendingPhoneDigits: String = "",
    val feedbackMessage: String? = null,
)

class BanguiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BanguiRepository(
        context = application,
        dao = BanguiDatabase.getInstance(application).dao(),
    )

    private val localNav = MutableStateFlow(LocalNavState())
    private val logoTapTimestamps = ArrayDeque<Long>()

    fun onLogoTap() {
        val now = System.currentTimeMillis()
        while (logoTapTimestamps.isNotEmpty() && now - logoTapTimestamps.first() > 2_500L) {
            logoTapTimestamps.removeFirst()
        }
        logoTapTimestamps.addLast(now)
        if (logoTapTimestamps.size >= 5) {
            logoTapTimestamps.clear()
            val currentRoute = localNav.value.route
            val fallback = if (currentRoute == AppRoute.AdminDashboard || currentRoute == AppRoute.Notifications) {
                localNav.value.lastPublicRouteBeforeAdmin
            } else {
                currentRoute
            }
            localNav.update {
                it.copy(
                    isAdminModeActive = true,
                    lastPublicRouteBeforeAdmin = fallback,
                    route = AppRoute.AdminDashboard,
                    feedbackMessage = "Mode Admin ouvert.",
                )
            }
        }
    }

    fun exitAdmin() {
        logoTapTimestamps.clear()
        val s = uiState.value.session
        val fallback = localNav.value.lastPublicRouteBeforeAdmin
        val dest = when {
            fallback != AppRoute.AdminDashboard && fallback != AppRoute.Notifications -> fallback
            !s.isLoggedIn -> AppRoute.Portal
            s.activeRole == UserRole.ARTISAN.key ->
                if (s.myArtisanId != null) AppRoute.ArtisanFeed else AppRoute.ArtisanSignup
            else ->
                if (s.clientName.isNotBlank() && s.clientQuartier.isNotBlank()) AppRoute.Directory else AppRoute.ClientSignup
        }
        localNav.update {
            it.copy(
                isAdminModeActive = false,
                route = dest,
            )
        }
    }

    private val coreDbFlow = combine(
        repository.sessionFlow,
        repository.artisansFlow,
        repository.missionsFlow,
        repository.allMessagesFlow,
        repository.allReviewsFlow,
    ) { session, artisans, missions, messages, reviews ->
        CoreSnapshot(
            session = session ?: SessionEntity(),
            artisans = artisans,
            missions = missions,
            messages = messages,
            reviews = reviews,
        )
    }

    private val extraDbFlow = combine(
        repository.favoritesFlow,
        repository.notificationsFlow,
        repository.pendingActionsFlow,
        NetworkMonitor.observe(application),
        combine(repository.needPostsFlow, repository.needApplicationsFlow) { posts, apps -> posts to apps },
    ) { favorites, notifications, pendingActions, networkState, social ->
        ExtraSnapshot(
            favoriteIds = favorites.map { it.artisanId }.toSet(),
            notifications = notifications,
            pendingActions = pendingActions,
            networkState = networkState,
            needPosts = social.first,
            needApplications = social.second,
        )
    }

    val uiState: StateFlow<BanguiUiState> = combine(
        coreDbFlow,
        extraDbFlow,
        localNav,
    ) { core, extra, nav ->
        BanguiUiState(
            isReady = nav.isReady,
            session = core.session,
            artisans = core.artisans,
            missions = core.missions,
            messages = core.messages,
            reviews = core.reviews,
            favoriteIds = extra.favoriteIds,
            notifications = extra.notifications,
            pendingActions = extra.pendingActions,
            needPosts = extra.needPosts,
            needApplications = extra.needApplications,
            networkState = extra.networkState,
            route = nav.route,
            previousRouteBeforeNotifs = nav.previousRouteBeforeNotifs,
            searchQuery = nav.searchQuery,
            selectedTrade = nav.selectedTrade,
            sortMode = nav.sortMode,
            filters = nav.filters,
            selectedMapArtisanId = nav.selectedMapArtisanId,
            isOtpSent = nav.isOtpSent,
            pendingPhoneDigits = nav.pendingPhoneDigits,
            feedbackMessage = nav.feedbackMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BanguiUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.sessionFlow.collect { session ->
                if (!localNav.value.isReady && session != null) {
                    val initialRoute = resolveHomeRoute(session)
                    localNav.update {
                        it.copy(
                            isReady = true,
                            route = initialRoute,
                            selectedTrade = if (session.activeRole == UserRole.CLIENT.key) session.clientFrequentNeed else "",
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            var wasOffline = false
            NetworkMonitor.observe(application).collect { state ->
                if (wasOffline && state == NetworkState.ONLINE && uiState.value.pendingUnsyncedCount > 0) {
                    repository.syncPendingActions()
                    localNav.update { it.copy(feedbackMessage = "Connexion rétablie : file locale synchronisée.") }
                }
                wasOffline = state == NetworkState.OFFLINE
            }
        }
    }

    private fun resolveHomeRoute(session: SessionEntity): AppRoute {
        if (!session.isLoggedIn) return AppRoute.Portal
        // Never restore Admin automatically on launch — Admin stays hidden until unlocked.
        return when (UserRole.fromKey(session.activeRole)) {
            UserRole.ARTISAN -> if (session.myArtisanId != null) AppRoute.ArtisanFeed else AppRoute.ArtisanSignup
            UserRole.CLIENT, UserRole.ADMIN -> if (session.clientName.isNotBlank() && session.clientQuartier.isNotBlank()) {
                AppRoute.Directory
            } else {
                AppRoute.ClientSignup
            }
        }
    }

    fun navigateTo(route: AppRoute) {
        viewModelScope.launch { repository.checkAndExpireMissions() }
        localNav.update { it.copy(route = route) }
    }

    fun openNotifications() {
        val current = localNav.value.route
        val fallback = if (current == AppRoute.Notifications) localNav.value.previousRouteBeforeNotifs else current
        localNav.update {
            it.copy(
                previousRouteBeforeNotifs = fallback,
                route = AppRoute.Notifications,
            )
        }
    }

    fun goBack() {
        val current = uiState.value
        if (current.route == AppRoute.AdminDashboard) {
            exitAdmin()
            return
        }
        val next = when (val r = current.route) {
            AppRoute.Portal -> AppRoute.Portal
            is AppRoute.RoleLogin -> AppRoute.Portal
            AppRoute.ClientSignup -> if (current.hasClientProfile) AppRoute.Directory else AppRoute.Portal
            AppRoute.ClientFeed -> AppRoute.Directory
            AppRoute.Directory -> AppRoute.Directory
            is AppRoute.ArtisanDetail -> AppRoute.Directory
            is AppRoute.MissionRequest -> AppRoute.ArtisanDetail(r.artisanId)
            AppRoute.ClientMissions -> AppRoute.Directory
            is AppRoute.MissionDetail -> if (current.activeRole == UserRole.CLIENT) AppRoute.ClientMissions else AppRoute.ArtisanJobs
            AppRoute.ArtisanSignup -> if (current.myArtisan != null) AppRoute.ArtisanFeed else AppRoute.Portal
            AppRoute.ArtisanFeed -> AppRoute.ArtisanFeed
            AppRoute.ArtisanJobs -> AppRoute.ArtisanFeed
            AppRoute.AdminDashboard -> AppRoute.Directory
            AppRoute.Notifications -> current.previousRouteBeforeNotifs
            AppRoute.Inbox -> if (current.activeRole == UserRole.CLIENT) AppRoute.Directory else AppRoute.ArtisanFeed
            is AppRoute.Chat -> r.returnTo
        }
        localNav.update { it.copy(route = next) }
    }

    fun toggleLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }

    fun requestOtp(phoneDigits: String) {
        localNav.update {
            it.copy(
                isOtpSent = true,
                pendingPhoneDigits = phoneDigits,
            )
        }
    }

    fun resetOtp() {
        localNav.update { it.copy(isOtpSent = false) }
    }

    fun completeOtpLogin(role: UserRole) {
        val publicRole = if (role == UserRole.ADMIN) UserRole.CLIENT else role
        logoTapTimestamps.clear()
        viewModelScope.launch {
            val phone = "+236 ${localNav.value.pendingPhoneDigits.chunked(2).joinToString(" ")}"
            repository.login(phone, publicRole)
            val s = uiState.value.session
            val dest = when (publicRole) {
                UserRole.CLIENT, UserRole.ADMIN -> if (s.clientName.isNotBlank() && s.clientQuartier.isNotBlank()) AppRoute.Directory else AppRoute.ClientSignup
                UserRole.ARTISAN -> if (s.myArtisanId != null) AppRoute.ArtisanFeed else AppRoute.ArtisanSignup
            }
            localNav.update {
                it.copy(
                    isAdminModeActive = false,
                    isOtpSent = false,
                    route = dest,
                    selectedTrade = if (publicRole == UserRole.CLIENT) s.clientFrequentNeed else "",
                )
            }
        }
    }

    fun openRoleLogin(role: UserRole) {
        val publicRole = if (role == UserRole.ADMIN) UserRole.CLIENT else role
        logoTapTimestamps.clear()
        localNav.update {
            it.copy(
                isOtpSent = false,
                route = AppRoute.RoleLogin(publicRole),
            )
        }
    }

    fun backToPortal() {
        logoTapTimestamps.clear()
        localNav.update {
            it.copy(
                isOtpSent = false,
                pendingPhoneDigits = "",
                route = AppRoute.Portal,
            )
        }
    }

    fun logout() {
        logoTapTimestamps.clear()
        viewModelScope.launch {
            repository.logout()
            localNav.update {
                it.copy(
                    isAdminModeActive = false,
                    isOtpSent = false,
                    pendingPhoneDigits = "",
                    route = AppRoute.Portal,
                )
            }
        }
    }

    // Cross-space switching is strictly disabled; users must log out back to the Portal.
    fun switchRole(@Suppress("UNUSED_PARAMETER") role: UserRole) = Unit

    fun updateSearchQuery(query: String) {
        localNav.update { it.copy(searchQuery = query) }
    }

    fun selectTradeFilter(trade: String) {
        localNav.update { it.copy(selectedTrade = trade, selectedMapArtisanId = null) }
    }

    fun selectSortMode(mode: SortMode) {
        localNav.update { it.copy(sortMode = mode) }
    }

    fun updateFilters(filters: DirectoryFilters) {
        localNav.update { it.copy(filters = filters, selectedMapArtisanId = null) }
    }

    fun resetFilters() {
        localNav.update {
            it.copy(
                filters = DirectoryFilters(),
                selectedTrade = "",
                searchQuery = "",
                selectedMapArtisanId = null,
            )
        }
    }

    fun selectMapArtisan(artisanId: String?) {
        localNav.update { it.copy(selectedMapArtisanId = artisanId) }
    }

    fun toggleFavorite(artisanId: String) {
        val wasFav = artisanId in uiState.value.favoriteIds
        viewModelScope.launch {
            repository.toggleFavorite(artisanId)
            localNav.update {
                it.copy(feedbackMessage = if (wasFav) "Retiré des favoris." else "Ajouté aux favoris.")
            }
        }
    }

    fun saveClientProfile(
        name: String,
        quartier: String,
        repere: String,
        frequentNeed: String,
    ) {
        viewModelScope.launch {
            repository.saveClientProfile(name, quartier, repere, frequentNeed)
            localNav.update {
                it.copy(
                    selectedTrade = frequentNeed,
                    route = AppRoute.Directory,
                    feedbackMessage = "Profil client enregistré.",
                )
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun showFeedback(message: String) {
        localNav.update { it.copy(feedbackMessage = message) }
    }

    fun syncPendingActions() {
        viewModelScope.launch {
            repository.syncPendingActions()
            localNav.update { it.copy(feedbackMessage = "File locale marquée comme synchronisée.") }
        }
    }

    fun clearSyncedPendingActions() {
        viewModelScope.launch {
            repository.clearSyncedPendingActions()
        }
    }

    fun addMissionAfterPhotos(missionId: String, uris: List<Uri>) {
        viewModelScope.launch {
            val saved = uris.take(3).mapNotNull { repository.copyPhotoToInternalStorage(it) }
            if (saved.isNotEmpty()) {
                repository.addMissionAfterPhotos(missionId, saved)
                localNav.update { it.copy(feedbackMessage = "Photo(s) après intervention ajoutée(s).") }
            }
        }
    }

    fun createNeedPost(
        trade: String,
        title: String,
        description: String,
        quartier: String,
        repere: String,
        urgency: String,
        budgetFcfa: Int?,
        photos: List<String>,
    ) {
        val s = uiState.value.session
        viewModelScope.launch {
            repository.createNeedPost(
                authorName = s.clientName,
                authorQuartier = quartier.ifBlank { s.clientQuartier },
                authorRepere = repere.ifBlank { s.clientRepere },
                trade = trade,
                title = title,
                description = description,
                budgetFcfa = budgetFcfa,
                urgency = urgency,
                photoPaths = photos,
            )
            localNav.update { it.copy(feedbackMessage = "Besoin publié ! Les artisans $trade sont notifiés.") }
        }
    }

    fun toggleNeedPostLike(postId: String) {
        viewModelScope.launch { repository.toggleNeedPostLike(postId) }
    }

    fun subscribeToNeedPost(post: NeedPostEntity, proposedPriceFcfa: Int, message: String) {
        val artisan = uiState.value.myArtisan ?: return
        viewModelScope.launch {
            repository.applyToNeedPost(post, artisan, proposedPriceFcfa, message)
            localNav.update { it.copy(feedbackMessage = "Proposition envoyée à ${post.authorName} !") }
        }
    }

    fun chooseNeedApplicant(applicationId: String) {
        viewModelScope.launch {
            val mission = repository.acceptNeedApplication(applicationId)
            if (mission != null) {
                localNav.update {
                    it.copy(
                        route = AppRoute.MissionDetail(mission.id),
                        feedbackMessage = "${mission.artisanName} choisi — mission ${mission.id} créée !",
                    )
                }
            }
        }
    }

    fun copySinglePhoto(uri: Uri, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            onResult(repository.copyPhotoToInternalStorage(uri))
        }
    }

    fun saveArtisanProfile(input: ArtisanProfileInput) {
        val isNew = uiState.value.myArtisan == null
        viewModelScope.launch {
            repository.saveArtisanProfile(input)
            localNav.update {
                it.copy(
                    route = AppRoute.ArtisanJobs,
                    feedbackMessage = if (isNew) {
                        "Dossier soumis — vérification en cours."
                    } else {
                        "Dossier artisan mis à jour."
                    },
                )
            }
        }
    }

    fun toggleAvailability() {
        val my = uiState.value.myArtisan ?: return
        viewModelScope.launch {
            repository.toggleArtisanAvailability(my.id, !my.isAvailable)
            localNav.update {
                it.copy(
                    feedbackMessage = if (!my.isAvailable) "Vous êtes maintenant disponible." else "Vous êtes indiqué indisponible.",
                )
            }
        }
    }

    fun setArtisanValidation(artisanId: String, status: ValidationStatus) {
        viewModelScope.launch {
            repository.setArtisanValidation(artisanId, status)
            localNav.update {
                it.copy(
                    feedbackMessage = if (status == ValidationStatus.APPROVED) {
                        "Artisan validé et visible dans l’annuaire."
                    } else {
                        "Artisan suspendu de l’annuaire."
                    },
                )
            }
        }
    }

    fun subscribeArtisanPlan(tier: SubscriptionTier, paymentMethod: String, paymentRef: String) {
        val artisan = uiState.value.myArtisan ?: return
        viewModelScope.launch {
            repository.activateArtisanSubscription(artisan.id, tier, paymentMethod, paymentRef)
            localNav.update {
                it.copy(
                    feedbackMessage = when (tier) {
                        SubscriptionTier.CERTIFIED -> "Félicitations ! Votre badge Certifié Pro est actif."
                        SubscriptionTier.BOOST -> "Votre profil est maintenant mis en avant (Pro Boost)."
                        SubscriptionTier.FREE -> "Abonnement revenu au niveau gratuit."
                    }
                )
            }
        }
    }

    fun adminSetArtisanSubscription(artisanId: String, tier: SubscriptionTier) {
        viewModelScope.launch {
            repository.setArtisanSubscriptionByAdmin(artisanId, tier)
            localNav.update {
                it.copy(feedbackMessage = "Niveau de visibilité mis à jour : ${tier.label}.")
            }
        }
    }

    fun flagReview(reviewId: String, reason: String) {
        viewModelScope.launch {
            repository.flagReview(reviewId, reason)
            localNav.update { it.copy(feedbackMessage = "Merci, cet avis a été signalé.") }
        }
    }

    fun setReviewHidden(reviewId: String, hidden: Boolean) {
        viewModelScope.launch {
            repository.setReviewHidden(reviewId, hidden)
            localNav.update {
                it.copy(feedbackMessage = if (hidden) "Avis masqué et note recalculée." else "Avis rétabli.")
            }
        }
    }

    fun createMission(
        artisan: ArtisanEntity,
        description: String,
        scheduledDateTime: String,
        quartier: String,
        repere: String,
        urgency: String,
        budgetFcfa: Int?,
        photoPaths: List<String>,
    ) {
        val clientName = uiState.value.session.clientName.ifBlank { "Client" }
        viewModelScope.launch {
            val mission = repository.createMission(
                clientName = clientName,
                artisan = artisan,
                description = description,
                scheduledDateTime = scheduledDateTime,
                quartier = quartier,
                repere = repere,
                urgency = urgency,
                budgetFcfa = budgetFcfa,
                photoPaths = photoPaths,
            )
            localNav.update {
                it.copy(
                    route = AppRoute.MissionDetail(mission.id),
                    feedbackMessage = "Demande envoyée à ${artisan.name}.",
                )
            }
        }
    }

    fun updateMissionStatus(missionId: String, status: MissionStatus) {
        viewModelScope.launch {
            repository.updateMissionStatus(missionId, status)
        }
    }

    fun declarePayment(missionId: String, method: String, reference: String) {
        viewModelScope.launch {
            repository.declarePayment(missionId, method, reference)
            localNav.update { it.copy(feedbackMessage = "Paiement déclaré ($method).") }
        }
    }

    fun confirmPayment(missionId: String) {
        viewModelScope.launch {
            repository.confirmPayment(missionId)
            localNav.update { it.copy(feedbackMessage = "Réception confirmée, reçu émis.") }
        }
    }

    fun rejectPayment(missionId: String) {
        viewModelScope.launch {
            repository.rejectPayment(missionId)
            localNav.update { it.copy(feedbackMessage = "Paiement signalé comme non reçu.") }
        }
    }

    fun submitReview(missionId: String, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.submitReview(missionId, rating, comment)
            localNav.update { it.copy(feedbackMessage = "Merci pour votre avis !") }
        }
    }

    fun openChat(missionId: String, returnTo: AppRoute) {
        val role = uiState.value.activeRole
        localNav.update { it.copy(route = AppRoute.Chat(missionId, returnTo)) }
        viewModelScope.launch {
            repository.markMissionMessagesRead(missionId, role)
        }
    }

    fun markChatRead(missionId: String) {
        val role = uiState.value.activeRole
        viewModelScope.launch {
            repository.markMissionMessagesRead(missionId, role)
        }
    }

    fun sendTextMessage(missionId: String, text: String) {
        val role = uiState.value.activeRole
        viewModelScope.launch {
            repository.sendTextMessage(missionId, role, text)
        }
    }

    fun sendPriceOffer(missionId: String, amountFcfa: Int) {
        viewModelScope.launch {
            repository.sendPriceOffer(missionId, amountFcfa)
        }
    }

    fun respondToOffer(missionId: String, messageId: String, accept: Boolean, amountFcfa: Int) {
        viewModelScope.launch {
            repository.respondToOffer(missionId, messageId, accept, amountFcfa)
        }
    }

    fun markNotificationRead(notif: NotificationEntity) {
        viewModelScope.launch {
            repository.markNotificationRead(notif.id)
        }
        when {
            notif.targetRole == UserRole.ADMIN.key -> navigateTo(AppRoute.AdminDashboard)
            notif.relatedMissionId != null && uiState.value.activeRole == UserRole.CLIENT ->
                navigateTo(AppRoute.MissionDetail(notif.relatedMissionId))
            notif.relatedMissionId != null && uiState.value.activeRole == UserRole.ARTISAN ->
                navigateTo(AppRoute.ArtisanJobs)
            else -> goBack()
        }
    }

    fun markAllNotificationsRead() {
        val role = if (localNav.value.isAdminModeActive) UserRole.ADMIN else uiState.value.activeRole
        viewModelScope.launch {
            repository.markAllNotificationsRead(role)
        }
    }

    fun activeNotificationRole(): UserRole =
        if (localNav.value.isAdminModeActive || localNav.value.route == AppRoute.AdminDashboard) {
            UserRole.ADMIN
        } else {
            uiState.value.activeRole
        }

    fun openFromPush(payload: PushPayload) {
        val targetRole = UserRole.fromKey(payload.targetRole)
        // Never allow a push intent to bypass the 5-tap hidden Admin gate
        if (targetRole == UserRole.ADMIN && !localNav.value.isAdminModeActive) {
            return
        }
        val currentSession = uiState.value.session
        if (!currentSession.isLoggedIn) return

        val missionId = payload.missionId
        when {
            targetRole == UserRole.ADMIN -> navigateTo(AppRoute.AdminDashboard)
            uiState.value.activeRole != targetRole -> {
                showFeedback("Cette alerte concerne l’espace ${targetRole.label}. Déconnectez-vous pour y accéder.")
            }
            missionId != null && (payload.typeKey == "chat_message" || payload.typeKey == "price_offer") -> {
                val fallback = if (targetRole == UserRole.CLIENT) AppRoute.MissionDetail(missionId) else AppRoute.ArtisanJobs
                openChat(missionId, fallback)
            }
            missionId != null && targetRole == UserRole.CLIENT -> navigateTo(AppRoute.MissionDetail(missionId))
            missionId != null && targetRole == UserRole.ARTISAN -> navigateTo(AppRoute.ArtisanJobs)
            else -> openNotifications()
        }
    }

    fun addPickedPhotos(uris: List<Uri>, maxCount: Int = 3, currentPaths: List<String>, onResult: (List<String>) -> Unit) {
        val remaining = (maxCount - currentPaths.size).coerceAtLeast(0)
        if (remaining == 0) return
        viewModelScope.launch {
            val saved = uris.take(remaining).mapNotNull { repository.copyPhotoToInternalStorage(it) }
            onResult(currentPaths + saved)
        }
    }

    fun sendPickedPhotoMessage(missionId: String, uri: Uri) {
        val role = uiState.value.activeRole
        viewModelScope.launch {
            val localPath = repository.copyPhotoToInternalStorage(uri)
            if (localPath != null) {
                repository.sendImageMessage(missionId, role, localPath)
            }
        }
    }

    fun consumeFeedback() {
        localNav.update { it.copy(feedbackMessage = null) }
    }

    private data class CoreSnapshot(
        val session: SessionEntity,
        val artisans: List<ArtisanEntity>,
        val missions: List<MissionEntity>,
        val messages: List<ChatMessageEntity>,
        val reviews: List<ReviewEntity>,
    )

    private data class ExtraSnapshot(
        val favoriteIds: Set<String>,
        val notifications: List<NotificationEntity>,
        val pendingActions: List<PendingActionEntity>,
        val networkState: NetworkState,
        val needPosts: List<NeedPostEntity>,
        val needApplications: List<NeedApplicationEntity>,
    )
}

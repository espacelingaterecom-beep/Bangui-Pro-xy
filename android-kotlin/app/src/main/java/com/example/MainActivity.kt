package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.HomeRepairService
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MissionStatus
import com.example.data.ThemeMode
import com.example.data.UserRole
import com.example.ui.AppRoute
import com.example.ui.BanguiUiState
import com.example.ui.BanguiViewModel
import com.example.ui.LocalAppStrings
import com.example.ui.components.ActiveSpaceBadge
import com.example.ui.components.BanguiPinLogo
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.NetworkStatusBanner
import com.example.ui.components.OfflineQueueBottomSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ArtisanDetailScreen
import com.example.ui.screens.ArtisanFeedScreen
import com.example.ui.screens.ArtisanJobsScreen
import com.example.ui.screens.ArtisanSignupScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CommunityFeed
import com.example.ui.screens.ProfilePage
import com.example.ui.screens.TwoTabs
import com.example.data.ValidationStatus
import com.example.ui.screens.ClientFeedScreen
import com.example.ui.screens.ClientMissionsScreen
import com.example.ui.screens.ClientSignupScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.MissionDetailScreen
import com.example.ui.screens.MissionRequestScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PortalScreen
import com.example.ui.screens.RoleLoginScreen
import com.example.ui.stringsFor
import com.example.ui.theme.BanguiProxyTheme
import com.example.util.LocalNotificationHelper
import com.example.util.PushPayload

class MainActivity : ComponentActivity() {
    private var pendingPushPayload by mutableStateOf<PushPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocalNotificationHelper.ensureChannel(this)
        handlePushIntent(intent)
        enableEdgeToEdge()
        setContent {
            val vm: BanguiViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (state.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            BanguiProxyTheme(darkTheme = darkTheme) {
                BanguiProxyApp(
                    state = state,
                    viewModel = vm,
                    pendingPushPayload = pendingPushPayload,
                    onConsumePushPayload = { pendingPushPayload = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handlePushIntent(intent)
    }

    private fun handlePushIntent(intent: Intent?) {
        val payload = LocalNotificationHelper.extractPayload(intent)
        if (payload != null) {
            pendingPushPayload = payload
            LocalNotificationHelper.clearPayload(intent)
        }
    }
}

private data class NavItemSpec(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0,
    val testTag: String,
)

@Composable
private fun BanguiProxyApp(
    state: BanguiUiState,
    viewModel: BanguiViewModel,
    pendingPushPayload: PushPayload? = null,
    onConsumePushPayload: () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val appStrings = remember(state.language) { stringsFor(state.language) }
    var showOfflineSheet by remember { mutableStateOf(false) }

    LaunchedEffect(state.isReady, pendingPushPayload) {
        if (state.isReady && pendingPushPayload != null) {
            viewModel.openFromPush(pendingPushPayload)
            onConsumePushPayload()
        }
    }

    LaunchedEffect(state.feedbackMessage) {
        state.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeFeedback()
        }
    }

    CompositionLocalProvider(LocalAppStrings provides appStrings) {
        if (!state.isReady) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    BanguiPinLogo(width = 76.dp)
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            return@CompositionLocalProvider
        }

        if (state.route == AppRoute.Portal) {
            PortalScreen(
                language = state.language,
                onSelectLanguage = viewModel::toggleLanguage,
                onChooseClient = { viewModel.openRoleLogin(UserRole.CLIENT) },
                onChooseArtisan = { viewModel.openRoleLogin(UserRole.ARTISAN) },
                onLogoTap = viewModel::onLogoTap,
            )
            return@CompositionLocalProvider
        }

        val loginRoute = state.route
        if (loginRoute is AppRoute.RoleLogin) {
            RoleLoginScreen(
                targetRole = loginRoute.role,
                language = state.language,
                isOtpSent = state.isOtpSent,
                pendingPhoneDigits = state.pendingPhoneDigits,
                onSelectLanguage = viewModel::toggleLanguage,
                onRequestOtp = viewModel::requestOtp,
                onVerifyOtp = viewModel::completeOtpLogin,
                onResetOtp = viewModel::resetOtp,
                onBackToPortal = viewModel::backToPortal,
                onLogoTap = viewModel::onLogoTap,
            )
            return@CompositionLocalProvider
        }

        val clientUnread = state.totalUnreadForRole(UserRole.CLIENT)
        val artisanUnread = state.totalUnreadForRole(UserRole.ARTISAN)
        val publicRole = if (state.activeRole == UserRole.ADMIN) UserRole.CLIENT else state.activeRole
        val notifUnread = state.unreadNotificationsForRole(publicRole)
        val hidePublicChrome = state.route is AppRoute.Chat ||
            state.route == AppRoute.Notifications ||
            state.route == AppRoute.AdminDashboard

        val navItems = when (publicRole) {
            UserRole.CLIENT -> listOf(
                NavItemSpec(
                    route = AppRoute.ClientFeed,
                    label = appStrings.navFeed,
                    selectedIcon = Icons.Filled.DynamicFeed,
                    unselectedIcon = Icons.Outlined.DynamicFeed,
                    testTag = "nav_feed",
                ),
                NavItemSpec(
                    route = AppRoute.Directory,
                    label = appStrings.navArtisans,
                    selectedIcon = Icons.Filled.HomeRepairService,
                    unselectedIcon = Icons.Outlined.HomeRepairService,
                    testTag = "nav_artisans",
                ),
                NavItemSpec(
                    route = AppRoute.ClientMissions,
                    label = appStrings.navMissions,
                    selectedIcon = Icons.Filled.Assignment,
                    unselectedIcon = Icons.Outlined.Assignment,
                    testTag = "nav_missions",
                ),
                NavItemSpec(
                    route = AppRoute.Inbox,
                    label = appStrings.navMessages,
                    selectedIcon = Icons.AutoMirrored.Filled.Chat,
                    unselectedIcon = Icons.AutoMirrored.Outlined.Chat,
                    badgeCount = clientUnread,
                    testTag = "nav_messages",
                ),
                NavItemSpec(
                    route = AppRoute.ClientSignup,
                    label = appStrings.navProfile,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    testTag = "nav_profile",
                ),
            )

            UserRole.ARTISAN -> listOf(
                NavItemSpec(
                    route = AppRoute.ArtisanFeed,
                    label = appStrings.navFeed,
                    selectedIcon = Icons.Filled.DynamicFeed,
                    unselectedIcon = Icons.Outlined.DynamicFeed,
                    testTag = "nav_artisan_feed",
                ),
                NavItemSpec(
                    route = AppRoute.ArtisanJobs,
                    label = appStrings.navMissions,
                    selectedIcon = Icons.Filled.Assignment,
                    unselectedIcon = Icons.Outlined.Assignment,
                    testTag = "nav_artisan_jobs",
                ),
                NavItemSpec(
                    route = AppRoute.Inbox,
                    label = appStrings.navMessages,
                    selectedIcon = Icons.AutoMirrored.Filled.Chat,
                    unselectedIcon = Icons.AutoMirrored.Outlined.Chat,
                    badgeCount = artisanUnread,
                    testTag = "nav_artisan_messages",
                ),
                NavItemSpec(
                    route = AppRoute.ArtisanSignup,
                    label = appStrings.navProfile,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    testTag = "nav_artisan_profile",
                ),
            )

            UserRole.ADMIN -> emptyList()
        }

        val selectedTabRoute = when (state.route) {
            is AppRoute.ArtisanDetail, is AppRoute.MissionRequest -> AppRoute.Directory
            is AppRoute.MissionDetail -> if (state.activeRole == UserRole.CLIENT) AppRoute.ClientMissions else AppRoute.ArtisanJobs
            is AppRoute.Chat -> AppRoute.Inbox
            else -> state.route
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (!hidePublicChrome) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            tonalElevation = 1.dp,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        BanguiPinLogo(
                                            width = 28.dp,
                                            modifier = Modifier
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null,
                                                    onClick = viewModel::onLogoTap,
                                                )
                                                .testTag("topbar_logo"),
                                        )
                                        Text(
                                            text = appStrings.appTitle,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        ActiveSpaceBadge(role = publicRole)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        LanguageToggleChip(
                                            current = state.language,
                                            onSelect = viewModel::toggleLanguage,
                                        )
                                        IconButton(
                                            onClick = viewModel::openNotifications,
                                            modifier = Modifier.testTag("notifications_bell_button"),
                                        ) {
                                            BadgedBox(
                                                badge = {
                                                    if (notifUnread > 0) {
                                                        Badge { Text(notifUnread.toString()) }
                                                    }
                                                },
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Notifications,
                                                    contentDescription = appStrings.notifications,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                    }
                                }
                                NetworkStatusBanner(
                                    networkState = state.networkState,
                                    pendingCount = state.pendingUnsyncedCount,
                                    onClick = { showOfflineSheet = true },
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!useRail && !hidePublicChrome && navItems.size > 1) {
                        NavigationBar(windowInsets = WindowInsets.navigationBars) {
                            navItems.forEach { item ->
                                val selected = selectedTabRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.route) },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (item.badgeCount > 0) {
                                                    Badge { Text(item.badgeCount.toString()) }
                                                }
                                            },
                                        ) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        }
                                    },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag(item.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail && !hidePublicChrome && navItems.size > 1) {
                        NavigationRail {
                            Spacer(Modifier.size(8.dp))
                            navItems.forEach { item ->
                                val selected = selectedTabRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.route) },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (item.badgeCount > 0) {
                                                    Badge { Text(item.badgeCount.toString()) }
                                                }
                                            },
                                        ) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                            )
                                        }
                                    },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag(item.testTag),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 680.dp)
                                .fillMaxSize(),
                        ) {
                            RouteContent(state = state, viewModel = viewModel)
                        }
                    }
                }
            }
        }

        if (showOfflineSheet) {
            OfflineQueueBottomSheet(
                networkState = state.networkState,
                actions = state.pendingActions,
                onSyncNow = viewModel::syncPendingActions,
                onClearSynced = viewModel::clearSyncedPendingActions,
                onDismiss = { showOfflineSheet = false },
            )
        }
    }
}

@Composable
private fun RouteContent(
    state: BanguiUiState,
    viewModel: BanguiViewModel,
) {
    when (val route = state.route) {
        AppRoute.Portal, is AppRoute.RoleLogin -> Unit

        AppRoute.ClientSignup -> {
            TwoTabs("Mon profil", "Informations", {
                ProfilePage("client:${state.session.phone}", state.session.clientName.ifBlank { "Mon profil" }, viewModel::copySinglePhoto)
            }, {
            ClientSignupScreen(
                session = state.session,
                themeMode = state.themeMode,
                onSelectTheme = viewModel::setThemeMode,
                onSave = viewModel::saveClientProfile,
                onLogout = viewModel::logout,
                onBack = viewModel::goBack,
            )
            })
        }

        AppRoute.ClientFeed -> {
            if (!state.hasClientProfile) {
                ClientSignupScreen(
                    session = state.session,
                    themeMode = state.themeMode,
                    onSelectTheme = viewModel::setThemeMode,
                    onSave = viewModel::saveClientProfile,
                    onLogout = viewModel::logout,
                    onBack = viewModel::goBack,
                )
            } else {
                TwoTabs("Communauté", "Demandes", {
                    CommunityFeed("client:${state.session.phone}", state.session.clientName, state.artisans.filter { it.validation == ValidationStatus.APPROVED }, state.needPosts,
                        onOpenArtisan = { viewModel.navigateTo(AppRoute.ArtisanDetail(it)) }, reviews = state.reviews)
                }, {
                ClientFeedScreen(
                    clientName = state.session.clientName,
                    clientQuartier = state.session.clientQuartier,
                    clientRepere = state.session.clientRepere,
                    posts = state.needPosts,
                    applicationsForPost = state::applicationsForPost,
                    onToggleLike = viewModel::toggleNeedPostLike,
                    onPickPhotos = { uris, current, onResult ->
                        viewModel.addPickedPhotos(uris, 3, current, onResult)
                    },
                    onCreatePost = viewModel::createNeedPost,
                    onChooseApplicant = viewModel::chooseNeedApplicant,
                    onOpenMission = { missionId -> viewModel.navigateTo(AppRoute.MissionDetail(missionId)) },
                    artisanForId = state::artisanForId,
                )
                })
            }
        }

        AppRoute.Directory -> {
            if (!state.hasClientProfile) {
                ClientSignupScreen(
                    session = state.session,
                    themeMode = state.themeMode,
                    onSelectTheme = viewModel::setThemeMode,
                    onSave = viewModel::saveClientProfile,
                    onLogout = viewModel::logout,
                    onBack = viewModel::goBack,
                )
            } else {
                DirectoryScreen(
                    clientName = state.session.clientName,
                    clientQuartier = state.session.clientQuartier,
                    searchQuery = state.searchQuery,
                    selectedTrade = state.selectedTrade,
                    sortMode = state.sortMode,
                    filters = state.filters,
                    favoriteIds = state.favoriteIds,
                    selectedMapArtisanId = state.selectedMapArtisanId,
                    artisans = state.filteredArtisans,
                    distanceFor = state::distanceFor,
                    onSearchChange = viewModel::updateSearchQuery,
                    onSelectTrade = viewModel::selectTradeFilter,
                    onSelectSort = viewModel::selectSortMode,
                    onUpdateFilters = viewModel::updateFilters,
                    onResetFilters = viewModel::resetFilters,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onSelectMapArtisan = viewModel::selectMapArtisan,
                    onOpenArtisan = { viewModel.navigateTo(AppRoute.ArtisanDetail(it.id)) },
                    onEditProfile = { viewModel.navigateTo(AppRoute.ClientSignup) },
                )
            }
        }

        is AppRoute.ArtisanDetail -> {
            val artisan = state.artisans.firstOrNull { it.id == route.artisanId }
            if (artisan != null) {
                TwoTabs("Profil", "Détails et demande", { ProfilePage("artisan:${artisan.id}", artisan.name, reviews = state.reviews,
                    viewerKey = "client:${state.session.phone}", viewerName = state.session.clientName) }, {
                ArtisanDetailScreen(
                    artisan = artisan,
                    distanceKm = state.distanceFor(artisan),
                    reviews = state.reviewsForArtisan(artisan.id),
                    isFavorite = state.isFavorite(artisan.id),
                    onToggleFavorite = { viewModel.toggleFavorite(artisan.id) },
                    onFlagReview = viewModel::flagReview,
                    onRequestMission = { viewModel.navigateTo(AppRoute.MissionRequest(artisan.id)) },
                    onFeedback = viewModel::showFeedback,
                    onBack = viewModel::goBack,
                )
                })
            } else {
                LaunchedEffect(Unit) { viewModel.navigateTo(AppRoute.Directory) }
            }
        }

        is AppRoute.MissionRequest -> {
            val artisan = state.artisans.firstOrNull { it.id == route.artisanId }
            if (artisan != null) {
                MissionRequestScreen(
                    artisan = artisan,
                    defaultQuartier = state.session.clientQuartier,
                    defaultRepere = state.session.clientRepere,
                    onPickPhotos = { uris, current, onResult ->
                        viewModel.addPickedPhotos(uris, 3, current, onResult)
                    },
                    onSubmit = { desc, dt, q, rep, urg, budget, photos ->
                        viewModel.createMission(artisan, desc, dt, q, rep, urg, budget, photos)
                    },
                    onBack = viewModel::goBack,
                )
            } else {
                LaunchedEffect(Unit) { viewModel.navigateTo(AppRoute.Directory) }
            }
        }

        AppRoute.ClientMissions -> {
            ClientMissionsScreen(
                missions = state.clientMissions,
                unreadForMission = { state.unreadCountForMission(it, UserRole.CLIENT) },
                onOpenMission = { viewModel.navigateTo(AppRoute.MissionDetail(it.id)) },
                onBrowseArtisans = { viewModel.navigateTo(AppRoute.Directory) },
            )
        }

        is AppRoute.MissionDetail -> {
            val mission = state.missions.firstOrNull { it.id == route.missionId }
            if (mission != null) {
                MissionDetailScreen(
                    mission = mission,
                    unreadCount = state.unreadCountForMission(mission.id, UserRole.CLIENT),
                    onOpenChat = { viewModel.openChat(mission.id, AppRoute.MissionDetail(mission.id)) },
                    onCancelMission = { viewModel.updateMissionStatus(mission.id, MissionStatus.ANNULEE) },
                    onRelaunchMission = { viewModel.navigateTo(AppRoute.MissionRequest(mission.artisanId)) },
                    onDeclarePayment = { method, ref -> viewModel.declarePayment(mission.id, method, ref) },
                    onSubmitReview = { rating, comment -> viewModel.submitReview(mission.id, rating, comment) },
                    onBack = viewModel::goBack,
                )
            } else {
                LaunchedEffect(Unit) { viewModel.navigateTo(AppRoute.ClientMissions) }
            }
        }

        AppRoute.ArtisanSignup -> {
            val me = state.myArtisan
            val form: @Composable () -> Unit = {
            ArtisanSignupScreen(
                existing = state.myArtisan,
                sessionPhone = state.session.phone,
                themeMode = state.themeMode,
                onSelectTheme = viewModel::setThemeMode,
                onCopySinglePhoto = viewModel::copySinglePhoto,
                onPickPhotos = { uris, current, onResult ->
                    viewModel.addPickedPhotos(uris, 3, current, onResult)
                },
                onSave = viewModel::saveArtisanProfile,
                onLogout = viewModel::logout,
                onBack = viewModel::goBack,
            )
            }
            if (me == null) form() else TwoTabs("Mon profil", "Informations", {
                ProfilePage("artisan:${me.id}", me.name, viewModel::copySinglePhoto, state.reviews)
            }, form)
        }

        AppRoute.ArtisanFeed -> {
            val myArtisan = state.myArtisan
            if (myArtisan == null) {
                ArtisanSignupScreen(
                    existing = null,
                    sessionPhone = state.session.phone,
                    themeMode = state.themeMode,
                    onSelectTheme = viewModel::setThemeMode,
                    onCopySinglePhoto = viewModel::copySinglePhoto,
                    onPickPhotos = { uris, current, onResult ->
                        viewModel.addPickedPhotos(uris, 3, current, onResult)
                    },
                    onSave = viewModel::saveArtisanProfile,
                    onLogout = viewModel::logout,
                    onBack = viewModel::goBack,
                )
            } else {
                TwoTabs("Communauté", "Demandes", {
                    CommunityFeed("artisan:${myArtisan.id}", myArtisan.name, state.artisans.filter { it.validation == ValidationStatus.APPROVED }, state.needPosts,
                        reviews = state.reviews, onCopyPhoto = viewModel::copySinglePhoto)
                }, {
                ArtisanFeedScreen(
                    myArtisan = myArtisan,
                    posts = state.needPosts,
                    applications = state.needApplications,
                    onToggleLike = viewModel::toggleNeedPostLike,
                    onSubscribeNeed = viewModel::subscribeToNeedPost,
                    onSubscribePlan = viewModel::subscribeArtisanPlan,
                )
                })
            }
        }

        AppRoute.ArtisanJobs -> {
            val myArtisan = state.myArtisan
            if (myArtisan == null) {
                ArtisanSignupScreen(
                    existing = null,
                    sessionPhone = state.session.phone,
                    themeMode = state.themeMode,
                    onSelectTheme = viewModel::setThemeMode,
                    onCopySinglePhoto = viewModel::copySinglePhoto,
                    onPickPhotos = { uris, current, onResult ->
                        viewModel.addPickedPhotos(uris, 3, current, onResult)
                    },
                    onSave = viewModel::saveArtisanProfile,
                    onLogout = viewModel::logout,
                    onBack = viewModel::goBack,
                )
            } else {
                ArtisanJobsScreen(
                    myArtisan = myArtisan,
                    missions = state.missions,
                    needPosts = state.needPosts,
                    needApplications = state.needApplications,
                    unreadForMission = { state.unreadCountForMission(it, UserRole.ARTISAN) },
                    onToggleAvailability = viewModel::toggleAvailability,
                    onEditProfile = { viewModel.navigateTo(AppRoute.ArtisanSignup) },
                    onUpdateStatus = viewModel::updateMissionStatus,
                    onConfirmPayment = viewModel::confirmPayment,
                    onRejectPayment = viewModel::rejectPayment,
                    onOpenChat = { missionId -> viewModel.openChat(missionId, AppRoute.ArtisanJobs) },
                    onAddAfterPhotos = viewModel::addMissionAfterPhotos,
                    onSubscribeNeed = viewModel::subscribeToNeedPost,
                    onSubscribePlan = viewModel::subscribeArtisanPlan,
                )
            }
        }

        AppRoute.AdminDashboard -> {
            AdminDashboardScreen(
                artisans = state.artisans,
                reviews = state.reviews,
                missions = state.missions,
                unreadAdminNotifications = state.unreadNotificationsForRole(UserRole.ADMIN),
                onSetValidation = viewModel::setArtisanValidation,
                onSetReviewHidden = viewModel::setReviewHidden,
                onOpenNotifications = viewModel::openNotifications,
                onExitAdmin = viewModel::exitAdmin,
                onSetSubscription = viewModel::adminSetArtisanSubscription,
            )
        }

        AppRoute.Notifications -> {
            NotificationsScreen(
                notifications = state.notificationsForRole(viewModel.activeNotificationRole()),
                activeRoleKey = viewModel.activeNotificationRole().key,
                onTapNotification = viewModel::markNotificationRead,
                onMarkAllRead = viewModel::markAllNotificationsRead,
                onBack = viewModel::goBack,
            )
        }

        AppRoute.Inbox -> {
            val role = state.activeRole
            val roleMissions = state.missionsForRole(role)
            InboxScreen(
                role = role,
                missions = roleMissions,
                lastMessageFor = { missionId -> state.messagesForMission(missionId).lastOrNull() },
                unreadCountFor = { missionId -> state.unreadCountForMission(missionId, role) },
                onOpenConversation = { mission -> viewModel.openChat(mission.id, AppRoute.Inbox) },
            )
        }

        is AppRoute.Chat -> {
            val mission = state.missions.firstOrNull { it.id == route.missionId }
            if (mission != null) {
                ChatScreen(
                    role = state.activeRole,
                    mission = mission,
                    messages = state.messagesForMission(mission.id),
                    onSendText = { viewModel.sendTextMessage(mission.id, it) },
                    onSendPhotoUri = { viewModel.sendPickedPhotoMessage(mission.id, it) },
                    onSendPriceOffer = { viewModel.sendPriceOffer(mission.id, it) },
                    onRespondToOffer = { msgId, accept, amount ->
                        viewModel.respondToOffer(mission.id, msgId, accept, amount)
                    },
                    onMarkRead = { viewModel.markChatRead(mission.id) },
                    onBack = viewModel::goBack,
                )
            } else {
                LaunchedEffect(Unit) { viewModel.goBack() }
            }
        }
    }
}

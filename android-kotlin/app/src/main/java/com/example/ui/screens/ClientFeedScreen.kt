package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ArtisanEntity
import com.example.data.BanguiReference
import com.example.data.NeedApplicationEntity
import com.example.data.NeedPostEntity
import com.example.ui.LocalAppStrings
import com.example.ui.components.AddPhotoButton
import com.example.ui.components.ArtisanAvatar
import com.example.ui.components.ArtisanStatusBadgesRow
import com.example.ui.components.BanguiDropdownField
import com.example.ui.components.PortfolioPhotoGrid
import com.example.ui.components.ServiceCatalogModalSheet
import com.example.ui.components.TradeCatalogPickerField
import com.example.ui.components.formatFcfa
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.LateriteRed
import com.example.ui.theme.OubanguiBlue
import com.example.ui.theme.SavannaGreen
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientFeedScreen(
    clientName: String,
    clientQuartier: String,
    clientRepere: String,
    posts: List<NeedPostEntity>,
    applicationsForPost: (String) -> List<NeedApplicationEntity>,
    onToggleLike: (String) -> Unit,
    onPickPhotos: (uris: List<Uri>, current: List<String>, onResult: (List<String>) -> Unit) -> Unit,
    onCreatePost: (
        trade: String,
        title: String,
        description: String,
        quartier: String,
        repere: String,
        urgency: String,
        budgetFcfa: Int?,
        photos: List<String>,
    ) -> Unit,
    onChooseApplicant: (applicationId: String) -> Unit,
    onOpenMission: (missionId: String) -> Unit,
    modifier: Modifier = Modifier,
    artisanForId: (String) -> ArtisanEntity? = { null },
) {
    val s = LocalAppStrings.current
    var selectedTrade by rememberSaveable { mutableStateOf("") }
    var showComposer by remember { mutableStateOf(false) }
    var showCatalogFilter by remember { mutableStateOf(false) }
    var initialComposerTrade by remember { mutableStateOf(BanguiReference.CATEGORIES.first().trade) }
    var expandedPostIds by remember { mutableStateOf(setOf<String>()) }

    val filteredPosts = remember(posts, selectedTrade) {
        if (selectedTrade.isBlank()) posts else posts.filter { it.trade == selectedTrade }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "feed_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = s.feedTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Partagez vos besoins — les artisans qualifiés de Bangui vous répondent directement.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Social composer card
            item(key = "composer_card") {
                Surface(
                    onClick = {
                        initialComposerTrade = selectedTrade.ifBlank { BanguiReference.CATEGORIES.first().trade }
                        showComposer = true
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feed_composer_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val initials = clientName
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().uppercase() }
                                .ifBlank { "C" }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = s.feedComposerPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, tint = SavannaGreen, modifier = Modifier.size(18.dp))
                                Text("Photos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Rounded.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text("Budget", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = s.publishNeed,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Trade filter chips + full catalog picker
            item(key = "feed_filters") {
                val quickTrades = remember(selectedTrade) {
                    val base = BanguiReference.FEED_QUICK_TRADES
                    if (selectedTrade.isNotBlank() && selectedTrade !in base) listOf(selectedTrade) + base else base
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "filter_all") {
                        FilterChip(
                            selected = selectedTrade.isBlank(),
                            onClick = { selectedTrade = "" },
                            label = { Text(s.catAll) },
                        )
                    }
                    item(key = "filter_catalog_open") {
                        FilterChip(
                            selected = false,
                            onClick = { showCatalogFilter = true },
                            label = { Text("Tout le catalogue (${BanguiReference.CATEGORIES.size})") },
                            modifier = Modifier.testTag("feed_open_catalog_button"),
                        )
                    }
                    items(quickTrades, key = { it }) { tradeKey ->
                        val label = s.categoryLabel(tradeKey, BanguiReference.categoryLabelFor(tradeKey))
                        FilterChip(
                            selected = selectedTrade == tradeKey,
                            onClick = { selectedTrade = if (selectedTrade == tradeKey) "" else tradeKey },
                            label = { Text(label) },
                        )
                    }
                }
            }

            if (filteredPosts.isEmpty()) {
                item(key = "feed_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                            Text(
                                text = "Aucun besoin publié dans ce métier.",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Publiez votre demande pour recevoir des propositions d’artisans.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    val apps = applicationsForPost(post.id)
                    val expanded = post.id in expandedPostIds
                    SocialNeedPostCard(
                        post = post,
                        applications = apps,
                        artisanForId = artisanForId,
                        expanded = expanded,
                        onToggleExpand = {
                            expandedPostIds = if (expanded) expandedPostIds - post.id else expandedPostIds + post.id
                        },
                        onToggleLike = { onToggleLike(post.id) },
                        onChooseApplicant = onChooseApplicant,
                        onOpenAssignedMission = { missionId -> onOpenMission(missionId) },
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                initialComposerTrade = selectedTrade.ifBlank { BanguiReference.CATEGORIES.first().trade }
                showComposer = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("feed_publish_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = s.publishNeed)
        }
    }

    if (showCatalogFilter) {
        ServiceCatalogModalSheet(
            selectedTrade = selectedTrade,
            includeAllOption = true,
            allOptionLabel = "Tous les métiers & services",
            onSelectTrade = { picked ->
                selectedTrade = picked
                showCatalogFilter = false
            },
            onDismiss = { showCatalogFilter = false },
        )
    }

    if (showComposer) {
        ModalBottomSheet(
            onDismissRequest = { showComposer = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            NeedPostComposerSheet(
                defaultTrade = initialComposerTrade,
                defaultQuartier = clientQuartier.ifBlank { BanguiReference.QUARTIERS.first().name },
                defaultRepere = clientRepere,
                onPickPhotos = onPickPhotos,
                onDismiss = { showComposer = false },
                onSubmit = { trade, title, desc, quartier, repere, urgency, budget, photos ->
                    onCreatePost(trade, title, desc, quartier, repere, urgency, budget, photos)
                    showComposer = false
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SocialNeedPostCard(
    post: NeedPostEntity,
    applications: List<NeedApplicationEntity>,
    artisanForId: (String) -> ArtisanEntity?,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleLike: () -> Unit,
    onChooseApplicant: (String) -> Unit,
    onOpenAssignedMission: (String) -> Unit,
) {
    val s = LocalAppStrings.current
    val authorInitials = post.authorName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "B" }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("need_post_${post.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(
            width = if (post.isMine) 1.5.dp else 1.dp,
            color = if (post.isMine) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Author row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            if (post.isMine) MaterialTheme.colorScheme.primary else SavannaGreen,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = authorInitials,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        if (post.isMine) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "Moi",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${post.authorQuartier} · ${relativeTimeLabel(post.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (post.urgency == "Urgent") LateriteRed.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = post.urgency,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (post.urgency == "Urgent") LateriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // Domain + assigned status badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                ) {
                    Text(
                        text = post.trade,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                post.budgetFcfa?.let { budget ->
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = SavannaGreen.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = "Budget ~ ${formatFcfa(budget)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = SavannaGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                if (!post.isOpen) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = SavannaGreen,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Text(
                                text = s.assignedBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = post.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (post.photoPaths.isNotEmpty()) {
                PortfolioPhotoGrid(
                    photoPaths = post.photoPaths,
                    trade = post.trade,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // Social action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onToggleLike() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("like_post_${post.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = if (post.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Soutenir",
                        tint = if (post.isLikedByMe) LateriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = post.likesCount.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (post.isLikedByMe) LateriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                TextButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag("toggle_offers_${post.id}"),
                ) {
                    Icon(Icons.Rounded.People, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("${applications.size} ${s.applicantsLabel}")
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (applications.isEmpty()) {
                        Text(
                            text = "Aucun artisan ne s’est encore proposé sur ce besoin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    } else {
                        applications.forEach { app ->
                            val applicantArtisan = artisanForId(app.artisanId)
                            val distKm = BanguiReference.distanceKm(post.authorQuartier, app.artisanQuartier)
                            val distText = String.format(Locale.FRANCE, "%.1f km", distKm)
                            val applicantBorder = when {
                                app.status == "accepted" -> BorderStroke(1.5.dp, SavannaGreen)
                                applicantArtisan?.hasActiveCertification == true -> BorderStroke(1.5.dp, OubanguiBlue.copy(alpha = 0.6f))
                                applicantArtisan?.hasActiveBoost == true -> BorderStroke(1.5.dp, BanguiGold)
                                else -> null
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = applicantBorder,
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ArtisanAvatar(name = app.artisanName, trade = app.artisanTrade, size = 38.dp)
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(app.artisanName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(
                                                    text = "${app.artisanTrade} · ${app.artisanQuartier} ($distText)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                if (app.artisanRating > 0.0) {
                                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = BanguiGold, modifier = Modifier.size(14.dp))
                                                    Text(
                                                        text = String.format(Locale.FRANCE, "%.1f", app.artisanRating),
                                                        style = MaterialTheme.typography.labelSmall,
                                                    )
                                                }
                                            }
                                            if (applicantArtisan != null) {
                                                ArtisanStatusBadgesRow(artisan = applicantArtisan, compact = true)
                                            }
                                        }
                                        Text(
                                            text = formatFcfa(app.proposedPriceFcfa),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = SavannaGreen,
                                        )
                                    }
                                    Text(
                                        text = app.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (post.isMine && post.isOpen && app.status == "pending") {
                                        Button(
                                            onClick = { onChooseApplicant(app.id) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen, contentColor = Color.White),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("choose_applicant_${app.id}"),
                                        ) {
                                            Text(s.chooseArtisan)
                                        }
                                    } else if (app.status == "accepted") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "✓ Artisan retenu",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = SavannaGreen,
                                            )
                                            if (post.isMine && post.assignedMissionId != null) {
                                                TextButton(onClick = { onOpenAssignedMission(post.assignedMissionId) }) {
                                                    Text("Voir la mission")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NeedPostComposerSheet(
    defaultTrade: String,
    defaultQuartier: String,
    defaultRepere: String,
    onPickPhotos: (uris: List<Uri>, current: List<String>, onResult: (List<String>) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (
        trade: String,
        title: String,
        description: String,
        quartier: String,
        repere: String,
        urgency: String,
        budgetFcfa: Int?,
        photos: List<String>,
    ) -> Unit,
) {
    val s = LocalAppStrings.current
    var trade by rememberSaveable { mutableStateOf(defaultTrade) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var quartier by rememberSaveable { mutableStateOf(defaultQuartier) }
    var repere by rememberSaveable { mutableStateOf(defaultRepere) }
    var urgency by rememberSaveable { mutableStateOf("Cette semaine") }
    var budgetInput by rememberSaveable { mutableStateOf("") }
    var photoPaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3),
    ) { uris ->
        if (uris.isNotEmpty()) {
            onPickPhotos(uris, photoPaths) { photoPaths = it }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Publier un besoin",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = "Fermer")
            }
        }

        TradeCatalogPickerField(
            label = "Domaine / service recherché *",
            value = trade,
            placeholder = "Ex. Plombier, Service traiteur, Climaticien…",
            onSelect = { trade = it },
            testTag = "composer_trade_dropdown",
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; errorText = null },
            label = { Text("Titre de votre besoin *") },
            placeholder = { Text("Ex. Réparer une prise qui ne marche plus") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("composer_title_input"),
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it; errorText = null },
            label = { Text("Détails du besoin *") },
            placeholder = { Text("Expliquez le problème, le lieu et vos disponibilités…") },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("composer_description_input"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BanguiDropdownField(
                label = "Quartier",
                value = quartier,
                options = BanguiReference.QUARTIERS.map { it.name },
                placeholder = "Quartier",
                onSelect = { quartier = it },
                modifier = Modifier.weight(1f),
                testTag = "composer_quartier_dropdown",
            )
            OutlinedTextField(
                value = budgetInput,
                onValueChange = { raw -> budgetInput = raw.filter { it.isDigit() } },
                label = { Text("Budget (FCFA)") },
                placeholder = { Text("Ex. 10000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).testTag("composer_budget_input"),
            )
        }

        OutlinedTextField(
            value = repere,
            onValueChange = { repere = it },
            label = { Text("Repère (facultatif)") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Urgence", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BanguiReference.URGENCY_OPTIONS.forEach { opt ->
                FilterChip(
                    selected = urgency == opt,
                    onClick = { urgency = opt },
                    label = { Text(opt) },
                )
            }
        }

        if (photoPaths.isNotEmpty()) {
            PortfolioPhotoGrid(
                photoPaths = photoPaths,
                trade = trade,
                showRemove = true,
                onRemove = { idx -> photoPaths = photoPaths.filterIndexed { i, _ -> i != idx } },
            )
        }
        AddPhotoButton(
            count = photoPaths.size,
            maxCount = 3,
            label = "Ajouter des photos (facultatif)",
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
        )

        if (errorText != null) {
            Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                if (title.trim().length < 4 || description.trim().length < 8) {
                    errorText = "Ajoutez un titre et une courte description de votre besoin."
                } else {
                    onSubmit(
                        trade,
                        title,
                        description,
                        quartier,
                        repere,
                        urgency,
                        budgetInput.toIntOrNull(),
                        photoPaths,
                    )
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("composer_submit_button"),
        ) {
            Text(s.publishNeed)
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun relativeTimeLabel(timestamp: Long): String {
    val diffMin = ((System.currentTimeMillis() - timestamp) / 60_000L).coerceAtLeast(0L)
    return when {
        diffMin < 2 -> "À l’instant"
        diffMin < 60 -> "Il y a $diffMin min"
        diffMin < 1440 -> "Il y a ${diffMin / 60} h"
        else -> "Il y a ${diffMin / 1440} j"
    }
}

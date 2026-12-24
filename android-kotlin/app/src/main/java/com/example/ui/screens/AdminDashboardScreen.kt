package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.ArtisanEntity
import com.example.data.MissionEntity
import java.io.File
import com.example.data.ReviewEntity
import com.example.data.SubscriptionTier
import com.example.data.ValidationStatus
import com.example.ui.LocalAppStrings
import com.example.ui.components.ArtisanAvatar
import com.example.ui.components.PortfolioPhotoGrid
import com.example.ui.components.ReceiptCard
import com.example.ui.components.SubscriptionTierBadge
import com.example.ui.components.formatFcfa
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.SavannaGreen

@Composable
fun AdminDashboardScreen(
    artisans: List<ArtisanEntity>,
    reviews: List<ReviewEntity>,
    missions: List<MissionEntity>,
    unreadAdminNotifications: Int,
    onSetValidation: (artisanId: String, status: ValidationStatus) -> Unit,
    onSetReviewHidden: (reviewId: String, hidden: Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onExitAdmin: () -> Unit,
    modifier: Modifier = Modifier,
    onSetSubscription: (artisanId: String, tier: SubscriptionTier) -> Unit = { _, _ -> },
) {
    BackHandler(onBack = onExitAdmin)
    val s = LocalAppStrings.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val pendingArtisansCount = artisans.count { it.validation == ValidationStatus.PENDING }
    val flaggedReviewsCount = reviews.count { it.isFlagged && !it.isHidden }
    val confirmedVolume = missions.filter { it.paymentConfirmedDate != null }.sumOf { it.effectivePriceFcfa }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onExitAdmin,
                        modifier = Modifier.testTag("exit_admin_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quitter Admin",
                        )
                    }
                    Text(
                        text = s.adminTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("admin_notifications_bell"),
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadAdminNotifications > 0) {
                                Badge { Text(unreadAdminNotifications.toString()) }
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = s.notifications,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AdminKpiCard(label = "À valider", value = pendingArtisansCount.toString(), modifier = Modifier.weight(1f))
                AdminKpiCard(label = "Signalés", value = flaggedReviewsCount.toString(), modifier = Modifier.weight(1f))
                AdminKpiCard(
                    label = "Confirmé",
                    value = formatFcfa(confirmedVolume).replace(" FCFA", ""),
                    suffix = "FCFA",
                    modifier = Modifier.weight(1.3f),
                )
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("${s.adminValidation} (${pendingArtisansCount})", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("admin_tab_validation"),
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("${s.adminReviews} (${flaggedReviewsCount})", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("admin_tab_reviews"),
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text(s.adminPayments, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("admin_tab_payments"),
            )
        }

        AnimatedContent(
            targetState = selectedTab,
            label = "admin_tab_content",
            modifier = Modifier.weight(1f),
        ) { tab ->
            when (tab) {
                0 -> AdminValidationTab(
                    artisans = artisans,
                    onSetValidation = onSetValidation,
                    onSetSubscription = onSetSubscription,
                )
                1 -> AdminReviewsTab(
                    reviews = reviews,
                    artisanNameFor = { id -> artisans.firstOrNull { it.id == id }?.name ?: "Artisan" },
                    onSetReviewHidden = onSetReviewHidden,
                )
                else -> AdminPaymentsTab(missions = missions)
            }
        }
    }
}

@Composable
private fun AdminValidationTab(
    artisans: List<ArtisanEntity>,
    onSetValidation: (String, ValidationStatus) -> Unit,
    onSetSubscription: (String, SubscriptionTier) -> Unit,
) {
    val s = LocalAppStrings.current
    var previewIdPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }
    val sorted = artisans.sortedBy {
        when (it.validation) {
            ValidationStatus.PENDING -> 0
            ValidationStatus.REJECTED -> 1
            ValidationStatus.APPROVED -> 2
        }
    }

    previewIdPhoto?.let { (artisanName, path) ->
        Dialog(onDismissRequest = { previewIdPhoto = null }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${s.idDocumentAdminLabel} · $artisanName",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { previewIdPhoto = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Fermer")
                        }
                    }
                    AsyncImage(
                        model = File(path),
                        contentDescription = s.idDocumentAdminLabel,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(sorted, key = { it.id }) { artisan ->
            val badgeBg = when (artisan.validation) {
                ValidationStatus.PENDING -> MaterialTheme.colorScheme.tertiaryContainer
                ValidationStatus.APPROVED -> MaterialTheme.colorScheme.secondaryContainer
                ValidationStatus.REJECTED -> MaterialTheme.colorScheme.surfaceContainerHighest
            }
            val badgeFg = when (artisan.validation) {
                ValidationStatus.PENDING -> MaterialTheme.colorScheme.onTertiaryContainer
                ValidationStatus.APPROVED -> MaterialTheme.colorScheme.onSecondaryContainer
                ValidationStatus.REJECTED -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Surface(
                modifier = Modifier.fillMaxWidth().testTag("admin_artisan_${artisan.id}"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ArtisanAvatar(name = artisan.name, trade = artisan.trade, size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(artisan.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${artisan.trade} · ${artisan.quartier} · ${formatFcfa(artisan.baseRateFcfa)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(shape = RoundedCornerShape(99.dp), color = badgeBg) {
                            Text(
                                text = artisan.validation.label,
                                color = badgeFg,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    if (artisan.bio.isNotBlank()) {
                        Text(
                            text = artisan.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Admin-only verification dossier summary (ID document, zones, Mobile Money)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (artisan.yearsExperience > 0 || artisan.workshopAddress.isNotBlank()) {
                                Text(
                                    text = "${artisan.yearsExperience} ans d’exp. · Atelier : ${artisan.workshopAddress.ifBlank { artisan.quartier }}",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            Text(
                                text = "Zones : ${artisan.coveredQuartiers.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (artisan.orangeMoneyNumber.isNotBlank() || artisan.moovMoneyNumber.isNotBlank()) {
                                Text(
                                    text = listOfNotNull(
                                        artisan.orangeMoneyNumber.takeIf { it.isNotBlank() }?.let { "OM : $it" },
                                        artisan.moovMoneyNumber.takeIf { it.isNotBlank() }?.let { "Moov : $it" },
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (artisan.idDocumentType.isNotBlank() || artisan.idDocumentNumber.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Rounded.Badge, contentDescription = null, tint = SavannaGreen, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "${artisan.idDocumentType} · ${artisan.idDocumentNumber}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (artisan.idDocumentPhotoPath.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = { previewIdPhoto = artisan.name to artisan.idDocumentPhotoPath },
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.testTag("admin_view_id_${artisan.id}"),
                                        ) {
                                            Text(s.viewIdPhoto, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (artisan.photoPaths.isNotEmpty()) {
                        PortfolioPhotoGrid(photoPaths = artisan.photoPaths, trade = artisan.trade)
                    }

                    // Subscription & Certification control
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Abonnement / visibilité",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SubscriptionTierBadge(tier = artisan.effectiveTier)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SubscriptionTier.entries.forEach { tier ->
                            FilterChip(
                                selected = artisan.effectiveTier == tier,
                                onClick = { onSetSubscription(artisan.id, tier) },
                                label = {
                                    Text(
                                        text = when (tier) {
                                            SubscriptionTier.FREE -> "Gratuit"
                                            SubscriptionTier.BOOST -> "Boost"
                                            SubscriptionTier.CERTIFIED -> "Certifié"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_tier_${tier.key}_${artisan.id}"),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (artisan.validation != ValidationStatus.APPROVED) {
                            Button(
                                onClick = { onSetValidation(artisan.id, ValidationStatus.APPROVED) },
                                colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("admin_approve_${artisan.id}"),
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(s.validate)
                            }
                        }
                        if (artisan.validation != ValidationStatus.REJECTED) {
                            OutlinedButton(
                                onClick = { onSetValidation(artisan.id, ValidationStatus.REJECTED) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("admin_suspend_${artisan.id}"),
                            ) {
                                Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(s.suspend)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReviewsTab(
    reviews: List<ReviewEntity>,
    artisanNameFor: (String) -> String,
    onSetReviewHidden: (String, Boolean) -> Unit,
) {
    val s = LocalAppStrings.current
    var flaggedOnly by rememberSaveable { mutableStateOf(false) }
    val filtered = reviews
        .filter { !flaggedOnly || it.isFlagged || it.isHidden }
        .sortedBy { if (it.isFlagged && !it.isHidden) 0 else if (it.isHidden) 1 else 2 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "filter") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !flaggedOnly,
                    onClick = { flaggedOnly = false },
                    label = { Text("Tous (${reviews.size})") },
                )
                FilterChip(
                    selected = flaggedOnly,
                    onClick = { flaggedOnly = true },
                    leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Signalés / Masqués") },
                )
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Text(
                        text = "Aucun avis à modérer.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { review ->
                Surface(
                    modifier = Modifier.fillMaxWidth().testTag("admin_review_${review.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (review.isFlagged && !review.isHidden) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${review.authorName} → ${artisanNameFor(review.artisanId)}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                    repeat(review.rating.coerceIn(1, 5)) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = BanguiGold,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                            if (review.isHidden) {
                                Surface(shape = RoundedCornerShape(99.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                                    Text("Masqué", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            } else if (review.isFlagged) {
                                Surface(shape = RoundedCornerShape(99.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                                    Text(
                                        text = s.reportedBadge,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }

                        if (!review.flagReason.isNullOrBlank()) {
                            Text(
                                text = "Motif : ${review.flagReason}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }

                        Text(
                            text = review.comment,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        if (review.isHidden) {
                            OutlinedButton(
                                onClick = { onSetReviewHidden(review.id, false) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("restore_review_${review.id}"),
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(s.restoreReview)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onSetReviewHidden(review.id, true) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("hide_review_${review.id}"),
                            ) {
                                Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(s.hideReview)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPaymentsTab(
    missions: List<MissionEntity>,
) {
    val withPayments = missions.filter { it.paymentMethod != null }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (withPayments.isEmpty()) {
            item(key = "empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp),
                        )
                        Text("Aucun paiement déclaré", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Les déclarations Orange Money, Moov Money et espèces apparaîtront ici.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(withPayments, key = { it.id }) { mission ->
                if (mission.paymentConfirmedDate != null) {
                    ReceiptCard(mission = mission)
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Mission ${mission.id}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = formatFcfa(mission.effectivePriceFcfa),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text("${mission.clientName} → ${mission.artisanName}", style = MaterialTheme.typography.bodySmall)
                            Text("Mode : ${mission.paymentMethod}" + (mission.paymentRef?.let { " · Réf. $it" } ?: ""), style = MaterialTheme.typography.bodySmall)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                Text("En attente de confirmation artisan", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    suffix: String? = null,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
                if (suffix != null) {
                    Text(suffix, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

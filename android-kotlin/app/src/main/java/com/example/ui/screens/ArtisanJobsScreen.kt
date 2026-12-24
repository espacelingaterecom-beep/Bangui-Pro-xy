package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ArtisanEntity
import com.example.data.MissionEntity
import com.example.data.MissionStatus
import com.example.data.NeedApplicationEntity
import com.example.data.NeedPostEntity
import com.example.data.SubscriptionTier
import com.example.data.ValidationStatus
import com.example.ui.LocalAppStrings
import com.example.ui.components.ArtisanOpenNeedsSection
import com.example.ui.components.ArtisanStatsDashboard
import com.example.ui.components.ArtisanSubscriptionCard
import com.example.ui.components.BeforeAfterGallery
import com.example.ui.components.ExpiryCountdownPill
import com.example.ui.components.MissionStatusChip
import com.example.ui.components.ReceiptCard
import com.example.ui.components.SubscriptionPlansSheet
import com.example.ui.components.formatFcfa
import com.example.ui.theme.SavannaGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtisanJobsScreen(
    myArtisan: ArtisanEntity,
    missions: List<MissionEntity>,
    needPosts: List<NeedPostEntity> = emptyList(),
    needApplications: List<NeedApplicationEntity> = emptyList(),
    unreadForMission: (String) -> Int,
    onToggleAvailability: () -> Unit,
    onEditProfile: () -> Unit,
    onUpdateStatus: (String, MissionStatus) -> Unit,
    onConfirmPayment: (String) -> Unit,
    onRejectPayment: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onAddAfterPhotos: (missionId: String, uris: List<Uri>) -> Unit = { _, _ -> },
    onSubscribeNeed: (post: NeedPostEntity, priceFcfa: Int, message: String) -> Unit = { _, _, _ -> },
    onSubscribePlan: (tier: SubscriptionTier, paymentMethod: String, paymentRef: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showPlanSheet by remember { mutableStateOf(false) }
    val matchingOpenNeedsCount = needPosts.count { it.isOpen && it.trade == myArtisan.trade }
    val pendingCount = missions.count { it.status == MissionStatus.EN_ATTENTE }
    val activeCount = missions.count { it.status == MissionStatus.ACCEPTEE || it.status == MissionStatus.EN_COURS }
    val confirmedTotal = missions.filter { it.paymentConfirmedDate != null }.sumOf { it.effectivePriceFcfa }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.receivedMissions,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${myArtisan.name} · ${myArtisan.trade}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = onEditProfile,
                    modifier = Modifier.testTag("artisan_edit_profile_button"),
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(s.editProfile)
                }
            }
        }

        item(key = "tab_switcher") {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("${s.tabMissions} (${missions.size})") },
                    modifier = Modifier.testTag("artisan_tab_missions"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${s.openNeedsTab} ($matchingOpenNeedsCount)") },
                    modifier = Modifier.testTag("artisan_tab_needs"),
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(s.tabRevenue) },
                    modifier = Modifier.testTag("artisan_tab_revenue"),
                )
            }
        }

        // Validation Status Banner (Admin workflow)
        if (myArtisan.validation != ValidationStatus.APPROVED) {
            item(key = "validation_banner") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (myArtisan.validation == ValidationStatus.PENDING) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                ) {
                    Text(
                        text = if (myArtisan.validation == ValidationStatus.PENDING) {
                            s.pendingValidationBanner
                        } else {
                            s.rejectedValidationBanner
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (myArtisan.validation == ValidationStatus.PENDING) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        // Availability Switch Card
        item(key = "availability") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (myArtisan.isAvailable) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                border = BorderStroke(
                    1.dp,
                    if (myArtisan.isAvailable) SavannaGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (myArtisan.isAvailable) "Disponible" else "Indisponible",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (myArtisan.isAvailable) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (myArtisan.isAvailable) {
                                "Visible dans l’annuaire client (${myArtisan.trade}, ${myArtisan.quartier})"
                            } else {
                                "Masqué de l’annuaire pendant vos travaux"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = myArtisan.isAvailable,
                        onCheckedChange = { onToggleAvailability() },
                        modifier = Modifier.testTag("artisan_availability_switch"),
                    )
                }
            }
        }

        if (selectedTab == 1) {
            item(key = "open_needs_section") {
                ArtisanOpenNeedsSection(
                    myArtisan = myArtisan,
                    posts = needPosts,
                    applications = needApplications,
                    onSubscribe = onSubscribeNeed,
                )
            }
        } else if (selectedTab == 2) {
            item(key = "subscription_banner") {
                ArtisanSubscriptionCard(
                    myArtisan = myArtisan,
                    onUpgradeClick = { showPlanSheet = true },
                )
            }
            item(key = "stats_dashboard") {
                ArtisanStatsDashboard(
                    missions = missions,
                    averageRating = myArtisan.ratingAvg,
                )
            }
        } else {
        // KPI Summary Row
        item(key = "kpis") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KpiCard(label = s.pending, value = pendingCount.toString(), modifier = Modifier.weight(1f))
                KpiCard(label = s.active, value = activeCount.toString(), modifier = Modifier.weight(1f))
                KpiCard(label = s.collected, value = formatFcfa(confirmedTotal).replace(" FCFA", ""), suffix = "FCFA", modifier = Modifier.weight(1.3f))
            }
        }

        items(missions, key = { it.id }) { mission ->
            val unread = unreadForMission(mission.id)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("artisan_job_card_${mission.id}"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mission.clientName,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "${mission.id} · pour ${mission.artisanName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        MissionStatusChip(status = mission.status)
                    }

                    Text(
                        text = mission.description,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (mission.status == MissionStatus.EN_ATTENTE) {
                        ExpiryCountdownPill(expiresAt = mission.expiresAt)
                    }
                    Text(
                        text = "${mission.scheduledDateTime} · ${mission.quartier}, ${mission.repere} · ${mission.urgency}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    BeforeAfterGallery(
                        beforePaths = mission.photoPaths,
                        afterPaths = mission.afterPhotoPaths,
                        canAddAfterPhotos = mission.status == MissionStatus.EN_COURS || mission.status == MissionStatus.TERMINEE,
                        onAddAfterPhotos = { uris -> onAddAfterPhotos(mission.id, uris) },
                    )

                    Text(
                        text = "Montant : ${formatFcfa(mission.effectivePriceFcfa)}" +
                            if (mission.agreedPriceFcfa != null) " (convenu)" else " (tarif indicatif)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    // Workflow action buttons
                    when (mission.status) {
                        MissionStatus.EN_ATTENTE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { onUpdateStatus(mission.id, MissionStatus.ACCEPTEE) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("accept_job_${mission.id}"),
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text("Accepter")
                                }
                                OutlinedButton(
                                    onClick = { onUpdateStatus(mission.id, MissionStatus.REFUSEE) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("refuse_job_${mission.id}"),
                                ) {
                                    Text("Refuser")
                                }
                            }
                        }

                        MissionStatus.ACCEPTEE -> {
                            Button(
                                onClick = { onUpdateStatus(mission.id, MissionStatus.EN_COURS) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_job_${mission.id}"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Démarrer")
                            }
                        }

                        MissionStatus.EN_COURS -> {
                            Button(
                                onClick = { onUpdateStatus(mission.id, MissionStatus.TERMINEE) },
                                colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("complete_job_${mission.id}"),
                            ) {
                                Icon(Icons.Rounded.TaskAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Terminer")
                            }
                        }

                        else -> Unit
                    }

                    // Declared payment confirmation
                    if (mission.paymentMethod != null && mission.paymentConfirmedDate == null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${mission.clientName} déclare avoir payé ${formatFcfa(mission.effectivePriceFcfa)} par ${mission.paymentMethod}" +
                                        (mission.paymentRef?.let { ", réf. $it." } ?: "."),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onConfirmPayment(mission.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("confirm_payment_${mission.id}"),
                                    ) {
                                        Text("Confirmer", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { onRejectPayment(mission.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("reject_payment_${mission.id}"),
                                    ) {
                                        Text("Non reçu", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    if (mission.paymentConfirmedDate != null) {
                        ReceiptCard(mission = mission)
                    }

                    OutlinedButton(
                        onClick = { onOpenChat(mission.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("artisan_chat_${mission.id}"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(
                            if (unread > 0) "Chat avec ${mission.clientName} ($unread non lu)"
                            else "Chat avec ${mission.clientName}",
                        )
                    }
                }
            }
        }
        }

        item(key = "bottom_spacer") {
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showPlanSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlanSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            SubscriptionPlansSheet(
                currentTier = myArtisan.effectiveTier,
                onSubscribe = { tier, method, ref ->
                    onSubscribePlan(tier, method, ref)
                    showPlanSheet = false
                },
                onDismiss = { showPlanSheet = false },
            )
        }
    }
}

@Composable
private fun KpiCard(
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
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
                if (suffix != null) {
                    Text(
                        text = suffix,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

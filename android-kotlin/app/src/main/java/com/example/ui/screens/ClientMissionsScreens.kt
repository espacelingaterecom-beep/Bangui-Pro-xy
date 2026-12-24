package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BanguiReference
import com.example.data.MissionEntity
import com.example.data.MissionStatus
import com.example.ui.LocalAppStrings
import com.example.ui.components.ExpiryCountdownPill
import com.example.ui.components.MissionStatusChip
import com.example.ui.components.MissionStepper
import com.example.ui.components.BeforeAfterGallery
import com.example.ui.components.ReceiptCard
import com.example.ui.components.formatFcfa
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.MoovMoneyColor
import com.example.ui.theme.OrangeMoneyColor
import com.example.ui.theme.SavannaGreen

@Composable
fun ClientMissionsScreen(
    missions: List<MissionEntity>,
    unreadForMission: (String) -> Int,
    onOpenMission: (MissionEntity) -> Unit,
    onBrowseArtisans: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "title") {
            Text(
                text = "Mes missions",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        if (missions.isEmpty()) {
            item(key = "empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assignment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = "Aucune mission pour l’instant",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Choisissez un artisan proche de votre quartier pour envoyer votre première demande.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(onClick = onBrowseArtisans) {
                            Text("Trouver un artisan")
                        }
                    }
                }
            }
        } else {
            items(missions, key = { it.id }) { mission ->
                val unread = unreadForMission(mission.id)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMission(mission) }
                        .testTag("client_mission_card_${mission.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = mission.artisanName,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            MissionStatusChip(status = mission.status)
                        }
                        Text(
                            text = mission.description,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${mission.id} · ${mission.quartier}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (unread > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = MaterialTheme.colorScheme.tertiary,
                                    ) {
                                        Text(
                                            text = "$unread msg",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = formatFcfa(mission.effectivePriceFcfa),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MissionDetailScreen(
    mission: MissionEntity,
    unreadCount: Int,
    onOpenChat: () -> Unit,
    onCancelMission: () -> Unit,
    onRelaunchMission: () -> Unit,
    onDeclarePayment: (method: String, ref: String) -> Unit,
    onSubmitReview: (rating: Int, comment: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    BackHandler(onBack = onBack)

    var selectedMethod by rememberSaveable(mission.id) { mutableStateOf(BanguiReference.PAYMENT_METHODS.first()) }
    var paymentRef by rememberSaveable(mission.id) { mutableStateOf("") }
    var paymentError by rememberSaveable { mutableStateOf<String?>(null) }

    var pendingRating by rememberSaveable(mission.id) { mutableIntStateOf(5) }
    var reviewComment by rememberSaveable(mission.id) { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour")
            }
            Column {
                Text(
                    text = "Suivi ${mission.id}",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = mission.artisanName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Main Status & Summary Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = mission.artisanName,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    MissionStatusChip(status = mission.status)
                }

                MissionStepper(status = mission.status)

                if (mission.status == MissionStatus.EN_ATTENTE) {
                    ExpiryCountdownPill(expiresAt = mission.expiresAt)
                }

                Text(
                    text = mission.description,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = buildString {
                        append(mission.scheduledDateTime)
                        append(" · ")
                        append(mission.quartier)
                        if (mission.repere.isNotBlank()) append(", ${mission.repere}")
                        append(" · ")
                        append(mission.urgency)
                        mission.budgetFcfa?.let { append(" · Budget ${formatFcfa(it)}") }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (mission.agreedPriceFcfa != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "Prix convenu : ${formatFcfa(mission.agreedPriceFcfa)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
                BeforeAfterGallery(
                    beforePaths = mission.photoPaths,
                    afterPaths = mission.afterPhotoPaths,
                    canAddAfterPhotos = false,
                )
            }
        }

        // Open chat CTA
        Button(
            onClick = onOpenChat,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("open_chat_button"),
        ) {
            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(
                if (unreadCount > 0) "Ouvrir le chat ($unreadCount non lu)" else "Ouvrir le chat",
            )
        }

        if (mission.status == MissionStatus.EN_ATTENTE) {
            OutlinedButton(
                onClick = onCancelMission,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("cancel_mission_button"),
            ) {
                Text(s.cancelRequest)
            }
        }

        if (mission.status == MissionStatus.EXPIREE) {
            Button(
                onClick = onRelaunchMission,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("relaunch_mission_button"),
            ) {
                Text(s.relaunchMission)
            }
        }

        // Client cannot switch into Artisan space from here; direct chat keeps coordination clear.
        if (mission.status.code < MissionStatus.TERMINEE.code) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = "Suivez l’avancement de la mission ici ou échangez directement avec ${mission.artisanName} dans le chat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        // Payment & Review once mission is TERMINEE
        if (mission.status == MissionStatus.TERMINEE) {
            when {
                mission.paymentMethod == null -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Déclarer le paiement",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            if (mission.paymentRejected) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                ) {
                                    Text(
                                        text = "L’artisan n’a pas reçu le paiement. Vérifiez et déclarez de nouveau.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                BanguiReference.PAYMENT_METHODS.forEach { method ->
                                    val selected = selectedMethod == method
                                    val accentColor = when (method) {
                                        "Orange Money" -> OrangeMoneyColor
                                        "Moov Money" -> MoovMoneyColor
                                        else -> SavannaGreen
                                    }
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            selectedMethod = method
                                            paymentError = null
                                        },
                                        label = { Text(method, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = accentColor,
                                            selectedLabelColor = Color.White,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            if (selectedMethod != "Espèces") {
                                OutlinedTextField(
                                    value = paymentRef,
                                    onValueChange = {
                                        paymentRef = it
                                        paymentError = null
                                    },
                                    label = { Text("Référence SMS Mobile Money") },
                                    placeholder = { Text("Ex. OM-2412-8941") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("payment_ref_input"),
                                )
                            }
                            if (paymentError != null) {
                                Text(
                                    text = paymentError!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Button(
                                onClick = {
                                    if (selectedMethod != "Espèces" && paymentRef.trim().isBlank()) {
                                        paymentError = "Indiquez la référence reçue par SMS."
                                    } else {
                                        paymentError = null
                                        onDeclarePayment(selectedMethod, paymentRef)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("declare_payment_button"),
                            ) {
                                Text("Déclarer le paiement de ${formatFcfa(mission.effectivePriceFcfa)}")
                            }
                        }
                    }
                }

                mission.paymentConfirmedDate == null -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Paiement déclaré (${mission.paymentMethod})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "En attente de confirmation par ${mission.artisanName}. Vous pouvez le prévenir dans le chat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }

                else -> {
                    ReceiptCard(mission = mission)

                    if (mission.rating != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text("Votre avis", style = MaterialTheme.typography.titleSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(mission.rating) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = BanguiGold,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                if (!mission.reviewComment.isNullOrBlank()) {
                                    Text(
                                        text = mission.reviewComment,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("Notez l’artisan", style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    (1..5).forEach { star ->
                                        IconButton(
                                            onClick = { pendingRating = star },
                                            modifier = Modifier.testTag("star_rating_$star"),
                                        ) {
                                            Icon(
                                                imageVector = if (star <= pendingRating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                                contentDescription = "$star étoile(s)",
                                                tint = if (star <= pendingRating) BanguiGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(34.dp),
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = reviewComment,
                                    onValueChange = { reviewComment = it },
                                    label = { Text("Commentaire (facultatif)") },
                                    placeholder = { Text("Ex. Travail propre et ponctuel") },
                                    minLines = 2,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = { onSubmitReview(pendingRating, reviewComment) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("submit_review_button"),
                                ) {
                                    Text("Publier mon avis ($pendingRating/5)")
                                }
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onBack,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("Retour")
        }
        Spacer(Modifier.height(12.dp))
    }
}

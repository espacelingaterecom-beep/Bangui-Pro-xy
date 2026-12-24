package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ArtisanEntity
import com.example.data.SubscriptionTier
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.BanguiGoldDark
import com.example.ui.theme.BanguiGoldSoft
import com.example.ui.theme.MoovMoneyColor
import com.example.ui.theme.OrangeMoneyColor
import com.example.ui.theme.OubanguiBlue
import com.example.ui.theme.OubanguiBlueSoft
import com.example.ui.theme.SavannaGreen
import com.example.ui.theme.SavannaGreenSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Displays distinct trust & visibility badges side by side:
 * - Green "Compte vérifié" (Admin validation)
 * - Blue/Gold "Certifié Pro" (Paid certification subscription)
 * - Amber "Mis en avant" (Paid boost subscription)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArtisanStatusBadgesRow(
    artisan: ArtisanEntity,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val showCertified = artisan.hasActiveCertification
    val showBoost = artisan.hasActiveBoost && !showCertified
    val showValidated = artisan.isValidated

    if (!showValidated && !showCertified && !showBoost) return

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (showCertified) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = OubanguiBlue,
                border = BorderStroke(1.dp, BanguiGold),
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (compact) 7.dp else 9.dp,
                        vertical = if (compact) 2.dp else 3.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "Badge Certifié Pro",
                        tint = BanguiGold,
                        modifier = Modifier.size(if (compact) 12.dp else 14.dp),
                    )
                    Text(
                        text = "Certifié Pro",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        } else if (showBoost) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = BanguiGoldSoft,
                border = BorderStroke(1.dp, BanguiGold),
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (compact) 7.dp else 9.dp,
                        vertical = if (compact) 2.dp else 3.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = "Badge Mis en avant",
                        tint = BanguiGoldDark,
                        modifier = Modifier.size(if (compact) 12.dp else 14.dp),
                    )
                    Text(
                        text = "Mis en avant",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BanguiGoldDark,
                    )
                }
            }
        }

        if (showValidated) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = SavannaGreenSoft,
                border = BorderStroke(1.dp, SavannaGreen.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (compact) 7.dp else 9.dp,
                        vertical = if (compact) 2.dp else 3.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Compte vérifié",
                        tint = SavannaGreen,
                        modifier = Modifier.size(if (compact) 12.dp else 14.dp),
                    )
                    Text(
                        text = if (compact) "Vérifié" else "Compte vérifié",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SavannaGreen,
                    )
                }
            }
        }
    }
}

@Composable
fun SubscriptionTierBadge(
    tier: SubscriptionTier,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, icon) = when (tier) {
        SubscriptionTier.CERTIFIED -> Triple(OubanguiBlue, BanguiGold, Icons.Rounded.WorkspacePremium)
        SubscriptionTier.BOOST -> Triple(BanguiGoldSoft, BanguiGoldDark, Icons.Rounded.RocketLaunch)
        SubscriptionTier.FREE -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            null,
        )
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = tier.label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (tier == SubscriptionTier.CERTIFIED) Color.White else fg,
            )
        }
    }
}

@Composable
fun ArtisanSubscriptionCard(
    myArtisan: ArtisanEntity,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeTier = myArtisan.effectiveTier
    val expiryLabel = myArtisan.subscriptionExpiresAt
        ?.takeIf { activeTier != SubscriptionTier.FREE }
        ?.let {
            SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(it))
        }

    val borderBrush = when (activeTier) {
        SubscriptionTier.CERTIFIED -> Brush.linearGradient(listOf(OubanguiBlue, BanguiGold))
        SubscriptionTier.BOOST -> Brush.linearGradient(listOf(BanguiGold, OrangeMoneyColor))
        SubscriptionTier.FREE -> null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("artisan_subscription_card"),
        shape = RoundedCornerShape(18.dp),
        color = when (activeTier) {
            SubscriptionTier.CERTIFIED -> OubanguiBlue
            SubscriptionTier.BOOST -> BanguiGoldSoft
            SubscriptionTier.FREE -> MaterialTheme.colorScheme.surface
        },
        border = if (borderBrush != null) {
            BorderStroke(1.5.dp, borderBrush)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        },
        tonalElevation = 1.dp,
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
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            color = when (activeTier) {
                                SubscriptionTier.CERTIFIED -> BanguiGold
                                SubscriptionTier.BOOST -> BanguiGold
                                SubscriptionTier.FREE -> OubanguiBlueSoft
                            },
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when (activeTier) {
                            SubscriptionTier.CERTIFIED -> Icons.Rounded.WorkspacePremium
                            SubscriptionTier.BOOST -> Icons.Rounded.RocketLaunch
                            SubscriptionTier.FREE -> Icons.Rounded.AutoAwesome
                        },
                        contentDescription = null,
                        tint = when (activeTier) {
                            SubscriptionTier.CERTIFIED -> OubanguiBlue
                            SubscriptionTier.BOOST -> BanguiGoldDark
                            SubscriptionTier.FREE -> OubanguiBlue
                        },
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (activeTier) {
                            SubscriptionTier.CERTIFIED -> "Pro Certifié actif"
                            SubscriptionTier.BOOST -> "Pro Boost actif"
                            SubscriptionTier.FREE -> "Passez en tête des résultats"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (activeTier == SubscriptionTier.CERTIFIED) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = when {
                            activeTier == SubscriptionTier.CERTIFIED && expiryLabel != null ->
                                "Badge Certifié Pro & priorité max jusqu’au $expiryLabel"
                            activeTier == SubscriptionTier.BOOST && expiryLabel != null ->
                                "Profil mis en avant jusqu’au $expiryLabel"
                            else ->
                                "Boostez votre visibilité dans les recherches et obtenez le badge Certifié Pro."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (activeTier == SubscriptionTier.CERTIFIED) {
                            Color.White.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = BanguiGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (myArtisan.reviewCount > 0) {
                            "${String.format(Locale.FRANCE, "%.1f", myArtisan.ratingAvg)} (${myArtisan.reviewCount} avis)"
                        } else {
                            "Nouveau profil"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (activeTier == SubscriptionTier.CERTIFIED) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                }
                Button(
                    onClick = onUpgradeClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTier == SubscriptionTier.CERTIFIED) BanguiGold else OubanguiBlue,
                        contentColor = if (activeTier == SubscriptionTier.CERTIFIED) OubanguiBlue else Color.White,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_subscription_plans_button"),
                ) {
                    Text(
                        text = when (activeTier) {
                            SubscriptionTier.FREE -> "Booster"
                            SubscriptionTier.BOOST -> "Certifier"
                            SubscriptionTier.CERTIFIED -> "Prolonger"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun SubscriptionPlansSheet(
    currentTier: SubscriptionTier,
    onSubscribe: (tier: SubscriptionTier, paymentMethod: String, paymentRef: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedTier by rememberSaveable {
        mutableStateOf(
            if (currentTier == SubscriptionTier.BOOST) SubscriptionTier.CERTIFIED else SubscriptionTier.CERTIFIED,
        )
    }
    var paymentMethod by rememberSaveable { mutableStateOf("Orange Money") }
    var paymentRef by rememberSaveable { mutableStateOf("") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Abonnements & certification",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Simulation locale · Aucun prélèvement réel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = "Fermer")
            }
        }

        // Pro Boost plan
        PlanOptionCard(
            tier = SubscriptionTier.BOOST,
            selected = selectedTier == SubscriptionTier.BOOST,
            isCurrent = currentTier == SubscriptionTier.BOOST,
            title = "Pro Boost",
            priceLabel = "5 000 FCFA / mois",
            perks = listOf(
                "Profil mis en avant avant les comptes gratuits",
                "Badge ambre « Mis en avant » dans l’annuaire",
                "Meilleur placement dans les offres aux clients",
            ),
            onClick = { selectedTier = SubscriptionTier.BOOST },
            testTag = "select_plan_boost",
        )

        // Pro Certified plan
        PlanOptionCard(
            tier = SubscriptionTier.CERTIFIED,
            selected = selectedTier == SubscriptionTier.CERTIFIED,
            isCurrent = currentTier == SubscriptionTier.CERTIFIED,
            title = "Pro Certifié",
            priceLabel = "10 000 FCFA / mois",
            perks = listOf(
                "Badge officiel « Certifié Pro » (en plus du compte vérifié)",
                "1re position prioritaire dans les recherches & offres",
                "Encadré premium sur vos cartes artisan et candidatures",
                "Tous les avantages Pro Boost inclus (30 jours)",
            ),
            onClick = { selectedTier = SubscriptionTier.CERTIFIED },
            testTag = "select_plan_certified",
        )

        Text(
            text = "Moyen de paiement Mobile Money",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Orange Money" to OrangeMoneyColor, "Moov Money" to MoovMoneyColor).forEach { (method, accent) ->
                val isSelected = paymentMethod == method
                FilterChip(
                    selected = isSelected,
                    onClick = { paymentMethod = method },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else accent,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text(method) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("plan_pay_${method.lowercase().replace(" ", "_")}"),
                )
            }
        }

        OutlinedTextField(
            value = paymentRef,
            onValueChange = { paymentRef = it; errorText = null },
            label = { Text("Référence SMS (simulation)") },
            placeholder = { Text("Ex. OM-849201") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("plan_payment_ref_input"),
        )

        if (errorText != null) {
            Text(
                text = errorText!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Button(
            onClick = {
                val cleanedRef = paymentRef.trim()
                if (cleanedRef.length < 4) {
                    errorText = "Saisissez une référence SMS (au moins 4 caractères, ex. OM-1234)."
                } else {
                    onSubscribe(selectedTier, paymentMethod, cleanedRef)
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedTier == SubscriptionTier.CERTIFIED) OubanguiBlue else SavannaGreen,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("confirm_subscription_button"),
        ) {
            Text(
                text = "Activer ${selectedTier.label} · ${formatFcfa(selectedTier.monthlyPriceFcfa)}",
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PlanOptionCard(
    tier: SubscriptionTier,
    selected: Boolean,
    isCurrent: Boolean,
    title: String,
    priceLabel: String,
    perks: List<String>,
    onClick: () -> Unit,
    testTag: String,
) {
    val accent = if (tier == SubscriptionTier.CERTIFIED) OubanguiBlue else BanguiGoldDark
    val borderColor = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
    val bgColor = when {
        selected && tier == SubscriptionTier.CERTIFIED -> OubanguiBlueSoft.copy(alpha = 0.55f)
        selected && tier == SubscriptionTier.BOOST -> BanguiGoldSoft.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (tier == SubscriptionTier.CERTIFIED) {
                            Icons.Rounded.WorkspacePremium
                        } else {
                            Icons.Rounded.RocketLaunch
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                    if (isCurrent) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = SavannaGreen,
                        ) {
                            Text(
                                text = "Actif",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = priceLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent,
                )
            }
            perks.forEach { perk ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SavannaGreen,
                        modifier = Modifier.size(16.dp).padding(top = 1.dp),
                    )
                    Text(
                        text = perk,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

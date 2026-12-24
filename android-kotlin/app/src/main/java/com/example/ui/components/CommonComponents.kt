package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.MissionEntity
import com.example.data.MissionStatus
import com.example.data.UserRole
import com.example.ui.LocalAppStrings
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.SavannaGreen
import com.example.util.ReceiptSharer
import java.io.File
import kotlin.math.max

/**
 * Read-only role indicator shown in the top bar once a user is signed into their dedicated space.
 * Changing between Client and Artisan strictly requires logging out back to the Portal.
 */
@Composable
fun ActiveSpaceBadge(
    role: UserRole,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val isArtisan = role == UserRole.ARTISAN
    val accent = if (isArtisan) SavannaGreen else MaterialTheme.colorScheme.primary
    Surface(
        modifier = modifier.testTag("active_space_badge_${role.key}"),
        shape = RoundedCornerShape(99.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Text(
            text = s.roleLabel(role),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/**
 * Legacy dual toggle kept unused for reference only — no longer mounted in public chrome.
 */
@Composable
fun RoleSwitcher(
    activeRole: UserRole,
    clientUnread: Int,
    artisanUnread: Int,
    onSelectRole: (UserRole) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(99.dp)),
        shape = RoundedCornerShape(99.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf(
                UserRole.CLIENT to clientUnread,
                UserRole.ARTISAN to artisanUnread,
            ).forEach { (role, badgeCount) ->
                val selected = role == activeRole
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        )
                        .clickable { onSelectRole(role) }
                        .testTag("role_switch_${role.key}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = s.roleLabel(role),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (badgeCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = if (selected) BanguiGold else MaterialTheme.colorScheme.tertiary,
                            ) {
                                Text(
                                    text = badgeCount.toString(),
                                    color = if (selected) Color(0xFF0B1A3A) else Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact FR / SG bilingual toggle pill.
 */
@Composable
fun LanguageToggleChip(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(99.dp)),
        shape = RoundedCornerShape(99.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == current
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(36.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { onSelect(lang) }
                        .padding(horizontal = 10.dp)
                        .testTag("lang_toggle_${lang.code}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = lang.badge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
fun SimulationChip(
    text: String = "Simulation locale · Données fictives",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun MissionStatusChip(
    status: MissionStatus,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val (bg, fg) = when (status) {
        MissionStatus.EN_ATTENTE -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        MissionStatus.ACCEPTEE -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        MissionStatus.EN_COURS -> Color(0xFFFFF1C2) to Color(0xFF664800)
        MissionStatus.TERMINEE -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        MissionStatus.REFUSEE, MissionStatus.ANNULEE, MissionStatus.EXPIREE ->
            MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = bg,
    ) {
        Text(
            text = s.statusLabel(status),
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun ExpiryCountdownPill(
    expiresAt: Long,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val remainingMs = max(0L, expiresAt - System.currentTimeMillis())
    val hours = (remainingMs / 3_600_000L).toInt()
    val minutes = ((remainingMs % 3_600_000L) / 60_000L).toInt()
    val text = if (remainingMs == 0L) s.expiredLabel
    else if (hours >= 1) "${s.expiresInPrefix} ${hours} h"
    else "${s.expiresInPrefix} ${minutes} min"

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = Color(0xFFFFF4C2),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.HourglassTop,
                contentDescription = null,
                tint = Color(0xFF664E00),
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF664E00),
            )
        }
    }
}

@Composable
fun MissionStepper(
    status: MissionStatus,
    modifier: Modifier = Modifier,
) {
    if (status == MissionStatus.REFUSEE || status == MissionStatus.ANNULEE || status == MissionStatus.EXPIREE) {
        MissionStatusChip(status = status, modifier = modifier)
        return
    }
    val s = LocalAppStrings.current
    val steps = listOf(
        s.statusLabel(MissionStatus.EN_ATTENTE),
        s.statusLabel(MissionStatus.ACCEPTEE),
        s.statusLabel(MissionStatus.EN_COURS),
        s.statusLabel(MissionStatus.TERMINEE),
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        steps.forEachIndexed { idx, label ->
            val reached = status.code >= idx
            val isCurrent = status.code == idx
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                when {
                                    idx == 0 -> Color.Transparent
                                    reached -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                },
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .size(if (isCurrent) 14.dp else 10.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    status == MissionStatus.TERMINEE -> SavannaGreen
                                    reached -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                },
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                when {
                                    idx == steps.lastIndex -> Color.Transparent
                                    status.code > idx -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                },
                            ),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanguiDropdownField(
    label: String,
    value: String,
    options: List<String>,
    placeholder: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    labelForOption: (String) -> String = { it },
    testTag: String = "dropdown_field",
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = if (value.isBlank()) "" else labelForOption(value),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .testTag(testTag),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(labelForOption(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
fun PortfolioPhotoGrid(
    photoPaths: List<String>,
    trade: String,
    modifier: Modifier = Modifier,
    showRemove: Boolean = false,
    onRemove: ((Int) -> Unit)? = null,
    showPlaceholderTilesWhenEmpty: Boolean = false,
) {
    val (start, end) = tradeGradient(trade)
    if (photoPaths.isEmpty() && showPlaceholderTilesWhenEmpty) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(3) { index ->
                val accent = when (index) {
                    0 -> Brush.linearGradient(listOf(start, end))
                    1 -> Brush.linearGradient(listOf(end, Color(0xFF289728)))
                    else -> Brush.linearGradient(listOf(Color(0xFF003082), end))
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = tradeIcon(trade),
                        contentDescription = "Illustration d’exemple",
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
        return
    }
    if (photoPaths.isEmpty()) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        photoPaths.take(3).forEachIndexed { index, path ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                AsyncImage(
                    model = File(path),
                    contentDescription = "Photo ${index + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (showRemove && onRemove != null) {
                    IconButton(
                        onClick = { onRemove(index) },
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Retirer la photo",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
        repeat((3 - photoPaths.size).coerceAtLeast(0)) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun AddPhotoButton(
    count: Int,
    maxCount: Int = 3,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = count < maxCount,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("add_photo_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AddPhotoAlternate,
                contentDescription = null,
                tint = if (count < maxCount) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$count / $maxCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ReceiptCard(
    mission: MissionEntity,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, SavannaGreen.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = SavannaGreen,
                )
                Text(
                    text = "Reçu ${mission.id}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Paiement confirmé",
                    tint = SavannaGreen,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text("Client : ${mission.clientName}", style = MaterialTheme.typography.bodyMedium)
            Text("Artisan : ${mission.artisanName}", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Montant : ${formatFcfa(mission.effectivePriceFcfa)}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
            mission.paymentMethod?.let {
                Text("Mode : $it", style = MaterialTheme.typography.bodyMedium)
            }
            mission.paymentRef?.let {
                Text("Référence : $it", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = "Confirmé le ${mission.paymentConfirmedDate ?: ""} (simulation)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { ReceiptSharer.shareAsPng(context, mission) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_receipt_png_${mission.id}"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(s.shareImage, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { ReceiptSharer.shareAsText(context, mission) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_receipt_txt_${mission.id}"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(s.shareText, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun RatingStarsRow(
    rating: Double,
    showNumeric: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = BanguiGold,
            modifier = Modifier.size(16.dp),
        )
        if (showNumeric) {
            Text(
                text = if (rating <= 0.0) "Nouveau" else String.format(java.util.Locale.FRANCE, "%.1f", rating),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun QuartierBadge(
    quartier: String,
    distanceKm: Double? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = if (distanceKm != null) {
                "$quartier · ${String.format(java.util.Locale.FRANCE, "%.1f", distanceKm)} km"
            } else quartier,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

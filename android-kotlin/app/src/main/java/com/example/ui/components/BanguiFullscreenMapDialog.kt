package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.data.ArtisanEntity
import com.example.data.BanguiReference
import com.example.ui.LocalAppStrings
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.OubanguiBlue

/**
 * Edge-to-edge fullscreen interactive Bangui map explorer with live trade filter chips,
 * neighborhood quick-jump bar, full 2D pan/pinch-zoom, and floating artisan preview card.
 */
@Composable
fun BanguiFullscreenMapDialog(
    userQuartier: String,
    artisans: List<ArtisanEntity>,
    selectedArtisanId: String?,
    selectedTrade: String,
    favoriteIds: Set<String>,
    distanceFor: (ArtisanEntity) -> Double,
    onSelectArtisan: (String?) -> Unit,
    onSelectTrade: (String) -> Unit,
    onOpenArtisan: (ArtisanEntity) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = LocalAppStrings.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var focusedQuartier by remember { mutableStateOf<String?>(null) }

    val selectedArtisan = remember(artisans, selectedArtisanId) {
        artisans.firstOrNull { it.id == selectedArtisanId }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("fullscreen_map_dialog"),
        ) {
            // Main full-bleed interactive map viewport
            InteractiveBanguiMapSurface(
                userQuartier = userQuartier,
                artisans = artisans,
                selectedArtisanId = selectedArtisanId,
                focusedQuartier = focusedQuartier,
                favoriteIds = favoriteIds,
                distanceFor = distanceFor,
                isFullscreen = true,
                onSelectArtisan = onSelectArtisan,
                onFocusQuartier = { q ->
                    focusedQuartier = if (focusedQuartier == q) null else q
                },
                onToggleFullscreen = onDismiss,
                modifier = Modifier.fillMaxSize(),
            )

            // Top floating header + trade filter chips
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 8.dp)
                    .zIndex(20f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = (if (isDark) Color(0xFF0E1830) else Color.White).copy(alpha = 0.94f),
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Color.White.copy(alpha = 0.14f) else OubanguiBlue.copy(alpha = 0.12f),
                        ),
                        shadowElevation = 4.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (isDark) BanguiGold else OubanguiBlue,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Carte de Bangui",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "· ${artisans.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isDark) BanguiGold else OubanguiBlue,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_fullscreen_map_button"),
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = CircleShape,
                            color = (if (isDark) Color(0xFF0E1830) else Color.White).copy(alpha = 0.94f),
                            border = BorderStroke(
                                1.dp,
                                if (isDark) Color.White.copy(alpha = 0.14f) else OubanguiBlue.copy(alpha = 0.12f),
                            ),
                            shadowElevation = 4.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Fermer la carte plein écran",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                // Trade filter chip strip synced directly with DirectoryScreen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val mapTrades = buildList {
                        addAll(BanguiReference.FEATURED_TRADES)
                        if (selectedTrade.isNotBlank() && selectedTrade !in this) {
                            add(0, selectedTrade)
                        }
                    }
                    val cats = listOf("" to s.catAll) + mapTrades.map { tradeKey ->
                        tradeKey to s.categoryLabel(tradeKey, BanguiReference.categoryLabelFor(tradeKey))
                    }
                    cats.forEach { (tradeKey, label) ->
                        val selected = selectedTrade == tradeKey
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTrade(tradeKey) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (tradeKey.isBlank()) Icons.Rounded.Apps else tradeIcon(tradeKey),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = (if (isDark) Color(0xFF0E1830) else Color.White).copy(alpha = 0.92f),
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                iconColor = if (tradeKey.isBlank()) MaterialTheme.colorScheme.primary else tradePinColor(tradeKey),
                                selectedContainerColor = OubanguiBlue,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = BanguiGold,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = if (isDark) Color.White.copy(alpha = 0.14f) else OubanguiBlue.copy(alpha = 0.12f),
                                selectedBorderColor = BanguiGold,
                            ),
                            elevation = FilterChipDefaults.filterChipElevation(elevation = 3.dp),
                            modifier = Modifier.testTag("map_filter_${tradeKey.ifBlank { "tous" }}"),
                        )
                    }
                }
            }

            // Bottom area: Quartier quick-jump bar + floating preview card
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 12.dp)
                    .zIndex(20f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnimatedVisibility(
                    visible = selectedArtisan != null,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                ) {
                    selectedArtisan?.let { art ->
                        MapPreviewCard(
                            artisan = art,
                            distanceKm = distanceFor(art),
                            isFavorite = art.id in favoriteIds,
                            onToggleFavorite = { onToggleFavorite(art.id) },
                            onDismiss = { onSelectArtisan(null) },
                            onOpen = {
                                onDismiss()
                                onOpenArtisan(art)
                            },
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }
                }

                // Quick-jump quartier pill strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BanguiReference.QUARTIERS.forEach { qp ->
                        val count = artisans.count { it.quartier == qp.name }
                        val isFocused = focusedQuartier == qp.name
                        Surface(
                            onClick = {
                                focusedQuartier = if (isFocused) null else qp.name
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = when {
                                isFocused -> BanguiGold
                                isDark -> Color(0xFF0E1830).copy(alpha = 0.92f)
                                else -> Color.White.copy(alpha = 0.94f)
                            },
                            border = BorderStroke(
                                width = if (isFocused) 1.5.dp else 1.dp,
                                color = if (isFocused) OubanguiBlue else if (isDark) Color.White.copy(alpha = 0.14f) else OubanguiBlue.copy(alpha = 0.12f),
                            ),
                            shadowElevation = 3.dp,
                            modifier = Modifier.testTag("map_jump_${qp.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = qp.name,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isFocused) FontWeight.Bold else FontWeight.SemiBold,
                                    ),
                                    color = if (isFocused) Color(0xFF0B1A3A) else MaterialTheme.colorScheme.onSurface,
                                )
                                if (count > 0) {
                                    Text(
                                        text = "($count)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isFocused) OubanguiBlue else if (isDark) BanguiGold else OubanguiBlue,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.size(4.dp))
                }
            }
        }
    }
}

package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ArtisanEntity
import com.example.data.BanguiReference
import com.example.data.SortMode
import com.example.ui.DirectoryFilters
import com.example.ui.LocalAppStrings
import com.example.ui.components.ArtisanAvatar
import com.example.ui.components.ArtisanStatusBadgesRow
import com.example.ui.components.BanguiMapCard
import com.example.ui.components.QuartierBadge
import com.example.ui.components.RatingStarsRow
import com.example.ui.components.ServiceCatalogModalSheet
import com.example.ui.components.formatFcfa
import com.example.ui.components.tradeIcon
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.LateriteRed
import com.example.ui.theme.OubanguiBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectoryScreen(
    clientName: String,
    clientQuartier: String,
    searchQuery: String,
    selectedTrade: String,
    sortMode: SortMode,
    filters: DirectoryFilters,
    favoriteIds: Set<String>,
    selectedMapArtisanId: String?,
    artisans: List<ArtisanEntity>,
    distanceFor: (ArtisanEntity) -> Double,
    onSearchChange: (String) -> Unit,
    onSelectTrade: (String) -> Unit,
    onSelectSort: (SortMode) -> Unit,
    onUpdateFilters: (DirectoryFilters) -> Unit,
    onResetFilters: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectMapArtisan: (String?) -> Unit,
    onOpenArtisan: (ArtisanEntity) -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    var showFilterSheet by remember { mutableStateOf(false) }
    var showCatalogSheet by remember { mutableStateOf(false) }

    if (showCatalogSheet) {
        ServiceCatalogModalSheet(
            selectedTrade = selectedTrade,
            includeAllOption = true,
            allOptionLabel = "Tous les métiers & services",
            onSelectTrade = { picked ->
                onSelectTrade(picked)
                showCatalogSheet = false
            },
            onDismiss = { showCatalogSheet = false },
        )
    }

    if (showFilterSheet) {
        var tempFilters by remember(filters) { mutableStateOf(filters) }
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(s.filters, style = MaterialTheme.typography.headlineSmall)

                Text(s.maxPrice, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BanguiReference.PRICE_FILTERS.forEach { price ->
                        val selected = tempFilters.maxPriceFcfa == price
                        FilterChip(
                            selected = selected,
                            onClick = { tempFilters = tempFilters.copy(maxPriceFcfa = price) },
                            label = {
                                Text(
                                    text = if (price == null) s.catAll else "≤ ${price / 1000}k",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Text(s.minRating, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BanguiReference.RATING_FILTERS.forEach { rating ->
                        val selected = tempFilters.minRating == rating
                        FilterChip(
                            selected = selected,
                            onClick = { tempFilters = tempFilters.copy(minRating = rating) },
                            label = {
                                Text(
                                    text = if (rating <= 0.0) s.catAll else "≥ $rating ★",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(s.favoritesOnly, style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = tempFilters.favoritesOnly,
                        onCheckedChange = { tempFilters = tempFilters.copy(favoritesOnly = it) },
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onResetFilters()
                            showFilterSheet = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text(s.reset)
                    }
                    Button(
                        onClick = {
                            onUpdateFilters(tempFilters)
                            showFilterSheet = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apply_filters_button"),
                    ) {
                        Text(s.apply)
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
                        text = "${s.hello} ${clientName.ifBlank { "Client" }}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${s.youAreIn} ${clientQuartier.ifBlank { "Bangui" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(
                    onClick = onEditProfile,
                    modifier = Modifier.testTag("edit_profile_shortcut"),
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(s.editProfile)
                }
            }
        }

        // Refined Interactive Map with zoom, pan, quartier focus & fullscreen explorer
        item(key = "map") {
            BanguiMapCard(
                userQuartier = clientQuartier.ifBlank { "Miskine" },
                artisans = artisans,
                selectedArtisanId = selectedMapArtisanId,
                favoriteIds = favoriteIds,
                distanceFor = distanceFor,
                onSelectArtisan = onSelectMapArtisan,
                onOpenArtisan = onOpenArtisan,
                onToggleFavorite = onToggleFavorite,
                selectedTrade = selectedTrade,
                onSelectTrade = onSelectTrade,
            )
        }

        // Search + Filter button row
        item(key = "search") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(s.searchPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Effacer")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("directory_search_input"),
                )
                Surface(
                    onClick = { showFilterSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    color = if (filters.activeCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (filters.activeCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("open_filters_button"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = s.filters,
                            tint = if (filters.activeCount > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                        if (filters.activeCount > 0) {
                            Text(
                                text = filters.activeCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Compact 3x2 Category Grid (4 featured + Tous + Catalogue complet)
        item(key = "categories") {
            val quickTrades = BanguiReference.FEATURED_TRADES.take(4)
            val quickGrid = listOf("" to s.catAll) +
                quickTrades.map { tradeKey ->
                    tradeKey to s.categoryLabel(tradeKey, BanguiReference.categoryLabelFor(tradeKey))
                } +
                listOf("__catalog__" to "Catalogue (${BanguiReference.CATEGORIES.size})")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quickGrid.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowItems.forEach { (tradeKey, label) ->
                            val isCatalogBtn = tradeKey == "__catalog__"
                            val isCatalogSelected = isCatalogBtn && selectedTrade.isNotBlank() && selectedTrade !in quickTrades
                            val selected = if (isCatalogBtn) isCatalogSelected else selectedTrade == tradeKey
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (isCatalogBtn) showCatalogSheet = true else onSelectTrade(tradeKey)
                                    }
                                    .testTag(if (isCatalogBtn) "open_full_catalog_button" else "cat_${tradeKey.ifBlank { "tous" }}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 11.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isCatalogBtn -> Icons.Rounded.Search
                                            tradeKey.isBlank() -> Icons.Rounded.Apps
                                            else -> tradeIcon(tradeKey)
                                        },
                                        contentDescription = if (isCatalogBtn) "Ouvrir tout le catalogue des métiers" else null,
                                        tint = if (selected || isCatalogBtn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(21.dp),
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected || isCatalogBtn) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (selected || isCatalogBtn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
                if (selectedTrade.isNotBlank() && selectedTrade !in quickTrades) {
                    FilterChip(
                        selected = true,
                        onClick = { onSelectTrade("") },
                        leadingIcon = {
                            Icon(tradeIcon(selectedTrade), contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        trailingIcon = {
                            Icon(Icons.Rounded.Close, contentDescription = "Retirer le filtre", modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(
                                text = "$selectedTrade (${BanguiReference.categoryLabelFor(selectedTrade)})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("active_catalog_trade_chip"),
                    )
                }
            }
        }

        // Quick Favorites + Sort Row
        item(key = "sort") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = filters.favoritesOnly,
                    onClick = { onUpdateFilters(filters.copy(favoritesOnly = !filters.favoritesOnly)) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (filters.favoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("${s.catFavorites} (${favoriteIds.size})", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LateriteRed,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                    ),
                    modifier = Modifier.testTag("favorites_quick_chip"),
                )
                Spacer(Modifier.weight(1f))
                SortMode.entries.forEach { mode ->
                    FilterChip(
                        selected = sortMode == mode,
                        onClick = { onSelectSort(mode) },
                        label = {
                            Text(
                                text = if (mode == SortMode.DISTANCE) s.sortNearest else s.sortRated,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("sort_${mode.key}"),
                    )
                }
            }
        }

        if (artisans.isEmpty()) {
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
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(s.noArtisanFound, style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onResetFilters) {
                            Text(s.showAllTrades)
                        }
                    }
                }
            }
        } else {
            items(artisans, key = { it.id }) { artisan ->
                ArtisanListCard(
                    artisan = artisan,
                    distanceKm = distanceFor(artisan),
                    isFavorite = artisan.id in favoriteIds,
                    onToggleFavorite = { onToggleFavorite(artisan.id) },
                    onClick = { onOpenArtisan(artisan) },
                )
            }
        }

        item(key = "bottom_spacer") {
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ArtisanListCard(
    artisan: ArtisanEntity,
    distanceKm: Double,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    val cardBorder = when {
        artisan.hasActiveCertification -> BorderStroke(1.5.dp, OubanguiBlue.copy(alpha = 0.6f))
        artisan.hasActiveBoost -> BorderStroke(1.5.dp, BanguiGold)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("artisan_card_${artisan.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (artisan.hasActiveBoost) 2.dp else 1.dp,
        border = cardBorder,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ArtisanAvatar(name = artisan.name, trade = artisan.trade, size = 54.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = artisan.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = artisan.trade,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    RatingStarsRow(rating = artisan.ratingAvg)
                }
                QuartierBadge(quartier = artisan.quartier, distanceKm = distanceKm)
                ArtisanStatusBadgesRow(artisan = artisan, compact = true)
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_button_${artisan.id}"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                        tint = if (isFavorite) LateriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    Text(
                        text = formatFcfa(artisan.baseRateFcfa),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

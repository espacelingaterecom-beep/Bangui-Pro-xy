package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BanguiReference
import com.example.data.TradeCategory
import com.example.ui.LocalAppStrings

/**
 * Clickable form field that opens the full searchable catalog of 100+ trades & services
 * grouped across 10 sectors.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeCatalogPickerField(
    label: String,
    value: String,
    placeholder: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    includeAllOption: Boolean = false,
    allOptionLabel: String = "Tous les métiers",
    testTag: String = "trade_catalog_field",
) {
    var showSheet by remember { mutableStateOf(false) }
    val displayValue = when {
        value.isBlank() && includeAllOption -> allOptionLabel
        value.isBlank() -> ""
        else -> BanguiReference.categoryLabelFor(value).let { catLabel ->
            if (catLabel.equals(value, ignoreCase = true)) value else "$value ($catLabel)"
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showSheet = true }
            .testTag(testTag),
    ) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            leadingIcon = {
                Icon(
                    imageVector = if (value.isBlank()) Icons.Rounded.Apps else tradeIcon(value),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Ouvrir le catalogue des métiers",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLeadingIconColor = MaterialTheme.colorScheme.primary,
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }

    if (showSheet) {
        ServiceCatalogModalSheet(
            selectedTrade = value,
            includeAllOption = includeAllOption,
            allOptionLabel = allOptionLabel,
            onSelectTrade = { picked ->
                onSelect(picked)
                showSheet = false
            },
            onDismiss = { showSheet = false },
        )
    }
}

/**
 * Full-height ModalBottomSheet displaying all 100+ trades & services grouped by sector,
 * with live accent-insensitive search and sector filter chips.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceCatalogModalSheet(
    selectedTrade: String,
    includeAllOption: Boolean = false,
    allOptionLabel: String = "Tous les métiers",
    onSelectTrade: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        ServiceCatalogSheetContent(
            selectedTrade = selectedTrade,
            includeAllOption = includeAllOption,
            allOptionLabel = allOptionLabel,
            onSelectTrade = onSelectTrade,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun ServiceCatalogSheetContent(
    selectedTrade: String,
    includeAllOption: Boolean,
    allOptionLabel: String,
    onSelectTrade: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = LocalAppStrings.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedSectorKey by rememberSaveable { mutableStateOf("") }

    val matching = remember(query, selectedSectorKey) {
        BanguiReference.searchTrades(query, selectedSectorKey.ifBlank { null })
    }
    val grouped = remember(matching) {
        BanguiReference.SERVICE_SECTORS.mapNotNull { sector ->
            val items = matching.filter { it.sectorKey == sector.key }
            if (items.isEmpty()) null else sector to items
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.88f)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Catalogue des métiers & services",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "${matching.size} service(s) sur ${BanguiReference.CATEGORIES.size} · ${BanguiReference.SERVICE_SECTORS.size} secteurs",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_catalog_sheet_button"),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Fermer le catalogue")
            }
        }

        // Instant Search Bar
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Ex. traiteur, plombier, clim, photo, ménage…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("catalog_search_input"),
        )

        // Sector Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item(key = "sector_all") {
                FilterChip(
                    selected = selectedSectorKey.isBlank(),
                    onClick = { selectedSectorKey = "" },
                    label = { Text("Tous (${BanguiReference.CATEGORIES.size})", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("catalog_sector_all"),
                )
            }
            items(BanguiReference.SERVICE_SECTORS, key = { it.key }) { sector ->
                val count = remember(sector.key) { BanguiReference.tradesInSector(sector.key).size }
                val isSelected = selectedSectorKey == sector.key
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedSectorKey = if (isSelected) "" else sector.key },
                    leadingIcon = {
                        Icon(
                            imageVector = sectorIcon(sector.key),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("${sector.shortLabel} ($count)", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("catalog_sector_${sector.key}"),
                )
            }
        }

        // Scrollable Grouped List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (includeAllOption && query.isBlank() && selectedSectorKey.isBlank()) {
                item(key = "option_all_trades") {
                    CatalogTradeRow(
                        title = allOptionLabel,
                        subtitle = "Afficher tous les artisans & services",
                        icon = Icons.Rounded.Apps,
                        gradient = MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.tertiary,
                        selected = selectedTrade.isBlank(),
                        onClick = { onSelectTrade("") },
                        testTag = "catalog_pick_all",
                    )
                }
            }

            if (grouped.isEmpty()) {
                item(key = "catalog_empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Aucun métier trouvé pour « $query »",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "Essayez un autre mot-clé (ex. traiteur, solaire, couture, chauffeur).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                grouped.forEach { (sector, trades) ->
                    item(key = "header_${sector.key}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = sectorIcon(sector.key),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${sector.label} (${trades.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    items(trades, key = { it.trade }) { cat: TradeCategory ->
                        CatalogTradeRow(
                            title = cat.trade,
                            subtitle = s.categoryLabel(cat.trade, cat.categoryLabel),
                            icon = tradeIcon(cat.trade),
                            gradient = tradeGradient(cat.trade),
                            selected = selectedTrade == cat.trade,
                            onClick = { onSelectTrade(cat.trade) },
                            testTag = "catalog_pick_${BanguiReference.normalizeForSearch(cat.trade).replace(Regex("[^a-z0-9]+"), "_")}",
                        )
                    }
                }
            }

            item(key = "bottom_pad") { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun CatalogTradeRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: Pair<Color, Color>,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Brush.linearGradient(listOf(gradient.first, gradient.second)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Sélectionné",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

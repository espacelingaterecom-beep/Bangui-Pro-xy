package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArtisanEntity
import com.example.ui.LocalAppStrings
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.LateriteRed
import com.example.ui.theme.OubanguiBlue
import com.example.ui.theme.SavannaGreen

/**
 * Display coordinates (normalized 0f..1f) aligned to the illustrated Bangui base map
 * (img_bangui_map_light / img_bangui_map_dark). Distances still come from BanguiReference.
 */
internal object BanguiMapDisplayCoords {
    val QUARTIER_POSITIONS: Map<String, Offset> = mapOf(
        "Bégoua" to Offset(0.49f, 0.16f),
        "Combattant" to Offset(0.31f, 0.30f),
        "Gobongo" to Offset(0.66f, 0.28f),
        "Miskine" to Offset(0.48f, 0.44f),
        "PK5" to Offset(0.31f, 0.56f),
        "Centre-ville" to Offset(0.58f, 0.62f),
        "Bimbo" to Offset(0.19f, 0.72f),
    )

    val RIVER_LABEL_POS = Offset(0.79f, 0.72f)
    const val RIVER_LABEL_ROTATION = -33f

    fun positionFor(quartier: String): Offset =
        QUARTIER_POSITIONS[quartier] ?: Offset(0.48f, 0.44f)
}

internal fun tradePinColor(trade: String): Color = when (trade) {
    "Plombier" -> OubanguiBlue
    "Électricienne" -> Color(0xFFD98A00)
    "Maçon" -> Color(0xFFB44C1E)
    "Coiffeuse" -> LateriteRed
    "Mécanicien" -> SavannaGreen
    else -> when (com.example.data.BanguiReference.sectorForTrade(trade)?.key) {
        "btp" -> Color(0xFFB44C1E)
        "auto" -> SavannaGreen
        "tech" -> Color(0xFF00838F)
        "food" -> Color(0xFFEF6C00)
        "events" -> Color(0xFF7B1FA2)
        "home" -> Color(0xFF00695C)
        "beauty" -> LateriteRed
        "edu" -> Color(0xFF3949AB)
        "care" -> Color(0xFFD81B60)
        "pro" -> Color(0xFF455A64)
        else -> OubanguiBlue
    }
}

@Composable
internal fun QuartierMapLabel(
    name: String,
    isUserQuartier: Boolean,
    isFocused: Boolean = false,
    artisanCount: Int = 0,
    isDark: Boolean,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        isFocused -> BanguiGold
        isUserQuartier -> OubanguiBlue.copy(alpha = if (isDark) 0.94f else 0.90f)
        isDark -> Color(0xFF0E1830).copy(alpha = 0.82f)
        else -> Color.White.copy(alpha = 0.88f)
    }
    val textColor = when {
        isFocused -> Color(0xFF0B1A3A)
        isUserQuartier -> Color.White
        isDark -> Color(0xFFDCE6FA)
        else -> Color(0xFF233252)
    }

    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$name ($artisanCount artisans)" }
            .testTag("map_quartier_${name.lowercase()}"),
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = when {
            isFocused -> BorderStroke(1.5.dp, OubanguiBlue)
            isUserQuartier -> BorderStroke(1.dp, BanguiGold.copy(alpha = 0.9f))
            else -> BorderStroke(0.6.dp, if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFFCBD4E8))
        },
        shadowElevation = if (isFocused || isUserQuartier) 4.dp else 1.5.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (isFocused || isUserQuartier) FontWeight.Bold else FontWeight.SemiBold,
                    letterSpacing = 0.1.sp,
                ),
                color = textColor,
                maxLines = 1,
            )
            if (artisanCount > 0) {
                Text(
                    text = "· $artisanCount",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (isFocused) OubanguiBlue else if (isUserQuartier) BanguiGold else OubanguiBlue,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun UserPulseMarker(
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "user_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_scale",
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.48f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_alpha",
    )

    Box(
        modifier = modifier.size(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Soft radar pulse ring
        Box(
            modifier = Modifier
                .size(26.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(OubanguiBlue.copy(alpha = pulseAlpha)),
        )
        // Static outer halo
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(BanguiGold.copy(alpha = 0.28f)),
        )
        // Crisp white-bordered blue ring with gold center
        Box(
            modifier = Modifier
                .size(16.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .padding(2.dp)
                .clip(CircleShape)
                .background(OubanguiBlue)
                .padding(2.5.dp)
                .clip(CircleShape)
                .background(BanguiGold),
        )
    }
}

@Composable
internal fun ArtisanMapPin(
    artisan: ArtisanEntity,
    isSelected: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pinColor = tradePinColor(artisan.trade)
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.2f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "pin_scale",
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .semantics {
                contentDescription = "${artisan.name}, ${artisan.trade}, ${formatFcfa(artisan.baseRateFcfa)}"
            }
            .testTag("map_pin_${artisan.id}"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.scale(scale),
            contentAlignment = Alignment.Center,
        ) {
            if (isSelected) {
                // Glowing golden ring behind selected pin
                Box(
                    modifier = Modifier
                        .offset(y = (-2).dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BanguiGold.copy(alpha = 0.40f))
                        .border(1.5.dp, BanguiGold, CircleShape),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    // Main circular badge
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 32.dp else 28.dp)
                            .shadow(
                                elevation = if (isSelected) 8.dp else 4.dp,
                                shape = CircleShape,
                            )
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) OubanguiBlue else pinColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = tradeIcon(artisan.trade),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(if (isSelected) 16.dp else 14.dp),
                        )
                    }

                    // Tiny favorite badge dot
                    if (isFavorite) {
                        Box(
                            modifier = Modifier
                                .offset(x = 3.dp, y = (-3).dp)
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(1.5.dp)
                                .clip(CircleShape)
                                .background(LateriteRed),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(7.dp),
                            )
                        }
                    }
                }

                // Teardrop pointer tip
                Canvas(
                    modifier = Modifier
                        .offset(y = (-2).dp)
                        .size(width = 10.dp, height = 6.dp),
                ) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width / 2f, size.height)
                        close()
                    }
                    drawPath(path, color = Color.White)
                    val inner = Path().apply {
                        moveTo(size.width * 0.2f, 0f)
                        lineTo(size.width * 0.8f, 0f)
                        lineTo(size.width / 2f, size.height * 0.72f)
                        close()
                    }
                    drawPath(inner, color = if (isSelected) OubanguiBlue else pinColor)
                }
            }
        }
    }
}

@Composable
internal fun SelectedPinPriceBubble(
    priceFcfa: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = OubanguiBlue,
        border = BorderStroke(1.5.dp, BanguiGold),
        shadowElevation = 6.dp,
    ) {
        Text(
            text = formatFcfa(priceFcfa),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = Color.White,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
internal fun MapPreviewCard(
    artisan: ArtisanEntity,
    distanceKm: Double,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val accentColor = tradePinColor(artisan.trade)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("map_preview_card"),
    ) {
        Column {
            // Subtle trade-colored top accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accentColor),
            )
            Column(
                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ArtisanAvatar(name = artisan.name, trade = artisan.trade, size = 46.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = artisan.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (artisan.isValidated) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Validé",
                                    tint = SavannaGreen,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = artisan.trade,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = accentColor,
                            )
                            RatingStarsRow(rating = artisan.ratingAvg)
                        }
                        QuartierBadge(quartier = artisan.quartier, distanceKm = distanceKm)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("map_preview_fav_button"),
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favori",
                                tint = if (isFavorite) LateriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Fermer l’aperçu",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = formatFcfa(artisan.baseRateFcfa),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    Button(
                        onClick = onOpen,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OubanguiBlue),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("map_preview_open_button"),
                    ) {
                        Text(s.viewProfile)
                    }
                }
            }
        }
    }
}

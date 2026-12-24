package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.ArtisanEntity
import com.example.data.BanguiReference
import com.example.ui.LocalAppStrings
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.LateriteRed
import com.example.ui.theme.OubanguiBlue
import com.example.ui.theme.SavannaGreen
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private const val MAP_IMAGE_ASPECT = 1.5f
private const val MIN_ZOOM = 1.0f
private const val MAX_ZOOM = 3.0f

private fun clampPan(pan: Offset, viewW: Float, viewH: Float, worldW: Float, worldH: Float, zoom: Float): Offset {
    val maxX = max(0f, (worldW * zoom - viewW) / 2f)
    val maxY = max(0f, (worldH * zoom - viewH) / 2f)
    return Offset(
        x = pan.x.coerceIn(-maxX, maxX),
        y = pan.y.coerceIn(-maxY, maxY),
    )
}

private fun normToScreen(
    norm: Offset,
    viewW: Float,
    viewH: Float,
    worldW: Float,
    worldH: Float,
    zoom: Float,
    pan: Offset,
): Offset = Offset(
    x = (norm.x - 0.5f) * worldW * zoom + viewW / 2f + pan.x,
    y = (norm.y - 0.5f) * worldH * zoom + viewH / 2f + pan.y,
)

private fun targetPanForNorm(
    norm: Offset,
    viewW: Float,
    viewH: Float,
    worldW: Float,
    worldH: Float,
    targetZoom: Float,
): Offset = clampPan(
    pan = Offset(
        x = (0.5f - norm.x) * worldW * targetZoom,
        y = (0.5f - norm.y) * worldH * targetZoom,
    ),
    viewW = viewW,
    viewH = viewH,
    worldW = worldW,
    worldH = worldH,
    zoom = targetZoom,
)

/**
 * Embedded interactive Bangui map card with pinch/button zoom, drag pan when zoomed,
 * tappable neighborhood labels, artisan pins, floating preview card, and fullscreen explorer.
 */
@Composable
fun BanguiMapCard(
    userQuartier: String,
    artisans: List<ArtisanEntity>,
    selectedArtisanId: String?,
    favoriteIds: Set<String>,
    distanceFor: (ArtisanEntity) -> Double,
    onSelectArtisan: (String?) -> Unit,
    onOpenArtisan: (ArtisanEntity) -> Unit,
    onToggleFavorite: (String) -> Unit,
    selectedTrade: String = "",
    onSelectTrade: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var focusedQuartier by remember { mutableStateOf<String?>(null) }
    var showFullscreen by remember { mutableStateOf(false) }

    val selectedArtisan = remember(artisans, selectedArtisanId) {
        artisans.firstOrNull { it.id == selectedArtisanId }
    }

    if (showFullscreen) {
        BanguiFullscreenMapDialog(
            userQuartier = userQuartier,
            artisans = artisans,
            selectedArtisanId = selectedArtisanId,
            selectedTrade = selectedTrade,
            favoriteIds = favoriteIds,
            distanceFor = distanceFor,
            onSelectArtisan = onSelectArtisan,
            onSelectTrade = onSelectTrade,
            onOpenArtisan = onOpenArtisan,
            onToggleFavorite = onToggleFavorite,
            onDismiss = { showFullscreen = false },
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bangui_map_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) Color.White.copy(alpha = 0.12f) else OubanguiBlue.copy(alpha = 0.14f),
        ),
        shadowElevation = 4.dp,
    ) {
        Column {
            InteractiveBanguiMapSurface(
                userQuartier = userQuartier,
                artisans = artisans,
                selectedArtisanId = selectedArtisanId,
                focusedQuartier = focusedQuartier,
                favoriteIds = favoriteIds,
                distanceFor = distanceFor,
                isFullscreen = false,
                onSelectArtisan = onSelectArtisan,
                onFocusQuartier = { q ->
                    focusedQuartier = if (focusedQuartier == q) null else q
                },
                onToggleFullscreen = { showFullscreen = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.48f)
                    .clip(
                        if (selectedArtisan != null) {
                            RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                        } else {
                            RoundedCornerShape(22.dp)
                        },
                    ),
            )

            AnimatedVisibility(
                visible = selectedArtisan != null,
                enter = expandVertically() + slideInVertically { it / 3 } + fadeIn(),
                exit = shrinkVertically() + slideOutVertically { it / 3 } + fadeOut(),
            ) {
                selectedArtisan?.let { art ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(10.dp),
                    ) {
                        MapPreviewCard(
                            artisan = art,
                            distanceKm = distanceFor(art),
                            isFavorite = art.id in favoriteIds,
                            onToggleFavorite = { onToggleFavorite(art.id) },
                            onDismiss = { onSelectArtisan(null) },
                            onOpen = { onOpenArtisan(art) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Shared zoomable/pannable Bangui map surface locked accurately to the 3:2 illustrated base map.
 */
@Composable
internal fun InteractiveBanguiMapSurface(
    userQuartier: String,
    artisans: List<ArtisanEntity>,
    selectedArtisanId: String?,
    focusedQuartier: String?,
    favoriteIds: Set<String>,
    distanceFor: (ArtisanEntity) -> Double,
    isFullscreen: Boolean,
    onSelectArtisan: (String?) -> Unit,
    onFocusQuartier: (String?) -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val mapResId = if (isDark) {
        R.drawable.img_bangui_map_dark_1798074411213
    } else {
        R.drawable.img_bangui_map_light_1798074409244
    }

    val scope = rememberCoroutineScope()
    val zoomAnim = remember { Animatable(1f) }
    val panAnim = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val zoom = zoomAnim.value
    val pan = panAnim.value

    val userNorm = remember(userQuartier) { BanguiMapDisplayCoords.positionFor(userQuartier) }

    val pinPositions = remember(artisans) {
        val grouped = artisans.groupBy { it.quartier }
        buildList {
            grouped.forEach { (quartier, group) ->
                val center = BanguiMapDisplayCoords.positionFor(quartier)
                group.forEachIndexed { idx, art ->
                    val offset = if (group.size == 1) {
                        Offset(0f, -0.055f)
                    } else {
                        val spreadAngle = -PI * 0.85 + (PI * 0.70) * (idx.toDouble() / (group.size - 1).coerceAtLeast(1))
                        Offset(
                            x = (cos(spreadAngle) * 0.068).toFloat(),
                            y = (sin(spreadAngle) * 0.072).toFloat() - 0.025f,
                        )
                    }
                    add(
                        art to Offset(
                            x = (center.x + offset.x).coerceIn(0.08f, 0.90f),
                            y = (center.y + offset.y).coerceIn(0.14f, 0.84f),
                        ),
                    )
                }
            }
        }
    }

    val selectedEntry = remember(pinPositions, selectedArtisanId) {
        pinPositions.firstOrNull { it.first.id == selectedArtisanId }
    }

    BoxWithConstraints(
        modifier = modifier.semantics { contentDescription = "Carte interactive de Bangui" },
    ) {
        val density = LocalDensity.current
        val viewW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val viewH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val worldW = max(viewW, viewH * MAP_IMAGE_ASPECT)
        val worldH = max(viewH, viewW / MAP_IMAGE_ASPECT)
        val pinBoxHalfPx = with(density) { 24.dp.toPx() }

        fun animateCamera(targetZoom: Float, targetNorm: Offset? = null) {
            val z = targetZoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
            val nextPan = if (targetNorm != null) {
                targetPanForNorm(targetNorm, viewW, viewH, worldW, worldH, z)
            } else {
                clampPan(pan * (z / zoom.coerceAtLeast(0.01f)), viewW, viewH, worldW, worldH, z)
            }
            scope.launch {
                launch { zoomAnim.animateTo(z, spring(stiffness = 380f)) }
                launch { panAnim.animateTo(nextPan, spring(stiffness = 380f)) }
            }
        }

        // Smoothly glide camera when a quartier pill or bottom jump chip is selected
        LaunchedEffect(focusedQuartier, viewW, viewH) {
            if (focusedQuartier != null) {
                val target = BanguiMapDisplayCoords.positionFor(focusedQuartier)
                val targetZ = zoomAnim.value.coerceAtLeast(1.85f)
                val p = targetPanForNorm(target, viewW, viewH, worldW, worldH, targetZ)
                launch { zoomAnim.animateTo(targetZ, spring(stiffness = 320f)) }
                launch { panAnim.animateTo(p, spring(stiffness = 320f)) }
            } else if (!isFullscreen && selectedArtisanId == null) {
                launch { zoomAnim.animateTo(1f, spring(stiffness = 320f)) }
                launch { panAnim.animateTo(Offset.Zero, spring(stiffness = 320f)) }
            }
        }

        // Interactive gesture layer: tap / double-tap zoom, pinch zoom & drag pan
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isFullscreen, zoom > 1.03f, viewW, viewH) {
                    detectTapGestures(
                        onTap = { onSelectArtisan(null) },
                        onDoubleTap = { tap ->
                            if (zoomAnim.value > 1.35f) {
                                onFocusQuartier(null)
                                animateCamera(1f, Offset(0.5f, 0.5f))
                            } else {
                                val nextZ = 2.0f
                                val tapNormX = ((tap.x - viewW / 2f - panAnim.value.x) / (worldW * zoomAnim.value) + 0.5f).coerceIn(0f, 1f)
                                val tapNormY = ((tap.y - viewH / 2f - panAnim.value.y) / (worldH * zoomAnim.value) + 0.5f).coerceIn(0f, 1f)
                                animateCamera(nextZ, Offset(tapNormX, tapNormY))
                            }
                        },
                    )
                }
                .pointerInput(isFullscreen, viewW, viewH) {
                    detectTransformGestures(panZoomLock = true) { _, panChange, zoomChange, _ ->
                        val currentZ = zoomAnim.value
                        val allowPan = isFullscreen || currentZ > 1.03f || zoomChange != 1f
                        if (!allowPan) return@detectTransformGestures
                        val nextZ = (currentZ * zoomChange).coerceIn(MIN_ZOOM, MAX_ZOOM)
                        val nextPan = clampPan(panAnim.value + panChange, viewW, viewH, worldW, worldH, nextZ)
                        scope.launch {
                            zoomAnim.snapTo(nextZ)
                            panAnim.snapTo(nextPan)
                        }
                    }
                },
        ) {
            // 1. Illustrated base map scaled identically to worldW × worldH
            Image(
                painter = painterResource(id = mapResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = pan.x
                        translationY = pan.y
                    },
            )

            // Subtle atmospheric vignette for overlay contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                (if (isDark) Color(0xFF070E1F) else Color(0xFF0B1A3A)).copy(alpha = if (isDark) 0.25f else 0.06f),
                                Color.Transparent,
                                Color.Transparent,
                                (if (isDark) Color(0xFF070E1F) else Color(0xFF0B1A3A)).copy(alpha = if (isDark) 0.26f else 0.08f),
                            ),
                        ),
                    ),
            )

            // 2. Curved route arc connecting user quartier and selected artisan
            if (selectedEntry != null) {
                val (_, artNorm) = selectedEntry
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val start = normToScreen(userNorm, viewW, viewH, worldW, worldH, zoom, pan)
                    val end = normToScreen(artNorm, viewW, viewH, worldW, worldH, zoom, pan)
                    val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
                    val ctrl = Offset(mid.x, mid.y - size.height * 0.11f)
                    val curve = Path().apply {
                        moveTo(start.x, start.y)
                        quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
                    }
                    drawPath(
                        path = curve,
                        color = if (isDark) Color(0xFF0A1124).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.92f),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawPath(
                        path = curve,
                        color = if (isDark) BanguiGold else OubanguiBlue,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
                        ),
                    )
                }
            }

            // 3. Diagonal "Oubangui" river label locked to the water
            val riverScreen = normToScreen(BanguiMapDisplayCoords.RIVER_LABEL_POS, viewW, viewH, worldW, worldH, zoom, pan)
            Text(
                text = "Oubangui",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = (11f * (0.9f + (zoom - 1f) * 0.15f)).sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.8.sp,
                ),
                color = if (isDark) Color(0xFF9EC7FA).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.96f),
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (riverScreen.x - with(density) { 36.dp.toPx() }).roundToInt(),
                            y = (riverScreen.y - with(density) { 8.dp.toPx() }).roundToInt(),
                        )
                    }
                    .rotate(BanguiMapDisplayCoords.RIVER_LABEL_ROTATION),
            )

            // 4. Tappable quartier label pills (tap to zoom right into that neighborhood!)
            BanguiReference.QUARTIERS.forEach { qp ->
                val norm = BanguiMapDisplayCoords.positionFor(qp.name)
                val sp = normToScreen(norm, viewW, viewH, worldW, worldH, zoom, pan)
                val isUser = qp.name == userQuartier
                val isFocused = qp.name == focusedQuartier
                val count = artisans.count { it.quartier == qp.name }
                QuartierMapLabel(
                    name = qp.name,
                    isUserQuartier = isUser,
                    isFocused = isFocused,
                    artisanCount = count,
                    isDark = isDark,
                    onClick = { onFocusQuartier(qp.name) },
                    modifier = Modifier
                        .zIndex(if (isFocused) 2f else if (isUser) 1.5f else 1f)
                        .offset {
                            val halfLabelW = with(density) { (qp.name.length * 3.1f + (if (count > 0) 14f else 8f)).dp.toPx() }
                            val lx = (sp.x - halfLabelW).roundToInt()
                            val ly = (sp.y + with(density) { 10.dp.toPx() }).roundToInt()
                            IntOffset(lx, ly)
                        },
                )
            }

            // 5. Distance pill at midpoint of route curve
            if (selectedEntry != null) {
                val (art, artNorm) = selectedEntry
                val distText = String.format(Locale.FRANCE, "%.1f km", distanceFor(art))
                val start = normToScreen(userNorm, viewW, viewH, worldW, worldH, zoom, pan)
                val end = normToScreen(artNorm, viewW, viewH, worldW, worldH, zoom, pan)
                val midX = (start.x + end.x) / 2f
                val midY = (start.y + end.y) / 2f - viewH * 0.06f
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isDark) BanguiGold else OubanguiBlue,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF0A1124) else Color.White),
                    modifier = Modifier
                        .zIndex(4f)
                        .offset {
                            IntOffset(
                                x = (midX - with(density) { 24.dp.toPx() }).roundToInt(),
                                y = (midY - with(density) { 10.dp.toPx() }).roundToInt(),
                            )
                        },
                ) {
                    Text(
                        text = distText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = if (isDark) Color(0xFF0A1124) else Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            // 6. Pulsing user quartier marker
            val userScreen = normToScreen(userNorm, viewW, viewH, worldW, worldH, zoom, pan)
            UserPulseMarker(
                modifier = Modifier
                    .zIndex(2.5f)
                    .offset {
                        IntOffset(
                            x = (userScreen.x - pinBoxHalfPx).roundToInt(),
                            y = (userScreen.y - pinBoxHalfPx).roundToInt(),
                        )
                    },
            )

            // 7. Interactive sculpted artisan pins (selected on top)
            pinPositions.sortedBy { it.first.id == selectedArtisanId }.forEach { (art, norm) ->
                val isSelected = art.id == selectedArtisanId
                val isFav = art.id in favoriteIds
                val sp = normToScreen(norm, viewW, viewH, worldW, worldH, zoom, pan)

                ArtisanMapPin(
                    artisan = art,
                    isSelected = isSelected,
                    isFavorite = isFav,
                    onClick = {
                        if (isSelected) {
                            onSelectArtisan(null)
                        } else {
                            onSelectArtisan(art.id)
                            if (zoom >= 1.2f) {
                                animateCamera(zoom, norm)
                            }
                        }
                    },
                    modifier = Modifier
                        .zIndex(if (isSelected) 6f else 3f)
                        .offset {
                            IntOffset(
                                x = (sp.x - pinBoxHalfPx).roundToInt(),
                                y = (sp.y - pinBoxHalfPx).roundToInt(),
                            )
                        },
                )

                if (isSelected) {
                    SelectedPinPriceBubble(
                        priceFcfa = art.baseRateFcfa,
                        modifier = Modifier
                            .zIndex(7f)
                            .offset {
                                val bx = (sp.x - with(density) { 34.dp.toPx() }).roundToInt()
                                val by = (sp.y - with(density) { 46.dp.toPx() }).roundToInt()
                                IntOffset(bx, by)
                            },
                    )
                }
            }
        }

        // 8. Top status badge (embedded mode only — fullscreen renders its own header)
        if (!isFullscreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(start = 10.dp, end = 4.dp, top = 4.dp)
                    .zIndex(10f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = (if (isDark) Color(0xFF0E1830) else Color.White).copy(alpha = 0.92f),
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = if (isDark) Color.White.copy(alpha = 0.14f) else OubanguiBlue.copy(alpha = 0.12f),
                    ),
                    shadowElevation = 3.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(SavannaGreen),
                        )
                        Text(
                            text = focusedQuartier ?: "Bangui",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "· ${artisans.size} dispo",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (zoom > 1.05f) {
                            Text(
                                text = String.format(Locale.FRANCE, "· %.1f×", zoom),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isDark) BanguiGold else OubanguiBlue,
                            )
                        }
                    }
                }

                // Expand fullscreen button
                MapControlButton(
                    icon = Icons.Rounded.OpenInFull,
                    contentDescription = "Ouvrir la carte en plein écran",
                    isDark = isDark,
                    onClick = onToggleFullscreen,
                    testTag = "map_fullscreen_button",
                )
            }
        }

        // 9. Right-side zoom & recenter vertical toolbar (48.dp touch targets)
        Column(
            modifier = Modifier
                .align(if (isFullscreen) Alignment.CenterEnd else Alignment.BottomEnd)
                .padding(
                    end = 4.dp,
                    bottom = if (isFullscreen) 0.dp else 4.dp,
                )
                .zIndex(10f),
            verticalArrangement = Arrangement.spacedBy((-8).dp),
        ) {
            MapControlButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Zoomer",
                isDark = isDark,
                enabled = zoom < MAX_ZOOM - 0.05f,
                onClick = { animateCamera((zoom + 0.55f).coerceAtMost(MAX_ZOOM)) },
                testTag = "map_zoom_in_button",
            )
            MapControlButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "Dézoomer",
                isDark = isDark,
                enabled = zoom > MIN_ZOOM + 0.05f,
                onClick = {
                    val nextZ = (zoom - 0.55f).coerceAtLeast(MIN_ZOOM)
                    if (nextZ <= 1.02f) onFocusQuartier(null)
                    animateCamera(nextZ)
                },
                testTag = "map_zoom_out_button",
            )
            MapControlButton(
                icon = Icons.Rounded.MyLocation,
                contentDescription = "Recentrer sur $userQuartier",
                isDark = isDark,
                tint = if (isDark) BanguiGold else OubanguiBlue,
                onClick = {
                    onFocusQuartier(null)
                    onSelectArtisan(null)
                    animateCamera(1f, Offset(0.5f, 0.5f))
                },
                testTag = "map_recenter_button",
            )
        }

        // 10. Bottom-left subtle legend & interaction hint (embedded mode only)
        if (!isFullscreen) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = (if (isDark) Color(0xFF0E1830) else Color.White).copy(alpha = 0.90f),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.14f) else OubanguiBlue.copy(alpha = 0.10f),
                ),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .zIndex(8f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MapLegendItem(color = BanguiGold, border = OubanguiBlue, label = userQuartier)
                    MapLegendItem(color = LateriteRed, border = Color.White, label = s.navArtisans)
                }
            }
        }
    }
}

@Composable
private fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isDark: Boolean,
    enabled: Boolean = true,
    tint: Color? = null,
    testTag: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.testTag(testTag),
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = (if (isDark) Color(0xFF0E1830) else Color.White).copy(alpha = if (enabled) 0.92f else 0.55f),
            border = BorderStroke(
                width = 0.8.dp,
                color = if (isDark) Color.White.copy(alpha = 0.16f) else OubanguiBlue.copy(alpha = 0.14f),
            ),
            shadowElevation = if (enabled) 3.dp else 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = (tint ?: MaterialTheme.colorScheme.onSurface).copy(alpha = if (enabled) 1f else 0.4f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun MapLegendItem(
    color: Color,
    border: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(border)
                .padding(1.5.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.dp
import com.example.data.ArtisanEntity
import com.example.data.BanguiReference
import com.example.data.NeedApplicationEntity
import com.example.data.NeedPostEntity
import com.example.ui.LocalAppStrings
import com.example.ui.theme.BanguiGoldDark
import com.example.ui.theme.BanguiGoldSoft
import com.example.ui.theme.LateriteRed
import com.example.ui.theme.SavannaGreen
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArtisanOpenNeedsSection(
    myArtisan: ArtisanEntity,
    posts: List<NeedPostEntity>,
    applications: List<NeedApplicationEntity>,
    onSubscribe: (post: NeedPostEntity, proposedPriceFcfa: Int, message: String) -> Unit,
    modifier: Modifier = Modifier,
    onToggleLike: ((String) -> Unit)? = null,
    defaultRecommended: Boolean = false,
) {
    val s = LocalAppStrings.current
    // 0 = Recommandés (ranked all), 1 = Mon métier, 2 = Tous
    var filterMode by rememberSaveable { mutableIntStateOf(if (defaultRecommended) 0 else 1) }
    var subscribingPost by remember { mutableStateOf<NeedPostEntity?>(null) }

    val openPosts = remember(posts) { posts.filter { it.isOpen } }
    val matchingCount = remember(openPosts, myArtisan.trade) {
        openPosts.count { it.trade == myArtisan.trade }
    }
    val displayed = remember(openPosts, filterMode, myArtisan) {
        val base = when (filterMode) {
            1 -> openPosts.filter { it.trade == myArtisan.trade }
            else -> openPosts
        }
        base.sortedByDescending { BanguiReference.needPostMatchScore(it, myArtisan) }
    }

    subscribingPost?.let { post ->
        SubscribeToNeedDialog(
            post = post,
            defaultPrice = post.budgetFcfa ?: myArtisan.baseRateFcfa,
            onDismiss = { subscribingPost = null },
            onSubmit = { price, message ->
                onSubscribe(post, price, message)
                subscribingPost = null
            },
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = filterMode == 0,
                onClick = { filterMode = 0 },
                leadingIcon = {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text("Recommandés") },
                modifier = Modifier.testTag("artisan_needs_filter_recommended"),
            )
            FilterChip(
                selected = filterMode == 1,
                onClick = { filterMode = 1 },
                label = { Text("${s.myTradeOnly} ($matchingCount)") },
                modifier = Modifier.testTag("artisan_needs_filter_trade"),
            )
            FilterChip(
                selected = filterMode == 2,
                onClick = { filterMode = 2 },
                label = { Text("${s.allTrades} (${openPosts.size})") },
                modifier = Modifier.testTag("artisan_needs_filter_all"),
            )
        }

        if (displayed.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = SavannaGreen, modifier = Modifier.size(34.dp))
                    Text(
                        text = s.noOpenNeedYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            displayed.forEach { post ->
                val myApp = applications.firstOrNull { it.postId == post.id && it.artisanId == myArtisan.id }
                val matchesMyTrade = post.trade == myArtisan.trade
                val distanceKm = BanguiReference.distanceKm(myArtisan.quartier, post.authorQuartier)
                val inCoveredZone = post.authorQuartier in myArtisan.coveredQuartiers
                val isRecommended = matchesMyTrade && (inCoveredZone || distanceKm <= 3.5)
                val distanceText = String.format(Locale.FRANCE, "%.1f km", distanceKm)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("artisan_open_need_${post.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(
                        width = if (isRecommended || matchesMyTrade) 1.5.dp else 1.dp,
                        color = if (isRecommended || matchesMyTrade) SavannaGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                    ),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = post.authorName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "${post.authorQuartier} · $distanceText" + if (post.authorRepere.isNotBlank()) " · ${post.authorRepere}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (post.urgency == "Urgent") LateriteRed.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = post.urgency,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (post.urgency == "Urgent") LateriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (isRecommended) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = BanguiGoldSoft,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BanguiGoldDark, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = "Recommandé",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BanguiGoldDark,
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (matchesMyTrade) SavannaGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            ) {
                                Text(
                                    text = if (matchesMyTrade) "✓ ${post.trade}" else post.trade,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (matchesMyTrade) SavannaGreen else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            post.budgetFcfa?.let { budget ->
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = "Budget ~ ${formatFcfa(budget)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = post.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (post.photoPaths.isNotEmpty()) {
                            PortfolioPhotoGrid(photoPaths = post.photoPaths, trade = post.trade)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (onToggleLike != null) {
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onToggleLike(post.id) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .testTag("artisan_like_post_${post.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (post.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Soutenir",
                                        tint = if (post.isLikedByMe) LateriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = post.likesCount.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (post.isLikedByMe) LateriteRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            if (myApp != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SavannaGreen.copy(alpha = 0.14f),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SavannaGreen, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = s.appliedBadge,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = SavannaGreen,
                                            )
                                        }
                                        Text(
                                            text = formatFcfa(myApp.proposedPriceFcfa),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = SavannaGreen,
                                        )
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { subscribingPost = post },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen, contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("subscribe_need_${post.id}"),
                                ) {
                                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.subscribeToNeed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscribeToNeedDialog(
    post: NeedPostEntity,
    defaultPrice: Int,
    onDismiss: () -> Unit,
    onSubmit: (priceFcfa: Int, message: String) -> Unit,
) {
    val s = LocalAppStrings.current
    var priceInput by rememberSaveable(post.id) { mutableStateOf(defaultPrice.takeIf { it > 0 }?.toString().orEmpty()) }
    var message by rememberSaveable(post.id) { mutableStateOf("") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.subscribeToNeed) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${post.title} (${post.authorQuartier})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { raw -> priceInput = raw.filter { it.isDigit() }; errorText = null },
                    label = { Text(s.proposedPriceLabel) },
                    leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("subscribe_price_input"),
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(s.pitchMessageLabel) },
                    placeholder = { Text("Ex. Disponible dès cet après-midi…") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("subscribe_message_input"),
                )
                if (errorText != null) {
                    Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceInput.toIntOrNull() ?: 0
                    if (price <= 0) {
                        errorText = "Indiquez un tarif supérieur à 0 FCFA."
                    } else {
                        onSubmit(price, message)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SavannaGreen, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_subscribe_button"),
            ) {
                Text(s.sendApplication)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        },
    )
}

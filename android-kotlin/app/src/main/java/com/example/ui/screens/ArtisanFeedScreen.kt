package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.ArtisanEntity
import com.example.data.NeedApplicationEntity
import com.example.data.NeedPostEntity
import com.example.data.SubscriptionTier
import com.example.ui.components.ArtisanOpenNeedsSection
import com.example.ui.components.ArtisanStatusBadgesRow
import com.example.ui.components.ArtisanSubscriptionCard
import com.example.ui.components.SubscriptionPlansSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtisanFeedScreen(
    myArtisan: ArtisanEntity,
    posts: List<NeedPostEntity>,
    applications: List<NeedApplicationEntity>,
    onToggleLike: (String) -> Unit,
    onSubscribeNeed: (post: NeedPostEntity, proposedPriceFcfa: Int, message: String) -> Unit,
    onSubscribePlan: (tier: SubscriptionTier, paymentMethod: String, paymentRef: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPlanSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "artisan_feed_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Fil des missions",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "${myArtisan.trade} · ${myArtisan.quartier} · Classé selon proximité et métier",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ArtisanStatusBadgesRow(artisan = myArtisan)
            }
        }

        item(key = "artisan_subscription_banner") {
            ArtisanSubscriptionCard(
                myArtisan = myArtisan,
                onUpgradeClick = { showPlanSheet = true },
            )
        }

        item(key = "artisan_feed_needs") {
            ArtisanOpenNeedsSection(
                myArtisan = myArtisan,
                posts = posts,
                applications = applications,
                onSubscribe = onSubscribeNeed,
                onToggleLike = onToggleLike,
                defaultRecommended = true,
            )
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

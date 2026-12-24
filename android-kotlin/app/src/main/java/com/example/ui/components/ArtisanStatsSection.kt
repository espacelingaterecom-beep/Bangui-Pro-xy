package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MissionEntity
import com.example.data.MissionStatus
import com.example.ui.LocalAppStrings
import com.example.ui.theme.BanguiGold
import com.example.ui.theme.MoovMoneyColor
import com.example.ui.theme.OrangeMoneyColor
import com.example.ui.theme.OubanguiBlue
import com.example.ui.theme.OubanguiBlueDark
import com.example.ui.theme.SavannaGreen
import java.util.Locale

private enum class StatsPeriod { ALL, MONTH, WEEK }

private data class RevenueBarBucket(
    val label: String,
    val amountFcfa: Int,
)

private data class PaymentSlice(
    val label: String,
    val amountFcfa: Int,
    val color: Color,
)

@Composable
fun ArtisanStatsDashboard(
    missions: List<MissionEntity>,
    averageRating: Double,
    modifier: Modifier = Modifier,
) {
    val s = LocalAppStrings.current
    var period by remember { mutableStateOf(StatsPeriod.ALL) }
    var selectedBarIndex by remember { mutableIntStateOf(-1) }

    val now = remember { System.currentTimeMillis() }
    val dayMs = 24L * 60L * 60L * 1000L

    val periodMissions = remember(missions, period) {
        when (period) {
            StatsPeriod.ALL -> missions
            StatsPeriod.MONTH -> missions.filter { now - it.createdAt <= 30L * dayMs }
            StatsPeriod.WEEK -> missions.filter { now - it.createdAt <= 7L * dayMs }
        }
    }

    val confirmedMissions = remember(periodMissions) {
        periodMissions.filter { it.paymentConfirmedDate != null }
    }
    val totalCollected = remember(confirmedMissions) {
        confirmedMissions.sumOf { it.effectivePriceFcfa }
    }
    val completedCount = remember(periodMissions) {
        periodMissions.count { it.status == MissionStatus.TERMINEE }
    }
    val respondedCount = remember(periodMissions) {
        periodMissions.count {
            it.status != MissionStatus.EN_ATTENTE && it.status != MissionStatus.EXPIREE
        }
    }
    val acceptedCount = remember(periodMissions) {
        periodMissions.count {
            it.status == MissionStatus.ACCEPTEE ||
                it.status == MissionStatus.EN_COURS ||
                it.status == MissionStatus.TERMINEE
        }
    }
    val acceptanceRate = remember(respondedCount, acceptedCount) {
        if (respondedCount == 0) 100 else ((acceptedCount.toDouble() / respondedCount) * 100).toInt()
    }

    // 4 chronological buckets for the animated revenue bar chart
    val barBuckets = remember(confirmedMissions, now) {
        val b3 = confirmedMissions.filter { (now - it.createdAt) < 7L * dayMs }.sumOf { it.effectivePriceFcfa }
        val b2 = confirmedMissions.filter { (now - it.createdAt) in (7L * dayMs)..(14L * dayMs - 1) }.sumOf { it.effectivePriceFcfa }
        val b1 = confirmedMissions.filter { (now - it.createdAt) in (14L * dayMs)..(21L * dayMs - 1) }.sumOf { it.effectivePriceFcfa }
        val b0 = confirmedMissions.filter { (now - it.createdAt) >= 21L * dayMs }.sumOf { it.effectivePriceFcfa }
        listOf(
            RevenueBarBucket("S-4+", b0),
            RevenueBarBucket("S-3", b1),
            RevenueBarBucket("S-2", b2),
            RevenueBarBucket("7j", b3),
        )
    }

    val paymentSlices = remember(confirmedMissions) {
        val om = confirmedMissions.filter { it.paymentMethod == "Orange Money" }.sumOf { it.effectivePriceFcfa }
        val mv = confirmedMissions.filter { it.paymentMethod == "Moov Money" }.sumOf { it.effectivePriceFcfa }
        val cash = confirmedMissions.filter { it.paymentMethod == "Espèces" || it.paymentMethod.isNullOrBlank() }.sumOf { it.effectivePriceFcfa }
        listOf(
            PaymentSlice("Orange Money", om, OrangeMoneyColor),
            PaymentSlice("Moov Money", mv, MoovMoneyColor),
            PaymentSlice("Espèces", cash, SavannaGreen),
        ).filter { it.amountFcfa > 0 }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Period filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                StatsPeriod.ALL to s.statsPeriodAll,
                StatsPeriod.MONTH to s.statsPeriodMonth,
                StatsPeriod.WEEK to s.statsPeriodWeek,
            ).forEach { (item, label) ->
                val selected = period == item
                FilterChip(
                    selected = selected,
                    onClick = {
                        period = item
                        selectedBarIndex = -1
                    },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("stats_period_${item.name.lowercase()}"),
                )
            }
        }

        // Hero revenue card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("artisan_revenue_hero_card"),
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(listOf(OubanguiBlue, OubanguiBlueDark)),
                    )
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = BanguiGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = s.collected,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                    Text(
                        text = formatFcfa(totalCollected),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                    )
                    Text(
                        text = "${confirmedMissions.size} paiement(s) confirmé(s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = BanguiGold.copy(alpha = 0.92f),
                    )
                }
            }
        }

        // 3 KPI cards row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatsMiniCard(
                icon = Icons.Rounded.CheckCircle,
                tint = SavannaGreen,
                label = s.statsCompletedMissions,
                value = completedCount.toString(),
                modifier = Modifier.weight(1f),
            )
            StatsMiniCard(
                icon = Icons.Rounded.TrendingUp,
                tint = OubanguiBlue,
                label = s.statsAcceptanceRate,
                value = "$acceptanceRate %",
                modifier = Modifier.weight(1f),
            )
            StatsMiniCard(
                icon = Icons.Rounded.Star,
                tint = Color(0xFFD98A00),
                label = s.statsAvgRating,
                value = if (averageRating > 0.0) String.format(Locale.FRANCE, "%.1f", averageRating) else "—",
                modifier = Modifier.weight(1f),
            )
        }

        // Revenue Bar Chart Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = s.statsByPeriodTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                    if (selectedBarIndex in barBuckets.indices) {
                        val b = barBuckets[selectedBarIndex]
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "${b.label} : ${formatFcfa(b.amountFcfa)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                val maxVal = (barBuckets.maxOfOrNull { it.amountFcfa } ?: 0).coerceAtLeast(1)
                val barColorPrimary = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceVariant

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    barBuckets.forEachIndexed { idx, bucket ->
                        val fraction by animateFloatAsState(
                            targetValue = (bucket.amountFcfa.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f),
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
                            label = "bar_$idx",
                        )
                        val isSelected = selectedBarIndex == idx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedBarIndex = if (isSelected) -1 else idx },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (bucket.amountFcfa > 0) "${bucket.amountFcfa / 1000}k" else "0",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp),
                            ) {
                                val r = CornerRadius(14f, 14f)
                                // Track
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(size.width * 0.14f, 0f),
                                    size = Size(size.width * 0.72f, size.height),
                                    cornerRadius = r,
                                )
                                // Filled animated bar
                                val barH = (size.height * fraction).coerceAtLeast(if (bucket.amountFcfa > 0) 10f else 0f)
                                if (barH > 0f) {
                                    drawRoundRect(
                                        color = if (isSelected) BanguiGold else barColorPrimary,
                                        topLeft = Offset(size.width * 0.14f, size.height - barH),
                                        size = Size(size.width * 0.72f, barH),
                                        cornerRadius = r,
                                    )
                                }
                            }
                            Text(
                                text = bucket.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Mobile Money Donut Chart Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = s.statsByMethodTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )

                if (paymentSlices.isEmpty()) {
                    Text(
                        text = s.statsNoPaymentYet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val total = paymentSlices.sumOf { it.amountFcfa }.coerceAtLeast(1)
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(116.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Butt)
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke,
                                )
                                var startAngle = -90f
                                paymentSlices.forEach { slice ->
                                    val sweep = (slice.amountFcfa.toFloat() / total.toFloat()) * 360f
                                    drawArc(
                                        color = slice.color,
                                        startAngle = startAngle,
                                        sweepAngle = (sweep - 3f).coerceAtLeast(2f),
                                        useCenter = false,
                                        style = stroke,
                                    )
                                    startAngle += sweep
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${paymentSlices.size}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                )
                                Text(
                                    text = "modes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            paymentSlices.forEach { slice ->
                                val pct = ((slice.amountFcfa.toFloat() / total) * 100).toInt()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(slice.color),
                                        )
                                        Text(
                                            text = slice.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatFcfa(slice.amountFcfa),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        )
                                        Text(
                                            text = "$pct %",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun StatsMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

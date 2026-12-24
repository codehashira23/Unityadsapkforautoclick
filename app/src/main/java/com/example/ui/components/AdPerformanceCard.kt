package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.AdStats
import com.example.R
import com.example.ui.theme.GoldBright
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TileAmberEnd
import com.example.ui.theme.TileAmberStart
import com.example.ui.theme.TileBlueEnd
import com.example.ui.theme.TileBlueStart
import com.example.ui.theme.TileCyanEnd
import com.example.ui.theme.TileCyanStart
import com.example.ui.theme.TileEmeraldEnd
import com.example.ui.theme.TileEmeraldStart
import com.example.ui.theme.TileGoldEnd
import com.example.ui.theme.TileGoldStart
import com.example.ui.theme.TileIndigoEnd
import com.example.ui.theme.TileIndigoStart
import com.example.ui.theme.TileRoseEnd
import com.example.ui.theme.TileRoseStart
import com.example.ui.theme.TileVioletEnd
import com.example.ui.theme.TileVioletStart
import java.util.Locale

@Composable
fun AdPerformanceCard(
    stats: AdStats,
    modifier: Modifier = Modifier
) {
    val animatedCtr by animateFloatAsState(
        targetValue = stats.ctrPercent.toFloat(),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "ctr_anim"
    )
    val animatedEarnings by animateFloatAsState(
        targetValue = stats.estimatedEarningsUsd.toFloat(),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "earnings_anim"
    )

    GlassCard(modifier = modifier) {
        SectionHeader(
            title = stringResource(R.string.label_ad_performance),
            icon = Icons.Rounded.BarChart,
            iconTint = GoldBright
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 2-column grid of gradient stat tiles
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedIntStatTile(
                    title = "Total Ad Clicks",
                    value = stats.totalClicks,
                    icon = Icons.Rounded.TouchApp,
                    colors = listOf(TileCyanStart, TileCyanEnd),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "CTR %",
                    formattedValue = String.format(Locale.US, "%.1f%%", animatedCtr),
                    icon = Icons.Rounded.Percent,
                    colors = listOf(TileVioletStart, TileVioletEnd),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedIntStatTile(
                    title = "Rewarded Watched",
                    value = stats.rewardedWatched,
                    icon = Icons.Rounded.CardGiftcard,
                    colors = listOf(TileGoldStart, TileGoldEnd),
                    modifier = Modifier.weight(1f)
                )
                AnimatedIntStatTile(
                    title = "Interstitials Shown",
                    value = stats.interstitialsShown,
                    icon = Icons.Rounded.Tv,
                    colors = listOf(TileBlueStart, TileBlueEnd),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedIntStatTile(
                    title = "Ads Skipped",
                    value = stats.adsSkipped,
                    icon = Icons.Rounded.FastForward,
                    colors = listOf(TileIndigoStart, TileIndigoEnd),
                    modifier = Modifier.weight(1f)
                )
                AnimatedIntStatTile(
                    title = "Total Coins Earned",
                    value = stats.totalCoinsEarned,
                    icon = Icons.Rounded.MonetizationOn,
                    colors = listOf(TileAmberStart, TileAmberEnd),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedIntStatTile(
                    title = "Load Success",
                    value = stats.loadSuccess,
                    icon = Icons.Rounded.CheckCircle,
                    colors = listOf(TileEmeraldStart, TileEmeraldEnd),
                    modifier = Modifier.weight(1f)
                )
                AnimatedIntStatTile(
                    title = "Load Failed",
                    value = stats.loadFailed,
                    icon = Icons.Rounded.Error,
                    colors = listOf(TileRoseStart, TileRoseEnd),
                    modifier = Modifier.weight(1f)
                )
            }

            // Full-width Estimated Earnings tile
            EstimatedEarningsTile(
                estimatedUsd = animatedEarnings,
                impressions = stats.impressions
            )
        }
    }
}

@Composable
private fun AnimatedIntStatTile(
    title: String,
    value: Long,
    icon: ImageVector,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val animated by animateIntAsState(
        targetValue = value.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "stat_count_$title"
    )
    StatTile(
        title = title,
        formattedValue = String.format(Locale.US, "%,d", animated),
        icon = icon,
        colors = colors,
        modifier = modifier
    )
}

@Composable
private fun StatTile(
    title: String,
    formattedValue: String,
    icon: ImageVector,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = colors.map { it.copy(alpha = 0.28f) }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.first().copy(alpha = 0.65f),
                        colors.last().copy(alpha = 0.25f)
                    )
                ),
                shape = shape
            )
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(colors = colors)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = formattedValue,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EstimatedEarningsTile(
    estimatedUsd: Float,
    impressions: Long
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        TileEmeraldStart.copy(alpha = 0.28f),
                        TileGoldStart.copy(alpha = 0.22f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(TileEmeraldStart.copy(alpha = 0.65f), GoldBright.copy(alpha = 0.45f))
                ),
                shape = shape
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(TileEmeraldStart, TileGoldStart))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_estimated_earnings),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "$impressions imp",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
            Text(
                text = String.format(Locale.US, "$%.4f", estimatedUsd),
                style = MaterialTheme.typography.displayMedium,
                color = GoldBright
            )
            Text(
                text = stringResource(R.string.label_estimated_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

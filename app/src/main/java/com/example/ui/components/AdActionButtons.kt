package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentMagenta
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.GoldBright
import com.example.ui.theme.TextPrimary

@Composable
fun AdActionButtons(
    rewardedPending: Boolean,
    interstitialPending: Boolean,
    onWatchRewardedClick: () -> Unit,
    onShowInterstitialClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconTransition = rememberInfiniteTransition(label = "action_icon_motion")

    // Gift icon wiggles every few seconds
    val giftRotation by iconTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3600
                0f at 0
                0f at 2400
                -14f at 2520
                14f at 2640
                -10f at 2760
                10f at 2880
                -5f at 3000
                0f at 3120
                0f at 3600
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "gift_wiggle"
    )

    // TV icon slight bounce every few seconds
    val tvBounceY by iconTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3400
                0f at 0
                0f at 2100
                -7f at 2280
                2f at 2460
                -4f at 2620
                0f at 2780
                0f at 3400
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "tv_bounce"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlowingShimmerAdButton(
            label = stringResource(R.string.action_watch_rewarded),
            icon = Icons.Rounded.CardGiftcard,
            iconContentDescription = stringResource(R.string.cd_gift_icon),
            isPending = rewardedPending,
            primaryColors = listOf(AccentPurple, AccentMagenta, AccentViolet),
            glowColor = AccentMagenta,
            accentIconTint = GoldBright,
            iconModifier = Modifier.graphicsLayer { rotationZ = giftRotation },
            testTag = "watch_rewarded_button",
            onClick = onWatchRewardedClick
        )

        GlowingShimmerAdButton(
            label = stringResource(R.string.action_show_interstitial),
            icon = Icons.Rounded.Tv,
            iconContentDescription = stringResource(R.string.cd_tv_icon),
            isPending = interstitialPending,
            primaryColors = listOf(AccentIndigo, AccentBlue, AccentCyan),
            glowColor = AccentCyan,
            accentIconTint = TextPrimary,
            iconModifier = Modifier.graphicsLayer { translationY = tvBounceY },
            testTag = "show_interstitial_button",
            onClick = onShowInterstitialClick
        )
    }
}

@Composable
private fun GlowingShimmerAdButton(
    label: String,
    icon: ImageVector,
    iconContentDescription: String,
    isPending: Boolean,
    primaryColors: List<Color>,
    glowColor: Color,
    accentIconTint: Color,
    iconModifier: Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "btn_press_scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "btn_idle_glow_shimmer")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -350f,
        targetValue = 1100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "btn_shimmer"
    )

    val shape = RoundedCornerShape(22.dp)
    val baseBrush = Brush.linearGradient(colors = primaryColors)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            Color.White.copy(alpha = 0.24f),
            Color.Transparent
        ),
        start = Offset(shimmerOffset - 180f, 0f),
        end = Offset(shimmerOffset + 120f, 200f)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = (10f + 10f * glowPulse).dp,
                shape = shape,
                ambientColor = glowColor.copy(alpha = 0.6f * glowPulse),
                spotColor = glowColor.copy(alpha = 0.75f * glowPulse)
            )
            .clip(shape)
            .background(baseBrush)
            .background(shimmerBrush)
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.32f + 0.24f * glowPulse),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick
            )
            .testTag(testTag)
            .height(64.dp)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isPending) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = TextPrimary,
                    strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.action_loading_ad),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    tint = accentIconTint,
                    modifier = iconModifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

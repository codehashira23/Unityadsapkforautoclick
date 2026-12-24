package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.AdPlacementState
import com.example.R
import com.example.SdkStatus
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusIdle
import com.example.ui.theme.StatusLoading
import com.example.ui.theme.StatusReady
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdsEngineStatusCard(
    sdkStatus: SdkStatus,
    rewardedState: AdPlacementState,
    interstitialState: AdPlacementState,
    rawErrorText: String?,
    onReloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        SectionHeader(
            title = stringResource(R.string.label_engine_status),
            icon = Icons.Rounded.Sensors,
            iconTint = AccentViolet,
            trailing = {
                FilledTonalButton(
                    onClick = onReloadClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AccentViolet.copy(alpha = 0.22f),
                        contentColor = TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("reload_ads_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_reload_ads),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_reload_ads),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        StatusRow(
            label = "Unity SDK",
            value = when (sdkStatus) {
                is SdkStatus.Idle -> "Idle"
                is SdkStatus.Initializing -> "Initializing…"
                is SdkStatus.Ready -> "Initialized"
                is SdkStatus.Failed -> "Failed (${sdkStatus.errorCode})"
            },
            color = when (sdkStatus) {
                is SdkStatus.Idle -> StatusIdle
                is SdkStatus.Initializing -> StatusLoading
                is SdkStatus.Ready -> StatusReady
                is SdkStatus.Failed -> StatusError
            },
            isPulsing = sdkStatus is SdkStatus.Initializing
        )

        Spacer(modifier = Modifier.height(10.dp))

        StatusRow(
            label = "Rewarded Ad",
            value = placementLabel(rewardedState),
            color = placementColor(rewardedState),
            isPulsing = rewardedState is AdPlacementState.Loading
        )

        Spacer(modifier = Modifier.height(10.dp))

        StatusRow(
            label = "Interstitial Ad",
            value = placementLabel(interstitialState),
            color = placementColor(interstitialState),
            isPulsing = interstitialState is AdPlacementState.Loading
        )

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.28f))
                .border(1.dp, if (rawErrorText != null) StatusError.copy(alpha = 0.45f) else GlassBorderSubtle, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text(
                text = stringResource(R.string.label_raw_sdk_error),
                style = MaterialTheme.typography.labelMedium,
                color = if (rawErrorText != null) StatusError else TextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = rawErrorText ?: stringResource(R.string.label_no_error),
                style = MaterialTheme.typography.labelSmall,
                color = if (rawErrorText != null) TextPrimary else TextMuted,
                modifier = Modifier.testTag("raw_error_text")
            )
        }
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String,
    color: Color,
    isPulsing: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            PulsingStatusDot(color = color, isPulsing = isPulsing, size = 9.dp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = color
            )
        }
    }
}

private fun placementLabel(state: AdPlacementState): String = when (state) {
    is AdPlacementState.Idle -> "Idle"
    is AdPlacementState.Loading -> "Loading…"
    is AdPlacementState.Ready -> "Ready"
    is AdPlacementState.Showing -> "Showing"
    is AdPlacementState.Failed -> "Failed (${state.errorCode})"
}

private fun placementColor(state: AdPlacementState): Color = when (state) {
    is AdPlacementState.Idle -> StatusIdle
    is AdPlacementState.Loading -> StatusLoading
    is AdPlacementState.Ready -> StatusReady
    is AdPlacementState.Showing -> AccentViolet
    is AdPlacementState.Failed -> StatusError
}

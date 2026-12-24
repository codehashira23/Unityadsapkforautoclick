package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.DeviceInfo
import com.example.R
import com.example.SdkStatus
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusIdle
import com.example.ui.theme.StatusLoading
import com.example.ui.theme.StatusReady
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.util.Locale

@Composable
fun DeviceSessionCard(
    deviceInfo: DeviceInfo,
    sessionSeconds: Long,
    sdkStatus: SdkStatus,
    modifier: Modifier = Modifier
) {
    val minutes = sessionSeconds / 60L
    val seconds = sessionSeconds % 60L
    val timerFormatted = String.format(Locale.US, "%02d:%02d", minutes, seconds)

    val (sdkLabel, sdkColor) = when (sdkStatus) {
        is SdkStatus.Idle -> "Idle" to StatusIdle
        is SdkStatus.Initializing -> "Initializing…" to StatusLoading
        is SdkStatus.Ready -> "Initialized" to StatusReady
        is SdkStatus.Failed -> "Failed" to StatusError
    }

    GlassCard(modifier = modifier) {
        SectionHeader(
            title = stringResource(R.string.label_device_session),
            icon = Icons.Rounded.PhoneAndroid,
            iconTint = AccentViolet,
            trailing = { ModeBadge() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SessionRow(label = "Device Model", value = deviceInfo.model, mono = false)
            SessionRow(label = "Android Version", value = deviceInfo.androidVersion, mono = false)
            SessionRow(label = "App Version", value = deviceInfo.appVersion, mono = true)
            SessionRow(label = "Session Timer", value = timerFormatted, mono = true)
            SessionRow(
                label = "SDK Status",
                value = sdkLabel,
                mono = false,
                valueColor = sdkColor
            )
        }
    }
}

@Composable
private fun SessionRow(
    label: String,
    value: String,
    mono: Boolean,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = if (mono) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

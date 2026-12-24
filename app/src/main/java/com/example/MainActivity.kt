package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AdActionButtons
import com.example.ui.components.AdPerformanceCard
import com.example.ui.components.AdsEngineStatusCard
import com.example.ui.components.CoinBalanceCard
import com.example.ui.components.CoinBurstOverlay
import com.example.ui.components.DeviceSessionCard
import com.example.ui.components.FooterSection
import com.example.ui.components.HeaderSection
import com.example.ui.components.NetworkLocationCard
import com.example.ui.components.ResetStatsDialog
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.BgAbyssNavy
import com.example.ui.theme.BgDarkNavy
import com.example.ui.theme.BgDeepPurple
import com.example.ui.theme.BgMidIndigo
import com.example.ui.theme.GoldRich
import com.example.ui.theme.HopingMoneyTheme
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextPrimary

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            HopingMoneyTheme {
                HopingMoneyScreen(
                    viewModel = viewModel,
                    onShowAdRequested = { adType ->
                        viewModel.showAdInActivity(this@MainActivity, adType)
                    }
                )
            }
        }
    }
}

@Composable
private fun HopingMoneyScreen(
    viewModel: MainViewModel,
    onShowAdRequested: (AdType) -> Unit
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val sdkStatus by viewModel.sdkStatus.collectAsStateWithLifecycle()
    val rewardedState by viewModel.rewardedState.collectAsStateWithLifecycle()
    val interstitialState by viewModel.interstitialState.collectAsStateWithLifecycle()
    val rawErrorText by viewModel.rawErrorText.collectAsStateWithLifecycle()
    val rewardedPending by viewModel.rewardedPending.collectAsStateWithLifecycle()
    val interstitialPending by viewModel.interstitialPending.collectAsStateWithLifecycle()
    val locationState by viewModel.locationState.collectAsStateWithLifecycle()
    val sessionSeconds by viewModel.sessionSeconds.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showResetDialog by remember { mutableStateOf(false) }
    var rewardBurstTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.showAdRequests.collect { adType ->
            onShowAdRequested(adType)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.rewardEarnedEvents.collect {
            rewardBurstTrigger += 1
        }
    }

    LaunchedEffect(Unit) {
        viewModel.userMessages.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BgDeepPurple, BgMidIndigo, BgDarkNavy, BgAbyssNavy)
                )
            )
            .drawBehind {
                // Soft atmospheric radial glows for depth
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentViolet.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.10f),
                        radius = size.width * 0.85f
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.10f),
                    radius = size.width * 0.85f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentCyan.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.36f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.36f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GoldRich.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.50f, size.height * 0.85f),
                        radius = size.width * 0.70f
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.85f),
                    radius = size.width * 0.70f
                )
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = BgMidIndigo,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        ) { innerPadding ->
            val scrollState = rememberScrollState()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeaderSection()

                    CoinBalanceCard(
                        coinBalance = stats.totalCoinsEarned,
                        rewardTrigger = rewardBurstTrigger
                    )

                    AdActionButtons(
                        rewardedPending = rewardedPending,
                        interstitialPending = interstitialPending,
                        onWatchRewardedClick = { viewModel.onAdButtonClicked(AdType.REWARDED) },
                        onShowInterstitialClick = { viewModel.onAdButtonClicked(AdType.INTERSTITIAL) }
                    )

                    AdsEngineStatusCard(
                        sdkStatus = sdkStatus,
                        rewardedState = rewardedState,
                        interstitialState = interstitialState,
                        rawErrorText = rawErrorText,
                        onReloadClick = { viewModel.reloadAds() }
                    )

                    NetworkLocationCard(
                        state = locationState,
                        onRefreshClick = { viewModel.refreshLocation() }
                    )

                    AdPerformanceCard(stats = stats)

                    DeviceSessionCard(
                        deviceInfo = viewModel.deviceInfo,
                        sessionSeconds = sessionSeconds,
                        sdkStatus = sdkStatus
                    )

                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                            brush = SolidColor(StatusError.copy(alpha = 0.55f))
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = StatusError,
                            containerColor = StatusError.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("reset_stats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_reset_stats),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_reset_stats),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    FooterSection()

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Celebratory coin & confetti burst overlay on reward success
        CoinBurstOverlay(burstTrigger = rewardBurstTrigger)
    }

    if (showResetDialog) {
        ResetStatsDialog(
            onConfirm = {
                showResetDialog = false
                viewModel.resetStats()
            },
            onDismiss = { showResetDialog = false }
        )
    }
}

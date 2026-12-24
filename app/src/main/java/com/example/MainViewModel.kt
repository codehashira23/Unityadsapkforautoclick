package com.example

import android.app.Activity
import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class DeviceInfo(
    val model: String,
    val androidVersion: String,
    val appVersion: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val statsRepository = AdStatsRepository(application.applicationContext)
    private val networkLocationService = NetworkLocationService()
    private val adsManager = UnityAdsManager(
        context = application.applicationContext,
        statsRepository = statsRepository,
        scope = viewModelScope
    )

    val stats: StateFlow<AdStats> = statsRepository.statsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AdStats()
    )

    val sdkStatus: StateFlow<SdkStatus> = adsManager.sdkStatus
    val rewardedState: StateFlow<AdPlacementState> = adsManager.rewardedState
    val interstitialState: StateFlow<AdPlacementState> = adsManager.interstitialState
    val rawErrorText: StateFlow<String?> = adsManager.rawErrorText

    private val _rewardedPending = MutableStateFlow(false)
    val rewardedPending: StateFlow<Boolean> = _rewardedPending.asStateFlow()

    private val _interstitialPending = MutableStateFlow(false)
    val interstitialPending: StateFlow<Boolean> = _interstitialPending.asStateFlow()

    private val _locationState = MutableStateFlow<NetworkLocationUiState>(NetworkLocationUiState.Loading)
    val locationState: StateFlow<NetworkLocationUiState> = _locationState.asStateFlow()

    private val _sessionSeconds = MutableStateFlow(0L)
    val sessionSeconds: StateFlow<Long> = _sessionSeconds.asStateFlow()

    private val _localMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val userMessages: SharedFlow<String> = _localMessages.asSharedFlow()

    val rewardEarnedEvents: SharedFlow<Int> = adsManager.rewardEarnedEvents

    private val _showAdRequests = MutableSharedFlow<AdType>(extraBufferCapacity = 4)
    val showAdRequests: SharedFlow<AdType> = _showAdRequests.asSharedFlow()

    val deviceInfo: DeviceInfo = DeviceInfo(
        model = listOfNotNull(
            Build.MANUFACTURER?.takeIf { it.isNotBlank() },
            Build.MODEL?.takeIf { it.isNotBlank() }
        ).joinToString(" ").ifBlank { "Android Device" },
        androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        appVersion = resolveAppVersion(application)
    )

    private var rewardedWaitJob: Job? = null
    private var interstitialWaitJob: Job? = null

    init {
        viewModelScope.launch {
            adsManager.messages.collect { msg ->
                _localMessages.emit(msg)
            }
        }
        startSessionTimer()
        adsManager.initialize()
        refreshLocation()
    }

    private fun startSessionTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                _sessionSeconds.value += 1L
            }
        }
    }

    private fun resolveAppVersion(application: Application): String {
        return try {
            val pkgInfo = application.packageManager.getPackageInfo(application.packageName, 0)
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            "${pkgInfo.versionName ?: "1.0"} ($code)"
        } catch (_: Exception) {
            "1.0"
        }
    }

    fun onAdButtonClicked(adType: AdType) {
        val pendingFlow = if (adType == AdType.REWARDED) _rewardedPending else _interstitialPending
        if (pendingFlow.value) {
            return
        }

        val currentState = if (adType == AdType.REWARDED) {
            rewardedState.value
        } else {
            interstitialState.value
        }

        if (currentState is AdPlacementState.Ready) {
            _showAdRequests.tryEmit(adType)
            return
        }

        pendingFlow.value = true
        adsManager.ensureAdLoading(adType.placementId)

        val waitJob = viewModelScope.launch {
            val targetFlow = if (adType == AdType.REWARDED) rewardedState else interstitialState
            val ready = withTimeoutOrNull(Constants.AD_WAIT_TIMEOUT_MS) {
                targetFlow.filterIsInstance<AdPlacementState.Ready>().first()
            }
            pendingFlow.value = false
            if (ready != null) {
                _showAdRequests.tryEmit(adType)
            } else {
                _localMessages.emit(
                    getApplication<Application>().getString(R.string.msg_no_ad_available)
                )
            }
        }

        if (adType == AdType.REWARDED) {
            rewardedWaitJob?.cancel()
            rewardedWaitJob = waitJob
        } else {
            interstitialWaitJob?.cancel()
            interstitialWaitJob = waitJob
        }
    }

    fun showAdInActivity(activity: Activity, adType: AdType) {
        adsManager.showAd(activity, adType.placementId)
    }

    fun reloadAds() {
        adsManager.reloadAllAds()
    }

    fun refreshLocation() {
        viewModelScope.launch {
            _locationState.value = NetworkLocationUiState.Loading
            networkLocationService.fetchLocation()
                .onSuccess { data ->
                    _locationState.value = NetworkLocationUiState.Success(data)
                }
                .onFailure { error ->
                    _locationState.value = NetworkLocationUiState.Error(
                        error.message ?: "Unable to fetch location data"
                    )
                }
        }
    }

    fun resetStats() {
        viewModelScope.launch {
            statsRepository.resetStats()
            _localMessages.emit(
                getApplication<Application>().getString(R.string.msg_stats_reset)
            )
        }
    }

    override fun onCleared() {
        rewardedWaitJob?.cancel()
        interstitialWaitJob?.cancel()
        adsManager.clear()
        super.onCleared()
    }
}

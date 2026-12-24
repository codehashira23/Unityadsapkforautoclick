package com.example

import android.app.Activity
import android.content.Context
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SdkStatus {
    data object Idle : SdkStatus
    data object Initializing : SdkStatus
    data object Ready : SdkStatus
    data class Failed(val errorCode: String, val errorMessage: String) : SdkStatus
}

sealed interface AdPlacementState {
    data object Idle : AdPlacementState
    data object Loading : AdPlacementState
    data object Ready : AdPlacementState
    data object Showing : AdPlacementState
    data class Failed(val errorCode: String, val errorMessage: String) : AdPlacementState
}

enum class AdType(val placementId: String) {
    REWARDED(Constants.REWARDED_PLACEMENT_ID),
    INTERSTITIAL(Constants.INTERSTITIAL_PLACEMENT_ID)
}

class UnityAdsManager(
    context: Context,
    private val statsRepository: AdStatsRepository,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext

    private val _sdkStatus = MutableStateFlow<SdkStatus>(SdkStatus.Idle)
    val sdkStatus: StateFlow<SdkStatus> = _sdkStatus.asStateFlow()

    private val _rewardedState = MutableStateFlow<AdPlacementState>(AdPlacementState.Idle)
    val rewardedState: StateFlow<AdPlacementState> = _rewardedState.asStateFlow()

    private val _interstitialState = MutableStateFlow<AdPlacementState>(AdPlacementState.Idle)
    val interstitialState: StateFlow<AdPlacementState> = _interstitialState.asStateFlow()

    private val placementErrors = linkedMapOf<String, String>()
    private val _rawErrorText = MutableStateFlow<String?>(null)
    val rawErrorText: StateFlow<String?> = _rawErrorText.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _rewardEarnedEvents = MutableSharedFlow<Int>(extraBufferCapacity = 8)
    val rewardEarnedEvents: SharedFlow<Int> = _rewardEarnedEvents.asSharedFlow()

    private var rewardedRetryJob: Job? = null
    private var interstitialRetryJob: Job? = null
    private var initialized = false

    fun initialize() {
        if (initialized || _sdkStatus.value is SdkStatus.Initializing) {
            return
        }
        _sdkStatus.value = SdkStatus.Initializing

        UnityAds.initialize(
            appContext,
            Constants.UNITY_GAME_ID,
            Constants.TEST_MODE,
            object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    initialized = true
                    _sdkStatus.value = SdkStatus.Ready
                    synchronized(placementErrors) {
                        placementErrors.remove("SDK")
                        _rawErrorText.value = formatRawErrors()
                    }
                    loadAd(Constants.REWARDED_PLACEMENT_ID)
                    loadAd(Constants.INTERSTITIAL_PLACEMENT_ID)
                }

                override fun onInitializationFailed(
                    error: UnityAds.UnityAdsInitializationError?,
                    message: String?
                ) {
                    initialized = false
                    val code = error?.name ?: "UNKNOWN_ERROR"
                    val rawMessage = message.orEmpty()
                    _sdkStatus.value = SdkStatus.Failed(code, rawMessage)
                    recordRawError("SDK", "[$code] $rawMessage")
                }
            }
        )
    }

    fun reloadAllAds() {
        if (!initialized) {
            initialize()
            return
        }
        rewardedRetryJob?.cancel()
        interstitialRetryJob?.cancel()
        loadAd(Constants.REWARDED_PLACEMENT_ID)
        loadAd(Constants.INTERSTITIAL_PLACEMENT_ID)
    }

    fun ensureAdLoading(placementId: String) {
        if (!initialized) {
            initialize()
            return
        }
        val state = stateFlowFor(placementId).value
        if (state !is AdPlacementState.Loading && state !is AdPlacementState.Ready && state !is AdPlacementState.Showing) {
            loadAd(placementId)
        }
    }

    fun loadAd(placementId: String) {
        if (!initialized) return

        val stateFlow = stateFlowFor(placementId)
        if (stateFlow.value is AdPlacementState.Showing) return

        cancelRetryJob(placementId)
        stateFlow.value = AdPlacementState.Loading

        UnityAds.load(
            placementId,
            object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(loadedPlacementId: String?) {
                    val target = loadedPlacementId ?: placementId
                    cancelRetryJob(target)
                    stateFlowFor(target).value = AdPlacementState.Ready
                    clearRawError(target)
                    scope.launch {
                        statsRepository.recordLoadSuccess()
                    }
                }

                override fun onUnityAdsFailedToLoad(
                    failedPlacementId: String?,
                    error: UnityAds.UnityAdsLoadError?,
                    message: String?
                ) {
                    val target = failedPlacementId ?: placementId
                    val code = error?.name ?: "UNKNOWN_ERROR"
                    val rawMessage = message.orEmpty()
                    stateFlowFor(target).value = AdPlacementState.Failed(code, rawMessage)
                    recordRawError(target, "$target [$code] $rawMessage")
                    scope.launch {
                        statsRepository.recordLoadFailed()
                    }
                    // Stop infinite 5-second retry spam on permanent config errors
                    // (e.g. PLACEMENT_NOT_FOUND / INVALID_ARGUMENT). User can still retry
                    // manually via Reload Ads or tapping the ad buttons.
                    if (isRetryableLoadError(error, rawMessage)) {
                        scheduleRetry(target)
                    }
                }
            }
        )
    }

    private fun isRetryableLoadError(
        error: UnityAds.UnityAdsLoadError?,
        rawMessage: String
    ): Boolean {
        if (error == UnityAds.UnityAdsLoadError.INVALID_ARGUMENT) return false
        val normalized = rawMessage.lowercase()
        if (normalized.contains("placement not found") ||
            normalized.contains("placement_not_found") ||
            normalized.contains("correct placement id") ||
            normalized.contains("52102")
        ) {
            return false
        }
        return true
    }

    private fun recordRawError(key: String, rawText: String) {
        synchronized(placementErrors) {
            placementErrors[key] = rawText
            _rawErrorText.value = formatRawErrors()
        }
    }

    private fun clearRawError(key: String) {
        synchronized(placementErrors) {
            placementErrors.remove(key)
            _rawErrorText.value = formatRawErrors()
        }
    }

    private fun formatRawErrors(): String? {
        return if (placementErrors.isEmpty()) null else placementErrors.values.joinToString(separator = "\n\n")
    }

    fun showAd(activity: Activity, placementId: String) {
        if (activity.isFinishing || activity.isDestroyed) return

        val stateFlow = stateFlowFor(placementId)
        val isInterstitial = placementId == Constants.INTERSTITIAL_PLACEMENT_ID
        stateFlow.value = AdPlacementState.Showing

        scope.launch(Dispatchers.Main.immediate) {
            UnityAds.show(
                activity,
                placementId,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowFailure(
                        failedPlacementId: String?,
                        error: UnityAds.UnityAdsShowError?,
                        message: String?
                    ) {
                        val target = failedPlacementId ?: placementId
                        val code = error?.name ?: "UNKNOWN_ERROR"
                        val rawMessage = message.orEmpty()
                        stateFlowFor(target).value = AdPlacementState.Failed(code, rawMessage)
                        recordRawError(target, "$target [$code] $rawMessage")
                        _messages.tryEmit("$code: $rawMessage")
                        loadAd(target)
                    }

                    override fun onUnityAdsShowStart(startedPlacementId: String?) {
                        scope.launch {
                            statsRepository.recordImpression(isInterstitial = isInterstitial)
                        }
                    }

                    override fun onUnityAdsShowClick(clickedPlacementId: String?) {
                        scope.launch {
                            statsRepository.recordAdClick()
                        }
                    }

                    override fun onUnityAdsShowComplete(
                        completedPlacementId: String?,
                        state: UnityAds.UnityAdsShowCompletionState?
                    ) {
                        val target = completedPlacementId ?: placementId
                        if (target == Constants.REWARDED_PLACEMENT_ID) {
                            when (state) {
                                UnityAds.UnityAdsShowCompletionState.COMPLETED -> {
                                    scope.launch {
                                        statsRepository.recordRewardedCompleted(Constants.REWARD_COINS_PER_AD)
                                    }
                                    _rewardEarnedEvents.tryEmit(Constants.REWARD_COINS_PER_AD)
                                    _messages.tryEmit(
                                        "Congratulations! You earned +${Constants.REWARD_COINS_PER_AD} coins!"
                                    )
                                }

                                UnityAds.UnityAdsShowCompletionState.SKIPPED -> {
                                    scope.launch {
                                        statsRepository.recordAdSkipped()
                                    }
                                    _messages.tryEmit("Ad skipped — no coins awarded.")
                                }

                                null -> Unit
                            }
                        } else if (state == UnityAds.UnityAdsShowCompletionState.SKIPPED) {
                            scope.launch {
                                statsRepository.recordAdSkipped()
                            }
                        }
                        loadAd(target)
                    }
                }
            )
        }
    }

    private fun scheduleRetry(placementId: String) {
        cancelRetryJob(placementId)
        val job = scope.launch {
            delay(Constants.LOAD_RETRY_DELAY_MS)
            if (initialized && stateFlowFor(placementId).value !is AdPlacementState.Ready) {
                loadAd(placementId)
            }
        }
        if (placementId == Constants.REWARDED_PLACEMENT_ID) {
            rewardedRetryJob = job
        } else {
            interstitialRetryJob = job
        }
    }

    private fun cancelRetryJob(placementId: String) {
        if (placementId == Constants.REWARDED_PLACEMENT_ID) {
            rewardedRetryJob?.cancel()
            rewardedRetryJob = null
        } else {
            interstitialRetryJob?.cancel()
            interstitialRetryJob = null
        }
    }

    private fun stateFlowFor(placementId: String): MutableStateFlow<AdPlacementState> {
        return if (placementId == Constants.REWARDED_PLACEMENT_ID) {
            _rewardedState
        } else {
            _interstitialState
        }
    }

    fun clear() {
        rewardedRetryJob?.cancel()
        interstitialRetryJob?.cancel()
    }
}

package com.example

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.adStatsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "hopingmoney_ad_stats"
)

data class AdStats(
    val totalClicks: Long = 0L,
    val impressions: Long = 0L,
    val rewardedWatched: Long = 0L,
    val interstitialsShown: Long = 0L,
    val adsSkipped: Long = 0L,
    val totalCoinsEarned: Long = 0L,
    val loadSuccess: Long = 0L,
    val loadFailed: Long = 0L
) {
    val ctrPercent: Double
        get() = if (impressions > 0L) (totalClicks.toDouble() / impressions.toDouble()) * 100.0 else 0.0

    val estimatedEarningsUsd: Double
        get() = (impressions.toDouble() / 1000.0) * Constants.ESTIMATED_ECPM_USD
}

class AdStatsRepository(private val context: Context) {

    private object Keys {
        val TOTAL_CLICKS = longPreferencesKey("total_clicks")
        val IMPRESSIONS = longPreferencesKey("impressions")
        val REWARDED_WATCHED = longPreferencesKey("rewarded_watched")
        val INTERSTITIALS_SHOWN = longPreferencesKey("interstitials_shown")
        val ADS_SKIPPED = longPreferencesKey("ads_skipped")
        val TOTAL_COINS_EARNED = longPreferencesKey("total_coins_earned")
        val LOAD_SUCCESS = longPreferencesKey("load_success")
        val LOAD_FAILED = longPreferencesKey("load_failed")
    }

    val statsFlow: Flow<AdStats> = context.adStatsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            AdStats(
                totalClicks = prefs[Keys.TOTAL_CLICKS] ?: 0L,
                impressions = prefs[Keys.IMPRESSIONS] ?: 0L,
                rewardedWatched = prefs[Keys.REWARDED_WATCHED] ?: 0L,
                interstitialsShown = prefs[Keys.INTERSTITIALS_SHOWN] ?: 0L,
                adsSkipped = prefs[Keys.ADS_SKIPPED] ?: 0L,
                totalCoinsEarned = prefs[Keys.TOTAL_COINS_EARNED] ?: 0L,
                loadSuccess = prefs[Keys.LOAD_SUCCESS] ?: 0L,
                loadFailed = prefs[Keys.LOAD_FAILED] ?: 0L
            )
        }

    suspend fun recordAdClick() {
        context.adStatsDataStore.edit { prefs ->
            prefs[Keys.TOTAL_CLICKS] = (prefs[Keys.TOTAL_CLICKS] ?: 0L) + 1L
        }
    }

    suspend fun recordImpression(isInterstitial: Boolean) {
        context.adStatsDataStore.edit { prefs ->
            prefs[Keys.IMPRESSIONS] = (prefs[Keys.IMPRESSIONS] ?: 0L) + 1L
            if (isInterstitial) {
                prefs[Keys.INTERSTITIALS_SHOWN] = (prefs[Keys.INTERSTITIALS_SHOWN] ?: 0L) + 1L
            }
        }
    }

    suspend fun recordRewardedCompleted(coins: Int = Constants.REWARD_COINS_PER_AD) {
        context.adStatsDataStore.edit { prefs ->
            prefs[Keys.REWARDED_WATCHED] = (prefs[Keys.REWARDED_WATCHED] ?: 0L) + 1L
            prefs[Keys.TOTAL_COINS_EARNED] = (prefs[Keys.TOTAL_COINS_EARNED] ?: 0L) + coins.toLong()
        }
    }

    suspend fun recordAdSkipped() {
        context.adStatsDataStore.edit { prefs ->
            prefs[Keys.ADS_SKIPPED] = (prefs[Keys.ADS_SKIPPED] ?: 0L) + 1L
        }
    }

    suspend fun recordLoadSuccess() {
        context.adStatsDataStore.edit { prefs ->
            prefs[Keys.LOAD_SUCCESS] = (prefs[Keys.LOAD_SUCCESS] ?: 0L) + 1L
        }
    }

    suspend fun recordLoadFailed() {
        context.adStatsDataStore.edit { prefs ->
            prefs[Keys.LOAD_FAILED] = (prefs[Keys.LOAD_FAILED] ?: 0L) + 1L
        }
    }

    suspend fun resetStats() {
        context.adStatsDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}

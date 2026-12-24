package com.example

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

data class NetworkLocationData(
    val country: String,
    val countryCode: String,
    val flagEmoji: String,
    val region: String,
    val city: String,
    val ip: String,
    val isp: String,
    val timezone: String
)

sealed interface NetworkLocationUiState {
    data object Loading : NetworkLocationUiState
    data class Success(val data: NetworkLocationData) : NetworkLocationUiState
    data class Error(val message: String) : NetworkLocationUiState
}

class NetworkLocationService {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun fetchLocation(): Result<NetworkLocationData> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(Constants.IPWHO_ENDPOINT)
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        Exception("HTTP ${response.code}: ${response.message.ifBlank { "Request failed" }}")
                    )
                }
                if (body.isBlank()) {
                    return@withContext Result.failure(Exception("Empty response from ipwho.is"))
                }

                val json = JSONObject(body)
                if (!json.optBoolean("success", true)) {
                    val apiError = json.optString("message").ifBlank { "Lookup failed" }
                    return@withContext Result.failure(Exception(apiError))
                }

                val countryCode = json.optString("country_code").orEmpty()
                val connection = json.optJSONObject("connection")
                val ispValue = connection?.optString("isp")?.takeIf { it.isNotBlank() }
                    ?: connection?.optString("org")?.takeIf { it.isNotBlank() }
                    ?: "Unknown ISP"

                val tzObj = json.optJSONObject("timezone")
                val tzId = tzObj?.optString("id").orEmpty()
                val tzUtc = tzObj?.optString("utc").orEmpty()
                val timezoneValue = when {
                    tzId.isNotBlank() && tzUtc.isNotBlank() -> "$tzId (UTC$tzUtc)"
                    tzId.isNotBlank() -> tzId
                    tzUtc.isNotBlank() -> "UTC$tzUtc"
                    else -> "Unknown"
                }

                Result.success(
                    NetworkLocationData(
                        country = json.optString("country").ifBlank { "Unknown" },
                        countryCode = countryCode,
                        flagEmoji = countryCodeToFlagEmoji(countryCode),
                        region = json.optString("region").ifBlank { "Unknown" },
                        city = json.optString("city").ifBlank { "Unknown" },
                        ip = json.optString("ip").ifBlank { "Unknown" },
                        isp = ispValue,
                        timezone = timezoneValue
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun countryCodeToFlagEmoji(countryCode: String): String {
        val normalized = countryCode.trim().uppercase(Locale.US)
        if (normalized.length != 2 || normalized.any { it !in 'A'..'Z' }) {
            return "\uD83C\uDF10" // Globe fallback
        }
        val first = Character.codePointAt(normalized, 0) - 0x41 + 0x1F1E6
        val second = Character.codePointAt(normalized, 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }
}

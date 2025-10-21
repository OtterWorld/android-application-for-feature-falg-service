package com.featureflag.sdk.cache

import android.content.Context
import android.content.SharedPreferences
import com.featureflag.sdk.model.FeatureFlag
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal class FeatureFlagCache(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "feature_flag_cache",
        Context.MODE_PRIVATE
    )

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun saveFlags(flags: List<FeatureFlag>) {
        val jsonString = json.encodeToString(flags)
        prefs.edit().putString(KEY_FLAGS, jsonString).apply()
        prefs.edit().putLong(KEY_LAST_UPDATE, System.currentTimeMillis()).apply()
    }

    fun getFlags(): List<FeatureFlag> {
        val jsonString = prefs.getString(KEY_FLAGS, null) ?: return emptyList()
        return try {
            json.decodeFromString<List<FeatureFlag>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getLastUpdateTime(): Long {
        return prefs.getLong(KEY_LAST_UPDATE, 0)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_FLAGS = "flags"
        private const val KEY_LAST_UPDATE = "last_update"
    }
}

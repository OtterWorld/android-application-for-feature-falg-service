package com.featureflag.sdk

import android.content.Context
import com.featureflag.sdk.cache.FeatureFlagCache
import com.featureflag.sdk.model.FeatureFlag
import com.featureflag.sdk.network.FeatureFlagApi
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.Json

/**
 * Main client for interacting with the Feature Flag service.
 *
 * This client provides methods to fetch and check feature flags from your backend service.
 * It includes caching and automatic refresh capabilities.
 *
 * Usage:
 * ```
 * val client = FeatureFlagClient.Builder(context)
 *     .baseUrl("https://your-api.com")
 *     .refreshInterval(300_000) // 5 minutes
 *     .enableLogging(true)
 *     .build()
 *
 * // Initialize in Application class or early in app lifecycle
 * client.initialize()
 *
 * // Check if a feature is enabled
 * val isEnabled = client.isFeatureEnabled("new-ui")
 *
 * // Observe all flags
 * client.flags.collect { flags ->
 *     // Update UI with flags
 * }
 * ```
 */
class FeatureFlagClient private constructor(
    context: Context,
    private val baseUrl: String,
    private val refreshIntervalMs: Long,
    enableLogging: Boolean
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cache = FeatureFlagCache(context)

    private val httpClient = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }

        if (enableLogging) {
            install(Logging) {
                logger = Logger.ANDROID
                level = LogLevel.INFO
            }
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 30_000
            socketTimeoutMillis = 30_000
        }

        defaultRequest {
            url(baseUrl)
        }
    }

    private val api = FeatureFlagApi(httpClient, baseUrl)

    private val _flags = MutableStateFlow<List<FeatureFlag>>(emptyList())

    /**
     * Flow of all feature flags. Emits updates when flags are refreshed.
     */
    val flags: StateFlow<List<FeatureFlag>> = _flags.asStateFlow()

    private val _loading = MutableStateFlow(false)

    /**
     * Flow indicating whether flags are currently being loaded.
     */
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)

    /**
     * Flow of error messages, if any.
     */
    val error: StateFlow<String?> = _error.asStateFlow()

    private var refreshJob: Job? = null

    /**
     * Initialize the client. This should be called once, typically in your Application class.
     * Loads cached flags and starts automatic refresh if configured.
     */
    fun initialize() {
        // Load cached flags immediately
        _flags.value = cache.getFlags()

        // Fetch fresh flags
        scope.launch {
            refresh()
        }

        // Start auto-refresh if interval is positive
        if (refreshIntervalMs > 0) {
            startAutoRefresh()
        }
    }

    /**
     * Manually refresh all feature flags from the server.
     */
    suspend fun refresh(): Result<Unit> = withContext(Dispatchers.IO) {
        _loading.value = true
        _error.value = null

        api.getAllFlags()
            .onSuccess { fetchedFlags ->
                _flags.value = fetchedFlags
                cache.saveFlags(fetchedFlags)
                _loading.value = false
            }
            .onFailure { throwable ->
                _error.value = throwable.message ?: "Unknown error"
                _loading.value = false
            }
            .map { }
    }

    /**
     * Check if a feature flag is enabled by its key.
     *
     * @param key The unique key of the feature flag
     * @param defaultValue The value to return if the flag is not found (defaults to false)
     * @return true if the flag exists and is enabled, defaultValue if not found
     */
    fun isFeatureEnabled(key: String, defaultValue: Boolean = false): Boolean {
        return _flags.value.find { it.key == key }?.enabled ?: defaultValue
    }

    /**
     * Get a specific feature flag by its key.
     *
     * @param key The unique key of the feature flag
     * @return The FeatureFlag if found, null otherwise
     */
    fun getFlag(key: String): FeatureFlag? {
        return _flags.value.find { it.key == key }
    }

    /**
     * Observe a specific feature flag by its key.
     *
     * @param key The unique key of the feature flag
     * @return Flow emitting the flag's enabled state
     */
    fun observeFlag(key: String): Flow<Boolean> {
        return flags.map { flagsList ->
            flagsList.find { it.key == key }?.enabled ?: false
        }.distinctUntilChanged()
    }

    private fun startAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = scope.launch {
            while (isActive) {
                delay(refreshIntervalMs)
                refresh()
            }
        }
    }

    /**
     * Stop auto-refresh and clean up resources.
     * Call this when the client is no longer needed.
     */
    fun shutdown() {
        refreshJob?.cancel()
        scope.cancel()
        httpClient.close()
    }

    class Builder(private val context: Context) {
        private var baseUrl: String = "http://10.0.2.2:8080" // Android emulator localhost
        private var refreshIntervalMs: Long = 0 // Disabled by default
        private var enableLogging: Boolean = false

        /**
         * Set the base URL of your feature flag service.
         * For Android emulator: use http://10.0.2.2:PORT for localhost
         * For physical device: use your computer's IP address
         */
        fun baseUrl(url: String) = apply {
            this.baseUrl = url.removeSuffix("/")
        }

        /**
         * Set the automatic refresh interval in milliseconds.
         * Set to 0 to disable auto-refresh.
         */
        fun refreshInterval(intervalMs: Long) = apply {
            this.refreshIntervalMs = intervalMs
        }

        /**
         * Enable HTTP logging for debugging.
         */
        fun enableLogging(enabled: Boolean) = apply {
            this.enableLogging = enabled
        }

        fun build(): FeatureFlagClient {
            return FeatureFlagClient(context, baseUrl, refreshIntervalMs, enableLogging)
        }
    }
}

package com.featureflag.client

import android.app.Application
import com.featureflag.sdk.FeatureFlagClient

class FeatureFlagApplication : Application() {

    lateinit var featureFlagClient: FeatureFlagClient
        private set

    override fun onCreate() {
        super.onCreate()

        // Initialize Feature Flag Client
        featureFlagClient = FeatureFlagClient.Builder(this)
            .baseUrl("http://10.0.2.2:8080") // Change this to your backend URL
            .refreshInterval(300_000) // Refresh every 5 minutes
            .enableLogging(true) // Enable logging for development
            .build()

        featureFlagClient.initialize()
    }

    override fun onTerminate() {
        super.onTerminate()
        featureFlagClient.shutdown()
    }
}

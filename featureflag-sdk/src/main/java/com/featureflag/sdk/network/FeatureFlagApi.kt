package com.featureflag.sdk.network

import com.featureflag.sdk.model.FeatureFlag
import com.featureflag.sdk.model.FeatureFlagsResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

internal class FeatureFlagApi(
    private val httpClient: HttpClient,
    private val baseUrl: String
) {
    suspend fun getAllFlags(): Result<List<FeatureFlag>> = runCatching {
        val response = httpClient.get("$baseUrl/api/flags") {
            contentType(ContentType.Application.Json)
        }
        response.body<FeatureFlagsResponse>().flags
    }

    suspend fun getFlagByKey(key: String): Result<FeatureFlag> = runCatching {
        val response = httpClient.get("$baseUrl/api/flags/$key") {
            contentType(ContentType.Application.Json)
        }
        response.body<FeatureFlag>()
    }

    suspend fun checkFlagEnabled(key: String): Result<Boolean> = runCatching {
        getFlagByKey(key).getOrThrow().enabled
    }
}

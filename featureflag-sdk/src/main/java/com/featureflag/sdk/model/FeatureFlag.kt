package com.featureflag.sdk.model

import kotlinx.serialization.Serializable

@Serializable
data class FeatureFlag(
    val id: String,
    val name: String,
    val key: String,
    val description: String? = null,
    val enabled: Boolean,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class FeatureFlagsResponse(
    val flags: List<FeatureFlag>
)

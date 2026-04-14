package com.emply.sdk.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for creating a webhook configuration.
 */
@Serializable
data class WebhookConfigCreate(
    val url: String,
    val events: List<String>,
    val secret: String? = null
)

/**
 * Request body for updating a webhook configuration.
 */
@Serializable
data class WebhookConfigUpdate(
    val url: String? = null,
    val events: List<String>? = null,
    val secret: String? = null
)

/**
 * Webhook configuration returned by the API.
 */
@Serializable
data class WebhookConfig(
    val id: String,
    @SerialName("company_id")
    val companyId: String,
    val url: String,
    val events: List<String>,
    @SerialName("is_active")
    val isActive: Boolean,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String
)

/**
 * Webhook delivery record.
 */
@Serializable
data class WebhookDelivery(
    val id: String,
    @SerialName("webhook_config_id")
    val webhookConfigId: String,
    val event: String,
    @SerialName("status_code")
    val statusCode: Int? = null,
    val success: Boolean,
    @SerialName("attempted_at")
    val attemptedAt: String,
    @SerialName("response_body")
    val responseBody: String? = null
)

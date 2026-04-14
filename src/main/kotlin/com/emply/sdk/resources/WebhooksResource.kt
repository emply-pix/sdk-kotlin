package com.emply.sdk.resources

import com.emply.sdk.EmplyHttpClient
import com.emply.sdk.models.*
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * Resource for managing webhook configurations and viewing delivery history.
 */
class WebhooksResource internal constructor(
    private val http: EmplyHttpClient,
    private val json: Json
) {
    /**
     * Create a new webhook configuration.
     *
     * @param data Webhook configuration parameters
     * @return Created webhook config
     */
    suspend fun create(data: WebhookConfigCreate): WebhookConfig {
        val body = json.encodeToString(WebhookConfigCreate.serializer(), data)
        val response = http.post("/webhooks/config", body)
        return json.decodeFromString(WebhookConfig.serializer(), response)
    }

    /**
     * List all webhook configurations.
     *
     * @return List of webhook configs
     */
    suspend fun list(): List<WebhookConfig> {
        val response = http.get("/webhooks/config")
        return json.decodeFromString(ListSerializer(WebhookConfig.serializer()), response)
    }

    /**
     * Update a webhook configuration.
     *
     * @param id Webhook config UUID
     * @param data Fields to update
     * @return Updated webhook config
     */
    suspend fun update(id: String, data: WebhookConfigUpdate): WebhookConfig {
        val body = json.encodeToString(WebhookConfigUpdate.serializer(), data)
        val response = http.put("/webhooks/config/$id", body)
        return json.decodeFromString(WebhookConfig.serializer(), response)
    }

    /**
     * Delete a webhook configuration.
     *
     * @param id Webhook config UUID
     */
    suspend fun delete(id: String) {
        http.delete("/webhooks/config/$id")
    }

    /**
     * List delivery history for a webhook configuration.
     *
     * @param id Webhook config UUID
     * @return List of delivery records
     */
    suspend fun listDeliveries(id: String): List<WebhookDelivery> {
        val response = http.get("/webhooks/config/$id/deliveries")
        return json.decodeFromString(ListSerializer(WebhookDelivery.serializer()), response)
    }
}

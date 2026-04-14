package com.emply.sdk.resources

import com.emply.sdk.EmplyHttpClient
import com.emply.sdk.models.*
import kotlinx.serialization.json.Json

/**
 * Resource for managing recurring subscriptions.
 */
class SubscriptionsResource internal constructor(
    private val http: EmplyHttpClient,
    private val json: Json
) {
    /**
     * Create a new subscription.
     *
     * @param data Subscription creation parameters
     * @param idempotencyKey Optional idempotency key
     * @return Created subscription object
     */
    suspend fun create(data: SubscriptionCreate, idempotencyKey: String? = null): Subscription {
        val body = json.encodeToString(SubscriptionCreate.serializer(), data)
        val response = http.post("/subscriptions/", body, idempotencyKey)
        return json.decodeFromString(Subscription.serializer(), response)
    }

    /**
     * List subscriptions with optional filters.
     *
     * @param params Filter and pagination parameters
     * @return Paginated list of subscriptions
     */
    suspend fun list(params: SubscriptionListParams = SubscriptionListParams()): PaginatedList<Subscription> {
        val response = http.get("/subscriptions/", params.toQueryParams())
        return json.decodeFromString(
            PaginatedList.serializer(Subscription.serializer()),
            response
        )
    }

    /**
     * Get a subscription by ID.
     *
     * @param id Subscription UUID
     * @return Subscription object
     */
    suspend fun get(id: String): Subscription {
        val response = http.get("/subscriptions/$id")
        return json.decodeFromString(Subscription.serializer(), response)
    }

    /**
     * Update a subscription.
     *
     * @param id Subscription UUID
     * @param data Fields to update
     * @return Updated subscription object
     */
    suspend fun update(id: String, data: SubscriptionUpdate): Subscription {
        val body = json.encodeToString(SubscriptionUpdate.serializer(), data)
        val response = http.put("/subscriptions/$id", body)
        return json.decodeFromString(Subscription.serializer(), response)
    }

    /**
     * Pause an active subscription.
     *
     * @param id Subscription UUID
     * @return Updated subscription object with PAUSED status
     */
    suspend fun pause(id: String): Subscription {
        val response = http.post("/subscriptions/$id/pause")
        return json.decodeFromString(Subscription.serializer(), response)
    }

    /**
     * Resume a paused subscription.
     *
     * @param id Subscription UUID
     * @return Updated subscription object with ACTIVE status
     */
    suspend fun resume(id: String): Subscription {
        val response = http.post("/subscriptions/$id/resume")
        return json.decodeFromString(Subscription.serializer(), response)
    }

    /**
     * Cancel a subscription.
     *
     * @param id Subscription UUID
     * @return Updated subscription object with CANCELLED status
     */
    suspend fun cancel(id: String): Subscription {
        val response = http.post("/subscriptions/$id/cancel")
        return json.decodeFromString(Subscription.serializer(), response)
    }
}

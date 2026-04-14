package com.emply.sdk.resources

import com.emply.sdk.EmplyHttpClient
import com.emply.sdk.models.*
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * Resource for managing PIX charges.
 *
 * Supports INSTANT, BOLEPIX, CARNEPIX, and COBV charge types.
 */
class ChargesResource internal constructor(
    private val http: EmplyHttpClient,
    private val json: Json
) {
    /**
     * Create a new charge.
     *
     * @param data Charge creation parameters
     * @param idempotencyKey Optional idempotency key to prevent duplicate charges
     * @return Created charge object
     */
    suspend fun create(data: ChargeCreate, idempotencyKey: String? = null): Charge {
        val body = json.encodeToString(ChargeCreate.serializer(), data)
        val response = http.post("/charges/", body, idempotencyKey)
        return json.decodeFromString(Charge.serializer(), response)
    }

    /**
     * List charges with optional filters.
     *
     * @param params Filter and pagination parameters
     * @return Paginated list of charges
     */
    suspend fun list(params: ChargeListParams = ChargeListParams()): PaginatedList<Charge> {
        val response = http.get("/charges/", params.toQueryParams())
        return json.decodeFromString(
            PaginatedList.serializer(Charge.serializer()),
            response
        )
    }

    /**
     * Get a charge by ID.
     *
     * @param id Charge UUID
     * @return Charge object
     */
    suspend fun get(id: String): Charge {
        val response = http.get("/charges/$id")
        return json.decodeFromString(Charge.serializer(), response)
    }

    /**
     * Cancel a pending charge.
     *
     * @param id Charge UUID
     * @return Updated charge object
     */
    suspend fun cancel(id: String): Charge {
        val response = http.post("/charges/$id/cancel")
        return json.decodeFromString(Charge.serializer(), response)
    }

    /**
     * Refund a paid charge (full or partial).
     *
     * @param id Charge UUID
     * @param data Refund parameters (omit amount_cents for full refund)
     * @return Updated charge object
     */
    suspend fun refund(id: String, data: ChargeRefund = ChargeRefund()): Charge {
        val body = json.encodeToString(ChargeRefund.serializer(), data)
        val response = http.post("/charges/$id/refund", body)
        return json.decodeFromString(Charge.serializer(), response)
    }

    /**
     * Simulate payment for a charge (sandbox only).
     *
     * @param id Charge UUID
     * @return Updated charge object with PAID status
     */
    suspend fun simulatePayment(id: String): Charge {
        val response = http.post("/charges/$id/simulate-payment")
        return json.decodeFromString(Charge.serializer(), response)
    }

    /**
     * List all installments in a charge group (for CARNEPIX charges).
     *
     * @param groupId Charge group UUID
     * @return List of charges in the group
     */
    suspend fun listGroup(groupId: String): List<Charge> {
        val response = http.get("/charges/group/$groupId")
        return json.decodeFromString(ListSerializer(Charge.serializer()), response)
    }

    /**
     * Cancel all pending charges in a group.
     *
     * @param groupId Charge group UUID
     * @return List of cancelled charges
     */
    suspend fun cancelGroup(groupId: String): List<Charge> {
        val response = http.post("/charges/group/$groupId/cancel")
        return json.decodeFromString(ListSerializer(Charge.serializer()), response)
    }
}

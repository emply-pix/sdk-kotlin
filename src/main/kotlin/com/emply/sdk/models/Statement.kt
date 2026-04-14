package com.emply.sdk.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Account statement returned by the API.
 */
@Serializable
data class Statement(
    val entries: List<StatementEntry>,
    val total: Int
)

/**
 * Individual statement entry.
 */
@Serializable
data class StatementEntry(
    val id: String,
    val type: String,
    @SerialName("amount_cents")
    val amountCents: Int,
    val description: String? = null,
    @SerialName("created_at")
    val createdAt: String
)

/**
 * Account balance returned by the API.
 */
@Serializable
data class Balance(
    @SerialName("available_cents")
    val availableCents: Int,
    @SerialName("pending_cents")
    val pendingCents: Int,
    @SerialName("total_cents")
    val totalCents: Int
)

/**
 * Parameters for querying statements.
 */
data class StatementParams(
    val startDate: String? = null,
    val endDate: String? = null,
    val page: Int = 0,
    val size: Int = 20
) {
    fun toQueryParams(): Map<String, String> = buildMap {
        put("page", page.toString())
        put("size", size.toString())
        startDate?.let { put("start_date", it) }
        endDate?.let { put("end_date", it) }
    }
}

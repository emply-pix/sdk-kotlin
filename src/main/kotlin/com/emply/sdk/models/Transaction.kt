package com.emply.sdk.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Transaction object returned by the API.
 */
@Serializable
data class Transaction(
    val id: String,
    @SerialName("company_id")
    val companyId: String,
    @SerialName("charge_id")
    val chargeId: String? = null,
    val type: String,
    @SerialName("amount_cents")
    val amountCents: Int,
    val description: String? = null,
    @SerialName("created_at")
    val createdAt: String
)

/**
 * Filter parameters for listing transactions.
 */
data class TransactionListParams(
    val page: Int = 0,
    val size: Int = 20
) {
    fun toQueryParams(): Map<String, String> = mapOf(
        "page" to page.toString(),
        "size" to size.toString()
    )
}

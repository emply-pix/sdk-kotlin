package com.emply.sdk.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for creating a subscription.
 */
@Serializable
data class SubscriptionCreate(
    val name: String,
    @SerialName("client_id")
    val clientId: String,
    @SerialName("amount_cents")
    val amountCents: Int,
    val interval: SubscriptionInterval,
    val description: String? = null,
    @SerialName("start_date")
    val startDate: String? = null
)

/**
 * Request body for updating a subscription.
 */
@Serializable
data class SubscriptionUpdate(
    val name: String? = null,
    @SerialName("amount_cents")
    val amountCents: Int? = null,
    val interval: SubscriptionInterval? = null,
    val description: String? = null
)

/**
 * Subscription object returned by the API.
 */
@Serializable
data class Subscription(
    val id: String,
    @SerialName("company_id")
    val companyId: String,
    @SerialName("client_id")
    val clientId: String,
    val name: String,
    @SerialName("amount_cents")
    val amountCents: Int,
    val interval: SubscriptionInterval,
    val description: String? = null,
    val status: SubscriptionStatus,
    @SerialName("start_date")
    val startDate: String? = null,
    @SerialName("next_billing_date")
    val nextBillingDate: String? = null,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String
)

/**
 * Filter parameters for listing subscriptions.
 */
data class SubscriptionListParams(
    val status: SubscriptionStatus? = null,
    val page: Int = 0,
    val size: Int = 20
) {
    fun toQueryParams(): Map<String, String> = buildMap {
        put("page", page.toString())
        put("size", size.toString())
        status?.let { put("status", it.name) }
    }
}

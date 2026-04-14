package com.emply.sdk.models

import kotlinx.serialization.Serializable

/**
 * Paginated list response returned by all list endpoints.
 */
@Serializable
data class PaginatedList<T>(
    val items: List<T>,
    val total: Int
)

/**
 * Pagination query parameters.
 */
data class PaginationParams(
    val page: Int = 0,
    val size: Int = 20
) {
    init {
        require(page >= 0) { "page must be >= 0" }
        require(size in 1..100) { "size must be between 1 and 100" }
    }

    fun toQueryParams(): Map<String, String> = mapOf(
        "page" to page.toString(),
        "size" to size.toString()
    )
}

/**
 * Charge types supported by the Emply API.
 */
@Serializable
enum class ChargeType {
    INSTANT,
    BOLEPIX,
    CARNEPIX,
    COBV
}

/**
 * Charge statuses.
 */
@Serializable
enum class ChargeStatus {
    PENDING,
    PAID,
    CANCELLED,
    REFUNDED,
    FAILED,
    EXPIRED
}

/**
 * Subscription billing intervals.
 */
@Serializable
enum class SubscriptionInterval {
    WEEKLY,
    BIWEEKLY,
    MONTHLY,
    BIMONTHLY,
    QUARTERLY,
    SEMIANNUAL,
    ANNUAL
}

/**
 * Subscription statuses.
 */
@Serializable
enum class SubscriptionStatus {
    ACTIVE,
    PAUSED,
    CANCELLED
}

/**
 * Webhook event types.
 */
object WebhookEvents {
    const val CHARGE_CREATED = "charge.created"
    const val CHARGE_PAID = "charge.paid"
    const val CHARGE_CANCELLED = "charge.cancelled"
    const val CHARGE_REFUNDED = "charge.refunded"
    const val CHARGE_EXPIRED = "charge.expired"
    const val SUBSCRIPTION_CREATED = "subscription.created"
    const val SUBSCRIPTION_CANCELLED = "subscription.cancelled"
    const val SUBSCRIPTION_PAUSED = "subscription.paused"
    const val SUBSCRIPTION_RESUMED = "subscription.resumed"
    const val CLIENT_CREATED = "client.created"
    const val CLIENT_UPDATED = "client.updated"

    val ALL = listOf(
        CHARGE_CREATED, CHARGE_PAID, CHARGE_CANCELLED,
        CHARGE_REFUNDED, CHARGE_EXPIRED,
        SUBSCRIPTION_CREATED, SUBSCRIPTION_CANCELLED,
        SUBSCRIPTION_PAUSED, SUBSCRIPTION_RESUMED,
        CLIENT_CREATED, CLIENT_UPDATED
    )
}

/**
 * Detected environment based on API key prefix.
 */
enum class Environment {
    SANDBOX,
    PRODUCTION
}

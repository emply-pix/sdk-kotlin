package com.emply.sdk

import com.emply.sdk.models.Environment
import com.emply.sdk.resources.*
import kotlinx.serialization.json.Json
import java.io.Closeable

/**
 * Main client for the Emply PIX payment processing API.
 *
 * The environment (sandbox or production) is auto-detected from the API key prefix:
 * - `sk_sandbox_` keys route to the sandbox environment
 * - `sk_live_` keys route to the production environment
 *
 * Usage:
 * ```kotlin
 * val emply = Emply(apiKey = "sk_sandbox_xxx")
 *
 * // Create a charge
 * val charge = emply.charges.create(
 *     ChargeCreate(amountCents = 5000, description = "Test")
 * )
 *
 * // Don't forget to close when done
 * emply.close()
 * ```
 *
 * Or use Kotlin's `use` block for automatic cleanup:
 * ```kotlin
 * Emply(apiKey = "sk_sandbox_xxx").use { emply ->
 *     val charge = emply.charges.create(...)
 * }
 * ```
 *
 * @param apiKey API key starting with `sk_sandbox_` or `sk_live_`
 * @param baseUrl Optional custom base URL (defaults to `https://api.emply.com.br/api/v1`)
 */
class Emply(
    apiKey: String,
    baseUrl: String = DEFAULT_BASE_URL
) : Closeable {

    /** The detected environment based on the API key prefix. */
    val environment: Environment = detectEnvironment(apiKey)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        isLenient = true
    }

    private val httpClient = EmplyHttpClient(apiKey, baseUrl, json)

    /** PIX charges: create, list, cancel, refund, simulate payment. */
    val charges = ChargesResource(httpClient, json)

    /** Customer management: create, list, update, delete. */
    val clients = ClientsResource(httpClient, json)

    /** Recurring billing: create, pause, resume, cancel. */
    val subscriptions = SubscriptionsResource(httpClient, json)

    /** Transaction history: list, get. */
    val transactions = TransactionsResource(httpClient, json)

    /** Account statements and balance. */
    val statements = StatementsResource(httpClient, json)

    /** Webhook configuration and delivery history. */
    val webhooks = WebhooksResource(httpClient, json)

    /**
     * Close the underlying HTTP client and release resources.
     */
    override fun close() {
        httpClient.close()
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://api.emply.com.br/api/v1"
        const val VERSION = "1.0.0"

        private fun detectEnvironment(apiKey: String): Environment {
            return when {
                apiKey.startsWith("sk_sandbox_") -> Environment.SANDBOX
                apiKey.startsWith("sk_live_") -> Environment.PRODUCTION
                else -> throw IllegalArgumentException(
                    "Invalid API key format. Key must start with 'sk_sandbox_' or 'sk_live_'."
                )
            }
        }
    }
}

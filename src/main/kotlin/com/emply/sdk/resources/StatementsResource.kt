package com.emply.sdk.resources

import com.emply.sdk.EmplyHttpClient
import com.emply.sdk.models.*
import kotlinx.serialization.json.Json

/**
 * Resource for querying account statements and balance.
 */
class StatementsResource internal constructor(
    private val http: EmplyHttpClient,
    private val json: Json
) {
    /**
     * Get account statement with optional date range.
     *
     * @param params Date range and pagination parameters
     * @return Statement with entries
     */
    suspend fun get(params: StatementParams = StatementParams()): Statement {
        val response = http.get("/statements/", params.toQueryParams())
        return json.decodeFromString(Statement.serializer(), response)
    }

    /**
     * Get current account balance.
     *
     * @return Balance with available, pending, and total amounts in cents
     */
    suspend fun balance(): Balance {
        val response = http.get("/statements/balance")
        return json.decodeFromString(Balance.serializer(), response)
    }
}

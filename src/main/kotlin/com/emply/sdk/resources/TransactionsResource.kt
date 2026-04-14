package com.emply.sdk.resources

import com.emply.sdk.EmplyHttpClient
import com.emply.sdk.models.*
import kotlinx.serialization.json.Json

/**
 * Resource for querying transaction history.
 */
class TransactionsResource internal constructor(
    private val http: EmplyHttpClient,
    private val json: Json
) {
    /**
     * List transactions with pagination.
     *
     * @param params Pagination parameters
     * @return Paginated list of transactions
     */
    suspend fun list(params: TransactionListParams = TransactionListParams()): PaginatedList<Transaction> {
        val response = http.get("/transactions/", params.toQueryParams())
        return json.decodeFromString(
            PaginatedList.serializer(Transaction.serializer()),
            response
        )
    }

    /**
     * Get a transaction by ID.
     *
     * @param id Transaction UUID
     * @return Transaction object
     */
    suspend fun get(id: String): Transaction {
        val response = http.get("/transactions/$id")
        return json.decodeFromString(Transaction.serializer(), response)
    }
}

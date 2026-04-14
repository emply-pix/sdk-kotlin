package com.emply.sdk.resources

import com.emply.sdk.EmplyHttpClient
import com.emply.sdk.models.*
import kotlinx.serialization.json.Json

/**
 * Resource for managing customers (clients).
 */
class ClientsResource internal constructor(
    private val http: EmplyHttpClient,
    private val json: Json
) {
    /**
     * Create a new client.
     *
     * @param data Client creation parameters
     * @param idempotencyKey Optional idempotency key
     * @return Created client object
     */
    suspend fun create(data: ClientCreate, idempotencyKey: String? = null): Client {
        val body = json.encodeToString(ClientCreate.serializer(), data)
        val response = http.post("/clients/", body, idempotencyKey)
        return json.decodeFromString(Client.serializer(), response)
    }

    /**
     * List clients with optional search and pagination.
     *
     * @param params Search and pagination parameters
     * @return Paginated list of clients
     */
    suspend fun list(params: ClientListParams = ClientListParams()): PaginatedList<Client> {
        val response = http.get("/clients/", params.toQueryParams())
        return json.decodeFromString(
            PaginatedList.serializer(Client.serializer()),
            response
        )
    }

    /**
     * Get a client by ID.
     *
     * @param id Client UUID
     * @return Client object
     */
    suspend fun get(id: String): Client {
        val response = http.get("/clients/$id")
        return json.decodeFromString(Client.serializer(), response)
    }

    /**
     * Update a client.
     *
     * @param id Client UUID
     * @param data Fields to update (null fields are ignored)
     * @return Updated client object
     */
    suspend fun update(id: String, data: ClientUpdate): Client {
        val body = json.encodeToString(ClientUpdate.serializer(), data)
        val response = http.put("/clients/$id", body)
        return json.decodeFromString(Client.serializer(), response)
    }

    /**
     * Delete a client.
     *
     * @param id Client UUID
     */
    suspend fun delete(id: String) {
        http.delete("/clients/$id")
    }
}

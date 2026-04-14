package com.emply.sdk

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * Low-level HTTP client that wraps ktor-client, handles authentication,
 * serialization, and error mapping for the Emply API.
 */
internal class EmplyHttpClient(
    private val apiKey: String,
    private val baseUrl: String,
    private val json: Json
) {
    private val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(json)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 10_000
        }
        expectSuccess = false
    }

    /**
     * Perform a GET request.
     */
    suspend fun get(
        path: String,
        queryParams: Map<String, String> = emptyMap()
    ): String {
        val response = httpClient.get(buildUrl(path)) {
            applyAuth()
            queryParams.forEach { (key, value) -> parameter(key, value) }
        }
        return handleResponse(response)
    }

    /**
     * Perform a POST request with a JSON body.
     */
    suspend fun post(
        path: String,
        body: String? = null,
        idempotencyKey: String? = null
    ): String {
        val response = httpClient.post(buildUrl(path)) {
            applyAuth()
            idempotencyKey?.let { header("X-Idempotency-Key", it) }
            if (body != null) {
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        }
        return handleResponse(response)
    }

    /**
     * Perform a PUT request with a JSON body.
     */
    suspend fun put(
        path: String,
        body: String
    ): String {
        val response = httpClient.put(buildUrl(path)) {
            applyAuth()
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        return handleResponse(response)
    }

    /**
     * Perform a DELETE request.
     */
    suspend fun delete(path: String): String {
        val response = httpClient.delete(buildUrl(path)) {
            applyAuth()
        }
        return handleResponse(response)
    }

    /**
     * Close the underlying HTTP client. Call this when the SDK is no longer needed.
     */
    fun close() {
        httpClient.close()
    }

    private fun buildUrl(path: String): String {
        val base = baseUrl.trimEnd('/')
        val cleanPath = path.trimStart('/')
        return "$base/$cleanPath"
    }

    private fun HttpRequestBuilder.applyAuth() {
        header(HttpHeaders.Authorization, "Bearer $apiKey")
    }

    private suspend fun handleResponse(response: HttpResponse): String {
        val body = response.bodyAsText()

        if (response.status.isSuccess()) {
            return body
        }

        val detail = try {
            json.decodeFromString(ApiErrorBody.serializer(), body).detail
        } catch (_: Exception) {
            body.ifBlank { "HTTP ${response.status.value}" }
        }

        val retryAfter = response.headers["Retry-After"]?.toIntOrNull()

        throw EmplyException(
            statusCode = response.status.value,
            detail = detail,
            retryAfter = retryAfter
        )
    }
}

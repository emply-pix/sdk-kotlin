package com.emply.sdk

import kotlinx.serialization.Serializable

/**
 * Exception thrown when the Emply API returns an error response.
 *
 * @property statusCode HTTP status code from the API
 * @property detail Error message from the API response body
 * @property retryAfter Seconds to wait before retrying (present on 429 responses)
 */
class EmplyException(
    val statusCode: Int,
    val detail: String,
    val retryAfter: Int? = null
) : RuntimeException("Emply API error $statusCode: $detail") {

    /** True when the API returned 401 Unauthorized. */
    val isUnauthorized: Boolean get() = statusCode == 401

    /** True when the API returned 403 Forbidden. */
    val isForbidden: Boolean get() = statusCode == 403

    /** True when the API returned 404 Not Found. */
    val isNotFound: Boolean get() = statusCode == 404

    /** True when the API returned 409 Conflict. */
    val isConflict: Boolean get() = statusCode == 409

    /** True when the API returned 422 Unprocessable Entity. */
    val isValidationError: Boolean get() = statusCode == 422

    /** True when the API returned 429 Too Many Requests. */
    val isRateLimited: Boolean get() = statusCode == 429

    /** True when the API returned a 5xx server error. */
    val isServerError: Boolean get() = statusCode in 500..599
}

/**
 * Error response body from the API.
 */
@Serializable
internal data class ApiErrorBody(
    val detail: String = "Unknown error"
)

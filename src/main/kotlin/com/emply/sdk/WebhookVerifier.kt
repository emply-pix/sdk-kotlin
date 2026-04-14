package com.emply.sdk

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Verifies HMAC-SHA256 signatures on incoming webhook payloads.
 *
 * Usage:
 * ```kotlin
 * val verifier = WebhookVerifier("your-webhook-secret")
 * val isValid = verifier.verify(requestBodyBytes, signatureHeader)
 * ```
 */
class WebhookVerifier(private val secret: String) {

    /**
     * Verify the webhook signature against the raw request body.
     *
     * @param payload Raw request body bytes
     * @param signature Value of the `X-Webhook-Signature` header
     * @return true if the signature is valid
     */
    fun verify(payload: ByteArray, signature: String): Boolean {
        val expected = computeSignature(payload)
        return timingSafeEquals(expected, signature)
    }

    /**
     * Verify the webhook signature against the raw request body as a string.
     *
     * @param payload Raw request body string
     * @param signature Value of the `X-Webhook-Signature` header
     * @return true if the signature is valid
     */
    fun verify(payload: String, signature: String): Boolean {
        return verify(payload.toByteArray(Charsets.UTF_8), signature)
    }

    /**
     * Compute the expected HMAC-SHA256 signature for a payload.
     *
     * @param payload Raw request body bytes
     * @return Hex-encoded HMAC-SHA256 signature
     */
    fun computeSignature(payload: ByteArray): String {
        val mac = Mac.getInstance(ALGORITHM)
        val keySpec = SecretKeySpec(secret.toByteArray(Charsets.UTF_8), ALGORITHM)
        mac.init(keySpec)
        val hash = mac.doFinal(payload)
        return hash.joinToString("") { "%02x".format(it) }
    }

    /**
     * Constant-time string comparison to prevent timing attacks.
     */
    private fun timingSafeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var result = 0
        for (i in a.indices) {
            result = result or (a[i].code xor b[i].code)
        }
        return result == 0
    }

    companion object {
        private const val ALGORITHM = "HmacSHA256"

        /** HTTP header name for the webhook signature. */
        const val SIGNATURE_HEADER = "X-Webhook-Signature"
    }
}

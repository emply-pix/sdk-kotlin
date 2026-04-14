package com.emply.sdk.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for creating a charge.
 */
@Serializable
data class ChargeCreate(
    @SerialName("amount_cents")
    val amountCents: Int,
    val description: String,
    val type: ChargeType = ChargeType.INSTANT,
    @SerialName("client_id")
    val clientId: String? = null,
    @SerialName("due_date")
    val dueDate: String? = null,
    val installments: Int? = null,
    @SerialName("installment_interval")
    val installmentInterval: Int? = null
)

/**
 * Charge object returned by the API.
 */
@Serializable
data class Charge(
    val id: String,
    @SerialName("company_id")
    val companyId: String,
    @SerialName("client_id")
    val clientId: String? = null,
    @SerialName("correlation_id")
    val correlationId: String? = null,
    @SerialName("amount_cents")
    val amountCents: Int,
    val description: String,
    val status: ChargeStatus,
    val type: ChargeType,
    @SerialName("pix_key")
    val pixKey: String? = null,
    @SerialName("qr_code_text")
    val qrCodeText: String? = null,
    @SerialName("qr_code_image_url")
    val qrCodeImageUrl: String? = null,
    @SerialName("due_date")
    val dueDate: String? = null,
    @SerialName("paid_at")
    val paidAt: String? = null,
    @SerialName("provider_id")
    val providerId: String? = null,
    @SerialName("charge_group_id")
    val chargeGroupId: String? = null,
    @SerialName("installment_number")
    val installmentNumber: Int? = null,
    @SerialName("installment_total")
    val installmentTotal: Int? = null,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("is_active")
    val isActive: Boolean
)

/**
 * Request body for refunding a charge.
 */
@Serializable
data class ChargeRefund(
    @SerialName("amount_cents")
    val amountCents: Int? = null
)

/**
 * Filter parameters for listing charges.
 */
data class ChargeListParams(
    val status: ChargeStatus? = null,
    val type: ChargeType? = null,
    val page: Int = 0,
    val size: Int = 20
) {
    fun toQueryParams(): Map<String, String> = buildMap {
        put("page", page.toString())
        put("size", size.toString())
        status?.let { put("status", it.name) }
        type?.let { put("type", it.name) }
    }
}

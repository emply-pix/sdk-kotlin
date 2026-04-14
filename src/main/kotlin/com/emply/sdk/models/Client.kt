package com.emply.sdk.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for creating a client.
 */
@Serializable
data class ClientCreate(
    val name: String,
    val email: String? = null,
    @SerialName("cpf_cnpj")
    val cpfCnpj: String,
    val phone: String? = null
)

/**
 * Request body for updating a client.
 */
@Serializable
data class ClientUpdate(
    val name: String? = null,
    val email: String? = null,
    @SerialName("cpf_cnpj")
    val cpfCnpj: String? = null,
    val phone: String? = null
)

/**
 * Client object returned by the API.
 */
@Serializable
data class Client(
    val id: String,
    @SerialName("company_id")
    val companyId: String,
    val name: String,
    val email: String? = null,
    @SerialName("cpf_cnpj")
    val cpfCnpj: String,
    val phone: String? = null,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String
)

/**
 * Filter parameters for listing clients.
 */
data class ClientListParams(
    val search: String? = null,
    val page: Int = 0,
    val size: Int = 20
) {
    fun toQueryParams(): Map<String, String> = buildMap {
        put("page", page.toString())
        put("size", size.toString())
        search?.let { put("search", it) }
    }
}

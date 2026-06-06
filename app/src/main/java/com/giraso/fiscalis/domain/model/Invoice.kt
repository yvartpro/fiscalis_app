package com.giraso.fiscalis.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InvoiceRequest(
    val sats: Int,
    val description: String,
)

@Serializable
data class InvoiceRecord(
    @SerialName("request") val paymentRequest: String = "",
    @SerialName("description") val description: String? = null,
    @SerialName("tokens") val tokens: Int? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("id") val id: String? = null,
    @SerialName("is_confirmed") val isConfirmed: Boolean = false,
)


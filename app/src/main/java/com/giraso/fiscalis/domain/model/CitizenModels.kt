package com.giraso.fiscalis.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonObject

@Serializable
data class RegisterRequest(
    val fullname: String,
    @SerialName("national_id") val nationalId: String,
    val phone: String,
    val password: String,
)

@Serializable
data class LoginRequest(
    val phone: String,
    val password: String,
)

@Serializable
data class AuthPayload(
    val token: String? = null,
    val citizen: CitizenUser? = null,
)

@Serializable
data class CitizenUser(
    val uuid: String,
    @SerialName("full_name")
    val fullName: String,
    @SerialName("national_id") val nationalId: String,
    val phone: String,
)

@Serializable
data class GovernmentDocument(
    val id: Int,
    val name: String,
    val description: String? = null,
    @SerialName("price_bif") val priceBif: Long = 0,
    val memo: String? = null,
    val inputs: List<DocumentField> = emptyList(),
    val fields: List<DocumentField> = emptyList(),
    @SerialName("form_schema") val formSchema: List<DocumentField> = emptyList(),
) {
    @Transient
    val formFields: List<DocumentField> = when {
        inputs.isNotEmpty() -> inputs
        fields.isNotEmpty() -> fields
        else -> formSchema
    }
}

@Serializable
data class DocumentField(
    val key: String? = null,
    val name: String? = null,
    val label: String,
    val type: String = "text",
    val required: Boolean = true,
    val placeholder: String? = null,
    @SerialName("min_length") val minLength: Int? = null,
)

@Serializable
data class CreateApplicationRequest(
    @SerialName("document_id") val documentId: Int,
    @SerialName("form_data") val formData: JsonObject,
)

@Serializable
data class ApplicationPayment(
    @SerialName("payment_request") val paymentRequest: String? = null,
    val invoice: String? = null,
    @SerialName("amount_sats") val amountSats: Long? = null,
    @SerialName("amount_bif") val amountBif: Long? = null,
)

@Serializable
data class CitizenApplication(
    val id: Int,
    @SerialName("application_id") val applicationId: String? = null,
    val status: String = "PENDING_PAYMENT",
    val document: GovernmentDocument? = null,
    @SerialName("document_name") val documentName: String? = null,
    @SerialName("form_data") val formData: JsonObject? = null,
    @SerialName("download_url") val downloadUrl: String? = null,
    val payment: ApplicationPayment? = null,
    @SerialName("payment_request") val paymentRequest: String? = null,
    @SerialName("amount_sats") val amountSats: Long? = null,
    @SerialName("amount_bif") val amountBif: Long? = null,
) {
    @Transient
    val displayName: String = document?.name ?: documentName ?: "Document administratif"

    @Transient
    val invoice: String = payment?.paymentRequest ?: payment?.invoice ?: paymentRequest ?: ""
}

@Serializable
data class PaymentStatusPayload(
    val status: String,
)

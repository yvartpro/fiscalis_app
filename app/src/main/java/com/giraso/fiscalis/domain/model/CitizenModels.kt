package com.giraso.fiscalis.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonObject

@Serializable
data class RegisterRequest(
    @SerialName("full_name")
    val fullName: String,
    @SerialName("national_id")
    val nationalId: String,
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
data class CitizenProfilePayload(
    val citizen: CitizenUser
)

@Serializable
data class CitizenUser(
    val uuid: String,
    @SerialName("full_name")
    val fullName: String,
    @SerialName("national_id") val nationalId: String,
    val phone: String,
    @SerialName("is_verified") val isVerified: Int? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class CreateApplicationPayload(
    val application: CitizenApplication,
    val invoice: ApplicationPayment? = null,
    val payment: ApplicationPayment? = null,
) {
    @Transient
    val activeInvoice: ApplicationPayment? = invoice ?: payment
}

@Serializable
data class UserApplicationsPayload(
    val applications: List<CitizenApplication> = emptyList()
)

@Serializable
data class GovernmentDocument(
    val id: Int? = null,
    val code: String,
    val name: String,
    val description: String? = null,
    val category: String? = null,
    @SerialName("fee_sats") val sats: Long = 0,
    @SerialName("form_fields") val formFields: List<DocumentField> = emptyList(),
)

@Serializable
data class ServiceData(
    val services: List<GovernmentDocument> = emptyList()
)

@Serializable
data class DocumentField(
    val key: String,
    val label: String,
    val type: String = "text",
    val required: Boolean = true,
    val placeholder: String? = null,
    @SerialName("min_length") val minLength: Int? = null,
)

@Serializable
data class CreateApplicationRequest(
    @SerialName("service_code") val serviceCode: String,
    @SerialName("form_data") val formData: JsonObject,
)

@Serializable
data class ApplicationPayment(
    @SerialName("paymentRequest") val paymentRequest: String? = null,
    @SerialName("amountSats") val amountSats: Long? = null,
    @SerialName("expiresAt") val expiresAt: String? = null,
)

@Serializable
data class CitizenApplication(
    val uuid: String,
    @SerialName("receiptNumber") val receiptNumberCamel: String? = null,
    @SerialName("receipt_number") val receiptNumberSnake: String? = null,
    val status: String = "pending_payment",
    @SerialName("submitted_at") val submittedAt: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("service_name") val serviceName: String? = null,
    @SerialName("service_code") val serviceCode: String? = null,
    @SerialName("amount_sats") val amountSats: Long? = null,
    @SerialName("payment_status") val paymentStatus: String? = null,
    @SerialName("download_url") val downloadUrl: String? = null,
    val service: GovernmentDocument? = null,
) {
    @Transient
    val id: String = uuid

    @Transient
    val displayStatus: String = if (paymentStatus?.uppercase() == "EXPIRED") "EXPIRED" else status.uppercase()

    @Transient
    val receipt: String = receiptNumberCamel ?: receiptNumberSnake ?: ""

    @Transient
    val displayName: String = service?.name ?: serviceName ?: "Document administratif"

    @Transient
    val totalSats: Long = amountSats ?: service?.sats ?: 0
}

@Serializable
data class PaymentStatusPayload(
    val status: String,
)

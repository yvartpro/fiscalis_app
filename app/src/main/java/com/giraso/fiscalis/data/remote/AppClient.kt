package com.giraso.fiscalis.data.remote

import com.giraso.fiscalis.domain.ApiResponse
import com.giraso.fiscalis.domain.model.CreateApplicationPayload
import com.giraso.fiscalis.domain.model.UserApplicationsPayload
import com.giraso.fiscalis.domain.model.ServiceData
import com.giraso.fiscalis.domain.model.AuthPayload
import com.giraso.fiscalis.domain.model.CitizenProfilePayload
import com.giraso.fiscalis.domain.model.CreateApplicationRequest
import com.giraso.fiscalis.domain.model.InvoiceRecord
import com.giraso.fiscalis.domain.model.InvoiceRequest
import com.giraso.fiscalis.domain.model.LoginRequest
import com.giraso.fiscalis.domain.model.PaymentStatusPayload
import com.giraso.fiscalis.domain.model.RegisterRequest
import com.giraso.fiscalis.utils.Logger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AppClient(private val client: HttpClient, private val baseUrl: String) {
    suspend fun register(request: RegisterRequest): ApiResponse<AuthPayload> =
        client.post("$baseUrl/auth/citizen/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun login(request: LoginRequest): ApiResponse<AuthPayload> {
        val resp = client.post("$baseUrl/auth/citizen/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        val r = resp.bodyAsText()
        Logger.d("Login", r)
        return resp.body()
    }

    suspend fun getProfile(token: String?): ApiResponse<CitizenProfilePayload> =
        client.get("$baseUrl/auth/citizen/me") {
            bearer(token)
        }.body()

    suspend fun documents(token: String?): ApiResponse<ServiceData> =
        client.get("$baseUrl/services") {
            bearer(token)
        }.body()

    suspend fun createApplication(
        token: String?,
        request: CreateApplicationRequest
    ): ApiResponse<CreateApplicationPayload> =
        client.post("$baseUrl/applications") {
            bearer(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun paymentStatus(token: String?, uuid: String): ApiResponse<PaymentStatusPayload> =
        client.get("$baseUrl/applications/$uuid/payment-status") {
            bearer(token)
        }.body()

    suspend fun getReceipt(token: String?, uuid: String): ApiResponse<CreateApplicationPayload> {
        val resp = client.get("$baseUrl/applications/${uuid}/payment-info") {
            bearer(token)
        }
        val r = resp.bodyAsText()
        Logger.d("TT", r)
        return resp.body()
}

    suspend fun userApplications(token: String?): ApiResponse<UserApplicationsPayload> {
        val resp = client.get("$baseUrl/applications") {
            bearer(token)
        }

        val r = resp.bodyAsText()
        Logger.d("APLICAtionS", r)
        return resp.body()
    }

    fun downloadUrl(uuid: String): String = "$baseUrl/applications/$uuid/quittance"

    suspend fun createInvoice(request: InvoiceRequest): InvoiceRecord =
        client.post("$baseUrl/api/invoice") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun getInvoices(): List<InvoiceRecord> =
        client.get("$baseUrl/api/invoices").body()

    private fun io.ktor.client.request.HttpRequestBuilder.bearer(token: String?) {
        token?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
    }
}

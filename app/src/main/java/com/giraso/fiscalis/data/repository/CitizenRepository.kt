package com.giraso.fiscalis.data.repository

import com.giraso.fiscalis.data.local.TokenStore
import com.giraso.fiscalis.data.remote.AppClient
import com.giraso.fiscalis.domain.ApiResponse
import com.giraso.fiscalis.domain.model.AuthPayload
import com.giraso.fiscalis.domain.model.CitizenProfilePayload
import com.giraso.fiscalis.domain.model.CreateApplicationPayload
import com.giraso.fiscalis.domain.model.CitizenApplication
import com.giraso.fiscalis.domain.model.CreateApplicationRequest
import com.giraso.fiscalis.domain.model.GovernmentDocument
import com.giraso.fiscalis.domain.model.LoginRequest
import com.giraso.fiscalis.domain.model.PaymentStatusPayload
import com.giraso.fiscalis.domain.model.RegisterRequest
import com.giraso.fiscalis.utils.Logger
import com.giraso.fiscalis.utils.safeApiCall
import kotlinx.serialization.json.JsonObject

interface CitizenRepository {
    fun hasSession(): Boolean
    fun logout()
    suspend fun register(fullname: String, nationalId: String, phone: String, password: String): Result<ApiResponse<AuthPayload>>
    suspend fun login(phone: String, password: String): Result<ApiResponse<AuthPayload>>
    suspend fun getProfile(): Result<ApiResponse<CitizenProfilePayload>>
    suspend fun documents(): Result<ApiResponse<List<GovernmentDocument>>>
    suspend fun createApplication(serviceCode: String, formData: JsonObject): Result<ApiResponse<CreateApplicationPayload>>
    suspend fun getReceipt(uuid: String): Result<ApiResponse<CreateApplicationPayload>>
    suspend fun paymentStatus(uuid: String): Result<ApiResponse<PaymentStatusPayload>>
    suspend fun userApplications(): Result<ApiResponse<List<CitizenApplication>>>
    fun downloadUrl(uuid: String): String
}

class CitizenRepositoryImpl(
    private val appClient: AppClient,
    private val tokenStore: TokenStore,
) : CitizenRepository {
    override fun hasSession(): Boolean = tokenStore.token().isNullOrBlank().not()

    override fun logout() = tokenStore.clear()

    override suspend fun register(
        fullname: String,
        nationalId: String,
        phone: String,
        password: String,
    ): Result<ApiResponse<AuthPayload>> = safeApiCall {
        appClient.register(RegisterRequest(fullname, nationalId, phone, password)).also(::storeToken)
    }

    override suspend fun login(phone: String, password: String): Result<ApiResponse<AuthPayload>> = safeApiCall {
        appClient.login(LoginRequest(phone, password)).also(::storeToken)
    }

    override suspend fun getProfile(): Result<ApiResponse<CitizenProfilePayload>> = safeApiCall {
        appClient.getProfile(tokenStore.token())
    }

    override suspend fun documents(): Result<ApiResponse<List<GovernmentDocument>>> =
        safeApiCall {
            val response = appClient.documents(tokenStore.token())
            ApiResponse(
                success = response.success,
                message = response.message,
                data = response.data?.services?.map { it.copy(id = null) } ?: emptyList()
            )
        }

    override suspend fun createApplication(
        serviceCode: String,
        formData: JsonObject,
    ): Result<ApiResponse<CreateApplicationPayload>> {
        Logger.d("CitizenRepo", "createApplication: $serviceCode")
        return safeApiCall { appClient.createApplication(tokenStore.token(), CreateApplicationRequest(serviceCode, formData)) }
    }

    override suspend fun getReceipt(uuid: String): Result<ApiResponse<CreateApplicationPayload>> =
        safeApiCall { appClient.getReceipt(tokenStore.token(), uuid) }

    override suspend fun paymentStatus(uuid: String): Result<ApiResponse<PaymentStatusPayload>> =
        safeApiCall { appClient.paymentStatus(tokenStore.token(), uuid) }

    override suspend fun userApplications(): Result<ApiResponse<List<CitizenApplication>>> =
        safeApiCall {
            val response = appClient.userApplications(tokenStore.token())
            ApiResponse(
                success = response.success,
                message = response.message,
                data = response.data?.applications ?: emptyList()
            )
        }

    override fun downloadUrl(uuid: String): String = appClient.downloadUrl(uuid)

    private fun storeToken(response: ApiResponse<AuthPayload>) {
        response.data?.token?.takeIf { it.isNotBlank() }?.let(tokenStore::saveToken)
    }
}

package com.giraso.fiscalis.utils

import io.ktor.client.network.sockets.*
import io.ktor.client.plugins.*
import io.ktor.client.statement.*
import io.ktor.utils.io.errors.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

suspend fun <T> safeApiCall(apiCall: suspend () -> T): Result<T> {
    return try {
        Result.success(apiCall())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        val message = when (e) {
            is ResponseException -> {
                val body = e.response.bodyAsText()
                parseFormattedError(body, e.response.status.value)
            }
            is ConnectTimeoutException, is SocketTimeoutException, is HttpRequestTimeoutException ->
                "Le serveur ne répond pas (Timeout). Réessayez plus tard."
            is IOException -> {
                when {
                    e.message?.contains("SSL", ignoreCase = true) == true -> "Erreur de sécurité (SSL). Vérifiez la date de votre appareil."
                    else -> "Problème de connexion. Vérifiez votre Wi-Fi ou vos données mobiles."
                }
            }
            is SerializationException -> "Erreur de traitement des données serveur."
            else -> e.message ?: "Une erreur inconnue est survenue."
        }
        Result.failure(Exception(message))
    }
}

private suspend fun parseFormattedError(json: String, statusCode: Int): String {
    return try {
        val decoded = Json { ignoreUnknownKeys = true }.decodeFromString<ApiErrorResponse>(json)
        decoded.detail
            ?: decoded.message
            ?: decoded.errors?.values?.flatten()?.firstOrNull()
            ?: "Erreur $statusCode : Une erreur est survenue."
    } catch (e: Exception) {
        when (statusCode) {
            404 -> "Page non trouvée (404). Vérifiez l'URL de l'API."
            500 -> "Erreur interne du serveur (500)."
            else -> "Erreur serveur ($statusCode)."
        }
    }
}

@Serializable
data class ApiErrorResponse(
    val detail: String? = null,
    val message: String? = null,
    val errors: Map<String, List<String>>? = null
)

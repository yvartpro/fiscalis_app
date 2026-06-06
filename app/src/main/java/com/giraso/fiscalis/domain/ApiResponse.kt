package com.giraso.fiscalis.domain

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
  val success: Boolean = false,
  val message: String? = null,
  val data: T? = null
) {
  fun errorMessage(default: String = "Erreur"): String = message ?: default
}

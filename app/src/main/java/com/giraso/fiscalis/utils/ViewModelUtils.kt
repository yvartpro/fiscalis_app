package com.giraso.fiscalis.utils

import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModel
import com.giraso.fiscalis.domain.ApiResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import io.ktor.client.plugins.ResponseException

fun <T> ViewModel.launchWithState(
    stateFlow: MutableStateFlow<UiState<T>>,
    block: suspend () -> Result<ApiResponse<T>>,
    onSuccess: (T?) -> Unit = {},
    onFailure: (String) -> Unit = {}
) {
  stateFlow.value = UiState(isLoading = true)

  viewModelScope.launch {
    block().fold(
      onSuccess = { response ->
        if (response.success) {
          stateFlow.value = UiState(isLoading = false, data = response.data)
          onSuccess(response.data)
        } else {
          val msg = response.errorMessage()
          stateFlow.value = UiState(isLoading = false, error = msg)
          onFailure(msg)
        }
      },
      onFailure = { e ->
        val errorMsg = when (e) {
          is ResponseException -> {
            when (e.response.status.value) {
              in 400..499 -> "Données invalides (${e.response.status.value})"
              in 500..599 -> "Le serveur est indisponible (Erreur 500)"
              else -> "Erreur réseau : ${e.response.status.value}"
            }
          }
          else -> e.message ?: "Erreur de connexion inconnue"
        }

        stateFlow.value = UiState(isLoading = false, error = errorMsg)
        onFailure(errorMsg)
      }
    )
  }
}

fun <T> ViewModel.launchWithUiState(
    stateFlow: MutableStateFlow<UiState<T>>,
    block: suspend () -> Result<T>,
    onSuccess: (T?) -> Unit = {},
    onFailure: (String) -> Unit = {}
) {
    stateFlow.value = UiState(isLoading = true)

    viewModelScope.launch {
        block().fold(
            onSuccess = { response ->
                stateFlow.value = UiState(isLoading = false, data = response)
                onSuccess(response)
//                if (response) {
//                    stateFlow.value = UiState(isLoading = false, data = response)
//                    onSuccess(response)
//                } else {
//                    val errorMessage = response ?: "Erreur"
//                    stateFlow.value = UiState(isLoading = false, error = errorMessage)
//                    onFailure(errorMessage)
//                }
            },
            onFailure = { throwable ->
                val errorMessage = throwable.message ?: "Erreur de connexion inconnue"
                stateFlow.value = UiState(isLoading = false, error = errorMessage)
                onFailure(errorMessage)
            }
        )
    }
}


data class UiState<T>(
  val isLoading: Boolean = false,
  val error: String? = null,
  val data: T? = null,
)

package com.giraso.fiscalis.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.fiscalis.data.repository.CitizenRepository
import com.giraso.fiscalis.data.repository.ExchangeRepository
import com.giraso.fiscalis.domain.ApiResponse
import com.giraso.fiscalis.domain.model.CreateApplicationPayload
import com.giraso.fiscalis.domain.model.CitizenApplication
import com.giraso.fiscalis.domain.model.CitizenUser
import com.giraso.fiscalis.domain.model.GovernmentDocument
import com.giraso.fiscalis.utils.Logger
import com.giraso.fiscalis.utils.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class CitizenViewModel(
    private val repository: CitizenRepository,
    private val exchangeRepository: ExchangeRepository,
) : ViewModel() {
    private val _isAuthenticated = MutableStateFlow(repository.hasSession())
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    private val _rate = MutableStateFlow<Double?>(null)
    val rate: StateFlow<Double?> = _rate

    private val _authState = MutableStateFlow(UiState<Unit>())
    val authState: StateFlow<UiState<Unit>> = _authState

    private val _documentsState = MutableStateFlow(UiState<List<GovernmentDocument>>())
    val documentsState: StateFlow<UiState<List<GovernmentDocument>>> = _documentsState

    private val _applicationState = MutableStateFlow(UiState<CreateApplicationPayload>())
    val applicationState: StateFlow<UiState<CreateApplicationPayload>> = _applicationState

    private val _applicationsState = MutableStateFlow(UiState<List<CitizenApplication>>())
    val applicationsState: StateFlow<UiState<List<CitizenApplication>>> = _applicationsState

    private val _profileState = MutableStateFlow(UiState<CitizenUser>())
    val profileState: StateFlow<UiState<CitizenUser>> = _profileState

    private val _receiptState = MutableStateFlow(UiState<CreateApplicationPayload>())
    val receiptState: StateFlow<UiState<CreateApplicationPayload>> = _receiptState

    private val _paymentStatus = MutableStateFlow<String?>(null)
    val paymentStatus: StateFlow<String?> = _paymentStatus

    private var paymentPoll: Job? = null

    init {
        fetchRate()
        if (repository.hasSession()) {
            loadDocuments()
            loadApplications()
            loadProfile()
        }
    }

    fun loadProfile() {
        launchApi(_profileState) {
            repository.getProfile().map { resp ->
                ApiResponse(
                    success = resp.success,
                    message = resp.message,
                    data = resp.data?.citizen
                )
            }
        }
    }

    fun fetchRate() {
        viewModelScope.launch {
            try {
                _rate.value = exchangeRepository.getBifRate()
            } catch (e: Exception) {
                Logger.e("RATE", "Failed to fetch rate", e)
            }
        }
    }

    fun register(fullname: String, nationalId: String, phone: String, password: String) {
        runAuth { repository.register(fullname.trim(), nationalId.trim(), phone.trim(), password) }
    }

    fun login(phone: String, password: String) {
        runAuth { repository.login(phone.trim(), password) }
    }

    fun logout() {
        repository.logout()
        _isAuthenticated.value = false
        _applicationsState.value = UiState()
        _documentsState.value = UiState()
    }

    fun loadDocuments() {
        launchApi(_documentsState) { repository.documents() }
    }

    fun resetApplicationState() {
        _applicationState.value = UiState()
        _receiptState.value = UiState()
        _paymentStatus.value = null
        paymentPoll?.cancel()
    }

    fun loadReceipt(uuid: String) {
        launchApi(_receiptState, onSuccess = { payload ->
            payload?.let {
                _paymentStatus.value = it.application.status
                if (it.application.status == "pending_payment") startPaymentPolling(it.application.uuid)
            }
        }) { repository.getReceipt(uuid) }
    }

    fun submitApplication(document: GovernmentDocument, values: Map<String, String>) {
        resetApplicationState()
        val formData = buildJsonObject {
            document.formFields.forEach { field ->
                val key = field.key
                put(key, JsonPrimitive(values[key].orEmpty().trim()))
            }
        }

        launchApi(_applicationState, onSuccess = { payload ->
            payload?.let {
                _paymentStatus.value = it.application.status
                if (it.application.status == "pending_payment") startPaymentPolling(it.application.uuid)
            }
            loadApplications()
        }) { repository.createApplication(document.code, formData) }
    }

    fun loadApplications() {
        launchApi(_applicationsState) { repository.userApplications() }
    }

    fun startPaymentPolling(uuid: String) {
        paymentPoll?.cancel()
        paymentPoll = viewModelScope.launch {
            while (true) {
                repository.paymentStatus(uuid).fold(
                    onSuccess = { response ->
                        if (response.success) {
                            val status = response.data?.status?.uppercase()
                            _paymentStatus.value = status
                            if (status == "PAID" || status == "READY") {
                                loadApplications()
                                break
                            }
                        }
                    },
                    onFailure = { _paymentStatus.value = "NETWORK_WAITING" },
                )
                delay(4_000)
            }
        }
    }

    fun downloadUrl(uuid: String): String = repository.downloadUrl(uuid)

    private fun runAuth(block: suspend () -> Result<ApiResponse<*>>) {
        _authState.value = UiState(isLoading = true)
        viewModelScope.launch {
            block().fold(
                onSuccess = { response ->
                    Logger.d("AUTH", response.toString())
                    if (response.success) {
                        _authState.value = UiState(data = Unit)
                        _isAuthenticated.value = true
                        loadDocuments()
                        loadApplications()
                    } else {
                        _authState.value = UiState(error = response.errorMessage("Authentification impossible"))
                    }
                },
                onFailure = { throwable ->
                    throwable.message?.let { Logger.e("AUTH_ERR", it, throwable)}
                    _authState.value = UiState(error = throwable.message ?: "Erreur de connexion")
                },
            )
        }
    }

    private fun <T> launchApi(
        state: MutableStateFlow<UiState<T>>,
        onSuccess: (T?) -> Unit = {},
        block: suspend () -> Result<ApiResponse<T>>,
    ) {
        state.value = UiState(isLoading = true)
        viewModelScope.launch {
            block().fold(
                onSuccess = { response ->
                    if (response.success) {
                        state.value = UiState(data = response.data)
                        onSuccess(response.data)
                    } else {
                        state.value = UiState(error = response.errorMessage())
                    }
                },
                onFailure = { throwable ->
                    state.value = UiState(error = throwable.message ?: "Erreur de connexion")
                },
            )
        }
    }
}

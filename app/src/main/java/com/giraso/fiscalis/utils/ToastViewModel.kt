package com.giraso.fiscalis.utils

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ToastViewModel: ViewModel() {
  private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _toastVisible = MutableStateFlow(false)
  val toastVisible = _toastVisible.asStateFlow()

  private val _toastMessage = MutableStateFlow("")
  val toastMessage = _toastMessage.asStateFlow()

  private val _toastType = MutableStateFlow(ToastType.SUCCESS)
  val toastType = _toastType.asStateFlow()

  private var dismissalJob: Job? = null

  fun showToast(message: String, type: ToastType) {
    if (_toastVisible.value && _toastMessage.value == message && _toastType.value == type) return

    _toastMessage.value = message
    _toastType.value = type
    _toastVisible.value = true
    
    dismissalJob?.cancel()
    dismissalJob = coroutineScope.launch {
      delay(3000)
      _toastVisible.value = false
      _toastMessage.value = ""
    }
  }

  override fun onCleared() {
    super.onCleared()
    dismissalJob?.cancel()
    _toastVisible.value = false
  }
}

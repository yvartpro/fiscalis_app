package com.giraso.fiscalis.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.giraso.fiscalis.data.repository.ExchangeRepository
import com.giraso.fiscalis.utils.ConversionUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ExchangeViewModel(
    private val repository: ExchangeRepository
) : ViewModel() {

    private val _rate = MutableStateFlow<Double?>(null)
    val rate: StateFlow<Double?> = _rate

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Input fields as strings to bind directly to TextFields
    val btcInput = MutableStateFlow("")
    val satsInput = MutableStateFlow("")
    val bifInput = MutableStateFlow("")

    // Prevent feedback loops when updating related fields
    private var updating = false

    init {
        fetchRate()
    }

    fun fetchRate() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _rate.value = repository.getBifRate()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to load rate"
            } finally {
                _loading.value = false
            }
        }
    }

    fun onBtcChanged(text: String) {
        if (updating) return
        updating = true
        btcInput.value = text
        val btc = text.toDoubleOrNull()
        val rateVal = _rate.value
        if (btc != null && rateVal != null) {
            val bif = ConversionUtils.btcToBif(btc, rateVal)
            bifInput.value = ConversionUtils.formatBif(bif)
            val sats = ConversionUtils.bifToSats(bif, rateVal)
            satsInput.value = ConversionUtils.formatSats(sats)
        } else {
            bifInput.value = ""
            satsInput.value = ""
        }
        updating = false
    }

    fun onSatsChanged(text: String) {
        if (updating) return
        updating = true
        satsInput.value = text
        val sats = text.toLongOrNull()
        val rateVal = _rate.value
        if (sats != null && rateVal != null) {
            val bif = ConversionUtils.satsToBif(sats, rateVal)
            bifInput.value = ConversionUtils.formatBif(bif)
            val btc = ConversionUtils.bifToBtc(bif, rateVal)
            btcInput.value = ConversionUtils.formatBtc(btc)
        } else {
            btcInput.value = ""
            bifInput.value = ""
        }
        updating = false
    }

    fun onBifChanged(text: String) {
        if (updating) return
        updating = true
        bifInput.value = text
        val bif = text.toDoubleOrNull()
        val rateVal = _rate.value
        if (bif != null && rateVal != null) {
            val btc = ConversionUtils.bifToBtc(bif, rateVal)
            btcInput.value = ConversionUtils.formatBtc(btc)
            val sats = ConversionUtils.bifToSats(bif, rateVal)
            satsInput.value = ConversionUtils.formatSats(sats)
        } else {
            btcInput.value = ""
            satsInput.value = ""
        }
        updating = false
    }
}

package com.giraso.fiscalis.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CoinbaseResponse(
    val data: CoinbaseData
)

@Serializable
data class CoinbaseData(
    val currency: String,
    val rates: Map<String, String>
)

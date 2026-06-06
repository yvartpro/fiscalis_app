package com.giraso.fiscalis.data.repository

import com.giraso.fiscalis.data.remote.CoinbaseResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.call.body

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit

interface ExchangeRepository {
    suspend fun getBifRate(): Double?
}

class ExchangeRepositoryImpl(
    private val client: HttpClient,
    private val baseUrl: String = "https://api.coinbase.com/v2/exchange-rates?currency=BTC"
) : ExchangeRepository {
    private var cachedRate: Double? = null
    private var cacheTimestamp: Long = 0L
    private val mutex = Mutex()

    override suspend fun getBifRate(): Double? = mutex.withLock {
        val now = System.currentTimeMillis()
        if (cachedRate != null && now - cacheTimestamp < TimeUnit.SECONDS.toMillis(60)) {
            return cachedRate
        }
        return try {
            val response: String = client.get(baseUrl).body<String>()
            val parsed: CoinbaseResponse = Json { ignoreUnknownKeys = true }.decodeFromString(response)
            val rateStr = parsed.data.rates["BIF"] ?: return null
            val rate = rateStr.toDoubleOrNull()
            if (rate != null) {
                cachedRate = rate
                cacheTimestamp = now
            }
            rate
        } catch (e: Exception) {
            // Return stale value if available
            cachedRate
        }
    }
}

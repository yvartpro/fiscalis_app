package com.giraso.fiscalis.utils

import java.math.BigDecimal
import java.math.RoundingMode

object ConversionUtils {
    private const val SATS_IN_BTC = 100_000_000L

    /**
     * Convert BTC to BIF using the provided rate (BIF per BTC).
     */
    fun btcToBif(btc: Double, rate: Double): Double {
        return btc * rate
    }

    /**
     * Convert sats to BIF.
     * sats is a Long representing satoshis.
     */
    fun satsToBif(sats: Long, rate: Double): Double {
        val btc = sats.toDouble() / SATS_IN_BTC
        return btc * rate
    }

    /**
     * Convert BIF to BTC.
     */
    fun bifToBtc(bif: Double, rate: Double): Double {
        if (rate == 0.0) return 0.0
        return bif / rate
    }

    /**
     * Convert BIF to sats.
     */
    fun bifToSats(bif: Double, rate: Double): Long {
        if (rate == 0.0) return 0L
        val btc = bif / rate
        return (btc * SATS_IN_BTC).toLong()
    }

    /** Formatting helpers */
    fun formatBtc(btc: Double): String =
        BigDecimal(btc).setScale(8, RoundingMode.DOWN).stripTrailingZeros().toPlainString()

    fun formatBif(bif: Double): String =
        "${"%,.2f".format(bif)}"

    fun formatSats(sats: Long): String = sats.toString()
}

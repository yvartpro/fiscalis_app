package com.giraso.fiscalis.utils

import java.math.BigDecimal

private val ZERO = BigDecimal.ZERO

fun formatMoneyAmount(raw: String?): String {
  val parsed = raw?.toBigDecimalOrNull() ?: return raw.orEmpty()
  return parsed.toDisplayMoney()
}

fun multiplyMoneyAmount(raw: String?, quantity: Int): String {
  val parsed = raw?.toBigDecimalOrNull() ?: ZERO
  return parsed
    .multiply(quantity.toBigDecimal())
    .toDisplayMoney()
}

fun sumMoneyAmounts(amounts: Iterable<Pair<String?, Int>>): String {
  val total = amounts.fold(ZERO) { acc, (raw, quantity) ->
    acc + ((raw?.toBigDecimalOrNull() ?: ZERO).multiply(quantity.toBigDecimal()))
  }
  return total.toDisplayMoney()
}

private fun BigDecimal.toDisplayMoney(): String {
  val normalized = stripTrailingZeros()
  val plain = normalized.toPlainString()
  val parts = plain.split('.', limit = 2)
  val integerPart = parts[0]
  val sign = if (integerPart.startsWith("-")) "-" else ""
  val digits = integerPart.removePrefix("-")
  val groupedDigits = digits
    .reversed()
    .chunked(3)
    .joinToString(" ")
    .reversed()

  return buildString {
    append(sign)
    append(groupedDigits)
    if (parts.size > 1) {
      append(".")
      append(parts[1])
    }
  }
}

package com.example.mywatchtrace.utils

/** 1 birim dövizin TL karşılığı. [updatedOn] boşsa kurlar kullanıcı tarafından hiç girilmemiştir. */
data class ExchangeRates(
    val usd: Double = 34.0,
    val eur: Double = 37.0,
    val chf: Double = 39.0,
    val updatedOn: String = ""
) {
    private fun toTL(currency: String): Double = when (currency.uppercase()) {
        "USD" -> usd
        "EUR" -> eur
        "CHF" -> chf
        else -> 1.0
    }

    fun convert(amount: Double, from: String, to: String): Double = amount * toTL(from) / toTL(to)
}

private val RATE_PATTERN = Regex("""\d{1,6}([.,]\d{1,6})?""")

/** "42,85" veya "42.85" kabul eder. Fiyatlardan farklı olarak ayırıcı her zaman ondalıktır. Geçersizse null. */
fun parseRate(text: String): Double? =
    text.trim().takeIf(RATE_PATTERN::matches)?.replace(',', '.')?.toDoubleOrNull()?.takeIf { it > 0 }

/** Düzenleme alanı için: 42.85 -> "42,85", 34.0 -> "34" */
fun rateToInput(rate: Double): String =
    rate.toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ',')

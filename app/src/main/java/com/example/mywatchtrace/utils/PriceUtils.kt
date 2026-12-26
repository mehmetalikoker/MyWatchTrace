package com.example.mywatchtrace.utils

import java.util.Locale

private val TURKISH: Locale = Locale.forLanguageTag("tr-TR")

/**
 * Elle yazılmış fiyatı sayıya çevirir: "25.000", "25000", "1.250,50" ve "1,250.50" desteklenir.
 * Tek ayırıcıdan sonra tam üç hane varsa binlik ayırıcı sayılır. Anlaşılamayan metin 0 döner.
 */
fun parsePrice(text: String): Double {
    val s = text.filter { it.isDigit() || it == '.' || it == ',' }.trim('.', ',')
    val lastSeparator = s.indexOfLast { it == '.' || it == ',' }
    if (lastSeparator < 0) return s.toDoubleOrNull() ?: 0.0

    val separator = s[lastSeparator]
    val hasBothKinds = '.' in s && ',' in s
    val decimals = s.length - lastSeparator - 1
    val isDecimal = if (hasBothKinds) {
        s.count { it == separator } == 1
    } else {
        s.count { it == separator } == 1 && (decimals != 3 || s.startsWith("0"))
    }
    fun digits(part: String) = part.filter(Char::isDigit)
    val normalized = if (isDecimal) {
        digits(s.substring(0, lastSeparator)) + "." + s.substring(lastSeparator + 1)
    } else {
        digits(s)
    }
    return normalized.toDoubleOrNull() ?: 0.0
}

/** Örn: 1011500.0 -> "1.011.500,00 TL" */
fun formatPrice(amount: Double, currency: String): String =
    String.format(TURKISH, "%,.2f %s", amount, currency)

package com.example.mywatchtrace.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class PriceUtilsTest {
    @Test
    fun parsesHandWrittenPrices() {
        mapOf(
            "25.000" to 25000.0, "285.000" to 285000.0, "8.500" to 8500.0, "25000" to 25000.0,
            "1.250.000" to 1250000.0, "1.250,50" to 1250.5, "1,250.50" to 1250.5, "1.250.000,75" to 1250000.75,
            "25,000" to 25000.0, "99.90" to 99.9, "99,9" to 99.9, "0.500" to 0.5,
            " 25.000 TL " to 25000.0, "25 000" to 25000.0, "" to 0.0, "bilinmiyor" to 0.0, "." to 0.0
        ).forEach { (text, expected) -> assertEquals(text, expected, parsePrice(text), 0.0001) }
    }

    @Test
    fun formatsInTurkishStyle() {
        assertEquals("1.011.500,00 TL", formatPrice(1011500.0, "TL"))
        assertEquals("0,00 USD", formatPrice(0.0, "USD"))
    }
}

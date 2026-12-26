package com.example.mywatchtrace.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExchangeRatesTest {
    @Test
    fun convertsWithGivenRates() {
        val rates = ExchangeRates(usd = 40.0, eur = 50.0, chf = 80.0)
        assertEquals(25.0, rates.convert(1000.0, "TL", "USD"), 0.0001)
        assertEquals(5000.0, rates.convert(100.0, "EUR", "TL"), 0.0001)
        assertEquals(200.0, rates.convert(100.0, "CHF", "USD"), 0.0001)
        assertEquals(7.0, rates.convert(7.0, "TL", "TL"), 0.0001)
    }

    @Test
    fun parsesRates() {
        assertEquals(42.85, parseRate(" 42,85 ")!!, 0.0001)
        assertEquals(42.125, parseRate("42.125")!!, 0.0001)
        assertEquals(50.0, parseRate("50")!!, 0.0001)
        for (bad in listOf("", "0", "0,00", "-5", "abc", "1.2.3", "1e5", "NaN", "42,")) assertNull(bad, parseRate(bad))
    }

    @Test
    fun inputRoundTrips() {
        assertEquals("34", rateToInput(34.0))
        assertEquals("100", rateToInput(100.0))
        assertEquals("42,85", rateToInput(42.85))
    }
}

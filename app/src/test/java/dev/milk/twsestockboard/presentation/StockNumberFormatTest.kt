package dev.milk.twsestockboard.presentation

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class StockNumberFormatTest {
    @Test
    fun `formats a count with thousands separators`() {
        assertEquals("7,549,218", StockNumberFormatter.formatCount(BigDecimal("7549218")))
    }
}
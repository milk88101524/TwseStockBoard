package dev.milk.twsestockboard.presentation

import dev.milk.twsestockboard.presentation.StockNumberFormatter.formatChange
import dev.milk.twsestockboard.presentation.StockNumberFormatter.formatCount
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class StockNumberFormatTest {
    @Test
    fun `formats a count with thousands separators`() {
        assertEquals("7,549,218", formatCount(BigDecimal("7549218")))
    }

    @Test
    fun `missing count shows a dash`() {
        assertEquals("-", formatCount(null))
    }

    @Test
    fun `formats change with two decimals`() {
        assertEquals("-0.85", formatChange(BigDecimal("-0.8500")))
    }

    @Test
    fun `positive change has a plus sign`() {
        assertEquals("+5.00", formatChange(BigDecimal("5.0000")))
    }

    @Test
    fun `zero change has no sign`() {
        assertEquals("0.00", formatChange(BigDecimal("0.0000")))
    }

    @Test
    fun `missing change shows a dash`() {
        assertEquals("-", formatChange(null))
    }
}
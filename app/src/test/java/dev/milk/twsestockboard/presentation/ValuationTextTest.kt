package dev.milk.twsestockboard.presentation

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ValuationTextTest {
    @Test
    fun `formats a value as plain text`() {
        assertEquals("25.30", ValuationFormatter.format(BigDecimal("25.30")))
    }

    @Test
    fun `missing value shows a dash`() {
        assertEquals("-", ValuationFormatter.format(null))
    }
}
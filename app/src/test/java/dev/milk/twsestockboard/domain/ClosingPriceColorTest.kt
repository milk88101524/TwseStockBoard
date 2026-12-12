package dev.milk.twsestockboard.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ClosingPriceColorTest {
    @Test
    fun `closing above monthly average is red`() {
        assertEquals(PriceTrend.UP, PriceTrend.of(BigDecimal("11.40"), BigDecimal("10.28")))
    }

    @Test
    fun `closing below monthly average is green`() {
        assertEquals(PriceTrend.DOWN, PriceTrend.of(BigDecimal("10.28"), BigDecimal("11.40")))
    }

    @Test
    fun `closing equal to monthly average is default`() {
        assertEquals(PriceTrend.FLAT, PriceTrend.of(BigDecimal("10.28"), BigDecimal("10.28")))
    }

    @Test
    fun `closing equal with different scale is default`() {
        assertEquals(PriceTrend.FLAT, PriceTrend.of(BigDecimal("10.28"), BigDecimal("10.2800")))
    }

    @Test
    fun `missing closing price is default`() {
        assertEquals(PriceTrend.FLAT, PriceTrend.of(null, BigDecimal("10.2800")))
    }

    @Test
    fun `missing monthly average is default`() {
        assertEquals(PriceTrend.FLAT, PriceTrend.of(BigDecimal("10.2800"), null))
    }
}
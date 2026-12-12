package dev.milk.twsestockboard.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ChangeColorTest {
    @Test
    fun `positive change is red`() {
        assertEquals(PriceTrend.UP, PriceTrend.ofChange(BigDecimal("4.0000")))
    }

    @Test
    fun `negative change is green`() {
        assertEquals(PriceTrend.DOWN, PriceTrend.ofChange(BigDecimal("-4.0000")))
    }

    @Test
    fun `zero change is default`() {
        assertEquals(PriceTrend.FLAT, PriceTrend.ofChange(BigDecimal("0.0000")))
    }

    @Test
    fun `missing change is default`() {
        assertEquals(PriceTrend.FLAT, PriceTrend.ofChange(null))
    }
}
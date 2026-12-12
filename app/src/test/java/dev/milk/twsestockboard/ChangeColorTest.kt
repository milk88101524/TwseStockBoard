package dev.milk.twsestockboard

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ChangeColorTest {
    @Test
    fun `positive change is red`() {
        assertEquals(PriceTrend.UP, PriceTrend.ofChange(BigDecimal("4.0000")))
    }
}
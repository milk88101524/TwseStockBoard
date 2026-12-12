package dev.milk.twsestockboard.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class PriceParserTest {
    @Test
    fun `parses a decimal string`() {
        assertEquals(BigDecimal("10.28"), PriceParser.parse("10.28"))
    }

    @Test
    fun `parses a negative decimal string`() {
        assertEquals(BigDecimal("-0.9300"), PriceParser.parse("-0.9300"))
    }

    @Test
    fun `empty string returns null`() {
        assertNull(PriceParser.parse(""))
    }

    @Test
    fun `non numeric string returns null`() {
        assertNull(PriceParser.parse("a"))
    }

    @Test
    fun `parses a large integer string without overflow`() {
        assertEquals(BigDecimal("80230835936"), PriceParser.parse("80230835936"))
    }
}
package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.domain.stock
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class StockMergeTest {
    @Test
    fun `same code in all three sources merges into one stock`() {
        val dayAll = listOf(dayDto())
        val avgAll = listOf(avgDto())
        val valuations = listOf(valuationDto())

        // When
        val result = StockMerger.merge(dayAll, avgAll, valuations)

        // Then
        val expected = stock()
        assertEquals(listOf(expected), result)
    }

    @Test
    fun `stock without monthly average is kept`() {
        val result = StockMerger.merge(listOf(dayDto()), emptyList(), listOf(valuationDto()))

        val expected = stock(monthlyAveragePrice = null)
        assertEquals(listOf(expected), result)
    }

    @Test
    fun `stock without valuation is kept`() {
        val result = StockMerger.merge(listOf(dayDto()), listOf(avgDto()), emptyList())

        val expected = stock(peRatio = null, dividendYield = null, pbRatio = null)
        assertEquals(listOf(expected), result)
    }

    @Test
    fun `code only in average source is dropped`() {
        val result = StockMerger.merge(listOf(dayDto()), listOf(avgDto(), avgDto(code = "03063X", name = "某權證")), listOf(valuationDto()))

        val expected = stock()
        assertEquals(listOf(expected), result)
    }

    @Test
    fun `merged size equals daily trading size`() {
        val dayAll = listOf(
            dayDto(code = "2330", name = "台積電"),
            dayDto(code = "2317", name = "鴻海"),
        )
        val avgAll = listOf(
            avgDto(code = "2317", name = "鴻海", monthlyAveragePrice = "200.50"),     // 故意跟 DAY_ALL 順序相反
            avgDto(code = "2330", name = "台積電", monthlyAveragePrice = "1040.50"),
        )

        val result = StockMerger.merge(dayAll, avgAll, emptyList())

        val expected = listOf(
            stock(code = "2330", name = "台積電", monthlyAveragePrice = BigDecimal("1040.50"),
                peRatio = null, dividendYield = null, pbRatio = null),
            stock(code = "2317", name = "鴻海", monthlyAveragePrice = BigDecimal("200.50"),
                peRatio = null, dividendYield = null, pbRatio = null),
        )
        assertEquals(expected, result)
    }
}
package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto
import dev.milk.twsestockboard.domain.Stock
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
        val expected = expectedStock()
        assertEquals(listOf(expected), result)
    }

    @Test
    fun `stock without monthly average is kept`() {
        val result = StockMerger.merge(listOf(dayDto()), emptyList(), listOf(valuationDto()))

        val expected = expectedStock(monthlyAveragePrice = null)
        assertEquals(listOf(expected), result)
    }

    @Test
    fun `stock without valuation is kept`() {
        val result = StockMerger.merge(listOf(dayDto()), listOf(avgDto()), emptyList())

        val expected = expectedStock(peRatio = null, dividendYield = null, pbRatio = null)
        assertEquals(listOf(expected), result)
    }

    @Test
    fun `code only in average source is dropped`() {
        val result = StockMerger.merge(listOf(dayDto()), listOf(avgDto(), avgDto(code = "03063X", name = "某權證")), listOf(valuationDto()))

        val expected = expectedStock()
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
            expectedStock(code = "2330", name = "台積電", monthlyAveragePrice = BigDecimal("1040.50"),
                peRatio = null, dividendYield = null, pbRatio = null),
            expectedStock(code = "2317", name = "鴻海", monthlyAveragePrice = BigDecimal("200.50"),
                peRatio = null, dividendYield = null, pbRatio = null),
        )
        assertEquals(expected, result)
    }

    private fun dayDto(
        date: String = "1151212",
        code: String = "2330",
        name: String = "台積電",
        tradeVolume: String = "75500000",
        tradeValue: String = "80230835936",
        openingPrice: String = "1055.00",
        highestPrice: String = "1065.00",
        lowestPrice: String = "1050.00",
        closingPrice: String = "1060.00",
        change: String = "5.0000",
        transaction: String = "100000",
    ) = StockDayDto(
        date = date,
        code = code,
        name = name,
        tradeVolume = tradeVolume,
        tradeValue = tradeValue,
        openingPrice = openingPrice,
        highestPrice = highestPrice,
        lowestPrice = lowestPrice,
        closingPrice = closingPrice,
        change = change,
        transaction = transaction,
    )

    private fun avgDto(
        date: String = "1151212",
        code: String = "2330",
        name: String = "台積電",
        closingPrice: String = "1060.00",
        monthlyAveragePrice: String = "1040.50",
    ) = StockDayAvgDto(
        date = date,
        code = code,
        name = name,
        closingPrice = closingPrice,
        monthlyAveragePrice = monthlyAveragePrice
    )

    private fun valuationDto(
        date: String = "1151212",
        code: String = "2330",
        name: String = "台積電",
        peRatio: String = "25.30",
        dividendYield: String = "1.70",
        pbRatio: String = "7.20",
    ) = ValuationDto(
        date = date,
        code = code,
        name = name,
        peRatio = peRatio,
        dividendYield = dividendYield,
        pbRatio = pbRatio
    )

    private fun expectedStock(
        date: String = "1151212",
        code: String = "2330",
        name: String = "台積電",
        tradeVolume: BigDecimal = BigDecimal("75500000"),
        tradeValue: BigDecimal = BigDecimal("80230835936"),
        openingPrice: BigDecimal = BigDecimal("1055.00"),
        highestPrice: BigDecimal = BigDecimal("1065.00"),
        lowestPrice: BigDecimal = BigDecimal("1050.00"),
        closingPrice: BigDecimal = BigDecimal("1060.00"),
        change: BigDecimal = BigDecimal("5.0000"),
        transaction: BigDecimal = BigDecimal("100000"),
        monthlyAveragePrice: BigDecimal? = BigDecimal("1040.50"),
        peRatio: BigDecimal? = BigDecimal("25.30"),
        dividendYield: BigDecimal? = BigDecimal("1.70"),
        pbRatio: BigDecimal? = BigDecimal("7.20"),
    ) = Stock(
        date = date,
        code = code,
        name = name,
        tradeVolume = tradeVolume,
        tradeValue = tradeValue,
        openingPrice = openingPrice,
        highestPrice = highestPrice,
        lowestPrice = lowestPrice,
        closingPrice = closingPrice,
        change = change,
        transaction = transaction,
        monthlyAveragePrice = monthlyAveragePrice,
        peRatio = peRatio,
        dividendYield = dividendYield,
        pbRatio = pbRatio
    )
}
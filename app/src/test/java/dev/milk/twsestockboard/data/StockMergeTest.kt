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
        val expected = Stock(
            code = "2330",
            name = "台積電",
            tradeVolume = BigDecimal("75500000"),
            tradeValue = BigDecimal("80230835936"),
            openingPrice = BigDecimal("1055.00"),
            highestPrice = BigDecimal("1065.00"),
            lowestPrice = BigDecimal("1050.00"),
            closingPrice = BigDecimal("1060.00"),
            change = BigDecimal("5.0000"),
            transaction = BigDecimal("100000"),
            monthlyAveragePrice = BigDecimal("1040.50"),
            peRatio = BigDecimal("25.30"),
            dividendYield = BigDecimal("1.70"),
            pbRatio = BigDecimal("7.20"),
            date = "1151212",
        )
        assertEquals(listOf(expected), result)
    }

    @Test
    fun `stock without monthly average is kept`() {
        val result = StockMerger.merge(listOf(dayDto()), emptyList(), listOf(valuationDto()))

        val expected = Stock(
            code = "2330",
            name = "台積電",
            tradeVolume = BigDecimal("75500000"),
            tradeValue = BigDecimal("80230835936"),
            openingPrice = BigDecimal("1055.00"),
            highestPrice = BigDecimal("1065.00"),
            lowestPrice = BigDecimal("1050.00"),
            closingPrice = BigDecimal("1060.00"),
            change = BigDecimal("5.0000"),
            transaction = BigDecimal("100000"),
            monthlyAveragePrice = null,
            peRatio = BigDecimal("25.30"),
            dividendYield = BigDecimal("1.70"),
            pbRatio = BigDecimal("7.20"),
            date = "1151212",
        )
        assertEquals(listOf(expected), result)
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
}
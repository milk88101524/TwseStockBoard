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
        val dayAll = listOf(
            StockDayDto(
                code = "2330",
                name = "台積電",
                tradeVolume = "75500000",
                tradeValue = "80230835936",
                openingPrice = "1055.00",
                highestPrice = "1065.00",
                lowestPrice = "1050.00",
                closingPrice = "1060.00",
                change = "5.0000",
                transaction = "100000",
                date = "1151212"
            )
        )
        val avgAll = listOf(
            StockDayAvgDto(
                code = "2330",
                name = "台積電",
                closingPrice = "1060.00",
                monthlyAveragePrice = "1040.50",
                date = "1151212"
            )
        )
        val valuations = listOf(
            ValuationDto(
                code = "2330",
                name = "台積電",
                peRatio = "25.30",
                dividendYield = "1.70",
                pbRatio = "7.20",
                date = "1151212"
            )
        )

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
}
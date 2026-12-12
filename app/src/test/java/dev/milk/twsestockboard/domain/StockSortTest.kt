package dev.milk.twsestockboard.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class StockSortTest {
    @Test
    fun `sorts by code descending`() {
        val stocks = listOf(stock(code = "0050"), stock(code = "2330"), stock(code = "00400A"))

        val result = StockSorter.sort(stocks, SortOrder.DESCENDING)

        assertEquals(listOf("2330", "0050", "00400A"), result.map { it.code })
    }

    @Test
    fun `sorts by code ascending`() {
        val stocks = listOf(stock(code = "0050"), stock(code = "2330"), stock(code = "00400A"))

        val result = StockSorter.sort(stocks, SortOrder.ASCENDING)

        assertEquals(listOf("00400A", "0050", "2330"), result.map { it.code })
    }

    @Test
    fun `sorting does not mutate the original list`() {
        val stocks = mutableListOf(stock(code = "0050"), stock(code = "2330"), stock(code = "00400A"))

        StockSorter.sort(stocks, SortOrder.DESCENDING)

        assertEquals(listOf("0050", "2330", "00400A"), stocks.map { it.code })
    }
}
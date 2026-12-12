package dev.milk.twsestockboard.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

abstract class StockRemoteDataSourceContract {
    protected abstract fun createDataSource(path: String, status: Int, body: String): StockRemoteDataSource

    @Test
    fun `daily trading response is parsed`() = runTest {
        val dataSource = createDataSource("/exchangeReport/STOCK_DAY_ALL", 200, DAILY_TRADING_JSON)

        assertEquals(listOf(dayDto()), dataSource.getDailyTrading())
    }

    @Test
    fun `monthly average response is parsed`() = runTest {
        val dataSource = createDataSource("/exchangeReport/STOCK_DAY_AVG_ALL", 200, MONTHLY_AVERAGE_JSON)

        assertEquals(listOf(avgDto()), dataSource.getMonthlyAverage())
    }

    @Test
    fun `valuations response is parsed`() = runTest {
        val dataSource = createDataSource("/exchangeReport/BWIBBU_ALL", 200, VALUATIONS_JSON)

        assertEquals(listOf(valuationDto()), dataSource.getValuations())
    }

    @Test
    fun `server error throws io exception`() = runTest {
        val dataSource = createDataSource("/exchangeReport/STOCK_DAY_ALL", 500, "")

        val error = runCatching { dataSource.getDailyTrading() }.exceptionOrNull()

        assertTrue("expected IOException but was $error", error is IOException)
    }

    @Test
    fun `malformed json throws io exception`() = runTest {
        val dataSource = createDataSource("/exchangeReport/STOCK_DAY_ALL", 200, "not json")

        val error = runCatching { dataSource.getDailyTrading() }.exceptionOrNull()

        assertTrue("expected IOException but was $error", error is IOException)
    }
}
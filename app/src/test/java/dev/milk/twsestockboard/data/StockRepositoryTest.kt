package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.domain.stock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class StockRepositoryTest {
    @Test
    fun `all three calls succeed returns merged stocks`() = runTest {
        val remote = FakeStockRemoteDataSource(
            dailyTrading = listOf(dayDto()),
            monthlyAverage = listOf(avgDto()),
            valuations = listOf(valuationDto()),
        )
        val repository = StockRepositoryImpl(remote)

        val result = repository.getStocks()

        assertEquals(Result.success(listOf(stock())), result)
    }

    @Test
    fun `one call fails returns failure`() = runTest {
        val remote = FakeStockRemoteDataSource(
            dailyTrading = listOf(dayDto()),
            monthlyAverage = listOf(avgDto()),
            valuations = listOf(valuationDto()),
            valuationsError = IOException("timeout")
        )
        val repository = StockRepositoryImpl(remote)

        val result = repository.getStocks()

        assertTrue(result.exceptionOrNull() is IOException)
    }
}

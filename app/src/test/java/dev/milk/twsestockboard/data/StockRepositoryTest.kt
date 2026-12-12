package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.domain.Stock
import dev.milk.twsestockboard.domain.stock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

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

    @Test
    fun `cancellation is not turned into failure`() = runTest {
        val remote = FakeStockRemoteDataSource(
            dailyTrading = listOf(dayDto()),
            monthlyAverage = listOf(avgDto()),
            valuations = listOf(valuationDto()),
            valuationsError = CancellationException("cancelled"),
        )
        val repository = StockRepositoryImpl(remote)

        var thrown: Throwable? = null
        try {
            repository.getStocks()
        } catch (e: CancellationException) {
            thrown = e
        }

        assertTrue(thrown is CancellationException)
    }

    @Test
    fun `empty responses return an empty list`() = runTest {
        val remote = FakeStockRemoteDataSource(
            dailyTrading = emptyList(),
            monthlyAverage = emptyList(),
            valuations = emptyList()
        )
        val repository = StockRepositoryImpl(remote)

        val result = repository.getStocks()

        assertEquals(Result.success(emptyList<Stock>()), result)
    }
}

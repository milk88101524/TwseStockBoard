package dev.milk.twsestockboard.presentation

import dev.milk.twsestockboard.domain.SortOrder
import dev.milk.twsestockboard.domain.stock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class StockListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial state is loading`() = runTest {
        val viewModel = StockListViewModel(FakeStockRepository(Result.success(listOf(stock()))))

        assertEquals(StockListUiState.Loading, viewModel.uiState.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `load success emits stocks sorted by code descending`() = runTest {
        val stocks = listOf(stock(code = "1101"), stock(code = "2330"))
        val viewModel = StockListViewModel(FakeStockRepository(Result.success(stocks)))

        runCurrent()

        assertEquals(
            StockListUiState.Success(
                stocks = listOf(stock(code = "2330"), stock(code = "1101")),
                sortOrder = SortOrder.DESCENDING,
            ),
            viewModel.uiState.value,
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `load failure emits error`() = runTest {
        val viewModel = StockListViewModel(FakeStockRepository(Result.failure(IOException("timeout"))))

        runCurrent()

        assertEquals(StockListUiState.Error, viewModel.uiState.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `retry reloads`() = runTest {
        val repository = FakeStockRepository(Result.failure(IOException("timeout")))
        val viewModel = StockListViewModel(repository)
        runCurrent()

        repository.result = Result.success(listOf(stock()))
        viewModel.onEvent(StockListEvent.Retry)

        assertEquals(StockListUiState.Loading, viewModel.uiState.value)

        runCurrent()

        assertEquals(
            StockListUiState.Success(listOf(stock()), SortOrder.DESCENDING),
            viewModel.uiState.value,
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `changing sort reorders without reloading`() = runTest {
        val repository = FakeStockRepository(Result.success(listOf(stock(code = "1101"), stock(code = "2330"))))
        val viewModel = StockListViewModel(repository)
        runCurrent()

        viewModel.onEvent(StockListEvent.SortSelected(SortOrder.ASCENDING))
        runCurrent()

        assertEquals(
            StockListUiState.Success(
                stocks = listOf(stock(code = "1101"), stock(code = "2330")),
                sortOrder = SortOrder.ASCENDING,
            ),
            viewModel.uiState.value,
        )
        assertEquals(1, repository.callCount)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `retry keeps the selected sort order`() = runTest {
        val repository = FakeStockRepository(Result.failure(IOException("timeout")))
        val viewModel = StockListViewModel(repository)
        runCurrent()

        viewModel.onEvent(StockListEvent.SortSelected(SortOrder.ASCENDING))
        repository.result = Result.success(listOf(stock(code = "2330"), stock(code = "1101")))
        viewModel.onEvent(StockListEvent.Retry)
        runCurrent()

        assertEquals(
            StockListUiState.Success(
                stocks = listOf(stock(code = "1101"), stock(code = "2330")),
                sortOrder = SortOrder.ASCENDING,
            ),
            viewModel.uiState.value,
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `clicking a stock selects it for the valuation dialog`() = runTest {
        val viewModel = StockListViewModel(FakeStockRepository(Result.success(listOf(stock()))))
        runCurrent()

        viewModel.onEvent(StockListEvent.StockClicked(stock()))

        assertEquals(
            StockListUiState.Success(
                stocks = listOf(stock()),
                sortOrder = SortOrder.DESCENDING,
                selectedStock = stock(),
            ),
            viewModel.uiState.value,
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `dismissing the valuation clears it`() = runTest {
        val viewModel = StockListViewModel(FakeStockRepository(Result.success(listOf(stock()))))
        runCurrent()
        viewModel.onEvent(StockListEvent.StockClicked(stock()))

        viewModel.onEvent(StockListEvent.ValuationDismissed)

        assertEquals(
            StockListUiState.Success(
                stocks = listOf(stock()),
                sortOrder = SortOrder.DESCENDING,
            ),
            viewModel.uiState.value,
        )
    }
}
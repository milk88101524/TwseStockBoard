package dev.milk.twsestockboard.presentation

import dev.milk.twsestockboard.domain.stock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StockListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial state is loading`() = runTest {
        val viewModel = StockListViewModel(FakeStockRepository(Result.success(listOf(stock()))))

        assertEquals(StockListUiState.Loading, viewModel.uiState.value)
    }
}
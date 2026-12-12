package dev.milk.twsestockboard.presentation

import dev.milk.twsestockboard.domain.SortOrder
import dev.milk.twsestockboard.domain.Stock

sealed interface StockListUiState {
    data object Loading : StockListUiState
    data class Success(
        val stocks: List<Stock>,
        val sortOrder: SortOrder,
        val selectedStock: Stock? = null
    ) : StockListUiState

    data object Error : StockListUiState
}
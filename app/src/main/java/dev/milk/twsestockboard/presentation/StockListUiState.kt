package dev.milk.twsestockboard.presentation

sealed interface StockListUiState {
    data object Loading: StockListUiState
}
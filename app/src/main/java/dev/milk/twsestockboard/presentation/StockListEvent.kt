package dev.milk.twsestockboard.presentation

sealed interface StockListEvent {
    data object Retry: StockListEvent
}
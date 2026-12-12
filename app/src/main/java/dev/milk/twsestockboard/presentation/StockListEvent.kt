package dev.milk.twsestockboard.presentation

import dev.milk.twsestockboard.domain.SortOrder

sealed interface StockListEvent {
    data object Retry: StockListEvent
    data class SortSelected(val sortOrder: SortOrder): StockListEvent
}
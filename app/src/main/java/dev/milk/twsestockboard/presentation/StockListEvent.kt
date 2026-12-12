package dev.milk.twsestockboard.presentation

import dev.milk.twsestockboard.domain.SortOrder
import dev.milk.twsestockboard.domain.Stock

sealed interface StockListEvent {
    data object Retry : StockListEvent
    data class SortSelected(val sortOrder: SortOrder) : StockListEvent
    data class StockClicked(val stock: Stock) : StockListEvent
    data object ValuationDismissed : StockListEvent
}
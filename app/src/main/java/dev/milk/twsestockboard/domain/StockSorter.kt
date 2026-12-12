package dev.milk.twsestockboard.domain

object StockSorter {
    fun sort(stocks: List<Stock>, order: SortOrder): List<Stock> = stocks.sortedByDescending { it.code }
}
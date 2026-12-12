package dev.milk.twsestockboard.domain

object StockSorter {
    fun sort(stocks: List<Stock>, order: SortOrder): List<Stock> {
        return when (order) {
            SortOrder.DESCENDING -> stocks.sortedByDescending { it.code }
            SortOrder.ASCENDING -> stocks.sortedBy { it.code }
        }
    }
}
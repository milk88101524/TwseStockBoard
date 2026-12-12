package dev.milk.twsestockboard.presentation

import dev.milk.twsestockboard.domain.Stock
import dev.milk.twsestockboard.domain.StockRepository

class FakeStockRepository(
    private val result: Result<List<Stock>>
): StockRepository {
    override suspend fun getStocks(): Result<List<Stock>> = result
}
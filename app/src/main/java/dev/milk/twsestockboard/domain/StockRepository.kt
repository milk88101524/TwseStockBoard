package dev.milk.twsestockboard.domain

interface StockRepository {
    suspend fun getStocks(): Result<List<Stock>>
}
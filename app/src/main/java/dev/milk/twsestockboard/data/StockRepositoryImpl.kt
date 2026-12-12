package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.domain.Stock
import dev.milk.twsestockboard.domain.StockRepository

class StockRepositoryImpl(
    private val remote: StockRemoteDataSource,
) : StockRepository {
    override suspend fun getStocks(): Result<List<Stock>> = Result.success(
        StockMerger.merge(
            remote.getDailyTrading(),
            remote.getMonthlyAverage(),
            remote.getValuations()
        )
    )
}
package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.domain.Stock
import dev.milk.twsestockboard.domain.StockRepository
import java.io.IOException

class StockRepositoryImpl(
    private val remote: StockRemoteDataSource,
) : StockRepository {
    override suspend fun getStocks(): Result<List<Stock>> = try {
        Result.success(
            StockMerger.merge(
                remote.getDailyTrading(),
                remote.getMonthlyAverage(),
                remote.getValuations()
            )
        )
    } catch (e: IOException) {
        Result.failure(e)
    }
}
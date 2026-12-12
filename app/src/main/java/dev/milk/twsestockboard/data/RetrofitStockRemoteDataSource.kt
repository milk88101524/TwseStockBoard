package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto

class RetrofitStockRemoteDataSource(
    baseUrl: String,
): StockRemoteDataSource {
    override suspend fun getDailyTrading(): List<StockDayDto> {
        return emptyList()
    }

    override suspend fun getMonthlyAverage(): List<StockDayAvgDto> {
        return emptyList()
    }

    override suspend fun getValuations(): List<ValuationDto> {
        return emptyList()
    }

}
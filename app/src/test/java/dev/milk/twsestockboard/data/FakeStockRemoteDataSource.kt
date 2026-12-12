package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto

class FakeStockRemoteDataSource(
    val dailyTrading: List<StockDayDto>,
    val monthlyAverage: List<StockDayAvgDto>,
    val valuations: List<ValuationDto>
) : StockRemoteDataSource {
    override suspend fun getDailyTrading(): List<StockDayDto> = dailyTrading

    override suspend fun getMonthlyAverage(): List<StockDayAvgDto> = monthlyAverage

    override suspend fun getValuations(): List<ValuationDto> = valuations
}
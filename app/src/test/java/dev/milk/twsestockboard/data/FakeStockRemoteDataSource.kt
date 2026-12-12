package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto
import java.io.IOException

class FakeStockRemoteDataSource(
    val dailyTrading: List<StockDayDto>,
    val monthlyAverage: List<StockDayAvgDto>,
    val valuations: List<ValuationDto>,
    val valuationsError: Throwable? = null
) : StockRemoteDataSource {
    override suspend fun getDailyTrading(): List<StockDayDto> = dailyTrading

    override suspend fun getMonthlyAverage(): List<StockDayAvgDto> = monthlyAverage

    override suspend fun getValuations(): List<ValuationDto> = if (valuationsError != null) throw valuationsError else valuations
}
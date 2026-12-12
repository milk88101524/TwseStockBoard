package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto

interface StockRemoteDataSource {
    suspend fun getDailyTrading(): List<StockDayDto>
    suspend fun getMonthlyAverage(): List<StockDayAvgDto>
    suspend fun getValuations(): List<ValuationDto>
}
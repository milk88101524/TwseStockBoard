package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto
import retrofit2.http.GET

interface TwseService {
    @GET("exchangeReport/STOCK_DAY_ALL")
    suspend fun getDailyTrading(): List<StockDayDto>

    @GET("exchangeReport/STOCK_DAY_AVG_ALL")
    suspend fun getMonthlyAverage(): List<StockDayAvgDto>

    @GET("exchangeReport/BWIBBU_ALL")
    suspend fun getValuations(): List<ValuationDto>
}
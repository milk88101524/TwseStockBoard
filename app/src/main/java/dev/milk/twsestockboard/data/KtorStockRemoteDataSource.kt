package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto
import io.ktor.client.engine.HttpClientEngine

class KtorStockRemoteDataSource(engine: HttpClientEngine): StockRemoteDataSource {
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
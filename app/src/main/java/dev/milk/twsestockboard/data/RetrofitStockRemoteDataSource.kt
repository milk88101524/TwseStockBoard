package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException

class RetrofitStockRemoteDataSource(
    baseUrl: String,
) : StockRemoteDataSource {
    private val service = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(stockJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(TwseService::class.java)

    override suspend fun getDailyTrading(): List<StockDayDto> = call { service.getDailyTrading() }

    override suspend fun getMonthlyAverage(): List<StockDayAvgDto> =
        call { service.getMonthlyAverage() }

    override suspend fun getValuations(): List<ValuationDto> = call { service.getValuations() }

    private suspend fun <T> call(block: suspend () -> T): T = try {
        block()
    } catch (e: HttpException) {
        throw IOException(e)
    } catch (e: SerializationException) {
        throw IOException(e)
    }
}
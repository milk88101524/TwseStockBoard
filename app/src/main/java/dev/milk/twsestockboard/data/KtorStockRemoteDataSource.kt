package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.kotlinx.json.json
import java.io.IOException

class KtorStockRemoteDataSource(engine: HttpClientEngine) : StockRemoteDataSource {
    companion object {
        private const val BASE_URL = "https://openapi.twse.com.tw/v1"
    }

    private val client = HttpClient(engine) {
        install(ContentNegotiation) {
            json(stockJson)
        }

        HttpResponseValidator {
            validateResponse { response ->
                if (!response.status.isSuccess()) throw IOException("HTTP ${response.status}")
            }

            handleResponseExceptionWithRequest { cause, _ ->
                if (cause is ContentConvertException) throw IOException(cause)
            }
        }
    }

    override suspend fun getDailyTrading(): List<StockDayDto> =
        client.get("$BASE_URL/exchangeReport/STOCK_DAY_ALL").body()

    override suspend fun getMonthlyAverage(): List<StockDayAvgDto> =
        client.get("$BASE_URL/exchangeReport/STOCK_DAY_AVG_ALL").body()

    override suspend fun getValuations(): List<ValuationDto> =
        client.get("$BASE_URL/exchangeReport/BWIBBU_ALL").body()
}
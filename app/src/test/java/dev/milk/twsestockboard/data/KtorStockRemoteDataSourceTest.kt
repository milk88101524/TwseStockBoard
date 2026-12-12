package dev.milk.twsestockboard.data

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headers
import io.ktor.http.headersOf

class KtorStockRemoteDataSourceTest : StockRemoteDataSourceContract() {
    override fun createDataSource(
        path: String,
        status: Int,
        body: String
    ): StockRemoteDataSource {
        val engine = MockEngine { request ->
            if (request.url.encodedPath.endsWith(path)) {
                respond(
                    body,
                    HttpStatusCode.fromValue(status),
                    headersOf(HttpHeaders.ContentType, "application/json")
                )
            } else {
                respond("", HttpStatusCode.NotFound)
            }
        }
        return KtorStockRemoteDataSource(engine)
    }
}
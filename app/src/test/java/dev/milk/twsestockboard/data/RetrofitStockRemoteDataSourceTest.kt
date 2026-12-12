package dev.milk.twsestockboard.data

import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After

class RetrofitStockRemoteDataSourceTest: StockRemoteDataSourceContract() {
    private val server = MockWebServer()

    @After
    fun tearDown() {
        server.shutdown()
    }

    override fun createDataSource(
        path: String,
        status: Int,
        body: String
    ): StockRemoteDataSource {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                return if (request.requestUrl?.encodedPath?.endsWith(path) == true) {
                    MockResponse()
                        .setBody(body)
                        .setResponseCode(status)
                        .addHeader("Content-Type", "application/json")
                } else {
                    MockResponse().setResponseCode(404)
                }
            }
        }
        server.start()
        return RetrofitStockRemoteDataSource(server.url("/").toString())
    }
}
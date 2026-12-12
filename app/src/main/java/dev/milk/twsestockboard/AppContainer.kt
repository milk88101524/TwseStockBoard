package dev.milk.twsestockboard

import dev.milk.twsestockboard.data.KtorStockRemoteDataSource
import dev.milk.twsestockboard.data.StockRepositoryImpl
import dev.milk.twsestockboard.domain.StockRepository
import io.ktor.client.engine.cio.CIO

class AppContainer {
    val stockRepository: StockRepository = StockRepositoryImpl(KtorStockRemoteDataSource(CIO.create()))
}
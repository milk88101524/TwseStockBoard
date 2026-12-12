package dev.milk.twsestockboard

import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.milk.twsestockboard.data.KtorStockRemoteDataSource
import dev.milk.twsestockboard.data.StockRepositoryImpl
import dev.milk.twsestockboard.domain.StockRepository
import dev.milk.twsestockboard.presentation.StockListViewModel
import io.ktor.client.engine.cio.CIO

class AppContainer {
    val stockRepository: StockRepository =
        StockRepositoryImpl(KtorStockRemoteDataSource(CIO.create()))

    val stockListViewModelFactory = viewModelFactory {
        initializer {
            StockListViewModel(stockRepository, createSavedStateHandle())
        }
    }
}
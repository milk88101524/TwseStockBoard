package dev.milk.twsestockboard

import android.content.Context
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.milk.twsestockboard.data.KtorStockRemoteDataSource
import dev.milk.twsestockboard.data.StockRepositoryImpl
import dev.milk.twsestockboard.domain.StockRepository
import dev.milk.twsestockboard.presentation.StockListViewModel
import dev.milk.twsestockboard.theme.ThemeStore
import io.ktor.client.engine.cio.CIO

class AppContainer(context: Context) {
    val stockRepository: StockRepository =
        StockRepositoryImpl(KtorStockRemoteDataSource(CIO.create()))

    val stockListViewModelFactory = viewModelFactory {
        initializer {
            StockListViewModel(stockRepository, createSavedStateHandle())
        }
    }

    val themeStore = ThemeStore(context.getSharedPreferences("settings", Context.MODE_PRIVATE))
}
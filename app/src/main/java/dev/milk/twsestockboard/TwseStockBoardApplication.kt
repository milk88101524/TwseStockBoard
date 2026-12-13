package dev.milk.twsestockboard

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class TwseStockBoardApplication : Application() {
    val container by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(container.themeStore.load().nightMode)
    }
}
package dev.milk.twsestockboard.theme

import android.content.SharedPreferences
import androidx.core.content.edit

class ThemeStore(private val prefs: SharedPreferences) {
    fun load(): ThemeMode = ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, null))
    fun save(mode: ThemeMode) = prefs.edit { putString(KEY_THEME_MODE, mode.name) }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
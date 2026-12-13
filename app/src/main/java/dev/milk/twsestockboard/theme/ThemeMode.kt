package dev.milk.twsestockboard.theme

enum class ThemeMode {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromKey(key: String?): ThemeMode = LIGHT
    }
}
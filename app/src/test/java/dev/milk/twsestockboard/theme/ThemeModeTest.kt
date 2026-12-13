package dev.milk.twsestockboard.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test
    fun `missing theme falls back to system`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey(null))
    }

    @Test
    fun `stored theme is restored`() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromKey("DARK"))
    }

    @Test
    fun `unknown theme falls back to system`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("PURPLE"))
    }
}
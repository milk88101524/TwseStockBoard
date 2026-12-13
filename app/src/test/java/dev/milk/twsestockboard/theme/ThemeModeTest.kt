package dev.milk.twsestockboard.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test
    fun `missing theme falls back to system`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey(null))
    }
}
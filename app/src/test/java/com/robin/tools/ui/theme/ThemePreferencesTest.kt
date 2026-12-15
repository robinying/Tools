package com.robin.tools.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePreferencesTest {

    @Test
    fun defaultConfigUsesSystemModeAndDynamicColor() {
        val config = ThemeConfig()
        assertEquals(ThemeMode.SYSTEM, config.mode)
        assertTrue(config.dynamicColor)
    }

    @Test
    fun parseThemeModeHandlesKnownAndUnknownValues() {
        assertEquals(ThemeMode.SYSTEM, ThemePreferences.parseThemeMode("SYSTEM"))
        assertEquals(ThemeMode.LIGHT, ThemePreferences.parseThemeMode("LIGHT"))
        assertEquals(ThemeMode.DARK, ThemePreferences.parseThemeMode("DARK"))
        assertEquals(ThemeMode.SYSTEM, ThemePreferences.parseThemeMode(null))
        assertEquals(ThemeMode.SYSTEM, ThemePreferences.parseThemeMode(""))
        assertEquals(ThemeMode.SYSTEM, ThemePreferences.parseThemeMode("INVALID"))
    }
}

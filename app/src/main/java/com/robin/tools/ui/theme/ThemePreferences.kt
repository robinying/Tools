package com.robin.tools.ui.theme

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** User-selectable appearance mode. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

/** Active theme configuration persisted across launches. */
data class ThemeConfig(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true
)

/** Persists Material 3 theme mode and dynamic color preference. */
class ThemePreferences(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(
        ThemeConfig(
            mode = parseThemeMode(prefs.getString(KEY_THEME_MODE, null)),
            dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)
        )
    )
    val config: StateFlow<ThemeConfig> = _config.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        if (_config.value.mode == mode) return
        _config.value = _config.value.copy(mode = mode)
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun setDynamicColor(enabled: Boolean) {
        if (_config.value.dynamicColor == enabled) return
        _config.value = _config.value.copy(dynamicColor = enabled)
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "theme_preferences"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"

        fun parseThemeMode(raw: String?): ThemeMode =
            ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
    }
}

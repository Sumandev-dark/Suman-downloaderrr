package com.darkk.edge.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeSettings {
    private const val PREFS_NAME = "edge_theme_prefs"
    private const val KEY_THEME_INDEX = "theme_index"
    private const val KEY_DYNAMIC_COLOR = "dynamic_color"
    private const val KEY_DARK_THEME_MODE = "dark_theme_mode"

    var themeIndex by mutableStateOf(0)
    var dynamicColor by mutableStateOf(false)
    var darkThemeMode by mutableStateOf("SYSTEM") // "SYSTEM", "ON", "OFF"

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        themeIndex = prefs.getInt(KEY_THEME_INDEX, 0)
        dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        darkThemeMode = prefs.getString(KEY_DARK_THEME_MODE, "SYSTEM") ?: "SYSTEM"
    }

    fun saveThemeIndex(context: Context, index: Int) {
        themeIndex = index
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_THEME_INDEX, index)
            .apply()
    }

    fun saveDynamicColor(context: Context, enabled: Boolean) {
        dynamicColor = enabled
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DYNAMIC_COLOR, enabled)
            .apply()
    }

    fun saveDarkThemeMode(context: Context, mode: String) {
        darkThemeMode = mode
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DARK_THEME_MODE, mode)
            .apply()
    }
}

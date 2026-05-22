package com.darkk.edge.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun EdgeTheme(
    darkTheme: Boolean = when (ThemeSettings.darkThemeMode) {
        "ON" -> true
        "OFF" -> false
        else -> isSystemInDarkTheme()
    },
    dynamicColor: Boolean = ThemeSettings.dynamicColor,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            val customTheme = ColorSchemes.list.getOrNull(ThemeSettings.themeIndex) ?: ColorSchemes.list[0]
            if (darkTheme) customTheme.toDarkColorScheme() else customTheme.toLightColorScheme()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
package com.darkk.edge.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

data class CustomTheme(
    val name: String,
    val primaryLight: Color,
    val secondaryLight: Color,
    val tertiaryLight: Color,
    val backgroundLight: Color,
    val surfaceLight: Color,
    
    val primaryDark: Color,
    val secondaryDark: Color,
    val tertiaryDark: Color,
    val backgroundDark: Color,
    val surfaceDark: Color
) {
    fun toLightColorScheme(): ColorScheme {
        return lightColorScheme(
            primary = primaryLight,
            secondary = secondaryLight,
            tertiary = tertiaryLight,
            background = backgroundLight,
            surface = surfaceLight,
            surfaceVariant = backgroundLight.copy(alpha = 0.95f),
            onPrimary = Color.White,
            onSecondary = Color.White,
            onTertiary = Color.White,
            onBackground = primaryLight,
            onSurface = primaryLight,
            onSurfaceVariant = primaryLight.copy(alpha = 0.8f)
        )
    }

    fun toDarkColorScheme(): ColorScheme {
        return darkColorScheme(
            primary = primaryDark,
            secondary = secondaryDark,
            tertiary = tertiaryDark,
            background = backgroundDark,
            surface = surfaceDark,
            surfaceVariant = backgroundDark.copy(alpha = 0.95f),
            onPrimary = Color.Black,
            onSecondary = Color.Black,
            onTertiary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White,
            onSurfaceVariant = Color.White.copy(alpha = 0.8f)
        )
    }
}

object ColorSchemes {
    val list = listOf(
        // Theme 0: Default Green
        CustomTheme(
            name = "Default Green",
            primaryLight = Color(0xFF1B5E20),
            secondaryLight = Color(0xFF388E3C),
            tertiaryLight = Color(0xFF4CAF50),
            backgroundLight = Color(0xFFF1F8E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF81C784),
            secondaryDark = Color(0xFFA5D6A7),
            tertiaryDark = Color(0xFFC8E6C9),
            backgroundDark = Color(0xFF0A1F0A),
            surfaceDark = Color(0xFF122E12)
        ),
        // Theme 1: Sakura Pink (Screenshot 1 matching pink palette)
        CustomTheme(
            name = "Sakura Pink",
            primaryLight = Color(0xFFEC407A),
            secondaryLight = Color(0xFFF48FB1),
            tertiaryLight = Color(0xFFF8BBD0),
            backgroundLight = Color(0xFFFFF1F3),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFF48FB1),
            secondaryDark = Color(0xFFF8BBD0),
            tertiaryDark = Color(0xFFFFCDD2),
            backgroundDark = Color(0xFF2A1B1F),
            surfaceDark = Color(0xFF362428)
        ),
        // Theme 2: Khaki Green (Screenshot 2 matching)
        CustomTheme(
            name = "Khaki Green",
            primaryLight = Color(0xFF6B8E23),
            secondaryLight = Color(0xFF9ACD32),
            tertiaryLight = Color(0xFFBDB76B),
            backgroundLight = Color(0xFFF9FBE7),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFC5E1A5),
            secondaryDark = Color(0xFFE6EE9C),
            tertiaryDark = Color(0xFFFFF59D),
            backgroundDark = Color(0xFF1E231A),
            surfaceDark = Color(0xFF282F22)
        ),
        // Theme 3: Ocean Blue (Screenshot 3 matching)
        CustomTheme(
            name = "Ocean Blue",
            primaryLight = Color(0xFF0288D1),
            secondaryLight = Color(0xFF29B6F6),
            tertiaryLight = Color(0xFF4FC3F7),
            backgroundLight = Color(0xFFE1F5FE),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF81D4FA),
            secondaryDark = Color(0xFFB3E5FC),
            tertiaryDark = Color(0xFFE1F5FE),
            backgroundDark = Color(0xFF0D1B2A),
            surfaceDark = Color(0xFF1B263B)
        ),
        // Theme 4: Lavender Fields
        CustomTheme(
            name = "Lavender Fields",
            primaryLight = Color(0xFF673AB7),
            secondaryLight = Color(0xFF9575CD),
            tertiaryLight = Color(0xFFD1C4E9),
            backgroundLight = Color(0xFFF3E5F5),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFB39DDB),
            secondaryDark = Color(0xFFD1C4E9),
            tertiaryDark = Color(0xFFE1BEE7),
            backgroundDark = Color(0xFF1C0D2B),
            surfaceDark = Color(0xFF27153B)
        ),
        // Theme 5: Sunset Orange
        CustomTheme(
            name = "Sunset Orange",
            primaryLight = Color(0xFFE65100),
            secondaryLight = Color(0xFFFF9800),
            tertiaryLight = Color(0xFFFFB74D),
            backgroundLight = Color(0xFFFFF3E0),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFB74D),
            secondaryDark = Color(0xFFFFCC80),
            tertiaryDark = Color(0xFFFFE0B2),
            backgroundDark = Color(0xFF2E1905),
            surfaceDark = Color(0xFF3B230B)
        ),
        // Theme 6: Deep Violet
        CustomTheme(
            name = "Deep Violet",
            primaryLight = Color(0xFF4A148C),
            secondaryLight = Color(0xFF7B1FA2),
            tertiaryLight = Color(0xFF9C27B0),
            backgroundLight = Color(0xFFF3E5F5),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFCE93D8),
            secondaryDark = Color(0xFFE1BEE7),
            tertiaryDark = Color(0xFFF3E5F5),
            backgroundDark = Color(0xFF1E0A2D),
            surfaceDark = Color(0xFF28103A)
        ),
        // Theme 7: Amber Gold
        CustomTheme(
            name = "Amber Gold",
            primaryLight = Color(0xFFFF8F00),
            secondaryLight = Color(0xFFFFB300),
            tertiaryLight = Color(0xFFFFC107),
            backgroundLight = Color(0xFFFFF8E1),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFD54F),
            secondaryDark = Color(0xFFFFE082),
            tertiaryDark = Color(0xFFFFF9C4),
            backgroundDark = Color(0xFF261D02),
            surfaceDark = Color(0xFF332804)
        ),
        // Theme 8: Teal Breeze
        CustomTheme(
            name = "Teal Breeze",
            primaryLight = Color(0xFF00695C),
            secondaryLight = Color(0xFF00897B),
            tertiaryLight = Color(0xFF26A69A),
            backgroundLight = Color(0xFFE0F2F1),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF80CBC4),
            secondaryDark = Color(0xFFB2DFDB),
            tertiaryDark = Color(0xFFE0F2F1),
            backgroundDark = Color(0xFF001B17),
            surfaceDark = Color(0xFF052A25)
        ),
        // Theme 9: Crimson Fire
        CustomTheme(
            name = "Crimson Fire",
            primaryLight = Color(0xFFC62828),
            secondaryLight = Color(0xFFE53935),
            tertiaryLight = Color(0xFFEF5350),
            backgroundLight = Color(0xFFFFEBEE),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFEF9A9A),
            secondaryDark = Color(0xFFFFCDD2),
            tertiaryDark = Color(0xFFFFEBEE),
            backgroundDark = Color(0xFF2B0B0B),
            surfaceDark = Color(0xFF381212)
        ),
        // Theme 10: Forest Shade
        CustomTheme(
            name = "Forest Shade",
            primaryLight = Color(0xFF2E7D32),
            secondaryLight = Color(0xFF4CAF50),
            tertiaryLight = Color(0xFF81C784),
            backgroundLight = Color(0xFFE8F5E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFA5D6A7),
            secondaryDark = Color(0xFFC8E6C9),
            tertiaryDark = Color(0xFFE8F5E9),
            backgroundDark = Color(0xFF0E2211),
            surfaceDark = Color(0xFF16331C)
        ),
        // Theme 11: Chocolate Cream
        CustomTheme(
            name = "Chocolate Cream",
            primaryLight = Color(0xFF4E342E),
            secondaryLight = Color(0xFF6D4C41),
            tertiaryLight = Color(0xFF8D6E63),
            backgroundLight = Color(0xFFEFEBE9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFBCAAA4),
            secondaryDark = Color(0xFFD7CCC8),
            tertiaryDark = Color(0xFFEFEBE9),
            backgroundDark = Color(0xFF211715),
            surfaceDark = Color(0xFF2C201C)
        ),
        // Theme 12: Steel Grey
        CustomTheme(
            name = "Steel Grey",
            primaryLight = Color(0xFF37474F),
            secondaryLight = Color(0xFF455A64),
            tertiaryLight = Color(0xFF546E7A),
            backgroundLight = Color(0xFFECEFF1),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFB0BEC5),
            secondaryDark = Color(0xFFCFD8DC),
            tertiaryDark = Color(0xFFECEFF1),
            backgroundDark = Color(0xFF1E252B),
            surfaceDark = Color(0xFF2A323B)
        ),
        // Theme 13: Midnight Sky
        CustomTheme(
            name = "Midnight Sky",
            primaryLight = Color(0xFF1A237E),
            secondaryLight = Color(0xFF283593),
            tertiaryLight = Color(0xFF3F51B5),
            backgroundLight = Color(0xFFE8EAF6),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF9FA8DA),
            secondaryDark = Color(0xFFC5CAE9),
            tertiaryDark = Color(0xFFE8EAF6),
            backgroundDark = Color(0xFF0C1033),
            surfaceDark = Color(0xFF161A49)
        ),
        // Theme 14: Sky Blue
        CustomTheme(
            name = "Sky Blue",
            primaryLight = Color(0xFF0277BD),
            secondaryLight = Color(0xFF039BE5),
            tertiaryLight = Color(0xFF29B6F6),
            backgroundLight = Color(0xFFE1F5FE),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF81D4FA),
            secondaryDark = Color(0xFFB3E5FC),
            tertiaryDark = Color(0xFFE1F5FE),
            backgroundDark = Color(0xFF0B1F2D),
            surfaceDark = Color(0xFF132F42)
        ),
        // Theme 15: Neon Lime
        CustomTheme(
            name = "Neon Lime",
            primaryLight = Color(0xFF827717),
            secondaryLight = Color(0xFF9E9D24),
            tertiaryLight = Color(0xFFAFB42B),
            backgroundLight = Color(0xFFF9FBE7),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFE6EE9C),
            secondaryDark = Color(0xFFF0F4C3),
            tertiaryDark = Color(0xFFF9FBE7),
            backgroundDark = Color(0xFF232306),
            surfaceDark = Color(0xFF2F2F0A)
        ),
        // Theme 16: Coral Sunset
        CustomTheme(
            name = "Coral Sunset",
            primaryLight = Color(0xFFD84315),
            secondaryLight = Color(0xFFE64A19),
            tertiaryLight = Color(0xFFF4511E),
            backgroundLight = Color(0xFFFBE9E7),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFAB91),
            secondaryDark = Color(0xFFFFCCBC),
            tertiaryDark = Color(0xFFFBE9E7),
            backgroundDark = Color(0xFF2D120B),
            surfaceDark = Color(0xFF3B1B12)
        ),
        // Theme 17: Mint Leaf
        CustomTheme(
            name = "Mint Leaf",
            primaryLight = Color(0xFF004D40),
            secondaryLight = Color(0xFF00796B),
            tertiaryLight = Color(0xFF009688),
            backgroundLight = Color(0xFFE0F2F1),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF4DB6AC),
            secondaryDark = Color(0xFF80CBC4),
            tertiaryDark = Color(0xFFB2DFDB),
            backgroundDark = Color(0xFF021B17),
            surfaceDark = Color(0xFF072D27)
        ),
        // Theme 18: Rose Velvet
        CustomTheme(
            name = "Rose Velvet",
            primaryLight = Color(0xFF880E4F),
            secondaryLight = Color(0xFFAD1457),
            tertiaryLight = Color(0xFFC2185B),
            backgroundLight = Color(0xFFFCE4EC),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFF48FB1),
            secondaryDark = Color(0xFFF8BBD0),
            tertiaryDark = Color(0xFFFCE4EC),
            backgroundDark = Color(0xFF260515),
            surfaceDark = Color(0xFF330C20)
        ),
        // Theme 19: Autumn Leaf
        CustomTheme(
            name = "Autumn Leaf",
            primaryLight = Color(0xFFBF360C),
            secondaryLight = Color(0xFFD84315),
            tertiaryLight = Color(0xFFE64A19),
            backgroundLight = Color(0xFFFBE9E7),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFF8A65),
            secondaryDark = Color(0xFFFFAB91),
            tertiaryDark = Color(0xFFFFCCBC),
            backgroundDark = Color(0xFF2C0F05),
            surfaceDark = Color(0xFF3B180D)
        ),
        // Theme 20: Olive Grove
        CustomTheme(
            name = "Olive Grove",
            primaryLight = Color(0xFF558B2F),
            secondaryLight = Color(0xFF689F38),
            tertiaryLight = Color(0xFF7CB342),
            backgroundLight = Color(0xFFF1F8E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFA5D6A7),
            secondaryDark = Color(0xFFC8E6C9),
            tertiaryDark = Color(0xFFDCEDC8),
            backgroundDark = Color(0xFF1B2312),
            surfaceDark = Color(0xFF26311D)
        ),
        // Theme 21: Deep Indigo
        CustomTheme(
            name = "Deep Indigo",
            primaryLight = Color(0xFF0D47A1),
            secondaryLight = Color(0xFF1565C0),
            tertiaryLight = Color(0xFF1E88E5),
            backgroundLight = Color(0xFFE3F2FD),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF90CAF9),
            secondaryDark = Color(0xFFBBDEFB),
            tertiaryDark = Color(0xFFE3F2FD),
            backgroundDark = Color(0xFF04142D),
            surfaceDark = Color(0xFF0D2549)
        ),
        // Theme 22: Purple Rain
        CustomTheme(
            name = "Purple Rain",
            primaryLight = Color(0xFF311B92),
            secondaryLight = Color(0xFF4527A0),
            tertiaryLight = Color(0xFF5E35B1),
            backgroundLight = Color(0xFFEDE7F6),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFB39DDB),
            secondaryDark = Color(0xFFD1C4E9),
            tertiaryDark = Color(0xFFEDE7F6),
            backgroundDark = Color(0xFF0F0731),
            surfaceDark = Color(0xFF1A104E)
        ),
        // Theme 23: Honey Glow
        CustomTheme(
            name = "Honey Glow",
            primaryLight = Color(0xFFE65100),
            secondaryLight = Color(0xFFF57C00),
            tertiaryLight = Color(0xFFFF9800),
            backgroundLight = Color(0xFFFFF3E0),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFB74D),
            secondaryDark = Color(0xFFFFCC80),
            tertiaryDark = Color(0xFFFFE0B2),
            backgroundDark = Color(0xFF261102),
            surfaceDark = Color(0xFF331B08)
        ),
        // Theme 24: Emerald Sea
        CustomTheme(
            name = "Emerald Sea",
            primaryLight = Color(0xFF004D40),
            secondaryLight = Color(0xFF00695C),
            tertiaryLight = Color(0xFF00796B),
            backgroundLight = Color(0xFFE0F2F1),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF80CBC4),
            secondaryDark = Color(0xFFB2DFDB),
            tertiaryDark = Color(0xFFE0F2F1),
            backgroundDark = Color(0xFF011A16),
            surfaceDark = Color(0xFF052B24)
        ),
        // Theme 25: Cinnamon Warmth
        CustomTheme(
            name = "Cinnamon Warmth",
            primaryLight = Color(0xFF5D4037),
            secondaryLight = Color(0xFF795548),
            tertiaryLight = Color(0xFF8D6E63),
            backgroundLight = Color(0xFFEFEBE9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFD7CCC8),
            secondaryDark = Color(0xFFEFEBE9),
            tertiaryDark = Color(0xFFF5F5F5),
            backgroundDark = Color(0xFF231B19),
            surfaceDark = Color(0xFF302624)
        ),
        // Theme 26: Coral Pink
        CustomTheme(
            name = "Coral Pink",
            primaryLight = Color(0xFFC2185B),
            secondaryLight = Color(0xFFD81B60),
            tertiaryLight = Color(0xFFE91E63),
            backgroundLight = Color(0xFFFCE4EC),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFF48FB1),
            secondaryDark = Color(0xFFF8BBD0),
            tertiaryDark = Color(0xFFFCE4EC),
            backgroundDark = Color(0xFF260A15),
            surfaceDark = Color(0xFF321321)
        ),
        // Theme 27: Sunshine Gold
        CustomTheme(
            name = "Sunshine Gold",
            primaryLight = Color(0xFFF57F17),
            secondaryLight = Color(0xFFFBC02D),
            tertiaryLight = Color(0xFFFDD835),
            backgroundLight = Color(0xFFFFFDE7),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFF59D),
            secondaryDark = Color(0xFFFFF9C4),
            tertiaryDark = Color(0xFFFFFDE7),
            backgroundDark = Color(0xFF232002),
            surfaceDark = Color(0xFF302B03)
        ),
        // Theme 28: Ocean Breeze
        CustomTheme(
            name = "Ocean Breeze",
            primaryLight = Color(0xFF006064),
            secondaryLight = Color(0xFF00838F),
            tertiaryLight = Color(0xFF0097A7),
            backgroundLight = Color(0xFFE0F7FA),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF80DEEA),
            secondaryDark = Color(0xFFB2EBF2),
            tertiaryDark = Color(0xFFE0F7FA),
            backgroundDark = Color(0xFF011F22),
            surfaceDark = Color(0xFF053136)
        ),
        // Theme 29: Lime Zest
        CustomTheme(
            name = "Lime Zest",
            primaryLight = Color(0xFF33691E),
            secondaryLight = Color(0xFF558B2F),
            tertiaryLight = Color(0xFF689F38),
            backgroundLight = Color(0xFFF1F8E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFC5E1A5),
            secondaryDark = Color(0xFFDCEDC8),
            tertiaryDark = Color(0xFFF1F8E9),
            backgroundDark = Color(0xFF14200B),
            surfaceDark = Color(0xFF1D2C12)
        ),
        // Theme 30: Burgundy Red
        CustomTheme(
            name = "Burgundy Red",
            primaryLight = Color(0xFF880E4F),
            secondaryLight = Color(0xFFAD1457),
            tertiaryLight = Color(0xFFC2185B),
            backgroundLight = Color(0xFFFCE4EC),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFF48FB1),
            secondaryDark = Color(0xFFF8BBD0),
            tertiaryDark = Color(0xFFFCE4EC),
            backgroundDark = Color(0xFF280718),
            surfaceDark = Color(0xFF371224)
        ),
        // Theme 31: Sand Dunes
        CustomTheme(
            name = "Sand Dunes",
            primaryLight = Color(0xFFE65100),
            secondaryLight = Color(0xFFF57C00),
            tertiaryLight = Color(0xFFFF9800),
            backgroundLight = Color(0xFFFFF3E0),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFB74D),
            secondaryDark = Color(0xFFFFCC80),
            tertiaryDark = Color(0xFFFFE0B2),
            backgroundDark = Color(0xFF28180E),
            surfaceDark = Color(0xFF332014)
        ),
        // Theme 32: Charcoal Night
        CustomTheme(
            name = "Charcoal Night",
            primaryLight = Color(0xFF212121),
            secondaryLight = Color(0xFF424242),
            tertiaryLight = Color(0xFF616161),
            backgroundLight = Color(0xFFF5F5F5),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFE0E0E0),
            secondaryDark = Color(0xFFEEEEEE),
            tertiaryDark = Color(0xFFF5F5F5),
            backgroundDark = Color(0xFF121212),
            surfaceDark = Color(0xFF1E1E1E)
        ),
        // Theme 33: Turquoise Wave
        CustomTheme(
            name = "Turquoise Wave",
            primaryLight = Color(0xFF00796B),
            secondaryLight = Color(0xFF009688),
            tertiaryLight = Color(0xFF4DB6AC),
            backgroundLight = Color(0xFFE0F2F1),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF80CBC4),
            secondaryDark = Color(0xFFB2DFDB),
            tertiaryDark = Color(0xFFE0F2F1),
            backgroundDark = Color(0xFF051C1A),
            surfaceDark = Color(0xFF0D2E2B)
        ),
        // Theme 34: Royal Velvet
        CustomTheme(
            name = "Royal Velvet",
            primaryLight = Color(0xFF4A148C),
            secondaryLight = Color(0xFF6A1B9A),
            tertiaryLight = Color(0xFF8E24AA),
            backgroundLight = Color(0xFFF3E5F5),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFE1BEE7),
            secondaryDark = Color(0xFFF3E5F5),
            tertiaryDark = Color(0xFFF8BBD0),
            backgroundDark = Color(0xFF180327),
            surfaceDark = Color(0xFF250D35)
        ),
        // Theme 35: Rose Blush
        CustomTheme(
            name = "Rose Blush",
            primaryLight = Color(0xFFAD1457),
            secondaryLight = Color(0xFFD81B60),
            tertiaryLight = Color(0xFFEC407A),
            backgroundLight = Color(0xFFFCE4EC),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFF48FB1),
            secondaryDark = Color(0xFFF8BBD0),
            tertiaryDark = Color(0xFFFFCDD2),
            backgroundDark = Color(0xFF260E1A),
            surfaceDark = Color(0xFF331625)
        ),
        // Theme 36: Copper Glow
        CustomTheme(
            name = "Copper Glow",
            primaryLight = Color(0xFFE64A19),
            secondaryLight = Color(0xFFF4511E),
            tertiaryLight = Color(0xFFFF5722),
            backgroundLight = Color(0xFFFBE9E7),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFAB91),
            secondaryDark = Color(0xFFFFCCBC),
            tertiaryDark = Color(0xFFFFE0B2),
            backgroundDark = Color(0xFF2B1006),
            surfaceDark = Color(0xFF38190F)
        ),
        // Theme 37: Pistachio Green
        CustomTheme(
            name = "Pistachio Green",
            primaryLight = Color(0xFF558B2F),
            secondaryLight = Color(0xFF7CB342),
            tertiaryLight = Color(0xFF9CCC65),
            backgroundLight = Color(0xFFF1F8E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFC5E1A5),
            secondaryDark = Color(0xFFDCEDC8),
            tertiaryDark = Color(0xFFE8F5E9),
            backgroundDark = Color(0xFF1C2216),
            surfaceDark = Color(0xFF272F21)
        ),
        // Theme 38: Marine Depth
        CustomTheme(
            name = "Marine Depth",
            primaryLight = Color(0xFF01579B),
            secondaryLight = Color(0xFF0277BD),
            tertiaryLight = Color(0xFF0288D1),
            backgroundLight = Color(0xFFE1F5FE),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF81D4FA),
            secondaryDark = Color(0xFFB3E5FC),
            tertiaryDark = Color(0xFFE1F5FE),
            backgroundDark = Color(0xFF031625),
            surfaceDark = Color(0xFF0B243B)
        ),
        // Theme 39: Plum Fields
        CustomTheme(
            name = "Plum Fields",
            primaryLight = Color(0xFF4A148C),
            secondaryLight = Color(0xFF7B1FA2),
            tertiaryLight = Color(0xFF8E24AA),
            backgroundLight = Color(0xFFF3E5F5),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFE1BEE7),
            secondaryDark = Color(0xFFF3E5F5),
            tertiaryDark = Color(0xFFE1BEE7),
            backgroundDark = Color(0xFF1A0A26),
            surfaceDark = Color(0xFF241533)
        ),
        // Theme 40: Honey Mustard
        CustomTheme(
            name = "Honey Mustard",
            primaryLight = Color(0xFFF57F17),
            secondaryLight = Color(0xFFFBC02D),
            tertiaryLight = Color(0xFFFFF176),
            backgroundLight = Color(0xFFFFFDE7),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFF59D),
            secondaryDark = Color(0xFFFFF9C4),
            tertiaryDark = Color(0xFFFFFDE7),
            backgroundDark = Color(0xFF252305),
            surfaceDark = Color(0xFF33300C)
        ),
        // Theme 41: Sage Brush
        CustomTheme(
            name = "Sage Brush",
            primaryLight = Color(0xFF2E7D32),
            secondaryLight = Color(0xFF388E3C),
            tertiaryLight = Color(0xFF4CAF50),
            backgroundLight = Color(0xFFE8F5E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFA5D6A7),
            secondaryDark = Color(0xFFC8E6C9),
            tertiaryDark = Color(0xFFE8F5E9),
            backgroundDark = Color(0xFF112316),
            surfaceDark = Color(0xFF1A3323)
        ),
        // Theme 42: Sunset Pink
        CustomTheme(
            name = "Sunset Pink",
            primaryLight = Color(0xFFAD1457),
            secondaryLight = Color(0xFFC2185B),
            tertiaryLight = Color(0xFFD81B60),
            backgroundLight = Color(0xFFFCE4EC),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFF48FB1),
            secondaryDark = Color(0xFFF8BBD0),
            tertiaryDark = Color(0xFFFCE4EC),
            backgroundDark = Color(0xFF270A18),
            surfaceDark = Color(0xFF351224)
        ),
        // Theme 43: Ocean Sparkle
        CustomTheme(
            name = "Ocean Sparkle",
            primaryLight = Color(0xFF00838F),
            secondaryLight = Color(0xFF0097A7),
            tertiaryLight = Color(0xFF00ACC1),
            backgroundLight = Color(0xFFE0F7FA),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF80DEEA),
            secondaryDark = Color(0xFFB2EBF2),
            tertiaryDark = Color(0xFFE0F7FA),
            backgroundDark = Color(0xFF042127),
            surfaceDark = Color(0xFF0F3139)
        ),
        // Theme 44: Desert Sand
        CustomTheme(
            name = "Desert Sand",
            primaryLight = Color(0xFFE65100),
            secondaryLight = Color(0xFFF57C00),
            tertiaryLight = Color(0xFFFFB74D),
            backgroundLight = Color(0xFFFFF3E0),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFB74D),
            secondaryDark = Color(0xFFFFCC80),
            tertiaryDark = Color(0xFFFFE0B2),
            backgroundDark = Color(0xFF271509),
            surfaceDark = Color(0xFF332013)
        ),
        // Theme 45: Lavender Mist
        CustomTheme(
            name = "Lavender Mist",
            primaryLight = Color(0xFF673AB7),
            secondaryLight = Color(0xFF7E57C2),
            tertiaryLight = Color(0xFF9575CD),
            backgroundLight = Color(0xFFF3E5F5),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFB39DDB),
            secondaryDark = Color(0xFFD1C4E9),
            tertiaryDark = Color(0xFFEDE7F6),
            backgroundDark = Color(0xFF1E0E32),
            surfaceDark = Color(0xFF2A1744)
        ),
        // Theme 46: Rose Quartz
        CustomTheme(
            name = "Rose Quartz",
            primaryLight = Color(0xFFC2185B),
            secondaryLight = Color(0xFFD81B60),
            tertiaryLight = Color(0xFFEC407A),
            backgroundLight = Color(0xFFFCE4EC),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFF48FB1),
            secondaryDark = Color(0xFFF8BBD0),
            tertiaryDark = Color(0xFFFFCDD2),
            backgroundDark = Color(0xFF2B0A1A),
            surfaceDark = Color(0xFF3A1227)
        ),
        // Theme 47: Olive Leaf
        CustomTheme(
            name = "Olive Leaf",
            primaryLight = Color(0xFF558B2F),
            secondaryLight = Color(0xFF689F38),
            tertiaryLight = Color(0xFF8BC34A),
            backgroundLight = Color(0xFFF1F8E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFA5D6A7),
            secondaryDark = Color(0xFFC8E6C9),
            tertiaryDark = Color(0xFFDCEDC8),
            backgroundDark = Color(0xFF192212),
            surfaceDark = Color(0xFF24301B)
        ),
        // Theme 48: Deep Ocean
        CustomTheme(
            name = "Deep Ocean",
            primaryLight = Color(0xFF0D47A1),
            secondaryLight = Color(0xFF1565C0),
            tertiaryLight = Color(0xFF1976D2),
            backgroundLight = Color(0xFFE3F2FD),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF90CAF9),
            secondaryDark = Color(0xFFBBDEFB),
            tertiaryDark = Color(0xFFE3F2FD),
            backgroundDark = Color(0xFF03142B),
            surfaceDark = Color(0xFF0C2442)
        ),
        // Theme 49: Sweet Violet
        CustomTheme(
            name = "Sweet Violet",
            primaryLight = Color(0xFF4A148C),
            secondaryLight = Color(0xFF7B1FA2),
            tertiaryLight = Color(0xFF8E24AA),
            backgroundLight = Color(0xFFF3E5F5),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFE1BEE7),
            secondaryDark = Color(0xFFF3E5F5),
            tertiaryDark = Color(0xFFE1BEE7),
            backgroundDark = Color(0xFF1F0B2F),
            surfaceDark = Color(0xFF2A153A)
        ),
        // Theme 50: Golden Amber
        CustomTheme(
            name = "Golden Amber",
            primaryLight = Color(0xFFFF6F00),
            secondaryLight = Color(0xFFFF8F00),
            tertiaryLight = Color(0xFFFFB300),
            backgroundLight = Color(0xFFFFF8E1),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFD54F),
            secondaryDark = Color(0xFFFFE082),
            tertiaryDark = Color(0xFFFFF9C4),
            backgroundDark = Color(0xFF2A1B02),
            surfaceDark = Color(0xFF382904)
        ),
        // Theme 51: Turquoise Mint
        CustomTheme(
            name = "Turquoise Mint",
            primaryLight = Color(0xFF00796B),
            secondaryLight = Color(0xFF00897B),
            tertiaryLight = Color(0xFF009688),
            backgroundLight = Color(0xFFE0F2F1),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF80CBC4),
            secondaryDark = Color(0xFFB2DFDB),
            tertiaryDark = Color(0xFFE0F2F1),
            backgroundDark = Color(0xFF041E1A),
            surfaceDark = Color(0xFF0A2B27)
        ),
        // Theme 52: Copper Rust
        CustomTheme(
            name = "Copper Rust",
            primaryLight = Color(0xFFBF360C),
            secondaryLight = Color(0xFFD84315),
            tertiaryLight = Color(0xFFE64A19),
            backgroundLight = Color(0xFFFBE9E7),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFF8A65),
            secondaryDark = Color(0xFFFFAB91),
            tertiaryDark = Color(0xFFFFCCBC),
            backgroundDark = Color(0xFF290E04),
            surfaceDark = Color(0xFF38170B)
        ),
        // Theme 53: Emerald Light
        CustomTheme(
            name = "Emerald Light",
            primaryLight = Color(0xFF1B5E20),
            secondaryLight = Color(0xFF2E7D32),
            tertiaryLight = Color(0xFF388E3C),
            backgroundLight = Color(0xFFE8F5E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFA5D6A7),
            secondaryDark = Color(0xFFC8E6C9),
            tertiaryDark = Color(0xFFE8F5E9),
            backgroundDark = Color(0xFF0C2010),
            surfaceDark = Color(0xFF14301A)
        ),
        // Theme 54: Royal Purple
        CustomTheme(
            name = "Royal Purple",
            primaryLight = Color(0xFF311B92),
            secondaryLight = Color(0xFF3F51B5),
            tertiaryLight = Color(0xFF4A148C),
            backgroundLight = Color(0xFFEDE7F6),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFB39DDB),
            secondaryDark = Color(0xFFC5CAE9),
            tertiaryDark = Color(0xFFE1BEE7),
            backgroundDark = Color(0xFF110A2B),
            surfaceDark = Color(0xFF1D1442)
        ),
        // Theme 55: Sandalwood
        CustomTheme(
            name = "Sandalwood",
            primaryLight = Color(0xFF5D4037),
            secondaryLight = Color(0xFF6D4C41),
            tertiaryLight = Color(0xFF8D6E63),
            backgroundLight = Color(0xFFEFEBE9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFD7CCC8),
            secondaryDark = Color(0xFFEFEBE9),
            tertiaryDark = Color(0xFFF5F5F5),
            backgroundDark = Color(0xFF211A18),
            surfaceDark = Color(0xFF2D2321)
        ),
        // Theme 56: Cotton Candy
        CustomTheme(
            name = "Cotton Candy",
            primaryLight = Color(0xFFF06292),
            secondaryLight = Color(0xFFF48FB1),
            tertiaryLight = Color(0xFFBBDEFB),
            backgroundLight = Color(0xFFFFF1F5),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFF48FB1),
            secondaryDark = Color(0xFFF8BBD0),
            tertiaryDark = Color(0xFF90CAF9),
            backgroundDark = Color(0xFF2E1A22),
            surfaceDark = Color(0xFF3A232D)
        ),
        // Theme 57: Warm Amber
        CustomTheme(
            name = "Warm Amber",
            primaryLight = Color(0xFFE65100),
            secondaryLight = Color(0xFFFF9800),
            tertiaryLight = Color(0xFFFFB74D),
            backgroundLight = Color(0xFFFFF3E0),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFFFB74D),
            secondaryDark = Color(0xFFFFCC80),
            tertiaryDark = Color(0xFFFFE0B2),
            backgroundDark = Color(0xFF291705),
            surfaceDark = Color(0xFF38230D)
        ),
        // Theme 58: Sage Mint
        CustomTheme(
            name = "Sage Mint",
            primaryLight = Color(0xFF2E7D32),
            secondaryLight = Color(0xFF66BB6A),
            tertiaryLight = Color(0xFF80CBC4),
            backgroundLight = Color(0xFFE8F5E9),
            surfaceLight = Color.White,
            primaryDark = Color(0xFFA5D6A7),
            secondaryDark = Color(0xFFC8E6C9),
            tertiaryDark = Color(0xFFB2DFDB),
            backgroundDark = Color(0xFF0B1F13),
            surfaceDark = Color(0xFF133221)
        ),
        // Theme 59: Sky Blue Ice
        CustomTheme(
            name = "Sky Blue Ice",
            primaryLight = Color(0xFF0277BD),
            secondaryLight = Color(0xFF4FC3F7),
            tertiaryLight = Color(0xFFB3E5FC),
            backgroundLight = Color(0xFFE1F5FE),
            surfaceLight = Color.White,
            primaryDark = Color(0xFF81D4FA),
            secondaryDark = Color(0xFFB3E5FC),
            tertiaryDark = Color(0xFFE1F5FE),
            backgroundDark = Color(0xFF071D2A),
            surfaceDark = Color(0xFF102D3F)
        )
    )
}

package com.animexdevil.kaizen.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * `internal`, not private: `ui/widget/` builds its Glance color providers from these exact two
 * schemes. A widget with its own palette would be a third source of truth for the app's colours.
 */
internal val LightColors = lightColorScheme(
    primary = Color(0xFF66735B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2E8D9),
    onPrimaryContainer = Color(0xFF283222),
    secondary = Color(0xFFC66E45),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF8C7A6B),
    background = Color(0xFFFBF7EE),
    onBackground = Color(0xFF4A3525),
    surface = Color(0xFFFBF7EE),
    onSurface = Color(0xFF4A3525),
    surfaceVariant = Color(0xFFF0E9DC),
    onSurfaceVariant = Color(0xFF6B5A4D),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFB7C5A6),
    onPrimary = Color(0xFF26311F),
    primaryContainer = Color(0xFF3D4A34),
    secondary = Color(0xFFE3A07F),
    onSecondary = Color(0xFF482716),
    tertiary = Color(0xFFD5BDAA),
    background = Color(0xFF1E1A16),
    onBackground = Color(0xFFF2E8D9),
    surface = Color(0xFF1E1A16),
    onSurface = Color(0xFFF2E8D9),
    surfaceVariant = Color(0xFF393129),
    onSurfaceVariant = Color(0xFFD2C2B1),
)

@Composable
fun KaizenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    // Ripple is deliberately NOT disabled here. It was, app-wide, from commit 32b9348, one
    // line inside a bulk "eliminate recomposition waste" pass, with no measurement and no
    // design rationale recorded. The cost only surfaced months later as a usability report:
    // with zero touch feedback, nothing on the dashboard looked tappable, and two whole
    // insight screens went undiscovered because their only entry points were silent tiles.
    // If a specific surface ever measurably janks, scope the override to THAT composable.
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

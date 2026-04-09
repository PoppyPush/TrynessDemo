package com.yourapp.tryness_ver20.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    secondary = LightGrey,
    onSecondary = Black,
    tertiary = MediumGrey,
    background = Black,
    surface = NearBlack,
    onBackground = White,
    onSurface = White,
    surfaceVariant = DarkGrey,
    onSurfaceVariant = LightGrey,
    outline = MediumGrey
)

private val LightColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = White,
    secondary = DarkGrey,
    onSecondary = White,
    tertiary = MediumGrey,
    background = White,
    surface = NearWhite,
    onBackground = Black,
    onSurface = Black,
    surfaceVariant = LightGrey,
    onSurfaceVariant = DarkGrey,
    outline = MediumGrey
)

@Composable
fun Tryness_ver20Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disable dynamic color for strict B&W theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
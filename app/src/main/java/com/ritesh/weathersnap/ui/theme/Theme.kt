package com.ritesh.weathersnap.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WeatherSnapColors = darkColorScheme(
    primary = SunAmber,
    onPrimary = NightInk,
    primaryContainer = SunAmberSoft,
    onPrimaryContainer = NightInk,
    secondary = SkyBlue,
    onSecondary = NightInk,
    tertiary = FieldGreen,
    background = NightInk,
    onBackground = FrostWhite,
    surface = NightInk,
    onSurface = FrostWhite,
    surfaceVariant = StormSurface,
    onSurfaceVariant = MistWhite,
    outline = CloudOutline,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun WeatherSnapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = WeatherSnapColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}

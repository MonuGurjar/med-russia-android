package com.medrussia.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = MedOrange,
    onPrimary = SurfaceWhite,
    primaryContainer = Navy700,
    onPrimaryContainer = SurfaceWhite,
    secondary = MedicalBlue,
    onSecondary = SurfaceWhite,
    secondaryContainer = MedicalBlueLight,
    onSecondaryContainer = Navy800,
    tertiary = MedRed,
    onTertiary = SurfaceWhite,
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceBackground,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = MedOrange,
    onPrimary = SurfaceWhite,
    primaryContainer = Navy700,
    onPrimaryContainer = SurfaceWhite,
    secondary = MedicalBlue,
    onSecondary = SurfaceWhite,
    background = Navy900,
    onBackground = SurfaceWhite,
    surface = Navy800,
    onSurface = SurfaceWhite,
    surfaceVariant = Navy700,
    onSurfaceVariant = TextMuted,
    outline = Navy600
)

@Composable
fun MedRussiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                // Ensure edge-to-edge transparent system bars
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val customTextSelectionColors = TextSelectionColors(
        handleColor = MedOrange,
        backgroundColor = MedOrange.copy(alpha = 0.35f)
    )

    CompositionLocalProvider(LocalTextSelectionColors provides customTextSelectionColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

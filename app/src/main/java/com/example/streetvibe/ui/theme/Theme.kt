package com.example.streetvibe.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val StreetVibeDarkColorScheme = darkColorScheme(
    primary = AcidLime,
    onPrimary = OnAcidLime,
    primaryContainer = GraphiteElevated,
    onPrimaryContainer = AcidLime,
    secondary = PureWhite,
    onSecondary = ObsidianBg,
    secondaryContainer = GraphiteElevated,
    onSecondaryContainer = PureWhite,
    tertiary = EmeraldText,
    onTertiary = EmeraldBg,
    background = ObsidianBg,
    onBackground = PureWhite,
    surface = ObsidianBg,
    onSurface = PureWhite,
    surfaceVariant = GraphiteSurface,
    onSurfaceVariant = MutedGray,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = GraphiteSurface,
    surfaceContainer = GraphiteSurface,
    surfaceContainerHigh = GraphiteElevated,
    surfaceContainerHighest = GraphiteElevated,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorBg,
    onErrorContainer = ErrorRed
)

@Composable
fun StreetvibeTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = ObsidianBg.toArgb()
            window.navigationBarColor = ObsidianBg.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = StreetVibeDarkColorScheme,
        typography = Typography,
        content = content
    )
}
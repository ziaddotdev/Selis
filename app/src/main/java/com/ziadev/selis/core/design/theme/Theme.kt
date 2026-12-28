package com.ziadev.selis.core.design.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.ziadev.selis.core.model.ThemeMode

private val DarkScheme = darkColorScheme(
    primary = SignalYellow,
    onPrimary = AppBlack,
    primaryContainer = SignalYellow,
    onPrimaryContainer = AppBlack,
    secondary = InkDark,
    onSecondary = AppBlack,
    background = AppBlack,
    onBackground = InkDark,
    surface = AppBlack,
    onSurface = InkDark,
    surfaceContainerLowest = AppBlack,
    surfaceContainerLow = SurfaceLowDark,
    surfaceContainer = SurfaceLowDark,
    surfaceContainerHigh = SurfaceLowDark,
    surfaceContainerHighest = SurfaceLowDark,
    onSurfaceVariant = InkMutedDark,
    outline = OutlineDark,
    outlineVariant = OutlineDark,
    error = ErrorDark,
    onError = OnErrorDark,
    scrim = OverlayDark
)

private val LightScheme = lightColorScheme(
    primary = OchreDark,
    onPrimary = PureWhite,
    primaryContainer = OchreDark,
    onPrimaryContainer = PureWhite,
    secondary = InkLight,
    onSecondary = PureWhite,
    background = BackgroundLight,
    onBackground = InkLight,
    surface = PureWhite,
    onSurface = InkLight,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PureWhite,
    surfaceContainer = BackgroundLight,
    surfaceContainerHigh = PureWhite,
    surfaceContainerHighest = PureWhite,
    onSurfaceVariant = InkMutedLight,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
    error = ErrorLight,
    onError = OnErrorLight,
    scrim = OverlayDark
)

/**
 * Dynamic color is intentionally disabled so Selis always preserves its
 * Signal Yellow / App Black (dark) and Ochre / Warm White (light) identity.
 */
@Composable
fun SelisTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    layoutDirection: LayoutDirection = LayoutDirection.Rtl,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val scheme = if (dark) DarkScheme else LightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = scheme,
            typography = SelisTypography,
            shapes = SelisShapes,
            content = content
        )
    }
}

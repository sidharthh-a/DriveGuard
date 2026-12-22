package com.driveguard.app.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.driveguard.app.data.AppearanceMode

private val LightColors = lightColorScheme(
    primary = AccentLight,
    onPrimary = Color.White,
    primaryContainer = AccentSubtleLight,
    onPrimaryContainer = AccentHoverLight,
    secondary = InkLight,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSubtleLight,
    onSecondaryContainer = InkLight,
    tertiary = AttentionLight,
    onTertiary = Color.White,
    tertiaryContainer = AttentionSubtleLight,
    onTertiaryContainer = AttentionLight,
    error = DangerLight,
    onError = Color.White,
    errorContainer = DangerSubtleLight,
    onErrorContainer = OnDangerContainerLight,
    background = CanvasLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = SurfaceSubtleLight,
    onSurfaceVariant = InkMutedLight,
    surfaceContainerLowest = CanvasLight,
    surfaceContainerLow = SurfaceSubtleLight,
    surfaceContainer = SurfaceSubtleLight,
    surfaceContainerHigh = SurfaceRaisedLight,
    surfaceContainerHighest = SurfaceRaisedLight,
    outline = OutlineLight,
    outlineVariant = BorderLight,
    inverseSurface = InkLight,
    inverseOnSurface = SurfaceSubtleLight,
    surfaceTint = AccentLight,
)

private val DarkColors = darkColorScheme(
    primary = AccentDark,
    onPrimary = OnAccentDark,
    primaryContainer = AccentSubtleDark,
    onPrimaryContainer = AccentTextDark,
    secondary = InkDark,
    onSecondary = CanvasDark,
    secondaryContainer = SurfaceSubtleDark,
    onSecondaryContainer = InkDark,
    tertiary = AttentionTextDark,
    onTertiary = OnAttentionDark,
    tertiaryContainer = AttentionSubtleDark,
    onTertiaryContainer = AttentionTextDark,
    error = DangerTextDark,
    onError = OnDangerDark,
    errorContainer = DangerSubtleDark,
    onErrorContainer = DangerTextDark,
    background = CanvasDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceSubtleDark,
    onSurfaceVariant = InkMutedDark,
    surfaceContainerLowest = CanvasDark,
    surfaceContainerLow = SurfaceSubtleDark,
    surfaceContainer = SurfaceSubtleDark,
    surfaceContainerHigh = SurfaceRaisedDark,
    surfaceContainerHighest = SurfaceRaisedDark,
    outline = OutlineDark,
    outlineVariant = BorderDark,
    inverseSurface = InkDark,
    inverseOnSurface = CanvasDark,
    surfaceTint = AccentDark,
)

// Soft, consistent radii — cards and controls share one geometry so the app
// reads as a single system rather than a collection of widgets.
private val DriveGuardShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun DriveGuardTheme(
    // Dark is the default; System and Light remain options in Settings.
    appearanceMode: AppearanceMode = AppearanceMode.DARK,
    content: @Composable () -> Unit,
) {
    val dark = when (appearanceMode) {
        AppearanceMode.SYSTEM -> isSystemInDarkTheme()
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }

    // Keep the system bars legible when the user picks an appearance that
    // differs from the system setting (the manifest theme only sets a light
    // default, which used to leave dark status icons on a dark canvas).
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = DriveGuardTypography,
        shapes = DriveGuardShapes,
        content = content,
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

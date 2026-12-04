package com.driveguard.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// A GitHub-inspired palette: neutral canvas, a single hairline border, one
// blue accent for actions and links, and green/amber/red reserved for state.
// Nothing is tinted for decoration; the canvas is quiet so the status colour
// always means something.

// ---------------------------------------------------------------- light mode
val CanvasLight = Color(0xFFFFFFFF)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceSubtleLight = Color(0xFFF6F8FA)
val BorderLight = Color(0xFFD1D9E0)
val BorderMutedLight = Color(0xFFE4E8EC)
val InkLight = Color(0xFF1F2328)
val InkMutedLight = Color(0xFF59636E)
val SurfaceContainerLowLight = Color(0xFFF6F8FA)
val SurfaceContainerLight = Color(0xFFF6F8FA)
val SurfaceContainerHighLight = Color(0xFFEFF2F5)

val AccentLight = Color(0xFF0969DA)
val AccentHoverLight = Color(0xFF0550AE)
val AccentSubtleLight = Color(0xFFDDF4FF)

val SuccessLight = Color(0xFF1A7F37)
val SuccessSubtleLight = Color(0xFFDAFBE1)
val AttentionLight = Color(0xFF9A6700)
val AttentionSubtleLight = Color(0xFFFFF8C5)
val DangerLight = Color(0xFFD1242F)
val DangerSubtleLight = Color(0xFFFFEBE9)

// ----------------------------------------------------------------- dark mode
val CanvasDark = Color(0xFF0D1117)
val SurfaceDark = Color(0xFF0D1117)
val SurfaceSubtleDark = Color(0xFF151B23)
val BorderDark = Color(0xFF3D444D)
val BorderMutedDark = Color(0xFF2A313A)
val InkDark = Color(0xFFF0F6FC)
val InkMutedDark = Color(0xFF9198A1)
val SurfaceContainerLowDark = Color(0xFF151B23)
val SurfaceContainerDark = Color(0xFF151B23)
val SurfaceContainerHighDark = Color(0xFF1C232C)

val AccentDark = Color(0xFF1F6FEB)
val AccentTextDark = Color(0xFF4493F8)
val AccentSubtleDark = Color(0xFF121D2E)

val SuccessDark = Color(0xFF238636)
val SuccessTextDark = Color(0xFF3FB950)
val SuccessSubtleDark = Color(0xFF12261A)
val AttentionDark = Color(0xFF9E6A03)
val AttentionTextDark = Color(0xFFD29922)
val AttentionSubtleDark = Color(0xFF272115)
val DangerDark = Color(0xFFDA3633)
val DangerTextDark = Color(0xFFF85149)
val DangerSubtleDark = Color(0xFF2D1214)

// Material roles — light
val md_light_primary = AccentLight
val md_light_onPrimary = Color(0xFFFFFFFF)
val md_light_primaryContainer = AccentSubtleLight
val md_light_onPrimaryContainer = AccentHoverLight
val md_light_secondary = InkLight
val md_light_onSecondary = Color(0xFFFFFFFF)
val md_light_secondaryContainer = SurfaceSubtleLight
val md_light_onSecondaryContainer = InkLight
val md_light_tertiary = AttentionLight
val md_light_onTertiary = Color(0xFFFFFFFF)
val md_light_tertiaryContainer = AttentionSubtleLight
val md_light_onTertiaryContainer = AttentionLight
val md_light_error = DangerLight
val md_light_onError = Color(0xFFFFFFFF)
val md_light_errorContainer = DangerSubtleLight
val md_light_onErrorContainer = Color(0xFF82071E)
val md_light_background = CanvasLight
val md_light_onBackground = InkLight
val md_light_surface = SurfaceLight
val md_light_onSurface = InkLight
val md_light_surfaceVariant = SurfaceSubtleLight
val md_light_onSurfaceVariant = InkMutedLight
val md_light_outline = Color(0xFF818B98)
val md_light_outlineVariant = BorderLight
val md_light_inverseSurface = Color(0xFF1F2328)
val md_light_inverseOnSurface = Color(0xFFF6F8FA)

// Material roles — dark
val md_dark_primary = AccentDark
val md_dark_onPrimary = Color(0xFFFFFFFF)
val md_dark_primaryContainer = AccentSubtleDark
val md_dark_onPrimaryContainer = AccentTextDark
val md_dark_secondary = InkDark
val md_dark_onSecondary = Color(0xFF0D1117)
val md_dark_secondaryContainer = SurfaceSubtleDark
val md_dark_onSecondaryContainer = InkDark
val md_dark_tertiary = AttentionTextDark
val md_dark_onTertiary = Color(0xFF241A00)
val md_dark_tertiaryContainer = AttentionSubtleDark
val md_dark_onTertiaryContainer = AttentionTextDark
val md_dark_error = DangerTextDark
val md_dark_onError = Color(0xFF2D0B0D)
val md_dark_errorContainer = DangerSubtleDark
val md_dark_onErrorContainer = DangerTextDark
val md_dark_background = CanvasDark
val md_dark_onBackground = InkDark
val md_dark_surface = SurfaceDark
val md_dark_onSurface = InkDark
val md_dark_surfaceVariant = SurfaceSubtleDark
val md_dark_onSurfaceVariant = InkMutedDark
val md_dark_outline = Color(0xFF6E7681)
val md_dark_outlineVariant = BorderDark
val md_dark_inverseSurface = Color(0xFFF0F6FC)
val md_dark_inverseOnSurface = Color(0xFF0D1117)

// ------------------------------------------------------- semantic state ink
// Material 3 has no "success" role; these read the active scheme instead of
// the system setting so an in-app appearance override stays consistent.

private fun ColorScheme.isDark(): Boolean = surface.luminance() < 0.5f

/** "Everything is fine / monitoring" green. */
val ColorScheme.success: Color
    get() = if (isDark()) SuccessTextDark else SuccessLight

val ColorScheme.successContainer: Color
    get() = if (isDark()) SuccessSubtleDark else SuccessSubtleLight

/** "Caution / eyes closing" amber. */
val ColorScheme.attention: Color
    get() = if (isDark()) AttentionTextDark else AttentionLight

val ColorScheme.attentionContainer: Color
    get() = if (isDark()) AttentionSubtleDark else AttentionSubtleLight

/** "Alert" red. [ColorScheme.error] already carries the danger ink. */
val ColorScheme.dangerContainer: Color
    get() = if (isDark()) DangerSubtleDark else DangerSubtleLight

/** Brand accent that stays readable as text/icon in both modes. */
val ColorScheme.accentText: Color
    get() = if (isDark()) AccentTextDark else AccentHoverLight

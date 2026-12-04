package com.driveguard.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// A GitHub-inspired palette: neutral canvas, a single hairline border, one
// blue accent for actions and links, and green/amber/red reserved for state.
// Nothing is tinted for decoration; the canvas is quiet so the status colour
// always means something. Values are shared with the Play graphics generator.
//
// These are the only colour definitions in the app: Theme.kt maps them onto
// Material roles, and screens read the roles, never a token directly.

// ---------------------------------------------------------------- light mode
val CanvasLight = Color(0xFFFFFFFF)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceSubtleLight = Color(0xFFF6F8FA)
val SurfaceRaisedLight = Color(0xFFEFF2F5)
val BorderLight = Color(0xFFD1D9E0)
val InkLight = Color(0xFF1F2328)
val InkMutedLight = Color(0xFF59636E)
val OutlineLight = Color(0xFF818B98)

val AccentLight = Color(0xFF0969DA)
val AccentHoverLight = Color(0xFF0550AE)
val AccentSubtleLight = Color(0xFFDDF4FF)

val SuccessLight = Color(0xFF1A7F37)
val SuccessSubtleLight = Color(0xFFDAFBE1)
val AttentionLight = Color(0xFF9A6700)
val AttentionSubtleLight = Color(0xFFFFF8C5)
val DangerLight = Color(0xFFD1242F)
val DangerSubtleLight = Color(0xFFFFEBE9)
val OnDangerContainerLight = Color(0xFF82071E)

// ----------------------------------------------------------------- dark mode
val CanvasDark = Color(0xFF0D1117)
val SurfaceDark = Color(0xFF0D1117)
val SurfaceSubtleDark = Color(0xFF151B23)
val SurfaceRaisedDark = Color(0xFF1C232C)
val BorderDark = Color(0xFF3D444D)
val InkDark = Color(0xFFF0F6FC)
val InkMutedDark = Color(0xFF9198A1)

/** Second-level muted ink, only used on the dark camera overlay. */
val InkFaintDark = Color(0xFFB1BAC4)
val OutlineDark = Color(0xFF6E7681)

val AccentDark = Color(0xFF1F6FEB)
val AccentTextDark = Color(0xFF4493F8)
val AccentSubtleDark = Color(0xFF121D2E)

val SuccessTextDark = Color(0xFF3FB950)
val SuccessSubtleDark = Color(0xFF12261A)
val AttentionTextDark = Color(0xFFD29922)
val AttentionSubtleDark = Color(0xFF272115)
val DangerTextDark = Color(0xFFF85149)
val DangerSubtleDark = Color(0xFF2D1214)
val OnAttentionDark = Color(0xFF241A00)
val OnDangerDark = Color(0xFF2D0B0D)

// ------------------------------------------------------- semantic state ink
// Material 3 has no "success" role; these read the active scheme instead of
// the system setting so an in-app appearance override stays consistent.

private fun ColorScheme.isDark(): Boolean = surface.luminance() < 0.5f

/** "Everything is fine / monitoring" green. */
val ColorScheme.success: Color
    get() = if (isDark()) SuccessTextDark else SuccessLight

val ColorScheme.successContainer: Color
    get() = if (isDark()) SuccessSubtleDark else SuccessSubtleLight

/** "Caution / eyes closing" amber, and its container. */
val ColorScheme.attentionContainer: Color
    get() = if (isDark()) AttentionSubtleDark else AttentionSubtleLight

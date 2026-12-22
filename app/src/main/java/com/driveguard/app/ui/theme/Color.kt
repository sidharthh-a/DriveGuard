package com.driveguard.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Dark-first palette: deep slate canvas, one soft-teal accent for actions and
// links, and soft mint / gold / coral reserved for state (calm, caution,
// alert). Nothing is tinted for decoration; the canvas is quiet so the status
// colour always means something. Values are shared with the website and the
// brand asset generator.
//
// These are the only colour definitions in the app: Theme.kt maps them onto
// Material roles, and screens read the roles, never a token directly.

// ----------------------------------------------------------------- dark mode
val CanvasDark = Color(0xFF0F141B)
val SurfaceDark = Color(0xFF171E27)
val SurfaceSubtleDark = Color(0xFF1B232D)
val SurfaceRaisedDark = Color(0xFF1F2833)
val BorderDark = Color(0xFF2C3744)
val InkDark = Color(0xFFE6EDF3)
val InkMutedDark = Color(0xFF9AA8B7)
val OutlineDark = Color(0xFF6F7E8C)

val AccentDark = Color(0xFF7FB7BE)
val AccentTextDark = Color(0xFF7FB7BE)
val AccentSubtleDark = Color(0xFF153038)
val OnAccentDark = Color(0xFF0B1418)

val SuccessTextDark = Color(0xFF8FCB9B)
val SuccessSubtleDark = Color(0xFF15261C)
val AttentionTextDark = Color(0xFFE8C47C)
val AttentionSubtleDark = Color(0xFF2A2316)
val DangerTextDark = Color(0xFFE88388)
val DangerSubtleDark = Color(0xFF2E171A)
val OnAttentionDark = Color(0xFF2A1F08)
val OnDangerDark = Color(0xFF2D0D10)

/** Second-level muted ink, only used on the dark camera overlay. */
val InkFaintDark = Color(0xFFB4C0CC)

// ---------------------------------------------------------------- light mode
// Kept as a user option: white canvas, the same soft-teal family darkened for
// readable text and white button labels, and the same state hues deepened.
val CanvasLight = Color(0xFFF7F9FB)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceSubtleLight = Color(0xFFF1F5F7)
val SurfaceRaisedLight = Color(0xFFE8EEF2)
val BorderLight = Color(0xFFD3DDE4)
val InkLight = Color(0xFF10161D)
val InkMutedLight = Color(0xFF52606D)
val OutlineLight = Color(0xFF7B8896)

val AccentLight = Color(0xFF1F6F78)
val AccentHoverLight = Color(0xFF17555C)
val AccentSubtleLight = Color(0xFFDDEEF0)

val SuccessLight = Color(0xFF1E7A3E)
val SuccessSubtleLight = Color(0xFFDDF3E3)
val AttentionLight = Color(0xFF8A6100)
val AttentionSubtleLight = Color(0xFFFBF0D5)
val DangerLight = Color(0xFFB8323A)
val DangerSubtleLight = Color(0xFFFBE4E5)
val OnDangerContainerLight = Color(0xFF7A1A20)

// ------------------------------------------------------- semantic state ink
// Material 3 has no "success" role; these read the active scheme instead of
// the system setting so an in-app appearance override stays consistent.

private fun ColorScheme.isDark(): Boolean = surface.luminance() < 0.5f

/** "Everything is fine / monitoring" mint. */
val ColorScheme.success: Color
    get() = if (isDark()) SuccessTextDark else SuccessLight

val ColorScheme.successContainer: Color
    get() = if (isDark()) SuccessSubtleDark else SuccessSubtleLight

/** "Caution / eyes closing" gold, and its container. */
val ColorScheme.attentionContainer: Color
    get() = if (isDark()) AttentionSubtleDark else AttentionSubtleLight

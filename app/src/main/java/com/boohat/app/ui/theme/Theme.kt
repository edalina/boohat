package com.boohat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The app's colour roles. Screens use the names below (Ink, Panel, TextHi…), which follow the theme. */
@Immutable
data class BhPalette(
    val isDark: Boolean,
    /** The accent colour (orange by default): buttons, highlights, selected things. */
    val accent: Color,
    /** Softer amber used to tag warm-up sets. */
    val warmUp: Color,
    /** Screen background (and text/icons on top of [accent]). */
    val ink: Color,
    /** Cards. */
    val panel: Color,
    /** Raised cards, chips, input fields. */
    val panel2: Color,
    /** Dividers and outlines. */
    val line: Color,
    /** Main text. */
    val textHi: Color,
    /** Secondary text and icons. */
    val textLo: Color,
    val danger: Color,
    val accentContainer: Color,
    /** The bright (dark-theme) shade of the accent, for things drawn on dark even in the light theme. */
    val accentBright: Color = accent,
)

/** Near-black with one bold orange accent: the original Boohat look. */
val DarkPalette = BhPalette(
    isDark = true,
    accent = Color(0xFFFF7A1A),
    warmUp = Color(0xFFFFC857),
    ink = Color(0xFF0E0E0E),
    panel = Color(0xFF181818),
    panel2 = Color(0xFF242424),
    line = Color(0xFF303030),
    textHi = Color(0xFFF2F2F2),
    textLo = Color(0xFF8C8C8C),
    danger = Color(0xFFFF5C5C),
    accentContainer = Color(0xFF3A1F0A),
)

/** Warm off-white with the same orange, a shade deeper so it stays readable on light backgrounds. */
val LightPalette = BhPalette(
    isDark = false,
    accent = Color(0xFFE8640C),
    warmUp = Color(0xFFB7791F),
    ink = Color(0xFFF6F4F1),
    panel = Color(0xFFFFFFFF),
    panel2 = Color(0xFFECE8E3),
    line = Color(0xFFDAD4CD),
    textHi = Color(0xFF151515),
    textLo = Color(0xFF6B6763),
    danger = Color(0xFFD93636),
    accentContainer = Color(0xFFFFE3CF),
)

/**
 * Accent colours you can pick in Settings. Each has a bright shade for the dark theme and a deeper one
 * for the light theme (so text in it stays readable on white), plus a faint tint for highlighted rows.
 */
enum class AccentColor(
    val label: String,
    val onDark: Color,
    val onLight: Color,
    val tintOnDark: Color,
    val tintOnLight: Color,
) {
    ORANGE("Orange", Color(0xFFFF7A1A), Color(0xFFE8640C), Color(0xFF3A1F0A), Color(0xFFFFE3CF)),
    TOXIC_GREEN("Toxic green", Color(0xFFA3E635), Color(0xFF4D7C0F), Color(0xFF26360B), Color(0xFFE4F5C8)),
    VIOLET("Electric violet", Color(0xFFA78BFA), Color(0xFF7C3AED), Color(0xFF2A2245), Color(0xFFEDE6FF)),
    ICE_CYAN("Ice cyan", Color(0xFF22D3EE), Color(0xFF0E7490), Color(0xFF0B3339), Color(0xFFD2F4FA)),
    /** No colour at all: white highlights on dark themes, black on light ones. */
    MONO("Black & white", Color(0xFFF2F2F2), Color(0xFF151515), Color(0xFF2A2A2A), Color(0xFFE6E6E6)),
}

/** The palette for a theme (already resolved, so not [ThemeMode.SYSTEM]) and accent. */
fun bhPalette(mode: ThemeMode, accent: AccentColor): BhPalette {
    val base = if (mode == ThemeMode.LIGHT) LightPalette else DarkPalette
    return if (base.isDark) base.copy(accent = accent.onDark, accentContainer = accent.tintOnDark, accentBright = accent.onDark)
    else base.copy(accent = accent.onLight, accentContainer = accent.tintOnLight, accentBright = accent.onDark)
}

val LocalBhPalette = staticCompositionLocalOf { DarkPalette }

val Accent: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.accent
val WarmUp: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.warmUp
val Ink: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.ink
val Panel: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.panel
val Panel2: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.panel2
val Line: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.line
val TextHi: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.textHi
val TextLo: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.textLo
val Danger: Color @Composable @ReadOnlyComposable get() = LocalBhPalette.current.danger

/** Which theme the app uses; saved in Settings. Phone follows the phone's dark mode (Dark or Light). */
enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("Phone"),
}

val BhShape = RoundedCornerShape(6.dp)
val CardShape = RoundedCornerShape(8.dp)

private fun colorScheme(p: BhPalette): ColorScheme {
    val base = if (p.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.accent,
        onPrimary = p.ink,
        primaryContainer = p.accentContainer,
        onPrimaryContainer = p.accent,
        secondary = p.accent,
        onSecondary = p.ink,
        secondaryContainer = p.panel2,
        onSecondaryContainer = p.textHi,
        background = p.ink,
        onBackground = p.textHi,
        surface = p.ink,
        onSurface = p.textHi,
        surfaceVariant = p.panel2,
        onSurfaceVariant = p.textLo,
        surfaceContainerLowest = p.ink,
        surfaceContainerLow = p.panel,
        surfaceContainer = p.panel,
        surfaceContainerHigh = p.panel2,
        surfaceContainerHighest = p.panel2,
        outline = p.line,
        outlineVariant = p.line,
        error = p.danger,
        onError = p.ink,
    )
}


private val BhTypography = Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.Bold),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.Bold),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
    )
}

private val BhShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

/** The theme to show right now: Phone becomes Dark or Light from the phone's own setting. */
@Composable
fun ThemeMode.resolved(): ThemeMode =
    if (this == ThemeMode.SYSTEM) (if (isSystemInDarkTheme()) ThemeMode.DARK else ThemeMode.LIGHT) else this

/** Whether this (resolved) theme has a dark background. */
val ThemeMode.isDark: Boolean get() = this == ThemeMode.DARK

@Composable
fun BooHatTheme(mode: ThemeMode = ThemeMode.DARK, accent: AccentColor = AccentColor.ORANGE, content: @Composable () -> Unit) {
    val palette = remember(mode, accent) { bhPalette(mode, accent) }
    val scheme = remember(palette) { colorScheme(palette) }
    CompositionLocalProvider(LocalBhPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = BhTypography,
            shapes = BhShapes,
            content = content,
        )
    }
}

package com.progressknight.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.progressknight.R
import com.progressknight.game.CoinTier

@Immutable
data class Accents(
    val isDark: Boolean,
    val positive: Color,
    val negative: Color,
    val happiness: Color,
    val evil: Color,
    val warp: Color,
    val track: Color,
    val coin: Map<CoinTier, Color>,
)

private val DarkAccents = Accents(
    isDark = true,
    positive = Color(0xFF5BD08A),
    negative = Color(0xFFFF6B6B),
    happiness = Color(0xFF6CB4FF),
    evil = Color(0xFFFF4D5E),
    warp = Color(0xFFD27CF2),
    track = Color(0xFF262932),
    coin = mapOf(
        CoinTier.Platinum to Color(0xFF8FD3E3),
        CoinTier.Gold to Color(0xFFF2C94C),
        CoinTier.Silver to Color(0xFFB9BCC4),
        CoinTier.Copper to Color(0xFFCF8550),
    ),
)

private val LightAccents = Accents(
    isDark = false,
    positive = Color(0xFF1E9E55),
    negative = Color(0xFFD63B3B),
    happiness = Color(0xFF2472C8),
    evil = Color(0xFFC8102E),
    warp = Color(0xFF9B3CC0),
    track = Color(0xFFE9E7E2),
    coin = mapOf(
        CoinTier.Platinum to Color(0xFF2E8597),
        CoinTier.Gold to Color(0xFFB38600),
        CoinTier.Silver to Color(0xFF7A7D86),
        CoinTier.Copper to Color(0xFFA15C2F),
    ),
)

val LocalAccents = staticCompositionLocalOf { DarkAccents }

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFE9B44C),
    onPrimary = Color(0xFF1C1405),
    primaryContainer = Color(0xFF3A2D12),
    onPrimaryContainer = Color(0xFFFFDFA0),
    secondary = Color(0xFF9AA3B5),
    secondaryContainer = Color(0xFF2A2E38),
    onSecondaryContainer = Color(0xFFE6E8EE),
    background = Color(0xFF0E0F13),
    onBackground = Color(0xFFECEDF0),
    surface = Color(0xFF0E0F13),
    onSurface = Color(0xFFECEDF0),
    surfaceVariant = Color(0xFF1D1F26),
    onSurfaceVariant = Color(0xFF969AA6),
    surfaceContainerLowest = Color(0xFF0A0B0E),
    surfaceContainerLow = Color(0xFF14161B),
    surfaceContainer = Color(0xFF181A20),
    surfaceContainerHigh = Color(0xFF1F2128),
    surfaceContainerHighest = Color(0xFF272A32),
    outline = Color(0xFF3A3D47),
    outlineVariant = Color(0xFF2A2D35),
    error = Color(0xFFFF6B6B),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFFA87410),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE7B3),
    onPrimaryContainer = Color(0xFF3A2800),
    secondary = Color(0xFF5B6273),
    secondaryContainer = Color(0xFFEAE5D8),
    onSecondaryContainer = Color(0xFF2A2618),
    background = Color(0xFFF5F4F0),
    onBackground = Color(0xFF1A1B1F),
    surface = Color(0xFFF5F4F0),
    onSurface = Color(0xFF1A1B1F),
    surfaceVariant = Color(0xFFEDEBE6),
    onSurfaceVariant = Color(0xFF6A6D77),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBFAF8),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF0EEE9),
    surfaceContainerHighest = Color(0xFFE8E6E0),
    outline = Color(0xFFCFCCC4),
    outlineVariant = Color(0xFFE4E1DA),
    error = Color(0xFFD63B3B),
)

/** Tabular figures keep ticking numbers from jittering sideways (Plex digits are tabular already). */
val Numeric = TextStyle(fontFeatureSettings = "tnum")

val PlexSans = FontFamily(
    Font(R.font.ibm_plex_sans_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_bold, FontWeight.Bold),
)

val PlexSerif = FontFamily(
    Font(R.font.ibm_plex_serif_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_serif_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.ibm_plex_serif_semibold, FontWeight.SemiBold),
)

val PlexMono = FontFamily(
    Font(R.font.ibm_plex_mono_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
)

/** Serif for headings and story text. */
val DisplayFont = PlexSerif

private fun TextStyle.plex() = copy(fontFamily = PlexSans)

private val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = PlexSerif),
        displayMedium = displayMedium.copy(fontFamily = PlexSerif),
        displaySmall = displaySmall.copy(fontFamily = PlexSerif),
        headlineLarge = headlineLarge.copy(fontFamily = PlexSerif, fontWeight = FontWeight.SemiBold),
        headlineMedium = headlineMedium.copy(fontFamily = PlexSerif, fontWeight = FontWeight.SemiBold),
        headlineSmall = headlineSmall.copy(fontFamily = PlexSerif, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleLarge = titleLarge.plex(),
        titleMedium = titleMedium.plex().copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.plex().copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.plex(),
        bodyMedium = bodyMedium.plex(),
        bodySmall = bodySmall.plex(),
        labelLarge = labelLarge.plex().copy(fontWeight = FontWeight.Medium),
        labelMedium = labelMedium.plex().copy(fontWeight = FontWeight.Medium),
        labelSmall = labelSmall.plex().copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
fun ProgressKnightTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    CompositionLocalProvider(LocalAccents provides if (dark) DarkAccents else LightAccents) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = AppTypography,
            content = content,
        )
    }
}

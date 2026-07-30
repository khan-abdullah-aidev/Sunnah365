package com.sunnah365.learn.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Palette used by custom-drawn screens (cards, rails, gradients) — kept
 * separate from Material3's ColorScheme because most surfaces here are
 * bespoke rather than standard M3 components. */
data class AppColors(
    val bg: Color,
    val card: Color,
    val cardAlt: Color,
    val ink: Color,
    val inkSoft: Color,
    val muted: Color,
    val hairline: Color,
    val accent: Color,
    val accentLabel: Color,
    val glowRing: Color,
    val isDark: Boolean,
)

private val LightAppColors = AppColors(
    bg = Dawn.bg,
    card = Dawn.card,
    cardAlt = Dawn.cardAlt,
    ink = Dawn.ink,
    inkSoft = Dawn.inkSoft,
    muted = Dawn.muted,
    hairline = Dawn.hairline,
    accent = Dawn.accent,
    accentLabel = Dawn.accentLabel,
    glowRing = Dawn.glowRing,
    isDark = false,
)

private val DarkAppColors = AppColors(
    bg = Night.bg,
    card = Night.card,
    cardAlt = Night.card,
    ink = Night.ink,
    inkSoft = Night.inkSoft,
    muted = Night.muted,
    hairline = Night.hairline,
    accent = Night.accent,
    accentLabel = Night.accent,
    glowRing = Night.accent,
    isDark = true,
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

@Composable
fun Sunnah365Theme(
    languageCode: String = "en",
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColors
    val families = familiesFor(languageCode)

    CompositionLocalProvider(
        LocalAppColors provides appColors,
        LocalAppTypeFamilies provides families,
    ) {
        MaterialTheme(
            typography = BaseTypography,
            content = content,
        )
    }
}

package com.sunnah365.learn.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sunnah365.learn.R

/**
 * Two type roles, matched 1:1 across languages so English and Hindi share the
 * same voice rather than one script looking "borrowed" onto the other:
 *  - Headline: Newsreader (Latin) / Noto Serif Devanagari (Hindi)
 *  - Body:     Work Sans (Latin) / Noto Sans Devanagari (Hindi)
 */

val NewsreaderFamily = FontFamily(
    Font(R.font.newsreader_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.newsreader_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.newsreader_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.newsreader_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.newsreader_medium_italic, FontWeight.Medium, FontStyle.Italic),
)

val WorkSansFamily = FontFamily(
    Font(R.font.work_sans_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.work_sans_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.work_sans_semibold, FontWeight.SemiBold, FontStyle.Normal),
)

val NotoSerifDevanagariFamily = FontFamily(
    Font(R.font.noto_serif_deva_medium, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.noto_serif_deva_semibold, FontWeight.SemiBold, FontStyle.Normal),
)

val NotoSansDevanagariFamily = FontFamily(
    Font(R.font.noto_sans_deva_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.noto_sans_deva_medium, FontWeight.Medium, FontStyle.Normal),
)

/** Holds the two font families the active app language should use. */
data class AppTypeFamilies(
    val headline: FontFamily,
    val body: FontFamily,
)

val LocalAppTypeFamilies = staticCompositionLocalOf {
    AppTypeFamilies(NewsreaderFamily, WorkSansFamily)
}

fun familiesFor(languageCode: String): AppTypeFamilies = if (languageCode == "hi") {
    AppTypeFamilies(NotoSerifDevanagariFamily, NotoSansDevanagariFamily)
} else {
    AppTypeFamilies(NewsreaderFamily, WorkSansFamily)
}

/** Semantic text styles used across screens, independent of language — the
 * actual [FontFamily] is resolved at call site from [LocalAppTypeFamilies]. */
object AppTextStyles {
    val displayItalic: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.headline,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Italic,
            fontSize = 29.sp,
            lineHeight = 38.sp,
        )
    val headlineLarge: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.headline,
            fontWeight = FontWeight.Normal,
            fontSize = 25.sp,
            lineHeight = 33.sp,
        )
    val headlineMedium: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.headline,
            fontWeight = FontWeight.Normal,
            fontSize = 21.sp,
            lineHeight = 28.sp,
        )
    val titleSmall: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.headline,
            fontWeight = FontWeight.Normal,
            fontSize = 15.5.sp,
            lineHeight = 21.sp,
        )
    val quote: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.headline,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Italic,
            fontSize = 22.sp,
            lineHeight = 32.sp,
        )
    val quoteSmall: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.headline,
            fontWeight = FontWeight.Normal,
            fontStyle = FontStyle.Italic,
            fontSize = 14.5.sp,
            lineHeight = 23.sp,
        )
    val body: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.body,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 24.5.sp,
        )
    val label: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.body,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
        )
    val caption: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.body,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
    val button: TextStyle
        @Composable get() = TextStyle(
            fontFamily = LocalAppTypeFamilies.current.body,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 19.sp,
        )
}

val BaseTypography = Typography()

package com.prathyasha.prayer.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * One title voice per language:
 * - English: serif display/headline (existing identity), sans body.
 * - Malayalam: bundled Noto Sans Malayalam for everything (serif has no
 *   Malayalam glyphs, so titles previously fell back to an OEM font while
 *   body used another — two voices). SemiBold titles, same family.
 *
 * Malayalam-aware scale: line heights are generous ratios (>=1.45 for body)
 * so conjuncts and vowel signs above/below the baseline never clip.
 * [malayalamFamily] is null until the font pack is uploaded; Malayalam then
 * uses the device font with the same scale.
 */
fun typographyFor(malayalam: Boolean, malayalamFamily: FontFamily?): Typography {
    val ml = malayalam
    val title = if (ml) malayalamFamily ?: FontFamily.Default else FontFamily.Serif
    val body = if (ml) malayalamFamily ?: FontFamily.Default else FontFamily.Default
    return Typography(
        displaySmall = TextStyle(
            fontFamily = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp,
            lineHeight = 42.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 35.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 30.sp
        ),
        titleLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 28.sp
        ),
        titleMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 25.sp
        ),
        titleSmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 28.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 23.sp
        ),
        bodySmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 19.sp
        ),
        labelLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 21.sp // Malayalam appears in EN mode too (book names, brand)
        ),
        labelMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 19.sp // 1.58x: below-baseline vowel signs never clip
        ),
        labelSmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )
    )
}

/** English/default scale (also the pre-upload Malayalam fallback scale). */
val Typography = typographyFor(malayalam = false, malayalamFamily = null)

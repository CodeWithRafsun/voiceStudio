package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val ManropeFontFamily = FontFamily(
    Font(R.font.manrope, FontWeight.Normal),
    Font(R.font.manrope, FontWeight.Medium),
    Font(R.font.manrope, FontWeight.SemiBold),
    Font(R.font.manrope, FontWeight.Bold)
)

val NotoSansBengaliFontFamily = FontFamily(
    Font(R.font.noto_sans_bengali, FontWeight.Normal),
    Font(R.font.noto_sans_bengali, FontWeight.Medium),
    Font(R.font.noto_sans_bengali, FontWeight.SemiBold),
    Font(R.font.noto_sans_bengali, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold)
)

fun buildCodeSunTypography(isBangla: Boolean, scaleFactor: Float): Typography {
    val bodyFont = if (isBangla) NotoSansBengaliFontFamily else ManropeFontFamily
    val lineMultiplier = if (isBangla) 1.18f else 1.0f
    fun s(v: Float) = (v * scaleFactor).sp
    fun lh(v: Float) = (v * scaleFactor * lineMultiplier).sp

    return Typography(
        displayLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = s(34f),
            lineHeight = lh(40f),
            letterSpacing = if (isBangla) 0.sp else (-0.8).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = s(26f),
            lineHeight = lh(32f),
            letterSpacing = if (isBangla) 0.sp else (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(22f),
            lineHeight = lh(28f),
            letterSpacing = if (isBangla) 0.sp else (-0.3).sp
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(18f),
            lineHeight = lh(24f),
            letterSpacing = if (isBangla) 0.sp else (-0.15).sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(15f),
            lineHeight = lh(21f),
            letterSpacing = 0.sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = s(13f),
            lineHeight = lh(18f),
            letterSpacing = 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(15f),
            lineHeight = lh(23f),
            letterSpacing = 0.1.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(13.5f),
            lineHeight = lh(20f),
            letterSpacing = 0.15.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(12f),
            lineHeight = lh(17f),
            letterSpacing = 0.2.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(14f),
            lineHeight = lh(18f),
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = s(11.5f),
            lineHeight = lh(15f),
            letterSpacing = 0.25.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = s(10.5f),
            lineHeight = lh(13f),
            letterSpacing = 0.35.sp
        )
    )
}

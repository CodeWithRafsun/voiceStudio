package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CodeSunExtendedColors(
    val isDark: Boolean,
    val backgroundDeep: Color,
    val backgroundSecondary: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val border: Color,
    val borderAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val warning: Color,
    val info: Color
)

val LocalCodeSunColors = staticCompositionLocalOf {
    CodeSunExtendedColors(
        isDark = true,
        backgroundDeep = CsPrimaryBg,
        backgroundSecondary = CsSecondaryBg,
        surface = CsSurface,
        surfaceElevated = CsSurfaceElevated,
        glassSurface = CsGlassSurfaceDark,
        glassSurfaceStrong = CsGlassSurfaceStrongDark,
        border = CsBorderDark,
        borderAccent = CsBorderGreenDark,
        textPrimary = CsPrimaryTextDark,
        textSecondary = CsSecondaryTextDark,
        textTertiary = CsTertiaryTextDark,
        accent = CsPrimaryGreen,
        accentSecondary = CsSecondaryGreen,
        accentSoft = CsGreenDim,
        onAccent = Color(0xFF04120A),
        warning = CsWarning,
        info = CsInfo
    )
}

private val CodeSunDarkScheme = darkColorScheme(
    primary = CsPrimaryGreen,
    onPrimary = Color(0xFF04120A),
    primaryContainer = Color(0xFF0F2D1C),
    onPrimaryContainer = CsPrimaryGreen,
    secondary = CsSecondaryGreen,
    onSecondary = Color(0xFF04120A),
    secondaryContainer = Color(0xFF14241B),
    onSecondaryContainer = CsPrimaryTextDark,
    tertiary = CsInfo,
    onTertiary = Color(0xFF04131D),
    background = CsPrimaryBg,
    onBackground = CsPrimaryTextDark,
    surface = CsSurface,
    onSurface = CsPrimaryTextDark,
    surfaceVariant = CsSecondaryBg,
    onSurfaceVariant = CsSecondaryTextDark,
    outline = CsBorderDark,
    outlineVariant = Color(0x14FFFFFF),
    error = CsError,
    onError = Color(0xFF1C0508),
    errorContainer = CsErrorContainerDark,
    onErrorContainer = Color(0xFFFFB4BC)
)

private val CodeSunLightScheme = lightColorScheme(
    primary = CsLightPrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F7E5),
    onPrimaryContainer = Color(0xFF063A1E),
    secondary = CsLightSecondaryGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5EFE9),
    onSecondaryContainer = CsPrimaryTextLight,
    tertiary = Color(0xFF0077B6),
    onTertiary = Color.White,
    background = CsLightBg,
    onBackground = CsPrimaryTextLight,
    surface = CsLightSurface,
    onSurface = CsPrimaryTextLight,
    surfaceVariant = CsLightSecondaryBg,
    onSurfaceVariant = CsSecondaryTextLight,
    outline = CsBorderLight,
    outlineVariant = Color(0x12000000),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = CsErrorContainerLight,
    onErrorContainer = Color(0xFF690005)
)

val CodeSunShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

enum class AppThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String): AppThemeMode = entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class AppFontScale(val key: String, val multiplier: Float) {
    SMALL("small", 0.90f),
    DEFAULT("default", 1.00f),
    LARGE("large", 1.12f),
    EXTRA_LARGE("xl", 1.24f);

    companion object {
        fun fromKey(key: String): AppFontScale = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

@Composable
fun CodeSunVoiceStudioTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    isBangla: Boolean = false,
    fontScale: AppFontScale = AppFontScale.DEFAULT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val extendedColors = if (isDark) {
        CodeSunExtendedColors(
            isDark = true,
            backgroundDeep = CsPrimaryBg,
            backgroundSecondary = CsSecondaryBg,
            surface = CsSurface,
            surfaceElevated = CsSurfaceElevated,
            glassSurface = CsGlassSurfaceDark,
            glassSurfaceStrong = CsGlassSurfaceStrongDark,
            border = CsBorderDark,
            borderAccent = CsBorderGreenDark,
            textPrimary = CsPrimaryTextDark,
            textSecondary = CsSecondaryTextDark,
            textTertiary = CsTertiaryTextDark,
            accent = CsPrimaryGreen,
            accentSecondary = CsSecondaryGreen,
            accentSoft = CsGreenDim,
            onAccent = Color(0xFF04120A),
            warning = CsWarning,
            info = CsInfo
        )
    } else {
        CodeSunExtendedColors(
            isDark = false,
            backgroundDeep = CsLightBg,
            backgroundSecondary = CsLightSecondaryBg,
            surface = CsLightSurface,
            surfaceElevated = CsLightSurfaceElevated,
            glassSurface = CsGlassSurfaceLight,
            glassSurfaceStrong = Color(0xECFFFFFF),
            border = CsBorderLight,
            borderAccent = CsBorderGreenLight,
            textPrimary = CsPrimaryTextLight,
            textSecondary = CsSecondaryTextLight,
            textTertiary = CsTertiaryTextLight,
            accent = CsLightPrimaryGreen,
            accentSecondary = CsLightSecondaryGreen,
            accentSoft = Color(0x180D9F50),
            onAccent = Color.White,
            warning = Color(0xFFB76E00),
            info = Color(0xFF0077B6)
        )
    }

    val colorScheme = if (isDark) CodeSunDarkScheme else CodeSunLightScheme
    val typography = buildCodeSunTypography(isBangla = isBangla, scaleFactor = fontScale.multiplier)

    CompositionLocalProvider(LocalCodeSunColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = CodeSunShapes,
            content = content
        )
    }
}

object CodeSunTheme {
    val colors: CodeSunExtendedColors
        @Composable get() = LocalCodeSunColors.current
}

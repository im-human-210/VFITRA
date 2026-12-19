package com.asharabbas.vfitra.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.asharabbas.vfitra.R
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.data.ThemeMode

data class VColors(
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val surfaceHigh: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val borderStrong: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val lime: Color,
    val onLime: Color,
    val water: Color,
    val waterContainer: Color,
    val onWaterContainer: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warm: Color,
    val error: Color,
    val heroTop: Color,
    val heroBottom: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    val illustrationBg: Color,
)

val LightVColors = VColors(
    background = Color(0xFFF6F5F0), surface = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFF0EFE9),
    surfaceHigh = Color(0xFFFFFFFF), textPrimary = Color(0xFF1B201C), textSecondary = Color(0xFF667068),
    border = Color(0xFFE3E1D9), borderStrong = Color(0xFFCECDC3),
    primary = Color(0xFF4F7157), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE9DB), onPrimaryContainer = Color(0xFF1E3524),
    lime = Color(0xFFA8CC5A), onLime = Color(0xFF1E2C0B),
    water = Color(0xFF3D7FA5), waterContainer = Color(0xFFDDECF4), onWaterContainer = Color(0xFF123B52),
    success = Color(0xFF3E7A52), successContainer = Color(0xFFDDEDDF), onSuccessContainer = Color(0xFF183D25),
    warm = Color(0xFFA46F49), error = Color(0xFFB3261E),
    heroTop = Color(0xFF243D2E), heroBottom = Color(0xFF14241B),
    onHero = Color(0xFFF3F5EF), onHeroMuted = Color(0xFFBECABF), illustrationBg = Color(0xFF14221A),
)

val DarkVColors = VColors(
    background = Color(0xFF0E1210), surface = Color(0xFF171C19), surfaceAlt = Color(0xFF1F2621),
    surfaceHigh = Color(0xFF1D241F), textPrimary = Color(0xFFEDF2EC), textSecondary = Color(0xFF9FABA2),
    border = Color(0xFF2C3630), borderStrong = Color(0xFF3D4A41),
    primary = Color(0xFFA9CBAA), onPrimary = Color(0xFF12301D),
    primaryContainer = Color(0xFF2A4433), onPrimaryContainer = Color(0xFFD4E8D3),
    lime = Color(0xFFBEDA77), onLime = Color(0xFF1E2C0B),
    water = Color(0xFF84C2E6), waterContainer = Color(0xFF1B3442), onWaterContainer = Color(0xFFCDE8F7),
    success = Color(0xFF8FC7A0), successContainer = Color(0xFF203A2A), onSuccessContainer = Color(0xFFCDEBD5),
    warm = Color(0xFFD9B08B), error = Color(0xFFF2B8B5),
    heroTop = Color(0xFF274132), heroBottom = Color(0xFF14241B),
    onHero = Color(0xFFF3F5EF), onHeroMuted = Color(0xFFBECABF), illustrationBg = Color(0xFF121B16),
)

val LocalVColors = staticCompositionLocalOf { LightVColors }
val LocalLanguage = staticCompositionLocalOf { Language.EN }

private val LightScheme = lightColorScheme(
    primary = LightVColors.primary, onPrimary = LightVColors.onPrimary,
    primaryContainer = LightVColors.primaryContainer, onPrimaryContainer = LightVColors.onPrimaryContainer,
    secondary = Color(0xFF6D7D52), onSecondary = Color.White, secondaryContainer = Color(0xFFE8F0D8), onSecondaryContainer = Color(0xFF263414),
    tertiary = LightVColors.warm, onTertiary = Color.White, background = LightVColors.background, onBackground = LightVColors.textPrimary,
    surface = LightVColors.surface, onSurface = LightVColors.textPrimary, surfaceVariant = LightVColors.surfaceAlt,
    onSurfaceVariant = LightVColors.textSecondary, outline = LightVColors.border, outlineVariant = LightVColors.border,
    error = LightVColors.error, onError = Color.White, scrim = Color.Black,
)

private val DarkScheme = darkColorScheme(
    primary = DarkVColors.primary, onPrimary = DarkVColors.onPrimary,
    primaryContainer = DarkVColors.primaryContainer, onPrimaryContainer = DarkVColors.onPrimaryContainer,
    secondary = DarkVColors.lime, onSecondary = DarkVColors.onLime, secondaryContainer = Color(0xFF36451F), onSecondaryContainer = Color(0xFFE1F0C4),
    tertiary = DarkVColors.warm, onTertiary = Color(0xFF432A17), background = DarkVColors.background, onBackground = DarkVColors.textPrimary,
    surface = DarkVColors.surface, onSurface = DarkVColors.textPrimary, surfaceVariant = DarkVColors.surfaceAlt,
    onSurfaceVariant = DarkVColors.textSecondary, outline = DarkVColors.border, outlineVariant = DarkVColors.border,
    error = DarkVColors.error, onError = Color(0xFF601410), scrim = Color.Black,
)

private val Manrope = FontFamily(
    Font(R.font.manrope_variable, FontWeight.Normal),
    Font(R.font.manrope_variable, FontWeight.Medium),
    Font(R.font.manrope_variable, FontWeight.SemiBold),
    Font(R.font.manrope_variable, FontWeight.Bold),
    Font(R.font.manrope_variable, FontWeight.ExtraBold),
)

private val UrduNastaliq = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Medium),
    Font(R.font.noto_nastaliq_urdu, FontWeight.SemiBold),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold),
)

fun appTypography(urdu: Boolean): Typography {
    val family = if (urdu) UrduNastaliq else Manrope
    val factor = if (urdu) 1.65f else 1.28f
    fun st(size: TextUnit, weight: FontWeight, spacing: TextUnit = 0.sp, lineFactor: Float = factor) = TextStyle(
        fontFamily = family, fontWeight = weight, fontSize = size, lineHeight = size * lineFactor,
        letterSpacing = if (urdu) 0.sp else spacing,
    )
    return Typography(
        displayLarge = st(40.sp, FontWeight.Bold, (-0.8).sp, if (urdu) 1.5f else 1.1f),
        displayMedium = st(34.sp, FontWeight.Bold, (-0.6).sp, if (urdu) 1.5f else 1.12f),
        displaySmall = st(30.sp, FontWeight.Bold, (-0.3).sp, if (urdu) 1.55f else 1.15f),
        headlineLarge = st(28.sp, FontWeight.Bold, (-0.3).sp, if (urdu) 1.6f else 1.2f),
        headlineMedium = st(25.sp, FontWeight.Bold, (-0.2).sp, if (urdu) 1.62f else 1.22f),
        headlineSmall = st(22.sp, FontWeight.SemiBold, 0.sp, if (urdu) 1.62f else 1.25f),
        titleLarge = st(20.sp, FontWeight.Bold, 0.sp, if (urdu) 1.62f else 1.25f),
        titleMedium = st(16.sp, FontWeight.SemiBold, 0.sp, if (urdu) 1.65f else 1.3f),
        titleSmall = st(14.sp, FontWeight.SemiBold, 0.sp, if (urdu) 1.65f else 1.3f),
        bodyLarge = st(16.sp, FontWeight.Normal, 0.sp, if (urdu) 1.75f else 1.45f),
        bodyMedium = st(14.sp, FontWeight.Normal, 0.sp, if (urdu) 1.75f else 1.42f),
        bodySmall = st(12.5.sp, FontWeight.Normal, 0.sp, if (urdu) 1.75f else 1.4f),
        labelLarge = st(15.sp, FontWeight.SemiBold, 0.1.sp, if (urdu) 1.55f else 1.25f),
        labelMedium = st(13.sp, FontWeight.SemiBold, 0.2.sp, if (urdu) 1.6f else 1.25f),
        labelSmall = st(11.5.sp, FontWeight.SemiBold, 0.5.sp, if (urdu) 1.6f else 1.25f),
    )
}

@Composable
fun VFitraTheme(themeMode: ThemeMode, language: Language, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val v = if (dark) DarkVColors else LightVColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(
        LocalVColors provides v,
        LocalLanguage provides language,
        LocalLayoutDirection provides if (language == Language.UR) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = appTypography(urdu = language == Language.UR),
            content = content,
        )
    }
}

package com.rahathossain.notivault.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rahathossain.notivault.data.AppPalette
import com.rahathossain.notivault.data.ThemeMode
import com.rahathossain.notivault.data.ThemeSettings
import kotlin.math.abs

// Harmonious Google Prism accent stops (refined for M3 Expressive)
val GoogleBlue = Color(0xFF3370D6)
val GoogleRed = Color(0xFFD14136)
val GoogleYellow = Color(0xFFE0A40B)
val GoogleGreen = Color(0xFF2B8A44)
val GoogleViolet = Color(0xFF8347D4)

val GoogleRainbowColors = listOf(
    GoogleBlue,
    GoogleRed,
    GoogleYellow,
    GoogleGreen,
    GoogleViolet,
    GoogleBlue
)

val GoogleRainbowStops = listOf(
    GoogleBlue,
    GoogleViolet,
    GoogleRed,
    GoogleYellow,
    GoogleGreen
)

/**
 * M3 Expressive Effects Spring: crisp, liquid color crossfade with zero overshoot.
 */
val ExpressiveColorEffectsSpring = spring<Color>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

@Immutable
data class NotiVaultAccentTokens(
    val palette: AppPalette = AppPalette.DYNAMIC_MATERIAL_YOU,
    val isDark: Boolean = false,
    val isPureBlack: Boolean = false,
    val isRainbow: Boolean = false,
    val accentGradient: List<Color> = GoogleRainbowColors,
    val successContainer: Color = Color(0xFFD8EBD5),
    val onSuccessContainer: Color = Color(0xFF14451D),
    val photosAccent: Color = Color(0xFF14451D),
    val warningContainer: Color = Color(0xFFFFEBC2),
    val onWarningContainer: Color = Color(0xFF5D4000),
    val deletedCardSurface: Color = Color(0xFFFFF5F4),
    val bubbleSurface: Color = Color(0xFFF6ECEA)
) {
    fun appLabelColor(packageName: String, fallback: Color): Color {
        if (!isRainbow) return fallback
        return when (packageName) {
            "com.whatsapp", "com.whatsapp.w4b" -> if (isDark) Color(0xFF81C784) else Color(0xFF1E7E34)
            "com.facebook.orca", "com.facebook.mlite" -> if (isDark) Color(0xFF8AB4F8) else Color(0xFF1A64C8)
            "com.imo.android.imoim", "com.imo.android.imoimhd", "com.imo.android.imoimbeta" -> if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
            "com.instagram.android" -> if (isDark) Color(0xFFF48FB1) else Color(0xFFC2185B)
            "org.telegram.messenger", "org.telegram.messenger.web" -> if (isDark) Color(0xFF7DD3FC) else Color(0xFF0277BD)
            else -> {
                val paletteColors = if (isDark) {
                    listOf(Color(0xFF8AB4F8), Color(0xFFF28B82), Color(0xFFFDD663), Color(0xFF81C995), Color(0xFFC58AF9))
                } else {
                    listOf(Color(0xFF2860B5), Color(0xFFB03A31), Color(0xFF9C6D00), Color(0xFF1E7E34), Color(0xFF6548A8))
                }
                paletteColors[abs(packageName.hashCode()) % paletteColors.size]
            }
        }
    }
}

val LocalNotiVaultAccent = staticCompositionLocalOf { NotiVaultAccentTokens() }

/**
 * Pixel-grade Material 3 Expressive Typography using the native Android system font.
 * Strict weight discipline: Normal/Medium for headers and titles, SemiBold for section labels,
 * and tabular numerals (tnum) for hero counters.
 */
private val ExpressiveTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 31.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.15).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.1.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.15.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

/**
 * Harmonious HCT-calibrated Light Color Schemes.
 * Screen Canvas = surfaceContainer; Cards & Floating Nav = surfaceContainerLowest (#FFFFFF);
 * Hero Bento Tiles = surfaceContainerLow.
 */
private fun buildLightPaletteScheme(palette: AppPalette): ColorScheme {
    return when (palette) {
        AppPalette.SUNSET_CORAL -> lightColorScheme(
            primary = Color(0xFFB03A31),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFDAD5),
            onPrimaryContainer = Color(0xFF410002),
            secondary = Color(0xFF775652),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFF5DDDA),
            onSecondaryContainer = Color(0xFF3A2220),
            tertiary = Color(0xFF14451D),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFD8EBD5),
            onTertiaryContainer = Color(0xFF14451D),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFF6ECEA),
            onBackground = Color(0xFF231918),
            surface = Color(0xFFF6ECEA),
            onSurface = Color(0xFF231918),
            surfaceVariant = Color(0xFFF0E0DD),
            onSurfaceVariant = Color(0xFF534341),
            outline = Color(0xFF857370),
            outlineVariant = Color(0xFFD8C2BF),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFF8F6),
            surfaceContainer = Color(0xFFF6ECEA),
            surfaceContainerHigh = Color(0xFFEEE3E0),
            surfaceContainerHighest = Color(0xFFE7DAD7)
        )

        AppPalette.PIXEL_BLUE -> lightColorScheme(
            primary = Color(0xFF2860B5),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD6E3FF),
            onPrimaryContainer = Color(0xFF001B3E),
            secondary = Color(0xFF555F71),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFDCE3F2),
            onSecondaryContainer = Color(0xFF141E2E),
            tertiary = Color(0xFF14451D),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFD8EBD5),
            onTertiaryContainer = Color(0xFF14451D),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFEEF2F9),
            onBackground = Color(0xFF191C22),
            surface = Color(0xFFEEF2F9),
            onSurface = Color(0xFF191C22),
            surfaceVariant = Color(0xFFE0E5F0),
            onSurfaceVariant = Color(0xFF44474F),
            outline = Color(0xFF747780),
            outlineVariant = Color(0xFFC4C8D4),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF7F9FD),
            surfaceContainer = Color(0xFFEEF2F9),
            surfaceContainerHigh = Color(0xFFE6EBF4),
            surfaceContainerHighest = Color(0xFFDDE3EE)
        )

        AppPalette.GOOGLE_RAINBOW -> lightColorScheme(
            primary = Color(0xFF2B63B8),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD7E3FF),
            onPrimaryContainer = Color(0xFF001B3E),
            secondary = Color(0xFF5C587A),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE3DFF5),
            onSecondaryContainer = Color(0xFF1D1938),
            tertiary = Color(0xFF14451D),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFD8EBD5),
            onTertiaryContainer = Color(0xFF14451D),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFEFF2F8),
            onBackground = Color(0xFF1A1C21),
            surface = Color(0xFFEFF2F8),
            onSurface = Color(0xFF1A1C21),
            surfaceVariant = Color(0xFFE2E6F0),
            onSurfaceVariant = Color(0xFF454852),
            outline = Color(0xFF757884),
            outlineVariant = Color(0xFFC6CAD6),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF8FAFE),
            surfaceContainer = Color(0xFFEFF2F8),
            surfaceContainerHigh = Color(0xFFE7ECF4),
            surfaceContainerHighest = Color(0xFFDFE5EE)
        )

        AppPalette.NEON_EMERALD -> lightColorScheme(
            primary = Color(0xFF006B5E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFBBEFE5),
            onPrimaryContainer = Color(0xFF00201B),
            secondary = Color(0xFF4A635E),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD1EAE4),
            onSecondaryContainer = Color(0xFF08201C),
            tertiary = Color(0xFF14451D),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFD8EBD5),
            onTertiaryContainer = Color(0xFF14451D),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFEBF3F0),
            onBackground = Color(0xFF161D1B),
            surface = Color(0xFFEBF3F0),
            onSurface = Color(0xFF161D1B),
            surfaceVariant = Color(0xFFDBE7E3),
            onSurfaceVariant = Color(0xFF3F4946),
            outline = Color(0xFF6F7976),
            outlineVariant = Color(0xFFBEC9C5),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF6FBF9),
            surfaceContainer = Color(0xFFEBF3F0),
            surfaceContainerHigh = Color(0xFFE2ECE8),
            surfaceContainerHighest = Color(0xFFD9E5E1)
        )

        AppPalette.ROYAL_AMETHYST -> lightColorScheme(
            primary = Color(0xFF6548A8),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE9DDFF),
            onPrimaryContainer = Color(0xFF22005D),
            secondary = Color(0xFF615B71),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE7DFF5),
            onSecondaryContainer = Color(0xFF1E192B),
            tertiary = Color(0xFF14451D),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFD8EBD5),
            onTertiaryContainer = Color(0xFF14451D),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = Color(0xFFF2EEF8),
            onBackground = Color(0xFF1D1B22),
            surface = Color(0xFFF2EEF8),
            onSurface = Color(0xFF1D1B22),
            surfaceVariant = Color(0xFFE5DFF0),
            onSurfaceVariant = Color(0xFF494552),
            outline = Color(0xFF7A7584),
            outlineVariant = Color(0xFFCBC4D5),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFAF7FD),
            surfaceContainer = Color(0xFFF2EEF8),
            surfaceContainerHigh = Color(0xFFEAE5F3),
            surfaceContainerHighest = Color(0xFFE2DCEB)
        )

        AppPalette.DYNAMIC_MATERIAL_YOU -> buildLightPaletteScheme(AppPalette.PIXEL_BLUE)
    }
}

/**
 * Harmonious HCT-calibrated Dark Color Schemes.
 * Screen Canvas = surfaceContainer (deep tinted Tone 8);
 * Cards & Floating Nav = surfaceContainerLowest (elevated Tone 14 for clean card separation);
 * Hero Bento Tiles = surfaceContainerLow (Tone 11 inside dark primaryContainer).
 */
private fun buildDarkPaletteScheme(palette: AppPalette): ColorScheme {
    return when (palette) {
        AppPalette.SUNSET_CORAL -> darkColorScheme(
            primary = Color(0xFFFFB4AB),
            onPrimary = Color(0xFF690005),
            primaryContainer = Color(0xFF6E241E),
            onPrimaryContainer = Color(0xFFFFDAD5),
            secondary = Color(0xFFE7BDB8),
            onSecondary = Color(0xFF442926),
            secondaryContainer = Color(0xFF543734),
            onSecondaryContainer = Color(0xFFFFDAD5),
            tertiary = Color(0xFFA5D6A7),
            onTertiary = Color(0xFF0E3816),
            tertiaryContainer = Color(0xFF1E3A24),
            onTertiaryContainer = Color(0xFFC8EBC9),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF641917),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF151110),
            onBackground = Color(0xFFF1DFDD),
            surface = Color(0xFF151110),
            onSurface = Color(0xFFF1DFDD),
            surfaceVariant = Color(0xFF3A2E2C),
            onSurfaceVariant = Color(0xFFD8C2BF),
            outline = Color(0xFFA08C8A),
            outlineVariant = Color(0xFF4E3E3C),
            surfaceContainer = Color(0xFF151110),
            surfaceContainerLow = Color(0xFF1B1615),
            surfaceContainerLowest = Color(0xFF231D1C),
            surfaceContainerHigh = Color(0xFF2E2625),
            surfaceContainerHighest = Color(0xFF39302E)
        )

        AppPalette.PIXEL_BLUE -> darkColorScheme(
            primary = Color(0xFFA9C7FF),
            onPrimary = Color(0xFF002F65),
            primaryContainer = Color(0xFF1D437D),
            onPrimaryContainer = Color(0xFFD6E3FF),
            secondary = Color(0xFFBEC7DC),
            onSecondary = Color(0xFF283141),
            secondaryContainer = Color(0xFF374257),
            onSecondaryContainer = Color(0xFFDAE2F5),
            tertiary = Color(0xFFA5D6A7),
            onTertiary = Color(0xFF0E3816),
            tertiaryContainer = Color(0xFF1E3A24),
            onTertiaryContainer = Color(0xFFC8EBC9),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF641917),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF111318),
            onBackground = Color(0xFFE2E5EE),
            surface = Color(0xFF111318),
            onSurface = Color(0xFFE2E5EE),
            surfaceVariant = Color(0xFF2B313D),
            onSurfaceVariant = Color(0xFFC4C7D2),
            outline = Color(0xFF8E919C),
            outlineVariant = Color(0xFF3D4350),
            surfaceContainer = Color(0xFF111318),
            surfaceContainerLow = Color(0xFF171A21),
            surfaceContainerLowest = Color(0xFF1E222B),
            surfaceContainerHigh = Color(0xFF282D38),
            surfaceContainerHighest = Color(0xFF333946)
        )

        AppPalette.GOOGLE_RAINBOW -> darkColorScheme(
            primary = Color(0xFFABC7FF),
            onPrimary = Color(0xFF002F65),
            primaryContainer = Color(0xFF1E427A),
            onPrimaryContainer = Color(0xFFD7E3FF),
            secondary = Color(0xFFC8C2E8),
            onSecondary = Color(0xFF2F2A4A),
            secondaryContainer = Color(0xFF3F395E),
            onSecondaryContainer = Color(0xFFE4DFFB),
            tertiary = Color(0xFFA5D6A7),
            onTertiary = Color(0xFF0E3816),
            tertiaryContainer = Color(0xFF1E3A24),
            onTertiaryContainer = Color(0xFFC8EBC9),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF641917),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF111318),
            onBackground = Color(0xFFE3E5EE),
            surface = Color(0xFF111318),
            onSurface = Color(0xFFE3E5EE),
            surfaceVariant = Color(0xFF2C313E),
            onSurfaceVariant = Color(0xFFC5C8D3),
            outline = Color(0xFF8F929E),
            outlineVariant = Color(0xFF3E4452),
            surfaceContainer = Color(0xFF111318),
            surfaceContainerLow = Color(0xFF171A21),
            surfaceContainerLowest = Color(0xFF1E222B),
            surfaceContainerHigh = Color(0xFF282D38),
            surfaceContainerHighest = Color(0xFF333946)
        )

        AppPalette.NEON_EMERALD -> darkColorScheme(
            primary = Color(0xFF7FDCC9),
            onPrimary = Color(0xFF003730),
            primaryContainer = Color(0xFF0A4F45),
            onPrimaryContainer = Color(0xFFBBEFE5),
            secondary = Color(0xFFB1CCC5),
            onSecondary = Color(0xFF1D3530),
            secondaryContainer = Color(0xFF2F4943),
            onSecondaryContainer = Color(0xFFCDE8E1),
            tertiary = Color(0xFFA5D6A7),
            onTertiary = Color(0xFF0E3816),
            tertiaryContainer = Color(0xFF1E3A24),
            onTertiaryContainer = Color(0xFFC8EBC9),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF641917),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF0E1413),
            onBackground = Color(0xFFDEE6E3),
            surface = Color(0xFF0E1413),
            onSurface = Color(0xFFDEE6E3),
            surfaceVariant = Color(0xFF273431),
            onSurfaceVariant = Color(0xFFBEC9C5),
            outline = Color(0xFF899390),
            outlineVariant = Color(0xFF384744),
            surfaceContainer = Color(0xFF0E1413),
            surfaceContainerLow = Color(0xFF141C1A),
            surfaceContainerLowest = Color(0xFF1A2422),
            surfaceContainerHigh = Color(0xFF232F2D),
            surfaceContainerHighest = Color(0xFF2D3A37)
        )

        AppPalette.ROYAL_AMETHYST -> darkColorScheme(
            primary = Color(0xFFCDBEFF),
            onPrimary = Color(0xFF371777),
            primaryContainer = Color(0xFF492E89),
            onPrimaryContainer = Color(0xFFE9DDFF),
            secondary = Color(0xFFCBC2DC),
            onSecondary = Color(0xFF332D41),
            secondaryContainer = Color(0xFF453E56),
            onSecondaryContainer = Color(0xFFE7DFF5),
            tertiary = Color(0xFFA5D6A7),
            onTertiary = Color(0xFF0E3816),
            tertiaryContainer = Color(0xFF1E3A24),
            onTertiaryContainer = Color(0xFFC8EBC9),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF641917),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF131118),
            onBackground = Color(0xFFE6E1ED),
            surface = Color(0xFF131118),
            onSurface = Color(0xFFE6E1ED),
            surfaceVariant = Color(0xFF302B3B),
            onSurfaceVariant = Color(0xFFCBC4D5),
            outline = Color(0xFF948E9F),
            outlineVariant = Color(0xFF453F52),
            surfaceContainer = Color(0xFF131118),
            surfaceContainerLow = Color(0xFF1A1721),
            surfaceContainerLowest = Color(0xFF221E2B),
            surfaceContainerHigh = Color(0xFF2D2838),
            surfaceContainerHighest = Color(0xFF383245)
        )

        AppPalette.DYNAMIC_MATERIAL_YOU -> buildDarkPaletteScheme(AppPalette.PIXEL_BLUE)
    }
}

/**
 * Normalizes Android 12+ Dynamic Material You schemes so the exact same surface token contract
 * (canvas = surfaceContainer, cards = surfaceContainerLowest, bento tiles = surfaceContainerLow)
 * yields crisp elevated card contrast in both Light and Dark modes.
 */
private fun normalizeDynamicScheme(raw: ColorScheme, isDark: Boolean): ColorScheme {
    return if (isDark) {
        raw.copy(
            background = raw.surface,
            surfaceContainer = raw.surface,
            surfaceContainerLow = raw.surfaceContainerLow,
            surfaceContainerLowest = raw.surfaceContainerHigh,
            surfaceContainerHigh = raw.surfaceContainerHighest
        )
    } else {
        raw.copy(
            background = raw.surfaceContainer,
            surface = raw.surfaceContainer
        )
    }
}

private fun applyPureBlackOled(scheme: ColorScheme): ColorScheme {
    return scheme.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainer = Color.Black,
        surfaceContainerLowest = Color(0xFF121212),
        surfaceContainerLow = Color(0xFF0E0E10),
        surfaceContainerHigh = Color(0xFF1B1B1F),
        surfaceContainerHighest = Color(0xFF242429),
        outlineVariant = Color(0xFF2C2C32)
    )
}

private fun accentGradientFor(palette: AppPalette, scheme: ColorScheme): List<Color> {
    return when (palette) {
        AppPalette.GOOGLE_RAINBOW -> GoogleRainbowColors
        AppPalette.NEON_EMERALD -> listOf(scheme.primary, scheme.secondary, scheme.primaryContainer, scheme.primary)
        AppPalette.PIXEL_BLUE -> listOf(scheme.primary, scheme.secondary, scheme.primaryContainer, scheme.primary)
        AppPalette.SUNSET_CORAL -> listOf(scheme.primary, scheme.secondary, scheme.primaryContainer, scheme.primary)
        AppPalette.ROYAL_AMETHYST -> listOf(scheme.primary, scheme.secondary, scheme.primaryContainer, scheme.primary)
        AppPalette.DYNAMIC_MATERIAL_YOU -> listOf(scheme.primary, scheme.secondary, scheme.tertiary, scheme.primary)
    }
}

@Composable
private fun animateThemeColor(target: Color): Color {
    return animateColorAsState(
        targetValue = target,
        animationSpec = ExpressiveColorEffectsSpring,
        label = "themeColorEffectsSpring"
    ).value
}

@Composable
fun NotiVaultTheme(
    settings: ThemeSettings = ThemeSettings(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val isPureBlackActive = isDark && settings.isPureBlack

    val rawScheme = when {
        settings.palette == AppPalette.DYNAMIC_MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dynamic = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            normalizeDynamicScheme(dynamic, isDark)
        }
        isDark -> buildDarkPaletteScheme(settings.palette)
        else -> buildLightPaletteScheme(settings.palette)
    }

    val baseScheme = if (isPureBlackActive) applyPureBlackOled(rawScheme) else rawScheme

    // Live smooth liquid color transitions across all M3 tokens using no-bounce Effects Spring
    val animatedScheme = baseScheme.copy(
        primary = animateThemeColor(baseScheme.primary),
        onPrimary = animateThemeColor(baseScheme.onPrimary),
        primaryContainer = animateThemeColor(baseScheme.primaryContainer),
        onPrimaryContainer = animateThemeColor(baseScheme.onPrimaryContainer),
        secondary = animateThemeColor(baseScheme.secondary),
        onSecondary = animateThemeColor(baseScheme.onSecondary),
        secondaryContainer = animateThemeColor(baseScheme.secondaryContainer),
        onSecondaryContainer = animateThemeColor(baseScheme.onSecondaryContainer),
        tertiary = animateThemeColor(baseScheme.tertiary),
        onTertiary = animateThemeColor(baseScheme.onTertiary),
        tertiaryContainer = animateThemeColor(baseScheme.tertiaryContainer),
        onTertiaryContainer = animateThemeColor(baseScheme.onTertiaryContainer),
        error = animateThemeColor(baseScheme.error),
        onError = animateThemeColor(baseScheme.onError),
        errorContainer = animateThemeColor(baseScheme.errorContainer),
        onErrorContainer = animateThemeColor(baseScheme.onErrorContainer),
        background = animateThemeColor(baseScheme.background),
        onBackground = animateThemeColor(baseScheme.onBackground),
        surface = animateThemeColor(baseScheme.surface),
        onSurface = animateThemeColor(baseScheme.onSurface),
        surfaceVariant = animateThemeColor(baseScheme.surfaceVariant),
        onSurfaceVariant = animateThemeColor(baseScheme.onSurfaceVariant),
        outline = animateThemeColor(baseScheme.outline),
        outlineVariant = animateThemeColor(baseScheme.outlineVariant),
        surfaceContainerLowest = animateThemeColor(baseScheme.surfaceContainerLowest),
        surfaceContainerLow = animateThemeColor(baseScheme.surfaceContainerLow),
        surfaceContainer = animateThemeColor(baseScheme.surfaceContainer),
        surfaceContainerHigh = animateThemeColor(baseScheme.surfaceContainerHigh),
        surfaceContainerHighest = animateThemeColor(baseScheme.surfaceContainerHighest)
    )

    val targetSuccessContainer = if (isDark) Color(0xFF1E3A24) else Color(0xFFD8EBD5)
    val targetOnSuccessContainer = if (isDark) Color(0xFFA5D6A7) else Color(0xFF14451D)
    val targetWarningContainer = if (isDark) Color(0xFF463208) else Color(0xFFFFEBC2)
    val targetOnWarningContainer = if (isDark) Color(0xFFFFD88A) else Color(0xFF5D4000)
    val targetDeletedCardSurface = if (isDark) {
        if (isPureBlackActive) Color(0xFF1D1212) else Color(0xFF2B1C1B)
    } else {
        Color(0xFFFFF5F4)
    }
    val targetBubbleSurface = if (isDark) {
        animatedScheme.surfaceContainerHigh
    } else {
        animatedScheme.surfaceContainer
    }

    val accentTokens = NotiVaultAccentTokens(
        palette = settings.palette,
        isDark = isDark,
        isPureBlack = isPureBlackActive,
        isRainbow = settings.palette == AppPalette.GOOGLE_RAINBOW,
        accentGradient = accentGradientFor(settings.palette, animatedScheme),
        successContainer = animateThemeColor(targetSuccessContainer),
        onSuccessContainer = animateThemeColor(targetOnSuccessContainer),
        photosAccent = animateThemeColor(targetOnSuccessContainer),
        warningContainer = animateThemeColor(targetWarningContainer),
        onWarningContainer = animateThemeColor(targetOnWarningContainer),
        deletedCardSurface = animateThemeColor(targetDeletedCardSurface),
        bubbleSurface = targetBubbleSurface
    )

    CompositionLocalProvider(LocalNotiVaultAccent provides accentTokens) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = ExpressiveTypography,
            content = content
        )
    }
}

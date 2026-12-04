package com.rahathossain.notivault.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rahathossain.notivault.data.AppPalette
import com.rahathossain.notivault.data.ThemeMode
import com.rahathossain.notivault.data.ThemeSettings
import kotlin.math.abs

val GoogleBlue = Color(0xFF4285F4)
val GoogleRed = Color(0xFFEA4335)
val GoogleYellow = Color(0xFFFBBC04)
val GoogleGreen = Color(0xFF34A853)
val GoogleViolet = Color(0xFFA142F4)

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

@Immutable
data class NotiVaultAccentTokens(
    val palette: AppPalette = AppPalette.GOOGLE_RAINBOW,
    val isDark: Boolean = false,
    val isRainbow: Boolean = true,
    val accentGradient: List<Color> = GoogleRainbowColors,
    val softSurface: Color = Color(0xFFF7F9FC),
    val cardBackground: Color = Color(0xFFFFFFFF),
    val deletedCardBackground: Color = Color(0xFFFFF8F7),
    val bubbleBackground: Color = Color(0xFFF3F6FB),
    val pillShadowColor: Color = Color(0x181A2538)
) {
    fun appRingColors(packageName: String): List<Color> {
        if (!isRainbow) {
            return accentGradient
        }
        val idx = abs(packageName.hashCode()) % GoogleRainbowStops.size
        val c1 = GoogleRainbowStops[idx]
        val c2 = GoogleRainbowStops[(idx + 1) % GoogleRainbowStops.size]
        val c3 = GoogleRainbowStops[(idx + 2) % GoogleRainbowStops.size]
        return listOf(c1, c2, c3)
    }

    fun appLabelColor(packageName: String, fallback: Color): Color {
        if (!isRainbow) return fallback
        return when (packageName) {
            "com.whatsapp", "com.whatsapp.w4b" -> if (isDark) Color(0xFF4ADE80) else Color(0xFF1E8E3E)
            "com.facebook.orca", "com.facebook.mlite" -> if (isDark) Color(0xFF60A5FA) else Color(0xFF1A73E8)
            "com.imo.android.imoim", "com.imo.android.imoimhd", "com.imo.android.imoimbeta" -> if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
            "com.instagram.android" -> if (isDark) Color(0xFFF472B6) else Color(0xFFD93065)
            "org.telegram.messenger", "org.telegram.messenger.web" -> if (isDark) Color(0xFF38BDF8) else Color(0xFF0088CC)
            else -> {
                val paletteColors = if (isDark) {
                    listOf(Color(0xFF6BA5FF), Color(0xFFFF7B72), Color(0xFFFBD15B), Color(0xFF5BD47E), Color(0xFFC38BFF))
                } else {
                    listOf(Color(0xFF1A73E8), Color(0xFFD93025), Color(0xFFCA8A04), Color(0xFF1E8E3E), Color(0xFF7C3AED))
                }
                paletteColors[abs(packageName.hashCode()) % paletteColors.size]
            }
        }
    }
}

val LocalNotiVaultAccent = staticCompositionLocalOf { NotiVaultAccentTokens() }

private val ExpressiveTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.75).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.35).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.15).sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

private fun buildLightPaletteScheme(palette: AppPalette): ColorScheme {
    return when (palette) {
        AppPalette.GOOGLE_RAINBOW -> lightColorScheme(
            primary = Color(0xFF1A73E8),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFEAF2FF),
            onPrimaryContainer = Color(0xFF10499C),
            secondary = Color(0xFF7C4DFF),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFF3EEFF),
            onSecondaryContainer = Color(0xFF3E1D9E),
            tertiary = Color(0xFF1E8E3E),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFE6F6EC),
            onTertiaryContainer = Color(0xFF0D5B26),
            error = Color(0xFFEA4335),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFDECEB),
            onErrorContainer = Color(0xFFA81D13),
            background = Color(0xFFF6F8FC),
            onBackground = Color(0xFF151922),
            surface = Color(0xFFF6F8FC),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFEDF1F8),
            surfaceContainerHigh = Color(0xFFE6ECF5),
            surfaceContainerHighest = Color(0xFFDFE6F2),
            onSurface = Color(0xFF151922),
            surfaceVariant = Color(0xFFF5F7FB),
            onSurfaceVariant = Color(0xFF5A6270),
            outline = Color(0xFFD5DCE6),
            outlineVariant = Color(0xFFE7ECF3)
        )

        AppPalette.NEON_EMERALD -> lightColorScheme(
            primary = Color(0xFF00A890),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFDDF8F3),
            onPrimaryContainer = Color(0xFF00574B),
            secondary = Color(0xFF00BFA5),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFE5FAF6),
            onSecondaryContainer = Color(0xFF004D42),
            tertiary = Color(0xFF00897B),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFE0F2F1),
            onTertiaryContainer = Color(0xFF004D40),
            error = Color(0xFFE53935),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFDECEB),
            onErrorContainer = Color(0xFF9E1C1A),
            background = Color(0xFFF4FAF8),
            onBackground = Color(0xFF121A19),
            surface = Color(0xFFF4FAF8),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFEAF5F2),
            surfaceContainerHigh = Color(0xFFE1EFEA),
            surfaceContainerHighest = Color(0xFFD8E8E2),
            onSurface = Color(0xFF121A19),
            surfaceVariant = Color(0xFFF2F9F8),
            onSurfaceVariant = Color(0xFF4E6260),
            outline = Color(0xFFCCE2DF),
            outlineVariant = Color(0xFFE2F0EE)
        )

        AppPalette.PIXEL_BLUE -> lightColorScheme(
            primary = Color(0xFF1A73E8),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFE8F0FE),
            onPrimaryContainer = Color(0xFF174EA6),
            secondary = Color(0xFF4285F4),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFEDF3FE),
            onSecondaryContainer = Color(0xFF184A9E),
            tertiary = Color(0xFF1E8E3E),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFE6F4EA),
            onTertiaryContainer = Color(0xFF137333),
            error = Color(0xFFD93025),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE8E6),
            onErrorContainer = Color(0xFFA50E0E),
            background = Color(0xFFF6F8FC),
            onBackground = Color(0xFF171B22),
            surface = Color(0xFFF6F8FC),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFEDF1F8),
            surfaceContainerHigh = Color(0xFFE6ECF5),
            surfaceContainerHighest = Color(0xFFDFE6F2),
            onSurface = Color(0xFF171B22),
            surfaceVariant = Color(0xFFF5F8FD),
            onSurfaceVariant = Color(0xFF5B6370),
            outline = Color(0xFFD4DDF0),
            outlineVariant = Color(0xFFE6ECF7)
        )

        AppPalette.SUNSET_CORAL -> lightColorScheme(
            primary = Color(0xFFFF5252),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFEBEC),
            onPrimaryContainer = Color(0xFFA61C1C),
            secondary = Color(0xFFFF7043),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFFFF0EB),
            onSecondaryContainer = Color(0xFF9C3010),
            tertiary = Color(0xFF1E8E3E),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFE6F4EA),
            onTertiaryContainer = Color(0xFF137333),
            error = Color(0xFFD32F2F),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE8E6),
            onErrorContainer = Color(0xFF9A1B1B),
            background = Color(0xFFFDF7F6),
            onBackground = Color(0xFF1E1616),
            surface = Color(0xFFFDF7F6),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFF7ECEA),
            surfaceContainerHigh = Color(0xFFF1E3E0),
            surfaceContainerHighest = Color(0xFFEADAD6),
            onSurface = Color(0xFF1E1616),
            surfaceVariant = Color(0xFFFDF6F6),
            onSurfaceVariant = Color(0xFF6D5A5A),
            outline = Color(0xFFECD8D8),
            outlineVariant = Color(0xFFF5E8E8)
        )

        AppPalette.ROYAL_AMETHYST -> lightColorScheme(
            primary = Color(0xFF7C4DFF),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFF1ECFF),
            onPrimaryContainer = Color(0xFF3E18B3),
            secondary = Color(0xFF9E7BFF),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFF5F1FF),
            onSecondaryContainer = Color(0xFF4C25C4),
            tertiary = Color(0xFF00BFA5),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFE0F7F4),
            onTertiaryContainer = Color(0xFF005B4F),
            error = Color(0xFFE53935),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE8E6),
            onErrorContainer = Color(0xFF9E1C1A),
            background = Color(0xFFF8F6FD),
            onBackground = Color(0xFF181523),
            surface = Color(0xFFF8F6FD),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFEFEBF9),
            surfaceContainerHigh = Color(0xFFE7E1F5),
            surfaceContainerHighest = Color(0xFFDFD7F0),
            onSurface = Color(0xFF181523),
            surfaceVariant = Color(0xFFF7F5FD),
            onSurfaceVariant = Color(0xFF605A73),
            outline = Color(0xFFDFD8F2),
            outlineVariant = Color(0xFFEDE8F9)
        )

        AppPalette.DYNAMIC_MATERIAL_YOU -> buildLightPaletteScheme(AppPalette.PIXEL_BLUE)
    }
}

private fun buildDarkPaletteScheme(palette: AppPalette): ColorScheme {
    val baseBg = Color(0xFF111318)
    val baseSurface = Color(0xFF111318)
    val baseSurfaceContainerLowest = Color(0xFF0C0E12)
    val baseSurfaceContainerLow = Color(0xFF191C22)
    val baseSurfaceContainer = Color(0xFF1D2026)
    val baseSurfaceContainerHigh = Color(0xFF272B33)
    val baseSurfaceContainerHighest = Color(0xFF32363F)
    val baseSurfaceVar = Color(0xFF1C2330)
    val baseOutline = Color(0xFF2D3648)
    val baseOutlineVar = Color(0xFF222A38)

    return when (palette) {
        AppPalette.GOOGLE_RAINBOW -> darkColorScheme(
            primary = Color(0xFF7AB2FF),
            onPrimary = Color(0xFF06254E),
            primaryContainer = Color(0xFF18345C),
            onPrimaryContainer = Color(0xFFD6E6FF),
            secondary = Color(0xFFB69BFF),
            onSecondary = Color(0xFF250E66),
            secondaryContainer = Color(0xFF311E68),
            onSecondaryContainer = Color(0xFFE8DEFF),
            tertiary = Color(0xFF66D98B),
            onTertiary = Color(0xFF063818),
            tertiaryContainer = Color(0xFF134824),
            onTertiaryContainer = Color(0xFFD0F7DC),
            error = Color(0xFFFF7B72),
            onError = Color(0xFF5B0E0A),
            errorContainer = Color(0xFF4E1B1A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = baseBg,
            onBackground = Color(0xFFF1F5FB),
            surface = baseSurface,
            onSurface = Color(0xFFF1F5FB),
            surfaceVariant = baseSurfaceVar,
            onSurfaceVariant = Color(0xFFA0ACC0),
            outline = baseOutline,
            outlineVariant = baseOutlineVar,
            surfaceContainerLowest = baseSurfaceContainerLowest,
            surfaceContainerLow = baseSurfaceContainerLow,
            surfaceContainer = baseSurfaceContainer,
            surfaceContainerHigh = baseSurfaceContainerHigh,
            surfaceContainerHighest = baseSurfaceContainerHighest
        )

        AppPalette.NEON_EMERALD -> darkColorScheme(
            primary = Color(0xFF26E8CB),
            onPrimary = Color(0xFF00372F),
            primaryContainer = Color(0xFF0A4A40),
            onPrimaryContainer = Color(0xFFC4FAF1),
            secondary = Color(0xFF64FFDA),
            onSecondary = Color(0xFF00382F),
            secondaryContainer = Color(0xFF0D443B),
            onSecondaryContainer = Color(0xFFD6FFF4),
            tertiary = Color(0xFF4DB6AC),
            onTertiary = Color(0xFF00332E),
            error = Color(0xFFFF7B72),
            onError = Color(0xFF5B0E0A),
            errorContainer = Color(0xFF4E1B1A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF0B1312),
            onBackground = Color(0xFFECF7F5),
            surface = Color(0xFF111C1B),
            onSurface = Color(0xFFECF7F5),
            surfaceVariant = Color(0xFF182826),
            onSurfaceVariant = Color(0xFF9AB8B3),
            outline = Color(0xFF28413E),
            outlineVariant = Color(0xFF1D312E)
        )

        AppPalette.PIXEL_BLUE -> darkColorScheme(
            primary = Color(0xFF7CB2FF),
            onPrimary = Color(0xFF082752),
            primaryContainer = Color(0xFF163561),
            onPrimaryContainer = Color(0xFFD7E7FF),
            secondary = Color(0xFF8AB4F8),
            onSecondary = Color(0xFF092A58),
            secondaryContainer = Color(0xFF1A3861),
            onSecondaryContainer = Color(0xFFDAE8FF),
            tertiary = Color(0xFF66D98B),
            onTertiary = Color(0xFF063818),
            error = Color(0xFFFF7B72),
            onError = Color(0xFF5B0E0A),
            errorContainer = Color(0xFF4E1B1A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = baseBg,
            onBackground = Color(0xFFF1F5FB),
            surface = baseSurface,
            onSurface = Color(0xFFF1F5FB),
            surfaceVariant = baseSurfaceVar,
            onSurfaceVariant = Color(0xFFA0ACC0),
            outline = baseOutline,
            outlineVariant = baseOutlineVar,
            surfaceContainerLowest = baseSurfaceContainerLowest,
            surfaceContainerLow = baseSurfaceContainerLow,
            surfaceContainer = baseSurfaceContainer,
            surfaceContainerHigh = baseSurfaceContainerHigh,
            surfaceContainerHighest = baseSurfaceContainerHighest
        )

        AppPalette.SUNSET_CORAL -> darkColorScheme(
            primary = Color(0xFFFF7A7A),
            onPrimary = Color(0xFF5A0A0A),
            primaryContainer = Color(0xFF5E1B1E),
            onPrimaryContainer = Color(0xFFFFDADA),
            secondary = Color(0xFFFF9872),
            onSecondary = Color(0xFF521807),
            secondaryContainer = Color(0xFF592313),
            onSecondaryContainer = Color(0xFFFFDFD3),
            tertiary = Color(0xFF66D98B),
            onTertiary = Color(0xFF063818),
            error = Color(0xFFFF6E6E),
            onError = Color(0xFF5B0E0A),
            errorContainer = Color(0xFF4E1B1A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF140F10),
            onBackground = Color(0xFFFAF2F2),
            surface = Color(0xFF1D1517),
            onSurface = Color(0xFFFAF2F2),
            surfaceVariant = Color(0xFF291E20),
            onSurfaceVariant = Color(0xFFC2A8AB),
            outline = Color(0xFF453235),
            outlineVariant = Color(0xFF332426)
        )

        AppPalette.ROYAL_AMETHYST -> darkColorScheme(
            primary = Color(0xFFB394FF),
            onPrimary = Color(0xFF280D6B),
            primaryContainer = Color(0xFF361F78),
            onPrimaryContainer = Color(0xFFE9DFFF),
            secondary = Color(0xFFC9B3FF),
            onSecondary = Color(0xFF2D1175),
            secondaryContainer = Color(0xFF3B2480),
            onSecondaryContainer = Color(0xFFF0E8FF),
            tertiary = Color(0xFF38E5CC),
            onTertiary = Color(0xFF00372F),
            error = Color(0xFFFF7B72),
            onError = Color(0xFF5B0E0A),
            errorContainer = Color(0xFF4E1B1A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF100E19),
            onBackground = Color(0xFFF3F0FC),
            surface = Color(0xFF181426),
            onSurface = Color(0xFFF3F0FC),
            surfaceVariant = Color(0xFF221D35),
            onSurfaceVariant = Color(0xFFACA5C7),
            outline = Color(0xFF393254),
            outlineVariant = Color(0xFF2A2440)
        )

        AppPalette.DYNAMIC_MATERIAL_YOU -> buildDarkPaletteScheme(AppPalette.PIXEL_BLUE)
    }
}

private fun accentGradientFor(palette: AppPalette, scheme: ColorScheme): List<Color> {
    return when (palette) {
        AppPalette.GOOGLE_RAINBOW -> GoogleRainbowColors
        AppPalette.NEON_EMERALD -> listOf(Color(0xFF00BFA5), Color(0xFF00E5C4), Color(0xFF00897B), Color(0xFF00BFA5))
        AppPalette.PIXEL_BLUE -> listOf(Color(0xFF1A73E8), Color(0xFF4285F4), Color(0xFF669DF6), Color(0xFF1A73E8))
        AppPalette.SUNSET_CORAL -> listOf(Color(0xFFFF5252), Color(0xFFFF7043), Color(0xFFFF8A65), Color(0xFFFF5252))
        AppPalette.ROYAL_AMETHYST -> listOf(Color(0xFF7C4DFF), Color(0xFFA142F4), Color(0xFF536DFE), Color(0xFF7C4DFF))
        AppPalette.DYNAMIC_MATERIAL_YOU -> listOf(scheme.primary, scheme.secondary, scheme.tertiary, scheme.primary)
    }
}

@Composable
private fun animateColor(target: Color): Color {
    return animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 360),
        label = "themeColorCrossfade"
    ).value
}

@Composable
fun NotiVaultTheme(
    settings: ThemeSettings = ThemeSettings(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
   val isPureBlack = settings.themeMode == ThemeMode.PURE_BLACK
    val isDark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.PURE_BLACK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val rawScheme = when {
        settings.palette == AppPalette.DYNAMIC_MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> buildDarkPaletteScheme(settings.palette)
        else -> buildLightPaletteScheme(settings.palette)
    }

    val baseScheme = if (isPureBlack) rawScheme.copy(background = Color.Black, surface = Color.Black, surfaceContainerLowest = Color.Black, surfaceContainerLow = Color(0xFF0E0E10), surfaceContainer = Color(0xFF141418), surfaceContainerHigh = Color(0xFF1C1C22), surfaceContainerHighest = Color(0xFF24242C)) else rawScheme
    // Live instant color-crossfade animation across all key tokens
    val animatedScheme = baseScheme.copy(
        primary = animateColor(baseScheme.primary),
        onPrimary = animateColor(baseScheme.onPrimary),
        primaryContainer = animateColor(baseScheme.primaryContainer),
        onPrimaryContainer = animateColor(baseScheme.onPrimaryContainer),
        secondary = animateColor(baseScheme.secondary),
        onSecondary = animateColor(baseScheme.onSecondary),
        secondaryContainer = animateColor(baseScheme.secondaryContainer),
        onSecondaryContainer = animateColor(baseScheme.onSecondaryContainer),
        tertiary = animateColor(baseScheme.tertiary),
        onTertiary = animateColor(baseScheme.onTertiary),
        tertiaryContainer = animateColor(baseScheme.tertiaryContainer),
        onTertiaryContainer = animateColor(baseScheme.onTertiaryContainer),
        error = animateColor(baseScheme.error),
        onError = animateColor(baseScheme.onError),
        errorContainer = animateColor(baseScheme.errorContainer),
        onErrorContainer = animateColor(baseScheme.onErrorContainer),
        background = animateColor(baseScheme.background),
        onBackground = animateColor(baseScheme.onBackground),
        surface = animateColor(baseScheme.surface),
        onSurface = animateColor(baseScheme.onSurface),
        surfaceVariant = animateColor(baseScheme.surfaceVariant),
        onSurfaceVariant = animateColor(baseScheme.onSurfaceVariant),
        outline = animateColor(baseScheme.outline),
        outlineVariant = animateColor(baseScheme.outlineVariant),
        surfaceContainerLowest = animateColor(baseScheme.surfaceContainerLowest),
        surfaceContainerLow = animateColor(baseScheme.surfaceContainerLow),
        surfaceContainer = animateColor(baseScheme.surfaceContainer),
        surfaceContainerHigh = animateColor(baseScheme.surfaceContainerHigh),
        surfaceContainerHighest = animateColor(baseScheme.surfaceContainerHighest)
    )

    val accentTokens = NotiVaultAccentTokens(
        palette = settings.palette,
        isDark = isDark,
        isRainbow = settings.palette == AppPalette.GOOGLE_RAINBOW,
        accentGradient = accentGradientFor(settings.palette, animatedScheme),
        softSurface = animatedScheme.surfaceContainer,
        cardBackground = animatedScheme.surfaceContainerLow,
        deletedCardBackground = animateColor(if (isDark) animatedScheme.errorContainer.copy(alpha = 0.34f) else animatedScheme.errorContainer.copy(alpha = 0.42f)),
        bubbleBackground = animatedScheme.surfaceContainerHigh,
        pillShadowColor = if (isDark) Color(0x55000000) else Color(0x16000000)
    )

    CompositionLocalProvider(LocalNotiVaultAccent provides accentTokens) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = ExpressiveTypography,
            content = content
        )
    }
}

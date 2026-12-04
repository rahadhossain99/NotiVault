package com.rahathossain.notivault.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppPalette(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val swatchTopHex: Long,
    val swatchBottomLeftHex: Long,
    val swatchBottomRightHex: Long
) {
    DYNAMIC_MATERIAL_YOU(
        id = "dynamic_you",
        displayName = "Material You",
        shortLabel = "You",
        subtitle = "Android 12+ Wallpaper",
        swatchTopHex = 0xFF3E638C,
        swatchBottomLeftHex = 0xFFD2E4FF,
        swatchBottomRightHex = 0xFF28466B
    ),
    GOOGLE_RAINBOW(
        id = "google_rainbow",
        displayName = "Google Prism",
        shortLabel = "Prism",
        subtitle = "Prismatic Expressive",
        swatchTopHex = 0xFF2B63B8,
        swatchBottomLeftHex = 0xFFD7E3FF,
        swatchBottomRightHex = 0xFF1E8E3E
    ),
    NEON_EMERALD(
        id = "neon_emerald",
        displayName = "Neon Emerald",
        shortLabel = "Emerald",
        subtitle = "Calm Botanical Teal",
        swatchTopHex = 0xFF006B5E,
        swatchBottomLeftHex = 0xFFC5EFE6,
        swatchBottomRightHex = 0xFF004F45
    ),
    PIXEL_BLUE(
        id = "pixel_blue",
        displayName = "Pixel Blue",
        shortLabel = "Pixel",
        subtitle = "Classic Google Blue",
        swatchTopHex = 0xFF2860B5,
        swatchBottomLeftHex = 0xFFD6E3FF,
        swatchBottomRightHex = 0xFF174489
    ),
    SUNSET_CORAL(
        id = "sunset_coral",
        displayName = "Sunset Coral",
        shortLabel = "Coral",
        subtitle = "Warm Terracotta Red",
        swatchTopHex = 0xFFB03A31,
        swatchBottomLeftHex = 0xFFFFDAD5,
        swatchBottomRightHex = 0xFF7D2721
    ),
    ROYAL_AMETHYST(
        id = "royal_amethyst",
        displayName = "Royal Amethyst",
        shortLabel = "Violet",
        subtitle = "Refined Iris Violet",
        swatchTopHex = 0xFF6548A8,
        swatchBottomLeftHex = 0xFFE9DDFF,
        swatchBottomRightHex = 0xFF472C82
    );

    companion object {
        fun fromId(id: String?): AppPalette {
            return entries.firstOrNull { it.id == id } ?: DYNAMIC_MATERIAL_YOU
        }
    }
}

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): ThemeMode {
            return entries.firstOrNull { it.id == id } ?: SYSTEM
        }
    }
}

data class ThemeSettings(
    val palette: AppPalette = AppPalette.DYNAMIC_MATERIAL_YOU,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isPureBlack: Boolean = false
)

class ThemePreferencesRepository private constructor(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<ThemeSettings> = _settings.asStateFlow()

    private fun readSettings(): ThemeSettings {
        val palette = AppPalette.fromId(prefs.getString(KEY_PALETTE, AppPalette.DYNAMIC_MATERIAL_YOU.id))
        val rawMode = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.id)
        val legacyPureBlack = rawMode == LEGACY_PURE_BLACK_ID
        val mode = if (legacyPureBlack) ThemeMode.DARK else ThemeMode.fromId(rawMode)
        val pureBlack = if (prefs.contains(KEY_PURE_BLACK)) {
            prefs.getBoolean(KEY_PURE_BLACK, false)
        } else {
            legacyPureBlack
        }
        if (legacyPureBlack) {
            prefs.edit()
                .putString(KEY_THEME_MODE, ThemeMode.DARK.id)
                .putBoolean(KEY_PURE_BLACK, true)
                .apply()
        }
        return ThemeSettings(
            palette = palette,
            themeMode = mode,
            isPureBlack = pureBlack
        )
    }

    fun setPalette(palette: AppPalette) {
        prefs.edit().putString(KEY_PALETTE, palette.id).apply()
        _settings.value = _settings.value.copy(palette = palette)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setPureBlack(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PURE_BLACK, enabled).apply()
        _settings.value = _settings.value.copy(isPureBlack = enabled)
    }

    companion object {
        private const val PREFS_NAME = "notivault_theme_prefs"
        private const val KEY_PALETTE = "selected_palette"
        private const val KEY_THEME_MODE = "selected_theme_mode"
        private const val KEY_PURE_BLACK = "is_pure_black_oled"
        private const val LEGACY_PURE_BLACK_ID = "pure_black"

        @Volatile
        private var INSTANCE: ThemePreferencesRepository? = null

        fun getInstance(context: Context): ThemePreferencesRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThemePreferencesRepository(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}

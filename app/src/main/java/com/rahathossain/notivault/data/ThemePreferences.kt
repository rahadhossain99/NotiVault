package com.rahathossain.notivault.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppPalette(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val previewHex: Long
) {
    DYNAMIC_MATERIAL_YOU(
        id = "dynamic_you",
        displayName = "Material You",
        subtitle = "Android 12+ Wallpaper",
        previewHex = 0xFF5F6368
    ),
    GOOGLE_RAINBOW(
        id = "google_rainbow",
        displayName = "Google Rainbow",
        subtitle = "Prismatic Expressive",
        previewHex = 0xFF4285F4
    ),
    NEON_EMERALD(
        id = "neon_emerald",
        displayName = "Neon Emerald",
        subtitle = "Aura Expressive Teal",
        previewHex = 0xFF00BFA5
    ),
    PIXEL_BLUE(
        id = "pixel_blue",
        displayName = "Pixel Blue",
        subtitle = "Classic Google Blue",
        previewHex = 0xFF1A73E8
    ),
    SUNSET_CORAL(
        id = "sunset_coral",
        displayName = "Sunset Coral",
        subtitle = "Warm Vibrant Red",
        previewHex = 0xFFFF5252
    ),
    ROYAL_AMETHYST(
        id = "royal_amethyst",
        displayName = "Royal Amethyst",
        subtitle = "Deep Vivid Violet",
        previewHex = 0xFF7C4DFF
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
    DARK("dark", "Dark"),
    PURE_BLACK("pure_black", "Black");

    companion object {
        fun fromId(id: String?): ThemeMode {
            return entries.firstOrNull { it.id == id } ?: SYSTEM
        }
    }
}

data class ThemeSettings(
    val palette: AppPalette = AppPalette.DYNAMIC_MATERIAL_YOU,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

class ThemePreferencesRepository private constructor(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<ThemeSettings> = _settings.asStateFlow()

    private fun readSettings(): ThemeSettings {
        val palette = AppPalette.fromId(prefs.getString(KEY_PALETTE, AppPalette.DYNAMIC_MATERIAL_YOU.id))
        val mode = ThemeMode.fromId(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.id))
        return ThemeSettings(palette = palette, themeMode = mode)
    }

    fun setPalette(palette: AppPalette) {
        prefs.edit().putString(KEY_PALETTE, palette.id).apply()
        _settings.value = _settings.value.copy(palette = palette)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    companion object {
        private const val PREFS_NAME = "notivault_theme_prefs"
        private const val KEY_PALETTE = "selected_palette"
        private const val KEY_THEME_MODE = "selected_theme_mode"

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

package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.EdgeGlowStyle
import com.example.data.model.FontPairing
import com.example.data.model.HapticPattern
import com.example.data.model.LockClockStyle
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "universal_theme_studio_prefs"
)

data class StudioPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = true,
    val activeThemeId: String = "theme_liquid_aurora",
    val previousThemeId: String = "theme_liquid_aurora",
    val glassIntensity: Float = 0.72f,
    val scheduledDarkEnabled: Boolean = false,
    val scheduleStartHour: Int = 20,
    val scheduleEndHour: Int = 7,
    val wallpaperRotation: String = "Off",
    val fontPairing: FontPairing = FontPairing.STUDIO_DEFAULT,
    val reducedMotion: Boolean = false,
    val lockClockStyle: LockClockStyle = LockClockStyle.STACKED_EDITORIAL,
    val lockClockScale: Float = 1.0f,
    val lockAccentHex: String = "#3B82F6",
    val aodEdgeGlow: EdgeGlowStyle = EdgeGlowStyle.AURORA_PULSE,
    val aodShowWeather: Boolean = true,
    val aodShowBattery: Boolean = true,
    val activeSoundProfile: String = "Crystal Chime",
    val hapticPattern: HapticPattern = HapticPattern.LIQUID_PULSE,
    val hapticsEnabled: Boolean = true
)

class ThemePreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val PREVIOUS_THEME_ID = stringPreferencesKey("previous_theme_id")
        val GLASS_INTENSITY = floatPreferencesKey("glass_intensity")
        val SCHEDULED_DARK = booleanPreferencesKey("scheduled_dark")
        val SCHEDULE_START_HOUR = intPreferencesKey("schedule_start_hour")
        val SCHEDULE_END_HOUR = intPreferencesKey("schedule_end_hour")
        val WALLPAPER_ROTATION = stringPreferencesKey("wallpaper_rotation")
        val FONT_PAIRING = stringPreferencesKey("font_pairing")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val LOCK_CLOCK_STYLE = stringPreferencesKey("lock_clock_style")
        val LOCK_CLOCK_SCALE = floatPreferencesKey("lock_clock_scale")
        val LOCK_ACCENT_HEX = stringPreferencesKey("lock_accent_hex")
        val AOD_EDGE_GLOW = stringPreferencesKey("aod_edge_glow")
        val AOD_SHOW_WEATHER = booleanPreferencesKey("aod_show_weather")
        val AOD_SHOW_BATTERY = booleanPreferencesKey("aod_show_battery")
        val ACTIVE_SOUND_PROFILE = stringPreferencesKey("active_sound_profile")
        val HAPTIC_PATTERN = stringPreferencesKey("haptic_pattern")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val preferences: Flow<StudioPreferences> = context.studioPrefsDataStore.data.map { prefs ->
        StudioPreferences(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: true,
            activeThemeId = prefs[Keys.ACTIVE_THEME_ID] ?: "theme_liquid_aurora",
            previousThemeId = prefs[Keys.PREVIOUS_THEME_ID] ?: "theme_liquid_aurora",
            glassIntensity = prefs[Keys.GLASS_INTENSITY] ?: 0.72f,
            scheduledDarkEnabled = prefs[Keys.SCHEDULED_DARK] ?: false,
            scheduleStartHour = prefs[Keys.SCHEDULE_START_HOUR] ?: 20,
            scheduleEndHour = prefs[Keys.SCHEDULE_END_HOUR] ?: 7,
            wallpaperRotation = prefs[Keys.WALLPAPER_ROTATION] ?: "Off",
            fontPairing = runCatching {
                FontPairing.valueOf(prefs[Keys.FONT_PAIRING] ?: FontPairing.STUDIO_DEFAULT.name)
            }.getOrDefault(FontPairing.STUDIO_DEFAULT),
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            lockClockStyle = runCatching {
                LockClockStyle.valueOf(prefs[Keys.LOCK_CLOCK_STYLE] ?: LockClockStyle.STACKED_EDITORIAL.name)
            }.getOrDefault(LockClockStyle.STACKED_EDITORIAL),
            lockClockScale = prefs[Keys.LOCK_CLOCK_SCALE] ?: 1.0f,
            lockAccentHex = prefs[Keys.LOCK_ACCENT_HEX] ?: "#3B82F6",
            aodEdgeGlow = runCatching {
                EdgeGlowStyle.valueOf(prefs[Keys.AOD_EDGE_GLOW] ?: EdgeGlowStyle.AURORA_PULSE.name)
            }.getOrDefault(EdgeGlowStyle.AURORA_PULSE),
            aodShowWeather = prefs[Keys.AOD_SHOW_WEATHER] ?: true,
            aodShowBattery = prefs[Keys.AOD_SHOW_BATTERY] ?: true,
            activeSoundProfile = prefs[Keys.ACTIVE_SOUND_PROFILE] ?: "Crystal Chime",
            hapticPattern = runCatching {
                HapticPattern.valueOf(prefs[Keys.HAPTIC_PATTERN] ?: HapticPattern.LIQUID_PULSE.name)
            }.getOrDefault(HapticPattern.LIQUID_PULSE),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.studioPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        context.studioPrefsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun applyTheme(themeId: String, fontPairing: String? = null, soundProfile: String? = null) {
        context.studioPrefsDataStore.edit { prefs ->
            val current = prefs[Keys.ACTIVE_THEME_ID] ?: "theme_liquid_aurora"
            if (current != themeId) {
                prefs[Keys.PREVIOUS_THEME_ID] = current
            }
            prefs[Keys.ACTIVE_THEME_ID] = themeId
            if (fontPairing != null) {
                prefs[Keys.FONT_PAIRING] = fontPairing
            }
            if (soundProfile != null) {
                prefs[Keys.ACTIVE_SOUND_PROFILE] = soundProfile
            }
        }
    }

    suspend fun revertTheme() {
        context.studioPrefsDataStore.edit { prefs ->
            val prev = prefs[Keys.PREVIOUS_THEME_ID] ?: "theme_liquid_aurora"
            val curr = prefs[Keys.ACTIVE_THEME_ID] ?: "theme_liquid_aurora"
            prefs[Keys.ACTIVE_THEME_ID] = prev
            prefs[Keys.PREVIOUS_THEME_ID] = curr
        }
    }

    suspend fun setGlassIntensity(intensity: Float) {
        context.studioPrefsDataStore.edit { it[Keys.GLASS_INTENSITY] = intensity.coerceIn(0.2f, 1.0f) }
    }

    suspend fun setScheduledDark(enabled: Boolean, startHour: Int, endHour: Int) {
        context.studioPrefsDataStore.edit {
            it[Keys.SCHEDULED_DARK] = enabled
            it[Keys.SCHEDULE_START_HOUR] = startHour.coerceIn(0, 23)
            it[Keys.SCHEDULE_END_HOUR] = endHour.coerceIn(0, 23)
        }
    }

    suspend fun setWallpaperRotation(mode: String) {
        context.studioPrefsDataStore.edit { it[Keys.WALLPAPER_ROTATION] = mode }
    }

    suspend fun setFontPairing(pairing: FontPairing) {
        context.studioPrefsDataStore.edit { it[Keys.FONT_PAIRING] = pairing.name }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.studioPrefsDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setLockScreenConfig(
        clockStyle: LockClockStyle,
        scale: Float,
        accentHex: String,
        edgeGlow: EdgeGlowStyle,
        showWeather: Boolean,
        showBattery: Boolean
    ) {
        context.studioPrefsDataStore.edit {
            it[Keys.LOCK_CLOCK_STYLE] = clockStyle.name
            it[Keys.LOCK_CLOCK_SCALE] = scale.coerceIn(0.75f, 1.35f)
            it[Keys.LOCK_ACCENT_HEX] = accentHex
            it[Keys.AOD_EDGE_GLOW] = edgeGlow.name
            it[Keys.AOD_SHOW_WEATHER] = showWeather
            it[Keys.AOD_SHOW_BATTERY] = showBattery
        }
    }

    suspend fun setSoundHapticsConfig(
        soundProfile: String,
        hapticPattern: HapticPattern,
        hapticsEnabled: Boolean
    ) {
        context.studioPrefsDataStore.edit {
            it[Keys.ACTIVE_SOUND_PROFILE] = soundProfile
            it[Keys.HAPTIC_PATTERN] = hapticPattern.name
            it[Keys.HAPTICS_ENABLED] = hapticsEnabled
        }
    }

    suspend fun resetDefaults() {
        context.studioPrefsDataStore.edit { it.clear() }
    }
}

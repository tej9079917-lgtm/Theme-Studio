package com.example.data.local

import com.example.data.model.AppProfileEntity
import com.example.data.model.FontPairing
import com.example.data.model.IconPackEntity
import com.example.data.model.SoundPackEntity
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WallpaperItemEntity
import com.example.data.model.WidgetPresetEntity
import com.example.data.model.WindowsPresetEntity
import kotlinx.coroutines.flow.Flow

class StudioRepository(
    private val dao: StudioDao,
    private val prefsRepo: ThemePreferencesRepository
) {
    val preferences: Flow<StudioPreferences> = prefsRepo.preferences
    val themes: Flow<List<ThemePackageEntity>> = dao.observeThemes()
    val wallpapers: Flow<List<WallpaperItemEntity>> = dao.observeWallpapers()
    val iconPacks: Flow<List<IconPackEntity>> = dao.observeIconPacks()
    val widgets: Flow<List<WidgetPresetEntity>> = dao.observeWidgets()
    val appProfiles: Flow<List<AppProfileEntity>> = dao.observeAppProfiles()
    val windowsPresets: Flow<List<WindowsPresetEntity>> = dao.observeWindowsPresets()
    val soundPacks: Flow<List<SoundPackEntity>> = dao.observeSoundPacks()

    suspend fun ensureSeeded() {
        dao.insertThemesIfMissing(SeedCatalog.defaultThemes)
        dao.insertWallpapersIfMissing(SeedCatalog.defaultWallpapers)
        if (dao.getIconPackCount() == 0) {
            dao.upsertIconPacks(SeedCatalog.defaultIconPacks)
        }
        if (dao.getWidgetCount() == 0) {
            dao.upsertWidgets(SeedCatalog.defaultWidgets)
        }
        if (dao.getAppProfileCount() == 0) {
            dao.upsertAppProfiles(SeedCatalog.defaultAppProfiles)
        }
        dao.insertWindowsPresetsIfMissing(SeedCatalog.defaultWindowsPresets)
    }

    // Theme & Appearance preferences
    suspend fun setThemeMode(mode: ThemeMode) = prefsRepo.setThemeMode(mode)
    suspend fun setDynamicColor(enabled: Boolean) = prefsRepo.setDynamicColorEnabled(enabled)
    suspend fun applyTheme(theme: ThemePackageEntity) {
        dao.setThemeDownloaded(theme.id, true)
        prefsRepo.setDynamicColorEnabled(theme.id == "theme_material_bloom")
        prefsRepo.applyTheme(theme.id, theme.fontPairing, theme.soundProfile)
    }
    suspend fun revertTheme() = prefsRepo.revertTheme()
    suspend fun setGlassIntensity(value: Float) = prefsRepo.setGlassIntensity(value)
    suspend fun setScheduledDark(enabled: Boolean, startHour: Int, endHour: Int) =
        prefsRepo.setScheduledDark(enabled, startHour, endHour)
    suspend fun setWallpaperRotation(mode: String) = prefsRepo.setWallpaperRotation(mode)
    suspend fun setFontPairing(pairing: FontPairing) = prefsRepo.setFontPairing(pairing)
    suspend fun setReducedMotion(enabled: Boolean) = prefsRepo.setReducedMotion(enabled)
    suspend fun setLockScreenConfig(
        clockStyle: com.example.data.model.LockClockStyle,
        scale: Float,
        accentHex: String,
        edgeGlow: com.example.data.model.EdgeGlowStyle,
        showWeather: Boolean,
        showBattery: Boolean
    ) = prefsRepo.setLockScreenConfig(clockStyle, scale, accentHex, edgeGlow, showWeather, showBattery)

    suspend fun setSoundHapticsConfig(
        soundProfile: String,
        hapticPattern: com.example.data.model.HapticPattern,
        hapticsEnabled: Boolean
    ) = prefsRepo.setSoundHapticsConfig(soundProfile, hapticPattern, hapticsEnabled)

    suspend fun resetDefaults() = prefsRepo.resetDefaults()

    // CRUD
    suspend fun saveTheme(theme: ThemePackageEntity) = dao.upsertTheme(theme)
    suspend fun deleteTheme(id: String) = dao.deleteThemeById(id)
    suspend fun toggleThemeFavorite(id: String, current: Boolean) = dao.setThemeFavorite(id, !current)
    suspend fun toggleThemeDownloaded(id: String, current: Boolean) = dao.setThemeDownloaded(id, !current)

    suspend fun saveWallpaper(item: WallpaperItemEntity) = dao.upsertWallpaper(item)
    suspend fun toggleWallpaperFavorite(id: String, current: Boolean) = dao.setWallpaperFavorite(id, !current)
    suspend fun toggleWallpaperDownloaded(id: String, current: Boolean) = dao.setWallpaperDownloaded(id, !current)
    suspend fun deleteWallpaper(id: String) = dao.deleteWallpaperById(id)

    suspend fun saveIconPack(pack: IconPackEntity) = dao.upsertIconPack(pack)
    suspend fun activateIconPack(id: String) = dao.setActiveIconPack(id)

    suspend fun saveWidget(widget: WidgetPresetEntity) = dao.upsertWidget(widget)
    suspend fun deleteWidget(id: String) = dao.deleteWidgetById(id)

    suspend fun saveAppProfile(profile: AppProfileEntity) = dao.upsertAppProfile(profile)

    suspend fun saveWindowsPreset(preset: WindowsPresetEntity) = dao.upsertWindowsPreset(preset)
    suspend fun deleteWindowsPreset(id: String) = dao.deleteWindowsPresetById(id)

    suspend fun saveSoundPack(pack: SoundPackEntity) = dao.upsertSoundPack(pack)
    suspend fun saveSoundPacks(packs: List<SoundPackEntity>) = dao.upsertSoundPacks(packs)
    suspend fun getSoundPackById(id: String): SoundPackEntity? = dao.getSoundPackById(id)
    suspend fun deleteSoundPack(id: String) = dao.deleteSoundPackById(id)
}

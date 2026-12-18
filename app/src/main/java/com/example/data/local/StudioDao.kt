package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.AppProfileEntity
import com.example.data.model.IconPackEntity
import com.example.data.model.SoundPackEntity
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WallpaperItemEntity
import com.example.data.model.WidgetPresetEntity
import com.example.data.model.WindowsPresetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioDao {
    // Themes
    @Query("SELECT * FROM theme_packages ORDER BY isCustom DESC, isTrending DESC, createdAt DESC")
    fun observeThemes(): Flow<List<ThemePackageEntity>>

    @Query("SELECT COUNT(*) FROM theme_packages")
    suspend fun getThemeCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTheme(theme: ThemePackageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThemes(themes: List<ThemePackageEntity>)

    @Query("DELETE FROM theme_packages WHERE id = :id")
    suspend fun deleteThemeById(id: String)

    @Query("UPDATE theme_packages SET isFavorite = :favorite WHERE id = :id")
    suspend fun setThemeFavorite(id: String, favorite: Boolean)

    @Query("UPDATE theme_packages SET isDownloaded = :downloaded WHERE id = :id")
    suspend fun setThemeDownloaded(id: String, downloaded: Boolean)

    // Wallpapers
    @Query("SELECT * FROM wallpaper_items ORDER BY isCustom DESC, isFavorite DESC, createdAt DESC")
    fun observeWallpapers(): Flow<List<WallpaperItemEntity>>

    @Query("SELECT COUNT(*) FROM wallpaper_items")
    suspend fun getWallpaperCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallpaper(item: WallpaperItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallpapers(items: List<WallpaperItemEntity>)

    @Query("UPDATE wallpaper_items SET isFavorite = :favorite WHERE id = :id")
    suspend fun setWallpaperFavorite(id: String, favorite: Boolean)

    @Query("UPDATE wallpaper_items SET isDownloaded = :downloaded WHERE id = :id")
    suspend fun setWallpaperDownloaded(id: String, downloaded: Boolean)

    @Query("DELETE FROM wallpaper_items WHERE id = :id")
    suspend fun deleteWallpaperById(id: String)

    // Icon Packs
    @Query("SELECT * FROM icon_packs ORDER BY isCustom DESC, isActive DESC")
    fun observeIconPacks(): Flow<List<IconPackEntity>>

    @Query("SELECT COUNT(*) FROM icon_packs")
    suspend fun getIconPackCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIconPack(pack: IconPackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIconPacks(packs: List<IconPackEntity>)

    @Query("UPDATE icon_packs SET isActive = (id = :activeId)")
    suspend fun setActiveIconPack(activeId: String)

    // Widget Presets
    @Query("SELECT * FROM widget_presets ORDER BY isPinnedPreview DESC")
    fun observeWidgets(): Flow<List<WidgetPresetEntity>>

    @Query("SELECT COUNT(*) FROM widget_presets")
    suspend fun getWidgetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWidget(widget: WidgetPresetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWidgets(widgets: List<WidgetPresetEntity>)

    @Query("DELETE FROM widget_presets WHERE id = :id")
    suspend fun deleteWidgetById(id: String)

    // App Profiles
    @Query("SELECT * FROM app_profiles ORDER BY appName ASC")
    fun observeAppProfiles(): Flow<List<AppProfileEntity>>

    @Query("SELECT COUNT(*) FROM app_profiles")
    suspend fun getAppProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppProfile(profile: AppProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppProfiles(profiles: List<AppProfileEntity>)

    // Windows Presets
    @Query("SELECT * FROM windows_presets ORDER BY createdAt DESC")
    fun observeWindowsPresets(): Flow<List<WindowsPresetEntity>>

    @Query("SELECT COUNT(*) FROM windows_presets")
    suspend fun getWindowsPresetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWindowsPreset(preset: WindowsPresetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWindowsPresets(presets: List<WindowsPresetEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertThemesIfMissing(themes: List<ThemePackageEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWallpapersIfMissing(items: List<WallpaperItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWindowsPresetsIfMissing(presets: List<WindowsPresetEntity>)

    @Query("DELETE FROM windows_presets WHERE id = :id")
    suspend fun deleteWindowsPresetById(id: String)

    // Custom Sound Packs
    @Query("SELECT * FROM sound_packs ORDER BY createdAt DESC")
    fun observeSoundPacks(): Flow<List<SoundPackEntity>>

    @Query("SELECT * FROM sound_packs WHERE id = :id LIMIT 1")
    suspend fun getSoundPackById(id: String): SoundPackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSoundPack(pack: SoundPackEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSoundPacks(packs: List<SoundPackEntity>)

    @Query("DELETE FROM sound_packs WHERE id = :id")
    suspend fun deleteSoundPackById(id: String)
}

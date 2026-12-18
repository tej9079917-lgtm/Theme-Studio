package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PackageImportResult
import com.example.data.local.StudioDatabase
import com.example.data.local.StudioPreferences
import com.example.data.local.StudioRepository
import com.example.data.local.ThemePackageCodec
import com.example.data.local.ThemePreferencesRepository
import com.example.data.model.AppProfileEntity
import com.example.data.model.EdgeGlowStyle
import com.example.data.model.FontPairing
import com.example.data.model.HapticPattern
import com.example.data.model.IconPackEntity
import com.example.data.model.LockClockStyle
import com.example.data.model.SoundPackEntity
import com.example.data.model.SoundSlot
import com.example.data.model.SoundSynthPreset
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WallpaperAdjustments
import com.example.data.model.WallpaperCategory
import com.example.data.model.WallpaperItemEntity
import com.example.data.model.WallpaperTarget
import com.example.data.model.WidgetPresetEntity
import com.example.data.model.WindowsPresetEntity
import com.example.platform.AndroidCustomizationBridge
import com.example.platform.DeviceCapabilities
import com.example.platform.ImportedAudioSlot
import com.example.platform.ProceduralSpec
import com.example.platform.SoundHapticsEngine
import com.example.platform.SoundPackEngine
import com.example.platform.SoundscapeProfile
import com.example.platform.ThemeBundleImportResult
import com.example.platform.ThemeBundleMetadata
import com.example.platform.ThemeBundleZipEngine
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class StudioUiState(
    val preferences: StudioPreferences = StudioPreferences(),
    val themes: List<ThemePackageEntity> = emptyList(),
    val wallpapers: List<WallpaperItemEntity> = emptyList(),
    val iconPacks: List<IconPackEntity> = emptyList(),
    val widgets: List<WidgetPresetEntity> = emptyList(),
    val appProfiles: List<AppProfileEntity> = emptyList(),
    val windowsPresets: List<WindowsPresetEntity> = emptyList(),
    val soundPacks: List<SoundPackEntity> = emptyList(),
    val isApplyingWallpaper: Boolean = false,
    val isPackingBundle: Boolean = false
) {
    val activeTheme: ThemePackageEntity?
        get() = themes.find { it.id == preferences.activeThemeId } ?: themes.firstOrNull()

    val canRevertTheme: Boolean
        get() = preferences.previousThemeId != preferences.activeThemeId
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = StudioDatabase.getInstance(application)
    private val prefsRepository = ThemePreferencesRepository(application)
    private val repository = StudioRepository(database.studioDao(), prefsRepository)

    val deviceCapabilities: DeviceCapabilities =
        AndroidCustomizationBridge.getDeviceCapabilities(application)

    private val _isApplyingWallpaper = MutableStateFlow(false)
    private val _isPackingBundle = MutableStateFlow(false)
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<StudioUiState> = combine(
        repository.preferences,
        repository.themes,
        repository.wallpapers,
        repository.iconPacks,
        repository.widgets,
        repository.appProfiles,
        repository.windowsPresets,
        repository.soundPacks,
        _isApplyingWallpaper,
        _isPackingBundle
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        StudioUiState(
            preferences = values[0] as StudioPreferences,
            themes = values[1] as List<ThemePackageEntity>,
            wallpapers = values[2] as List<WallpaperItemEntity>,
            iconPacks = values[3] as List<IconPackEntity>,
            widgets = values[4] as List<WidgetPresetEntity>,
            appProfiles = values[5] as List<AppProfileEntity>,
            windowsPresets = values[6] as List<WindowsPresetEntity>,
            soundPacks = values[7] as List<SoundPackEntity>,
            isApplyingWallpaper = values[8] as Boolean,
            isPackingBundle = values[9] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudioUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    // Appearance Controls
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
            emitMessage("Theme mode set to ${mode.label}")
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDynamicColor(enabled)
            emitMessage(if (enabled) "Material You dynamic color enabled" else "Using custom theme palette")
        }
    }

    fun applyTheme(theme: ThemePackageEntity) {
        viewModelScope.launch {
            repository.applyTheme(theme)
            emitMessage("Applied \"${theme.name}\"")
        }
    }

    fun revertTheme() {
        viewModelScope.launch {
            repository.revertTheme()
            emitMessage("Reverted to previous theme")
        }
    }

    fun setGlassIntensity(intensity: Float) {
        viewModelScope.launch { repository.setGlassIntensity(intensity) }
    }

    fun setScheduledDark(enabled: Boolean, startHour: Int, endHour: Int) {
        viewModelScope.launch {
            repository.setScheduledDark(enabled, startHour, endHour)
            emitMessage(if (enabled) "Dark schedule active ($startHour:00–$endHour:00)" else "Dark schedule disabled")
        }
    }

    fun setWallpaperRotation(mode: String) {
        viewModelScope.launch {
            repository.setWallpaperRotation(mode)
            emitMessage("Wallpaper rotation: $mode")
        }
    }

    fun setFontPairing(pairing: FontPairing) {
        viewModelScope.launch {
            repository.setFontPairing(pairing)
            emitMessage("Typography switched to ${pairing.label}")
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedMotion(enabled) }
    }

    fun resetStudioDefaults() {
        viewModelScope.launch {
            repository.resetDefaults()
            emitMessage("Studio appearance settings reset to defaults")
        }
    }

    // Themes CRUD & JSON Import/Export
    fun toggleThemeFavorite(theme: ThemePackageEntity) {
        viewModelScope.launch {
            repository.toggleThemeFavorite(theme.id, theme.isFavorite)
        }
    }

    fun toggleThemeDownload(theme: ThemePackageEntity) {
        viewModelScope.launch {
            repository.toggleThemeDownloaded(theme.id, theme.isDownloaded)
            emitMessage(if (!theme.isDownloaded) "Saved \"${theme.name}\" offline" else "Removed from downloads")
        }
    }

    fun saveCustomTheme(theme: ThemePackageEntity, applyImmediately: Boolean = true) {
        viewModelScope.launch {
            repository.saveTheme(theme)
            if (applyImmediately) {
                repository.applyTheme(theme)
                emitMessage("Saved & applied \"${theme.name}\"")
            } else {
                emitMessage("Saved \"${theme.name}\" to My Creations")
            }
        }
    }

    fun deleteCustomTheme(theme: ThemePackageEntity) {
        viewModelScope.launch {
            repository.deleteTheme(theme.id)
            emitMessage("Deleted \"${theme.name}\"")
        }
    }

    fun exportThemeJson(theme: ThemePackageEntity) {
        val json = ThemePackageCodec.exportThemeToJson(theme)
        val safeName = theme.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val result = AndroidCustomizationBridge.shareTextFile(
            context = getApplication(),
            fileName = "${safeName.ifBlank { "theme" }}.uts.json",
            content = json,
            mimeType = "application/json"
        )
        result.onSuccess { emitMessage("Ready to share ${theme.name}.uts.json") }
            .onFailure { emitMessage("Export failed: ${it.localizedMessage}") }
    }

    fun exportFullBackup() {
        val themes = uiState.value.themes
        val json = ThemePackageCodec.exportAllThemesBackup(themes)
        val result = AndroidCustomizationBridge.shareTextFile(
            context = getApplication(),
            fileName = "universal_theme_studio_backup.json",
            content = json,
            mimeType = "application/json"
        )
        result.onSuccess { emitMessage("Exported backup (${themes.size} themes)") }
            .onFailure { emitMessage("Backup failed: ${it.localizedMessage}") }
    }

    fun importThemeJson(rawJson: String): PackageImportResult {
        val parsed = ThemePackageCodec.validateAndImportThemeJson(rawJson)
        if (parsed is PackageImportResult.Success) {
            viewModelScope.launch {
                repository.saveTheme(parsed.theme)
                repository.applyTheme(parsed.theme)
                emitMessage("Imported \"${parsed.theme.name}\" • ${parsed.scanSummary}")
            }
        } else if (parsed is PackageImportResult.Error) {
            emitMessage(parsed.reason)
        }
        return parsed
    }

    fun exportThemeBundleZip(
        selectedThemes: List<ThemePackageEntity>,
        bundleName: String,
        author: String,
        notes: String,
        selectedSoundPack: SoundPackEntity? = null
    ) {
        if (selectedThemes.isEmpty()) {
            emitMessage("Select at least one theme to bundle into a ZIP.")
            return
        }
        viewModelScope.launch {
            _isPackingBundle.value = true
            val allPacks = uiState.value.soundPacks
            val linkedPackIds = selectedThemes.mapNotNull { it.soundPackId.takeIf(String::isNotBlank) }.toSet()
            val attachedPacks = buildList {
                if (selectedSoundPack != null) add(selectedSoundPack)
                allPacks.filter { it.id in linkedPackIds }.forEach { add(it) }
            }.distinctBy { it.id }

            val result = ThemeBundleZipEngine.exportAndShareBundleZip(
                context = getApplication(),
                themes = selectedThemes,
                metadata = ThemeBundleMetadata(
                    bundleName = bundleName,
                    author = author,
                    notes = notes
                ),
                attachedSoundPacks = attachedPacks
            )
            _isPackingBundle.value = false
            result.onSuccess { emitMessage(it) }
                .onFailure { emitMessage("ZIP bundle failed: ${it.localizedMessage ?: "Export error"}") }
        }
    }

    fun importThemeBundleZip(
        uri: Uri,
        onComplete: (ThemeBundleImportResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isPackingBundle.value = true
            val result = ThemeBundleZipEngine.importBundleZipFromUri(getApplication(), uri)
            if (result is ThemeBundleImportResult.Success) {
                result.importedThemes.forEach { theme ->
                    repository.saveTheme(theme)
                }
                if (result.importedSoundPacks.isNotEmpty()) {
                    repository.saveSoundPacks(result.importedSoundPacks)
                }
                result.importedThemes.firstOrNull()?.let { repository.applyTheme(it) }
                emitMessage(result.summary)
            } else if (result is ThemeBundleImportResult.Error) {
                emitMessage(result.reason)
            }
            _isPackingBundle.value = false
            onComplete(result)
        }
    }

    // Wallpapers
    fun toggleWallpaperFavorite(item: WallpaperItemEntity) {
        viewModelScope.launch {
            repository.toggleWallpaperFavorite(item.id, item.isFavorite)
        }
    }

    fun toggleWallpaperDownload(item: WallpaperItemEntity) {
        viewModelScope.launch {
            repository.toggleWallpaperDownloaded(item.id, item.isDownloaded)
            emitMessage(if (!item.isDownloaded) "Saved \"${item.title}\" offline" else "Removed from offline library")
        }
    }

    fun importPhotoWallpaper(uriString: String, title: String = "Imported Studio Photo") {
        viewModelScope.launch {
            val active = uiState.value.activeTheme
            val item = WallpaperItemEntity(
                id = "wp_custom_${UUID.randomUUID().toString().take(8)}",
                title = title,
                category = WallpaperCategory.PHOTOGRAPHY.name,
                resolutionLabel = "Device Photo",
                assetKey = "uri:$uriString",
                accentHex = active?.primaryHex ?: "#3B82F6",
                secondaryHex = active?.secondaryHex ?: "#7C5CFF",
                isFavorite = true,
                isDownloaded = true,
                isCustom = true
            )
            repository.saveWallpaper(item)
            emitMessage("Added photo to Wallpaper Studio")
        }
    }

    fun saveWallpaperEdits(item: WallpaperItemEntity, adjustments: WallpaperAdjustments) {
        viewModelScope.launch {
            repository.saveWallpaper(
                item.copy(
                    blurRadius = adjustments.blurRadius,
                    brightness = adjustments.brightness,
                    contrast = adjustments.contrast,
                    saturation = adjustments.saturation,
                    overlayText = adjustments.overlayText,
                    isDownloaded = true
                )
            )
            emitMessage("Saved edits for \"${item.title}\"")
        }
    }

    fun applyWallpaper(item: WallpaperItemEntity, adjustments: WallpaperAdjustments, target: WallpaperTarget) {
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            val result = AndroidCustomizationBridge.applyWallpaper(
                context = getApplication(),
                wallpaper = item,
                adjustments = adjustments,
                target = target
            )
            _isApplyingWallpaper.value = false
            result.onSuccess { msg ->
                repository.saveWallpaper(item.copy(isDownloaded = true))
                emitMessage(msg)
            }.onFailure { err ->
                emitMessage("Could not apply wallpaper: ${err.localizedMessage ?: "Permission or OS limit"}")
            }
        }
    }

    // Icon Packs
    fun saveIconPack(pack: IconPackEntity, activate: Boolean = true) {
        viewModelScope.launch {
            repository.saveIconPack(pack)
            if (activate) {
                repository.activateIconPack(pack.id)
            }
            emitMessage("Saved icon pack \"${pack.name}\"")
        }
    }

    fun activateIconPack(pack: IconPackEntity) {
        viewModelScope.launch {
            repository.activateIconPack(pack.id)
            emitMessage("Activated icon pack \"${pack.name}\"")
        }
    }

    // Widgets
    fun saveWidgetPreset(widget: WidgetPresetEntity) {
        viewModelScope.launch {
            repository.saveWidget(widget)
            emitMessage("Saved widget \"${widget.name}\"")
        }
    }

    fun deleteWidgetPreset(widget: WidgetPresetEntity) {
        viewModelScope.launch {
            repository.deleteWidget(widget.id)
            emitMessage("Deleted widget \"${widget.name}\"")
        }
    }

    // App Customization & Pinned Shortcuts
    fun saveAppProfile(profile: AppProfileEntity) {
        viewModelScope.launch {
            repository.saveAppProfile(profile)
            emitMessage("Updated profile for ${profile.appName}")
        }
    }

    fun pinShortcutForProfile(profile: AppProfileEntity) {
        val result = AndroidCustomizationBridge.pinCustomAppShortcut(getApplication(), profile)
        result.onSuccess { emitMessage(it) }
            .onFailure { emitMessage(it.localizedMessage ?: "Launcher does not support pinned shortcuts") }
    }

    // Windows Studio
    fun saveWindowsPreset(preset: WindowsPresetEntity) {
        viewModelScope.launch {
            repository.saveWindowsPreset(preset)
            emitMessage("Saved Windows preset \"${preset.name}\"")
        }
    }

    fun exportWindowsThemeFile(preset: WindowsPresetEntity) {
        val ini = ThemePackageCodec.generateWindowsThemeIni(preset)
        val safeName = preset.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val result = AndroidCustomizationBridge.shareTextFile(
            context = getApplication(),
            fileName = "${safeName.ifBlank { "studio" }}.theme",
            content = ini,
            mimeType = "text/plain"
        )
        result.onSuccess { emitMessage("Ready to share ${safeName}.theme for Windows 10/11") }
            .onFailure { emitMessage("Export failed: ${it.localizedMessage}") }
    }

    fun openAndroidSettings(action: String) {
        AndroidCustomizationBridge.openSystemSettings(getApplication(), action)
    }

    // Lock Screen & AOD Studio
    fun saveLockScreenConfig(
        clockStyle: LockClockStyle,
        clockScale: Float,
        accentHex: String,
        edgeGlow: EdgeGlowStyle,
        showWeather: Boolean,
        showBattery: Boolean
    ) {
        viewModelScope.launch {
            repository.setLockScreenConfig(
                clockStyle = clockStyle,
                scale = clockScale,
                accentHex = accentHex,
                edgeGlow = edgeGlow,
                showWeather = showWeather,
                showBattery = showBattery
            )
            emitMessage("Saved Lock Screen & AOD style (${clockStyle.label})")
        }
    }

    fun applyActiveThemeLockWallpaper() {
        val active = uiState.value.activeTheme ?: return
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            val syntheticItem = WallpaperItemEntity(
                id = "lock_bg_${active.id}",
                title = "${active.name} Lock Screen",
                category = WallpaperCategory.ABSTRACT.name,
                resolutionLabel = "4K Lock Backdrop",
                assetKey = active.wallpaperKey,
                accentHex = active.primaryHex,
                secondaryHex = active.secondaryHex
            )
            val result = AndroidCustomizationBridge.applyWallpaper(
                context = getApplication(),
                wallpaper = syntheticItem,
                adjustments = WallpaperAdjustments(),
                target = WallpaperTarget.LOCK
            )
            _isApplyingWallpaper.value = false
            result.onSuccess { emitMessage(it) }
                .onFailure { emitMessage("Could not apply lock wallpaper: ${it.localizedMessage ?: "OS limit"}") }
        }
    }

    // Live Procedural Wallpaper Maker
    fun saveProceduralWallpaper(title: String, spec: ProceduralSpec) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank { spec.engine.label }
            val item = WallpaperItemEntity(
                id = "wp_gen_${UUID.randomUUID().toString().take(8)}",
                title = cleanTitle,
                category = WallpaperCategory.ABSTRACT.name,
                resolutionLabel = "1080×2340 Procedural",
                assetKey = spec.encodeAssetKey(),
                accentHex = spec.color1Hex,
                secondaryHex = spec.color2Hex,
                isFavorite = true,
                isDownloaded = true,
                isCustom = true
            )
            repository.saveWallpaper(item)
            emitMessage("Saved \"$cleanTitle\" to Wallpaper Studio")
        }
    }

    fun applyProceduralWallpaper(title: String, spec: ProceduralSpec, target: WallpaperTarget) {
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            val cleanTitle = title.trim().ifBlank { spec.engine.label }
            val result = AndroidCustomizationBridge.applyProceduralWallpaper(
                context = getApplication(),
                title = cleanTitle,
                spec = spec,
                target = target
            )
            _isApplyingWallpaper.value = false
            result.onSuccess { emitMessage(it) }
                .onFailure { emitMessage("Could not apply wallpaper: ${it.localizedMessage ?: "OS limit"}") }
        }
    }

    fun exportProceduralPng(title: String, spec: ProceduralSpec) {
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            val cleanTitle = title.trim().ifBlank { spec.engine.label }
            val result = AndroidCustomizationBridge.exportProceduralPng(
                context = getApplication(),
                title = cleanTitle,
                spec = spec
            )
            _isApplyingWallpaper.value = false
            result.onSuccess { emitMessage(it) }
                .onFailure { emitMessage("PNG export failed: ${it.localizedMessage}") }
        }
    }

    // Soundscape & Haptics Engine
    fun previewSoundscape(profile: SoundscapeProfile, hapticPattern: HapticPattern) {
        viewModelScope.launch {
            val hapticsOn = uiState.value.preferences.hapticsEnabled
            SoundHapticsEngine.playSoundscape(
                context = getApplication(),
                profile = profile,
                withHaptics = hapticsOn,
                overrideHaptic = hapticPattern
            )
        }
    }

    fun previewThemeSound(soundProfileName: String) {
        viewModelScope.launch {
            val profile = SoundHapticsEngine.findByNameOrDefault(soundProfileName)
            val prefs = uiState.value.preferences
            SoundHapticsEngine.playSoundscape(
                context = getApplication(),
                profile = profile,
                withHaptics = prefs.hapticsEnabled,
                overrideHaptic = profile.recommendedHaptic
            )
            emitMessage("Playing \"${profile.name}\" • ${profile.recommendedHaptic.label}")
        }
    }

    fun previewHaptic(pattern: HapticPattern) {
        SoundHapticsEngine.triggerHaptic(getApplication(), pattern)
    }

    fun saveSoundHapticsConfig(soundProfile: String, hapticPattern: HapticPattern, hapticsEnabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundHapticsConfig(soundProfile, hapticPattern, hapticsEnabled)
            emitMessage("Soundscape set to $soundProfile (${hapticPattern.label})")
        }
    }

    // Custom Sound Pack Generator
    fun previewSynthSoundSlot(
        preset: SoundSynthPreset,
        slot: SoundSlot,
        pitchMultiplier: Float,
        decaySpeed: Float
    ) {
        viewModelScope.launch {
            SoundPackEngine.playSynthPreview(preset, slot, pitchMultiplier, decaySpeed)
        }
    }

    fun previewSoundFile(filePath: String) {
        viewModelScope.launch {
            SoundPackEngine.playAudioFile(filePath)
                .onFailure { emitMessage("Audio preview failed: ${it.localizedMessage ?: "Unavailable"}") }
        }
    }

    fun importSlotAudioFile(
        slot: SoundSlot,
        uri: Uri,
        onImported: (ImportedAudioSlot) -> Unit
    ) {
        viewModelScope.launch {
            SoundPackEngine.importAudioUriToStaging(getApplication(), slot, uri)
                .onSuccess { imported ->
                    onImported(imported)
                    emitMessage("Loaded ${imported.displayLabel} into ${slot.label}")
                }
                .onFailure { err ->
                    emitMessage(err.localizedMessage ?: "Could not import audio file")
                }
        }
    }

    fun saveCustomSoundPack(
        packName: String,
        preset: SoundSynthPreset,
        pitchMultiplier: Float,
        decaySpeed: Float,
        importedNotif: ImportedAudioSlot?,
        importedRingtone: ImportedAudioSlot?,
        importedClick: ImportedAudioSlot?,
        onSaved: (SoundPackEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            SoundPackEngine.buildAndPersistSoundPackFiles(
                context = getApplication(),
                packName = packName,
                preset = preset,
                pitchMultiplier = pitchMultiplier,
                decaySpeed = decaySpeed,
                importedNotif = importedNotif,
                importedRingtone = importedRingtone,
                importedClick = importedClick
            ).onSuccess { pack ->
                repository.saveSoundPack(pack)
                emitMessage("Saved sound pack \"${pack.name}\" (Notification, Ringtone & UI Click)")
                onSaved(pack)
            }.onFailure { err ->
                emitMessage("Sound pack build failed: ${err.localizedMessage ?: "Error"}")
            }
        }
    }

    fun exportStandaloneSoundPackZip(pack: SoundPackEntity) {
        viewModelScope.launch {
            SoundPackEngine.exportStandaloneSoundPackZip(getApplication(), pack)
                .onSuccess { emitMessage(it) }
                .onFailure { emitMessage("Sound pack export failed: ${it.localizedMessage}") }
        }
    }

    fun deleteSoundPack(pack: SoundPackEntity) {
        viewModelScope.launch {
            SoundPackEngine.deletePackFiles(getApplication(), pack.id)
            repository.deleteSoundPack(pack.id)
            emitMessage("Deleted sound pack \"${pack.name}\"")
        }
    }
}

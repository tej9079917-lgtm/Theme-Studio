package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ThemeMode(val label: String) {
    SYSTEM("System Sync"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED Black")
}

enum class ThemeCategory(val label: String) {
    ALL("All"),
    VAPORWAVE("Vaporwave"),
    LUXURY_GOLD("Luxury Gold"),
    PASTEL_KAWAII("Pastel Kawaii"),
    COMPLETE("Complete"),
    AMOLED("AMOLED"),
    MATERIAL_YOU("Material You"),
    IOS_INSPIRED("iOS Inspired"),
    WINDOWS_11("Windows 11"),
    GAMING("Gaming"),
    ANIME("Anime"),
    MINIMALIST("Minimalist"),
    NATURE("Nature"),
    CYBERPUNK("Cyberpunk"),
    GLASSMORPHISM("Glassmorphism"),
    THREE_D("3D"),
    CUSTOM("Custom")
}

enum class ProceduralEngine(val label: String) {
    AURORA_MESH("Aurora Mesh"),
    VAPORWAVE_GRID("Vaporwave Grid"),
    LUXURY_FACETS("Luxury Facets"),
    PASTEL_BOKEH("Pastel Bokeh"),
    TOPO_WAVES("Topo Waves"),
    AMOLED_PRISM("AMOLED Prism")
}

enum class LockClockStyle(val label: String) {
    STACKED_EDITORIAL("Stacked"),
    LIQUID_PILL("Liquid Pill"),
    RETRO_MONO("Retro Mono"),
    ANALOG_RING("Analog Ring"),
    SPATIAL_BOLD("Spatial Bold")
}

enum class EdgeGlowStyle(val label: String) {
    AURORA_PULSE("Aurora Pulse"),
    NEON_EDGE("Neon Edge"),
    GOLD_SHIMMER("Gold Shimmer"),
    SOFT_BREATH("Soft Breath"),
    NONE("None")
}

enum class HapticPattern(val label: String, val subtitle: String) {
    CRISP_TICK("Crisp Tick", "Sharp micro-click for minimalist & mono themes"),
    LIQUID_PULSE("Liquid Pulse", "Smooth twin pulse for glassmorphism & aurora"),
    DOUBLE_TAP("Double Tap", "Energetic tactile double beat for gaming & retro"),
    SOFT_BREATH("Soft Breath", "Gentle fade swell for pastel & nature themes"),
    CYBER_BURST("Cyber Burst", "Triple rhythmic synth haptic for cyberpunk")
}

enum class SoundSlot(val key: String, val label: String, val fileStem: String) {
    NOTIFICATION("notification", "Notification", "notification"),
    RINGTONE("ringtone", "Ringtone", "ringtone"),
    UI_CLICK("ui_click", "UI Click", "ui_click")
}

enum class SoundSynthPreset(
    val label: String,
    val subtitle: String,
    val notifNotesHz: List<Double>,
    val ringtoneNotesHz: List<Double>,
    val clickHz: Double,
    val harmonicRichness: Double
) {
    CRYSTAL_GLASS(
        label = "Crystal Glass",
        subtitle = "Pure shimmering bell harmonics",
        notifNotesHz = listOf(880.0, 1174.66, 1567.98),
        ringtoneNotesHz = listOf(587.33, 880.0, 1174.66, 1318.51, 1174.66, 880.0, 1567.98, 1760.0),
        clickHz = 1480.0,
        harmonicRichness = 0.35
    ),
    VAPORWAVE_SYNTH(
        label = "Retro Synth",
        subtitle = "Warm neon 80s arpeggio tones",
        notifNotesHz = listOf(523.25, 659.25, 987.77),
        ringtoneNotesHz = listOf(440.0, 523.25, 659.25, 783.99, 659.25, 523.25, 783.99, 1046.5),
        clickHz = 920.0,
        harmonicRichness = 0.65
    ),
    LUXURY_GOLD(
        label = "Velvet Gold",
        subtitle = "Deep warm chime resonance",
        notifNotesHz = listOf(440.0, 554.37, 659.25),
        ringtoneNotesHz = listOf(329.63, 440.0, 554.37, 659.25, 880.0, 659.25, 554.37, 440.0),
        clickHz = 760.0,
        harmonicRichness = 0.25
    ),
    KAWAII_PLUCK(
        label = "Kawaii Pluck",
        subtitle = "Playful pastel music-box notes",
        notifNotesHz = listOf(1046.5, 1318.51, 1567.98),
        ringtoneNotesHz = listOf(783.99, 1046.5, 1318.51, 1567.98, 1318.51, 1567.98, 1760.0, 2093.0),
        clickHz = 1680.0,
        harmonicRichness = 0.42
    ),
    CYBER_PING(
        label = "Cyber Ping",
        subtitle = "Crisp futuristic HUD signals",
        notifNotesHz = listOf(698.46, 1046.5, 1396.91),
        ringtoneNotesHz = listOf(523.25, 783.99, 1046.5, 1396.91, 1046.5, 783.99, 1567.98, 1396.91),
        clickHz = 1920.0,
        harmonicRichness = 0.72
    ),
    ZEN_DROP(
        label = "Zen Drop",
        subtitle = "Minimal organic water-drop clicks",
        notifNotesHz = listOf(587.33, 739.99, 880.0),
        ringtoneNotesHz = listOf(440.0, 587.33, 739.99, 880.0, 739.99, 587.33, 739.99, 880.0),
        clickHz = 1120.0,
        harmonicRichness = 0.18
    )
}

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    ULTRA_HD("4K & 8K"),
    AMOLED("AMOLED"),
    ABSTRACT("Abstract"),
    NATURE("Nature"),
    CARS("Cars"),
    ANIME("Anime"),
    GAMING("Movies & Games"),
    SPACE("Space"),
    ARCHITECTURE("Architecture"),
    MINIMALIST("Minimalist"),
    PHOTOGRAPHY("Photography"),
    LIVE("Live"),
    AI_GENERATED("AI Concepts")
}

enum class WallpaperTarget(val label: String) {
    HOME("Home Screen"),
    LOCK("Lock Screen"),
    BOTH("Home & Lock")
}

enum class IconShape(val label: String, val tagline: String) {
    SQUIRCLE("Squircle", "Continuous superellipse"),
    TEARDROP("Teardrop", "Pointed corner drop"),
    CYLINDER("Cylinder", "Sleek stadium capsule"),
    LEAF("Leaf", "Organic twin-corner"),
    PEBBLE("Pebble", "Asymmetric river stone"),
    HEXAGON("Hexagon", "Soft 6-sided prism"),
    CIRCLE("Circle", "Classic full round"),
    ROUNDED("Rounded", "Balanced soft corners"),
    SQUARE("Square", "Crisp architectural frame")
}

enum class IconStyle(val label: String) {
    GLASS("Liquid Glass"),
    NEON("Neon Glow"),
    THREE_D("3D Depth"),
    MINIMALIST("Minimalist"),
    TRANSPARENT("Transparent")
}

enum class WidgetType(val label: String) {
    CLOCK("Clock"),
    CALENDAR("Calendar"),
    WEATHER("Weather"),
    BATTERY("Battery"),
    MUSIC("Music Player"),
    PHOTO("Photo Frame"),
    NOTES("Quick Notes"),
    SYSTEM_INFO("System Info"),
    CUSTOM_TEXT("Custom Text"),
    TRANSPARENT("Transparent")
}

enum class AppCategory(val label: String) {
    ALL("All"),
    SOCIAL("Social Media"),
    COMMUNICATION("Communication"),
    ENTERTAINMENT("Entertainment"),
    PRODUCTIVITY("Productivity"),
    GAMING("Gaming")
}

enum class FontPairing(val label: String) {
    STUDIO_DEFAULT("Outfit + Jakarta"),
    EDITORIAL("Modern Serif"),
    TECH_MONO("JetBrains Tech")
}

data class WallpaperAdjustments(
    val blurRadius: Float = 0f,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val tintHex: String = "#00000000",
    val tintAlpha: Float = 0f,
    val overlayText: String = "",
    val gradientEnabled: Boolean = false
)

@Entity(tableName = "theme_packages")
data class ThemePackageEntity(
    @PrimaryKey val id: String,
    val name: String,
    val creator: String,
    val description: String,
    val category: String,
    val platforms: String, // e.g., "Android 12+ • Windows 11"
    val primaryHex: String,
    val secondaryHex: String,
    val tertiaryHex: String,
    val lightBgHex: String,
    val darkBgHex: String,
    val wallpaperKey: String,
    val iconShape: String,
    val iconStyle: String,
    val widgetPresetId: String,
    val fontPairing: String,
    val soundProfile: String,
    val compatibilityNotes: String,
    val installSteps: String,
    val rating: Float = 4.8f,
    val isDownloaded: Boolean = false,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val isTrending: Boolean = false,
    val version: String = "1.0.0",
    val glassBlurIntensity: Float = 0.55f,
    val glassOpacity: Float = 0.72f,
    val soundPackId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallpaper_items")
data class WallpaperItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val resolutionLabel: String,
    val assetKey: String, // drawable key or "proc:<key>" or "uri:<contentUri>"
    val accentHex: String,
    val secondaryHex: String,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val isCustom: Boolean = false,
    val blurRadius: Float = 0f,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val overlayText: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "icon_packs")
data class IconPackEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shape: String,
    val style: String,
    val primaryHex: String,
    val secondaryHex: String,
    val cornerPercent: Int = 28,
    val scalePercent: Int = 92,
    val customImageUri: String = "",
    val isCustom: Boolean = false,
    val isActive: Boolean = false
)

@Entity(tableName = "widget_presets")
data class WidgetPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val widgetType: String,
    val sizeLabel: String, // "2x2", "4x2", "4x4"
    val accentHex: String,
    val glassAlpha: Float = 0.28f,
    val cornerDp: Int = 24,
    val customText: String = "Focus & Create",
    val isTransparent: Boolean = false,
    val isPinnedPreview: Boolean = true
)

@Entity(tableName = "app_profiles")
data class AppProfileEntity(
    @PrimaryKey val id: String,
    val appName: String,
    val packageName: String,
    val category: String,
    val customLabel: String,
    val accentHex: String,
    val iconShape: String,
    val iconStyle: String,
    val notificationTone: String,
    val profileThemeName: String,
    val autoSwitchEnabled: Boolean = true
)

@Entity(tableName = "windows_presets")
data class WindowsPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val targetOs: String, // "Windows 11 24H2" / "Windows 10/11"
    val systemDarkMode: Boolean,
    val appDarkMode: Boolean,
    val accentHex: String,
    val transparencyMica: Boolean,
    val taskbarCenter: Boolean,
    val cursorScheme: String,
    val soundScheme: String,
    val multiMonitorMode: String,
    val wallpaperTitle: String,
    val screensaver: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sound_packs")
data class SoundPackEntity(
    @PrimaryKey val id: String,
    val name: String,
    val creator: String = "You",
    val synthPreset: String = SoundSynthPreset.CRYSTAL_GLASS.name,
    val pitchMultiplier: Float = 1.0f,
    val decaySpeed: Float = 1.0f,
    val notificationPath: String = "",
    val notificationSource: String = "Synth",
    val ringtonePath: String = "",
    val ringtoneSource: String = "Synth",
    val uiClickPath: String = "",
    val uiClickSource: String = "Synth",
    val createdAt: Long = System.currentTimeMillis()
)

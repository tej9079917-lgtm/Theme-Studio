package com.example.data.local

import android.graphics.Color as AndroidColor
import com.example.data.model.FontPairing
import com.example.data.model.IconShape
import com.example.data.model.IconStyle
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WindowsPresetEntity
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

sealed interface PackageImportResult {
    data class Success(val theme: ThemePackageEntity, val scanSummary: String) : PackageImportResult
    data class Error(val reason: String) : PackageImportResult
}

object ThemePackageCodec {

    private const val FORMAT_IDENTIFIER = "universal-theme-studio-package"
    private const val CURRENT_SCHEMA_VERSION = 1
    private val HEX_REGEX = Regex("^#[0-9A-Fa-f]{6}$")

    fun exportThemeToJson(theme: ThemePackageEntity): String {
        val root = JSONObject().apply {
            put("format", FORMAT_IDENTIFIER)
            put("schemaVersion", CURRENT_SCHEMA_VERSION)
            put("id", theme.id)
            put("name", theme.name)
            put("creator", theme.creator)
            put("description", theme.description)
            put("category", theme.category)
            put("platforms", theme.platforms)
            put("version", theme.version)
            put("palette", JSONObject().apply {
                put("primary", theme.primaryHex)
                put("secondary", theme.secondaryHex)
                put("tertiary", theme.tertiaryHex)
                put("lightBackground", theme.lightBgHex)
                put("darkBackground", theme.darkBgHex)
            })
            put("components", JSONObject().apply {
                put("wallpaperKey", theme.wallpaperKey)
                put("iconShape", theme.iconShape)
                put("iconStyle", theme.iconStyle)
                put("widgetPresetId", theme.widgetPresetId)
                put("fontPairing", theme.fontPairing)
                put("soundProfile", theme.soundProfile)
                put("soundPackId", theme.soundPackId)
            })
            put("liquidGlass", JSONObject().apply {
                put("blurIntensity", theme.glassBlurIntensity.coerceIn(0f, 1f).toDouble())
                put("frostedOpacity", theme.glassOpacity.coerceIn(0.25f, 0.95f).toDouble())
            })
            put("compatibilityNotes", theme.compatibilityNotes)
            put("installSteps", theme.installSteps)
        }
        return root.toString(2)
    }

    fun exportAllThemesBackup(themes: List<ThemePackageEntity>): String {
        val array = JSONArray()
        themes.forEach { array.put(JSONObject(exportThemeToJson(it))) }
        return JSONObject().apply {
            put("format", "universal-theme-studio-backup")
            put("schemaVersion", CURRENT_SCHEMA_VERSION)
            put("count", themes.size)
            put("themes", array)
        }.toString(2)
    }

    fun validateAndImportThemeJson(rawJson: String): PackageImportResult {
        if (rawJson.length > 64_000) {
            return PackageImportResult.Error("Package rejected: exceeds 64 KB safety limit.")
        }
        val lowered = rawJson.lowercase()
        if (lowered.contains("<script") || lowered.contains("javascript:") || lowered.contains(".dex") || lowered.contains(".so")) {
            return PackageImportResult.Error("Security scan blocked unsafe content inside package.")
        }
        return try {
            val obj = JSONObject(rawJson)
            val format = obj.optString("format", "")
            if (format != FORMAT_IDENTIFIER) {
                return PackageImportResult.Error("Unrecognized package format. Expected '$FORMAT_IDENTIFIER'.")
            }
            val version = obj.optInt("schemaVersion", -1)
            if (version != CURRENT_SCHEMA_VERSION) {
                return PackageImportResult.Error("Unsupported schemaVersion ($version).")
            }
            val name = obj.optString("name", "").trim().take(48)
            if (name.isBlank()) {
                return PackageImportResult.Error("Theme name is missing.")
            }
            val palette = obj.optJSONObject("palette")
                ?: return PackageImportResult.Error("Missing palette block.")
            val primary = sanitizeHex(palette.optString("primary"), "#3B82F6")
            val secondary = sanitizeHex(palette.optString("secondary"), "#7C5CFF")
            val tertiary = sanitizeHex(palette.optString("tertiary"), "#06D6A0")
            val lightBg = sanitizeHex(palette.optString("lightBackground"), "#F4F7FC")
            val darkBg = sanitizeHex(palette.optString("darkBackground"), "#0A0E1A")

            val components = obj.optJSONObject("components")
            val rawCategory = obj.optString("category", ThemeCategory.CUSTOM.name)
            val safeCategory = runCatching { ThemeCategory.valueOf(rawCategory).name }
                .getOrDefault(ThemeCategory.CUSTOM.name)
            val safeIconShape = runCatching {
                IconShape.valueOf(components?.optString("iconShape") ?: IconShape.SQUIRCLE.name).name
            }.getOrDefault(IconShape.SQUIRCLE.name)
            val safeIconStyle = runCatching {
                IconStyle.valueOf(components?.optString("iconStyle") ?: IconStyle.GLASS.name).name
            }.getOrDefault(IconStyle.GLASS.name)
            val safeFont = runCatching {
                FontPairing.valueOf(components?.optString("fontPairing") ?: FontPairing.STUDIO_DEFAULT.name).name
            }.getOrDefault(FontPairing.STUDIO_DEFAULT.name)

            val glassObj = obj.optJSONObject("liquidGlass")
            val safeBlur = (glassObj?.optDouble("blurIntensity", 0.55) ?: 0.55).toFloat().coerceIn(0f, 1f)
            val safeOpacity = (glassObj?.optDouble("frostedOpacity", 0.72) ?: 0.72).toFloat().coerceIn(0.25f, 0.95f)
            val safeSoundPackId = components?.optString("soundPackId", "")?.take(64).orEmpty()

            val theme = ThemePackageEntity(
                id = "imported_${UUID.randomUUID().toString().take(8)}",
                name = name,
                creator = obj.optString("creator", "Imported Package").take(40),
                description = obj.optString("description", "Validated and imported local theme package.").take(240),
                category = safeCategory,
                platforms = obj.optString("platforms", "Android • Windows 11").take(60),
                primaryHex = primary,
                secondaryHex = secondary,
                tertiaryHex = tertiary,
                lightBgHex = lightBg,
                darkBgHex = darkBg,
                wallpaperKey = sanitizeWallpaperKey(components?.optString("wallpaperKey") ?: "draw:liquid_aurora"),
                iconShape = safeIconShape,
                iconStyle = safeIconStyle,
                widgetPresetId = components?.optString("widgetPresetId", "widget_clock_glass") ?: "widget_clock_glass",
                fontPairing = safeFont,
                soundProfile = components?.optString("soundProfile", "Crystal Chime")?.take(40) ?: "Crystal Chime",
                compatibilityNotes = obj.optString("compatibilityNotes", "Verified by Universal Theme Studio package scanner.").take(200),
                installSteps = obj.optString("installSteps", "Tap Apply to activate immediately.").take(240),
                isDownloaded = true,
                isCustom = true,
                version = obj.optString("version", "1.0.0").take(16),
                glassBlurIntensity = safeBlur,
                glassOpacity = safeOpacity,
                soundPackId = safeSoundPackId
            )
            PackageImportResult.Success(
                theme = theme,
                scanSummary = "Passed schema v$version & hex safety verification."
            )
        } catch (e: Exception) {
            PackageImportResult.Error("Invalid JSON syntax: ${e.localizedMessage ?: "Parse error"}")
        }
    }

    fun generateWindowsThemeIni(preset: WindowsPresetEntity): String {
        val colorInt = runCatching { AndroidColor.parseColor(preset.accentHex) }
            .getOrDefault(AndroidColor.rgb(59, 130, 246))
        val r = AndroidColor.red(colorInt)
        val g = AndroidColor.green(colorInt)
        val b = AndroidColor.blue(colorInt)
        // Windows ColorizationColor uses 0xC4RRGGBB format
        val winColorization = String.format("0XC4%02X%02X%02X", r, g, b)
        val systemMode = if (preset.systemDarkMode) "Dark" else "Light"
        val appMode = if (preset.appDarkMode) "Dark" else "Light"
        val wallpaperStyle = when {
            preset.multiMonitorMode.contains("Span", ignoreCase = true) -> "22"
            preset.multiMonitorMode.contains("Fit", ignoreCase = true) -> "6"
            else -> "10"
        }

        return buildString {
            appendLine("; Generated by Universal Theme Studio")
            appendLine("; Target OS: ${preset.targetOs}")
            appendLine("; Double-click this .theme file on Windows 10/11 to apply natively.")
            appendLine()
            appendLine("[Theme]")
            appendLine("DisplayName=${preset.name}")
            appendLine("SetLogonBackground=0")
            appendLine()
            appendLine("[Control Panel\\Desktop]")
            appendLine("Wallpaper=%SystemRoot%\\web\\wallpaper\\Windows\\img0.jpg")
            appendLine("TileWallpaper=0")
            appendLine("WallpaperStyle=$wallpaperStyle")
            appendLine("; Suggested Studio Wallpaper: ${preset.wallpaperTitle} (${preset.multiMonitorMode})")
            appendLine()
            appendLine("[VisualStyles]")
            appendLine("Path=%SystemRoot%\\resources\\themes\\Aero\\Aero.msstyles")
            appendLine("ColorStyle=NormalColor")
            appendLine("Size=NormalSize")
            appendLine("AutoColorization=0")
            appendLine("ColorizationColor=$winColorization")
            appendLine("SystemMode=$systemMode")
            appendLine("AppMode=$appMode")
            appendLine("Transparency=${if (preset.transparencyMica) 1 else 0}")
            appendLine()
            appendLine("[Control Panel\\Colors]")
            appendLine("Background=${if (preset.systemDarkMode) "10 14 26" else "244 247 252"}")
            appendLine("Hilight=$r $g $b")
            appendLine("HotTrackingColor=$r $g $b")
            appendLine()
            appendLine("[Control Panel\\Cursors]")
            appendLine("DefaultValue=${preset.cursorScheme}")
            appendLine()
            appendLine("[Sounds]")
            appendLine("SchemeName=${preset.soundScheme}")
            appendLine()
            appendLine("[MasterThemeSelector]")
            appendLine("MTSM=RJSPBS")
            appendLine()
            appendLine("; Taskbar Alignment Note: ${if (preset.taskbarCenter) "Centered (Windows 11 Default)" else "Left-Aligned"} (Configurable in Windows Settings > Personalization > Taskbar)")
            appendLine("; Screensaver Preference: ${preset.screensaver}")
        }
    }

    fun sanitizeHex(raw: String?, fallback: String): String {
        val candidate = raw?.trim().orEmpty()
        val normalized = if (candidate.startsWith("#")) candidate else "#$candidate"
        return if (HEX_REGEX.matches(normalized)) normalized.uppercase() else fallback
    }

    private fun sanitizeWallpaperKey(raw: String): String {
        return when {
            raw.startsWith("draw:") || raw.startsWith("proc:") -> raw.take(40)
            else -> "draw:liquid_aurora"
        }
    }
}

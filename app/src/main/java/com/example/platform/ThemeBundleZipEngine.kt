package com.example.platform

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.PackageImportResult
import com.example.data.local.ThemePackageCodec
import com.example.data.model.IconShape
import com.example.data.model.SoundPackEntity
import com.example.data.model.SoundSlot
import com.example.data.model.SoundSynthPreset
import com.example.data.model.ThemePackageEntity
import com.example.ui.components.buildAndroidIconPath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ThemeBundleMetadata(
    val bundleName: String,
    val author: String = "Universal Theme Studio",
    val notes: String = ""
)

sealed interface ThemeBundleImportResult {
    data class Success(
        val bundleName: String,
        val importedThemes: List<ThemePackageEntity>,
        val importedSoundPacks: List<SoundPackEntity> = emptyList(),
        val skippedCount: Int,
        val summary: String
    ) : ThemeBundleImportResult

    data class Error(val reason: String) : ThemeBundleImportResult
}

object ThemeBundleZipEngine {

    private const val BUNDLE_FORMAT_ID = "universal-theme-studio-bundle"
    private const val BUNDLE_SCHEMA_VERSION = 1
    private const val MAX_ZIP_ENTRIES = 100
    private const val MAX_JSON_ENTRY_BYTES = 64_000
    private const val MAX_AUDIO_ENTRY_BYTES = 8 * 1024 * 1024
    private const val MAX_TOTAL_READ_BYTES = 28 * 1024 * 1024

    suspend fun exportAndShareBundleZip(
        context: Context,
        themes: List<ThemePackageEntity>,
        metadata: ThemeBundleMetadata,
        attachedSoundPacks: List<SoundPackEntity> = emptyList()
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(themes.isNotEmpty()) { "Select at least one theme to bundle." }

            val cleanBundleName = metadata.bundleName.trim().ifBlank { "Custom Theme Bundle" }.take(48)
            val cleanAuthor = metadata.author.trim().ifBlank { "Studio Creator" }.take(36)
            val cleanNotes = metadata.notes.trim().take(200)
            val safeSlug = slugify(cleanBundleName).ifBlank { "theme_bundle" }

            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val zipFile = File(exportDir, "${safeSlug}.uts-bundle.zip")

            val timestampUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.format(Date())

            val manifestThemes = JSONArray()

            ZipOutputStream(zipFile.outputStream().buffered()).use { zos ->
                themes.forEachIndexed { index, theme ->
                    val prefix = String.format(Locale.US, "%02d_%s", index + 1, slugify(theme.name).ifBlank { "theme" })
                    val jsonEntryPath = "themes/$prefix.uts.json"
                    val thumbEntryPath = "thumbnails/$prefix.png"

                    // 1. Write validated .uts.json definition
                    val themeJsonBytes = ThemePackageCodec.exportThemeToJson(theme).toByteArray(Charsets.UTF_8)
                    zos.putNextEntry(ZipEntry(jsonEntryPath))
                    zos.write(themeJsonBytes)
                    zos.closeEntry()

                    // 2. Render & write 600x360 PNG preview thumbnail
                    val thumbBitmap = renderThemeThumbnailBitmap(context, theme)
                    val pngBytes = ByteArrayOutputStream().use { baos ->
                        thumbBitmap.compress(Bitmap.CompressFormat.PNG, 96, baos)
                        baos.toByteArray()
                    }
                    thumbBitmap.recycle()

                    zos.putNextEntry(ZipEntry(thumbEntryPath))
                    zos.write(pngBytes)
                    zos.closeEntry()

                    // 3. Register entry in manifest.json
                    manifestThemes.put(
                        JSONObject().apply {
                            put("id", theme.id)
                            put("name", theme.name)
                            put("creator", theme.creator)
                            put("category", theme.category)
                            put("platforms", theme.platforms)
                            put("iconShape", theme.iconShape)
                            put("iconStyle", theme.iconStyle)
                            put("jsonPath", jsonEntryPath)
                            put("thumbnailPath", thumbEntryPath)
                            put("palette", JSONObject().apply {
                                put("primary", theme.primaryHex)
                                put("secondary", theme.secondaryHex)
                                put("tertiary", theme.tertiaryHex)
                            })
                            put("liquidGlass", JSONObject().apply {
                                put("blurIntensity", theme.glassBlurIntensity.coerceIn(0f, 1f).toDouble())
                                put("frostedOpacity", theme.glassOpacity.coerceIn(0.25f, 0.95f).toDouble())
                            })
                            if (theme.soundPackId.isNotBlank()) {
                                put("soundPackId", theme.soundPackId)
                            }
                        }
                    )
                }

                // 3b. Write attached Custom Sound Packs (notification, ringtone, ui_click + sound_manifest.json)
                val manifestSoundPacks = JSONArray()
                val uniqueSoundPacks = attachedSoundPacks.distinctBy { it.id }
                uniqueSoundPacks.forEachIndexed { idx, pack ->
                    val folderSlug = String.format(Locale.US, "%02d_%s", idx + 1, slugify(pack.name).ifBlank { "sound_pack" })
                    val basePath = "sounds/$folderSlug"

                    val (notifName, notifBytes) = SoundPackEngine.resolveSlotBytesForExport(pack, SoundSlot.NOTIFICATION)
                    val (ringName, ringBytes) = SoundPackEngine.resolveSlotBytesForExport(pack, SoundSlot.RINGTONE)
                    val (clickName, clickBytes) = SoundPackEngine.resolveSlotBytesForExport(pack, SoundSlot.UI_CLICK)

                    val notifEntry = "$basePath/$notifName"
                    val ringEntry = "$basePath/$ringName"
                    val clickEntry = "$basePath/$clickName"
                    val soundManifestEntry = "$basePath/sound_manifest.json"

                    zos.putNextEntry(ZipEntry(notifEntry))
                    zos.write(notifBytes)
                    zos.closeEntry()

                    zos.putNextEntry(ZipEntry(ringEntry))
                    zos.write(ringBytes)
                    zos.closeEntry()

                    zos.putNextEntry(ZipEntry(clickEntry))
                    zos.write(clickBytes)
                    zos.closeEntry()

                    val soundManifest = SoundPackEngine.buildSoundManifestJson(
                        pack = pack,
                        notifFileName = notifName,
                        ringtoneFileName = ringName,
                        uiClickFileName = clickName
                    )
                    zos.putNextEntry(ZipEntry(soundManifestEntry))
                    zos.write(soundManifest.toString(2).toByteArray(Charsets.UTF_8))
                    zos.closeEntry()

                    manifestSoundPacks.put(
                        JSONObject().apply {
                            put("id", pack.id)
                            put("name", pack.name)
                            put("manifestPath", soundManifestEntry)
                            put("notificationPath", notifEntry)
                            put("ringtonePath", ringEntry)
                            put("uiClickPath", clickEntry)
                        }
                    )
                }

                // 4. Write root manifest.json
                val manifestJson = JSONObject().apply {
                    put("format", BUNDLE_FORMAT_ID)
                    put("schemaVersion", BUNDLE_SCHEMA_VERSION)
                    put("bundleName", cleanBundleName)
                    put("author", cleanAuthor)
                    put("notes", cleanNotes)
                    put("exportedAtUtc", timestampUtc)
                    put("themeCount", themes.size)
                    put("soundPackCount", uniqueSoundPacks.size)
                    put("themes", manifestThemes)
                    put("soundPacks", manifestSoundPacks)
                }.toString(2)

                zos.putNextEntry(ZipEntry("manifest.json"))
                zos.write(manifestJson.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }

            // Launch native Android Share Sheet via FileProvider
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", zipFile)
            val soundCountNote = if (attachedSoundPacks.isNotEmpty()) {
                " + ${attachedSoundPacks.distinctBy { it.id }.size} custom sound pack(s)"
            } else {
                ""
            }
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$cleanBundleName (${themes.size} themes$soundCountNote)")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Universal Theme Studio Bundle: $cleanBundleName — ${themes.size} themes with PNG previews$soundCountNote & manifest.json."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share $cleanBundleName ZIP").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

            "Bundled ${themes.size} themes + PNG previews$soundCountNote into ${zipFile.name}"
        }
    }

    suspend fun importBundleZipFromUri(
        context: Context,
        uri: Uri
    ): ThemeBundleImportResult = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext ThemeBundleImportResult.Error("Could not open selected ZIP archive.")

            var bundleName = "Imported ZIP Bundle"
            val importedThemes = mutableListOf<ThemePackageEntity>()
            val extractedSoundManifests = mutableMapOf<String, JSONObject>()
            val extractedSoundFiles = mutableMapOf<String, MutableMap<String, File>>()
            var skippedCount = 0
            var entryCount = 0
            var totalReadBytes = 0
            val importSessionTag = java.util.UUID.randomUUID().toString().take(6)

            ZipInputStream(inputStream.buffered()).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    entryCount++
                    if (entryCount > MAX_ZIP_ENTRIES) {
                        return@withContext ThemeBundleImportResult.Error("ZIP rejected: exceeds $MAX_ZIP_ENTRIES entry safety cap.")
                    }

                    val name = entry.name
                    if (!isSafeZipEntryPath(name)) {
                        return@withContext ThemeBundleImportResult.Error("Security scan blocked unsafe archive path: $name")
                    }

                    val normalized = name.replace('\\', '/')
                    val lower = normalized.lowercase(Locale.US)
                    if (lower.endsWith(".dex") || lower.endsWith(".so") || lower.endsWith(".jar") || lower.endsWith(".apk") || lower.endsWith(".exe")) {
                        return@withContext ThemeBundleImportResult.Error("Security scan blocked executable file inside ZIP: $name")
                    }

                    if (!entry.isDirectory) {
                        val ext = lower.substringAfterLast('.', "")
                        when {
                            lower == "manifest.json" || lower.endsWith(".uts.json") || lower.endsWith("sound_manifest.json") || lower.endsWith(".json") -> {
                                val bytes = readBoundedBytes(zis, MAX_JSON_ENTRY_BYTES)
                                totalReadBytes += bytes.size
                                if (totalReadBytes > MAX_TOTAL_READ_BYTES) {
                                    return@withContext ThemeBundleImportResult.Error("ZIP rejected: exceeds maximum safe size.")
                                }
                                val text = bytes.toString(Charsets.UTF_8)
                                when {
                                    lower == "manifest.json" -> {
                                        runCatching {
                                            val obj = JSONObject(text)
                                            val parsedName = obj.optString("bundleName", "").trim()
                                            if (parsedName.isNotBlank()) {
                                                bundleName = parsedName.take(48)
                                            }
                                        }
                                    }
                                    lower.endsWith("sound_manifest.json") -> {
                                        val folderKey = normalized.substringBeforeLast('/', "root")
                                        runCatching {
                                            extractedSoundManifests[folderKey] = JSONObject(text)
                                        }
                                    }
                                    lower.endsWith(".uts.json") || lower.startsWith("themes/") -> {
                                        when (val parsed = ThemePackageCodec.validateAndImportThemeJson(text)) {
                                            is PackageImportResult.Success -> importedThemes.add(parsed.theme)
                                            is PackageImportResult.Error -> skippedCount++
                                        }
                                    }
                                }
                            }
                            lower.startsWith("sounds/") && SoundPackEngine.isAllowedAudioExtension(ext) -> {
                                val bytes = readBoundedBytes(zis, MAX_AUDIO_ENTRY_BYTES)
                                totalReadBytes += bytes.size
                                if (totalReadBytes > MAX_TOTAL_READ_BYTES) {
                                    return@withContext ThemeBundleImportResult.Error("ZIP rejected: audio archive exceeds 28 MB safety cap.")
                                }
                                val folderKey = normalized.substringBeforeLast('/', "sounds/default")
                                val fileName = normalized.substringAfterLast('/')
                                val safeFolderSlug = "imp_${importSessionTag}_${slugify(folderKey).take(20)}"
                                val outDir = File(SoundPackEngine.soundPacksRootDir(context), safeFolderSlug).apply { mkdirs() }
                                val outFile = File(outDir, fileName)
                                outFile.writeBytes(bytes)
                                extractedSoundFiles.getOrPut(folderKey) { mutableMapOf() }[fileName.lowercase(Locale.US)] = outFile
                            }
                        }
                    }

                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            // Reconstruct imported SoundPackEntity records
            val importedSoundPacks = mutableListOf<SoundPackEntity>()
            val soundFolderKeys = (extractedSoundManifests.keys + extractedSoundFiles.keys).distinct()
            soundFolderKeys.forEachIndexed { idx, folderKey ->
                val manifest = extractedSoundManifests[folderKey]
                val filesMap = extractedSoundFiles[folderKey].orEmpty()
                if (manifest != null || filesMap.isNotEmpty()) {
                    val slotsObj = manifest?.optJSONObject("slots")
                    val notifSlot = slotsObj?.optJSONObject("notification")
                    val ringSlot = slotsObj?.optJSONObject("ringtone")
                    val clickSlot = slotsObj?.optJSONObject("uiClick")

                    fun findFile(preferredName: String?, stemPrefix: String): File? {
                        preferredName?.lowercase(Locale.US)?.let { filesMap[it] }?.let { return it }
                        return filesMap.entries.firstOrNull { it.key.startsWith(stemPrefix) }?.value
                    }

                    val notifFile = findFile(notifSlot?.optString("file"), "notification")
                    val ringFile = findFile(ringSlot?.optString("file"), "ringtone")
                    val clickFile = findFile(clickSlot?.optString("file"), "ui_click")

                    val rawPreset = manifest?.optString("synthPreset", SoundSynthPreset.CRYSTAL_GLASS.name)
                    val safePreset = runCatching { SoundSynthPreset.valueOf(rawPreset ?: "") }
                        .getOrDefault(SoundSynthPreset.CRYSTAL_GLASS)

                    importedSoundPacks.add(
                        SoundPackEntity(
                            id = "sp_imp_${importSessionTag}_${idx + 1}",
                            name = manifest?.optString("name", "Imported Sound Pack")?.take(40)
                                ?.ifBlank { "Imported Sound Pack" } ?: "Imported Sound Pack",
                            creator = manifest?.optString("creator", "Imported Bundle")?.take(32) ?: "Imported Bundle",
                            synthPreset = safePreset.name,
                            pitchMultiplier = (manifest?.optDouble("pitchMultiplier", 1.0) ?: 1.0).toFloat().coerceIn(0.6f, 1.6f),
                            decaySpeed = (manifest?.optDouble("decaySpeed", 1.0) ?: 1.0).toFloat().coerceIn(0.5f, 1.8f),
                            notificationPath = notifFile?.absolutePath.orEmpty(),
                            notificationSource = notifSlot?.optString("source", notifFile?.name ?: "Imported")?.take(36) ?: "Imported",
                            ringtonePath = ringFile?.absolutePath.orEmpty(),
                            ringtoneSource = ringSlot?.optString("source", ringFile?.name ?: "Imported")?.take(36) ?: "Imported",
                            uiClickPath = clickFile?.absolutePath.orEmpty(),
                            uiClickSource = clickSlot?.optString("source", clickFile?.name ?: "Imported")?.take(36) ?: "Imported"
                        )
                    )
                }
            }

            if (importedThemes.isEmpty() && importedSoundPacks.isEmpty()) {
                return@withContext ThemeBundleImportResult.Error(
                    "No valid Universal Theme Studio packages (*.uts.json) or sound packs were found inside this ZIP."
                )
            }

            val summary = buildString {
                if (importedThemes.isNotEmpty()) {
                    append("Imported ${importedThemes.size} theme")
                    if (importedThemes.size != 1) append("s")
                }
                if (importedSoundPacks.isNotEmpty()) {
                    if (isNotEmpty()) append(" + ")
                    append("${importedSoundPacks.size} sound pack")
                    if (importedSoundPacks.size != 1) append("s")
                }
                append(" from \"$bundleName\"")
                if (skippedCount > 0) append(" ($skippedCount invalid skipped)")
            }

            ThemeBundleImportResult.Success(
                bundleName = bundleName,
                importedThemes = importedThemes,
                importedSoundPacks = importedSoundPacks,
                skippedCount = skippedCount,
                summary = summary
            )
        } catch (e: Exception) {
            ThemeBundleImportResult.Error("ZIP import failed: ${e.localizedMessage ?: "Corrupted or unsupported archive"}")
        }
    }

    private fun renderThemeThumbnailBitmap(context: Context, theme: ThemePackageEntity): Bitmap {
        val width = 600
        val height = 360
        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        // 1. Backdrop artwork (bundled drawable or procedural art shader)
        val drawableRes = AndroidCustomizationBridge.resolveDrawableRes(theme.wallpaperKey)
        val backdrop: Bitmap = if (drawableRes != null) {
            BitmapFactory.decodeResource(context.resources, drawableRes)
                ?: ProceduralArtEngine.renderHighResBitmap(
                    ProceduralArtEngine.parseSpec(theme.wallpaperKey, theme.primaryHex, theme.secondaryHex),
                    width,
                    height
                )
        } else {
            val spec = ProceduralArtEngine.parseSpec(theme.wallpaperKey, theme.primaryHex, theme.secondaryHex)
            ProceduralArtEngine.renderHighResBitmap(spec, width, height)
        }

        // Center-crop draw backdrop into 600x360 card
        val srcRect = centerCropRect(backdrop.width, backdrop.height, width, height)
        val dstRect = Rect(0, 0, width, height)
        canvas.drawBitmap(backdrop, srcRect, dstRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        backdrop.recycle()

        // 2. Dark glass gradient scrim for crisp legibility
        val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(AndroidColor.argb(40, 8, 12, 24), AndroidColor.argb(120, 8, 12, 24), AndroidColor.argb(232, 6, 9, 18)),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)

        // 3. Adaptive Icon Shape badge (top-right preview)
        val primaryColor = safeColor(theme.primaryHex, "#3B82F6")
        val secondaryColor = safeColor(theme.secondaryHex, "#7C5CFF")
        val tertiaryColor = safeColor(theme.tertiaryHex, "#06D6A0")

        val iconShape = runCatching { IconShape.valueOf(theme.iconShape) }.getOrDefault(IconShape.SQUIRCLE)
        val badgeRect = RectF(width - 118f, 26f, width - 26f, 118f)
        val badgePath = buildAndroidIconPath(iconShape, badgeRect)
        val badgeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                badgeRect.left, badgeRect.top, badgeRect.right, badgeRect.bottom,
                primaryColor, secondaryColor, Shader.TileMode.CLAMP
            )
        }
        val badgeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = AndroidColor.argb(190, 255, 255, 255)
        }
        canvas.drawPath(badgePath, badgeFill)
        canvas.drawPath(badgePath, badgeStroke)

        val initialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val initial = theme.name.firstOrNull()?.uppercaseChar()?.toString() ?: "T"
        val baseline = badgeRect.centerY() - (initialPaint.descent() + initialPaint.ascent()) / 2f
        canvas.drawText(initial, badgeRect.centerX(), baseline, initialPaint)

        // 4. Category pill (top-left)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(165, 13, 19, 33) }
        val pillLabel = "${theme.category.replace('_', ' ')} • ${iconShape.label}"
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val pillWidth = pillTextPaint.measureText(pillLabel) + 32f
        canvas.drawRoundRect(RectF(26f, 26f, 26f + pillWidth, 62f), 18f, 18f, pillPaint)
        canvas.drawText(pillLabel, 42f, 50f, pillTextPaint)

        // 5. Color Palette Swatches (above title)
        val swatches = listOf(primaryColor, secondaryColor, tertiaryColor)
        val swatchStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = AndroidColor.argb(210, 255, 255, 255)
        }
        swatches.forEachIndexed { idx, col ->
            val cx = 42f + idx * 38f
            val cy = height - 118f
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col }
            canvas.drawCircle(cx, cy, 13f, fill)
            canvas.drawCircle(cx, cy, 13f, swatchStroke)
        }

        // 6. Theme Title & Metadata Footer
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(210, 226, 232, 240)
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(theme.name.take(28), 28f, height - 62f, titlePaint)
        canvas.drawText(
            "by ${theme.creator.take(22)} • ${theme.primaryHex} / ${theme.secondaryHex}",
            28f,
            height - 32f,
            subPaint
        )

        return out
    }

    private fun centerCropRect(srcW: Int, srcH: Int, dstW: Int, dstH: Int): Rect {
        val srcAspect = srcW.toFloat() / srcH.coerceAtLeast(1)
        val dstAspect = dstW.toFloat() / dstH.coerceAtLeast(1)
        return if (srcAspect > dstAspect) {
            val croppedW = (srcH * dstAspect).toInt()
            val left = (srcW - croppedW) / 2
            Rect(left, 0, left + croppedW, srcH)
        } else {
            val croppedH = (srcW / dstAspect).toInt()
            val top = (srcH - croppedH) / 2
            Rect(0, top, srcW, top + croppedH)
        }
    }

    private fun isSafeZipEntryPath(name: String): Boolean {
        if (name.isBlank() || name.startsWith("/") || name.startsWith("\\")) return false
        val normalized = name.replace('\\', '/')
        return !normalized.split('/').any { it == ".." }
    }

    private fun readBoundedBytes(zis: ZipInputStream, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        var total = 0
        while (true) {
            val read = zis.read(buf)
            if (read <= 0) break
            total += read
            if (total > maxBytes) {
                throw IllegalArgumentException("JSON entry exceeds $maxBytes byte safety limit.")
            }
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    private fun safeColor(hex: String, fallback: String): Int {
        return runCatching { AndroidColor.parseColor(hex) }
            .getOrElse { AndroidColor.parseColor(fallback) }
    }

    private fun slugify(raw: String): String {
        return raw.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_').take(32)
    }
}

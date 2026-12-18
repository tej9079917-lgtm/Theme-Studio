package com.example.platform

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppProfileEntity
import com.example.data.model.IconShape
import com.example.data.model.IconStyle
import com.example.data.model.WallpaperAdjustments
import com.example.data.model.WallpaperItemEntity
import com.example.data.model.WallpaperTarget
import com.example.ui.components.buildAndroidIconPath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class DeviceCapabilities(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdkInt: Int,
    val supportsDynamicColor: Boolean,
    val supportsLockScreenWallpaper: Boolean,
    val supportsPinnedShortcuts: Boolean
)

object AndroidCustomizationBridge {

    fun getDeviceCapabilities(context: Context): DeviceCapabilities {
        return DeviceCapabilities(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            sdkInt = Build.VERSION.SDK_INT,
            supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            supportsLockScreenWallpaper = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N,
            supportsPinnedShortcuts = ShortcutManagerCompat.isRequestPinShortcutSupported(context)
        )
    }

    fun resolveDrawableRes(assetKey: String): Int? = when (assetKey) {
        "draw:liquid_aurora" -> R.drawable.img_wall_liquid_aurora_1797585739057
        "draw:cyber_neon" -> R.drawable.img_wall_cyber_neon_1797585738525
        "draw:alpine_dawn" -> R.drawable.img_wall_alpine_dawn_1797585736274
        "draw:amoled_prism" -> R.drawable.img_wall_amoled_prism_1797585739545
        else -> null
    }

    suspend fun applyWallpaper(
        context: Context,
        wallpaper: WallpaperItemEntity,
        adjustments: WallpaperAdjustments,
        target: WallpaperTarget
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val baseBitmap = loadWallpaperBitmap(context, wallpaper)
            val editedBitmap = renderAdjustedBitmap(baseBitmap, adjustments)
            val manager = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val flags = when (target) {
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                manager.setBitmap(editedBitmap, null, true, flags)
            } else {
                manager.setBitmap(editedBitmap)
            }
            if (editedBitmap != baseBitmap) {
                editedBitmap.recycle()
            }
            baseBitmap.recycle()
            "Applied \"${wallpaper.title}\" to ${target.label}."
        }
    }

    private fun loadWallpaperBitmap(context: Context, wallpaper: WallpaperItemEntity): Bitmap {
        val drawableRes = resolveDrawableRes(wallpaper.assetKey)
        if (drawableRes != null) {
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
            BitmapFactory.decodeResource(context.resources, drawableRes, opts)?.let { return it }
        }
        if (wallpaper.assetKey.startsWith("uri:")) {
            val uri = Uri.parse(wallpaper.assetKey.removePrefix("uri:"))
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)?.let { return it }
            }
        }
        val spec = ProceduralArtEngine.parseSpec(wallpaper.assetKey, wallpaper.accentHex, wallpaper.secondaryHex)
        return ProceduralArtEngine.renderHighResBitmap(spec)
    }

    suspend fun exportProceduralPng(
        context: Context,
        title: String,
        spec: ProceduralSpec
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = ProceduralArtEngine.renderHighResBitmap(spec)
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "studio_wallpaper" }
            val file = File(exportDir, "${safeName}_1080x2340.png")
            file.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Export Wallpaper PNG").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            "Exported ${file.name}"
        }
    }

    suspend fun applyProceduralWallpaper(
        context: Context,
        title: String,
        spec: ProceduralSpec,
        target: WallpaperTarget
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = ProceduralArtEngine.renderHighResBitmap(spec)
            val manager = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val flags = when (target) {
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                manager.setBitmap(bitmap, null, true, flags)
            } else {
                manager.setBitmap(bitmap)
            }
            bitmap.recycle()
            "Applied \"$title\" to ${target.label}."
        }
    }

    private fun renderAdjustedBitmap(source: Bitmap, adj: WallpaperAdjustments): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val satMatrix = ColorMatrix().apply { setSaturation(adj.saturation.coerceIn(0f, 2f)) }
        val contrast = adj.contrast.coerceIn(0.5f, 1.8f)
        val translate = ((-0.5f * contrast + 0.5f) * 255f) + (adj.brightness * 120f)
        val bcMatrix = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        satMatrix.postConcat(bcMatrix)
        paint.colorFilter = ColorMatrixColorFilter(satMatrix)
        canvas.drawBitmap(source, 0f, 0f, paint)

        // Optional translucent tint/gradient overlay
        if (adj.tintAlpha > 0.02f || adj.gradientEnabled) {
            val tintColor = runCatching { AndroidColor.parseColor(adj.tintHex) }
                .getOrDefault(AndroidColor.parseColor("#3B82F6"))
            val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            if (adj.gradientEnabled) {
                overlayPaint.shader = LinearGradient(
                    0f, 0f, 0f, out.height.toFloat(),
                    AndroidColor.argb((adj.tintAlpha * 180).toInt().coerceIn(30, 180), AndroidColor.red(tintColor), AndroidColor.green(tintColor), AndroidColor.blue(tintColor)),
                    AndroidColor.argb(120, 8, 12, 24),
                    Shader.TileMode.CLAMP
                )
            } else {
                overlayPaint.color = tintColor
                overlayPaint.alpha = (adj.tintAlpha * 200).toInt().coerceIn(0, 200)
            }
            canvas.drawRect(0f, 0f, out.width.toFloat(), out.height.toFloat(), overlayPaint)
        }

        // Optional custom text overlay
        if (adj.overlayText.isNotBlank()) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = out.width * 0.075f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                setShadowLayer(16f, 0f, 6f, AndroidColor.argb(150, 0, 0, 0))
            }
            canvas.drawText(adj.overlayText.take(28), out.width / 2f, out.height * 0.24f, textPaint)
        }
        return out
    }

    fun pinCustomAppShortcut(context: Context, profile: AppProfileEntity): Result<String> {
        return runCatching {
            if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
                error("Your current Android launcher does not support pinned shortcuts.")
            }
            val launchIntent = context.packageManager.getLaunchIntentForPackage(profile.packageName)
                ?: Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    putExtra("launch_profile_id", profile.id)
                }

            val iconBitmap = renderCustomShortcutBitmap(profile)
            val shortcutInfo = ShortcutInfoCompat.Builder(context, "uts_shortcut_${profile.id}")
                .setShortLabel(profile.customLabel.ifBlank { profile.appName }.take(18))
                .setLongLabel("${profile.appName} • ${profile.profileThemeName}")
                .setIcon(IconCompat.createWithBitmap(iconBitmap))
                .setIntent(launchIntent)
                .build()

            ShortcutManagerCompat.requestPinShortcut(context, shortcutInfo, null)
            "Requested pinned shortcut \"${profile.customLabel}\" on your home screen."
        }
    }

    private fun renderCustomShortcutBitmap(profile: AppProfileEntity): Bitmap {
        val size = 192
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = runCatching { AndroidColor.parseColor(profile.accentHex) }
            .getOrDefault(AndroidColor.parseColor("#3B82F6"))

        val shape = runCatching { IconShape.valueOf(profile.iconShape) }.getOrDefault(IconShape.SQUIRCLE)
        val style = runCatching { IconStyle.valueOf(profile.iconStyle) }.getOrDefault(IconStyle.GLASS)

        val rect = RectF(12f, 12f, size - 12f, size - 12f)
        val path = buildAndroidIconPath(shape, rect)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                accent,
                AndroidColor.argb(
                    255,
                    (AndroidColor.red(accent) * 0.55f).toInt(),
                    (AndroidColor.green(accent) * 0.55f).toInt(),
                    (AndroidColor.blue(accent) * 0.75f).toInt()
                ),
                Shader.TileMode.CLAMP
            )
            alpha = if (style == IconStyle.TRANSPARENT) 120 else 255
        }
        canvas.drawPath(path, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = if (style == IconStyle.NEON) 8f else 4f
            color = AndroidColor.argb(180, 255, 255, 255)
        }
        canvas.drawPath(path, borderPaint)

        val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 76f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val initial = profile.customLabel.ifBlank { profile.appName }.firstOrNull()?.uppercaseChar()?.toString() ?: "A"
        val yPos = (size / 2f) - ((letterPaint.descent() + letterPaint.ascent()) / 2f)
        canvas.drawText(initial, size / 2f, yPos, letterPaint)

        return bitmap
    }

    fun shareTextFile(context: Context, fileName: String, content: String, mimeType: String): Result<String> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, fileName)
            file.writeText(content)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Export $fileName").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            "Exported $fileName"
        }
    }

    fun openSystemSettings(context: Context, action: String): Boolean {
        return runCatching {
            val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                true
            }.getOrDefault(false)
        }
    }
}

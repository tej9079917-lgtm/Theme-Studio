package com.example.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.data.model.ThemePackageEntity

// Signature Liquid Glass Studio Default Palette
val StudioCobalt = Color(0xFF3B82F6)
val StudioAuroraViolet = Color(0xFF7C5CFF)
val StudioCyberCyan = Color(0xFF06D6A0)
val StudioCoral = Color(0xFFFF6B6B)

val StudioLightBg = Color(0xFFF3F6FC)
val StudioDarkBg = Color(0xFF0A0E1A)
val StudioAmoledBg = Color(0xFF000000)

fun parseHexColor(hex: String, fallback: Color = StudioCobalt): Color {
    return runCatching {
        val clean = hex.trim().let { if (it.startsWith("#")) it else "#$it" }
        Color(AndroidColor.parseColor(clean))
    }.getOrDefault(fallback)
}

fun Color.toHexString(): String {
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

private fun contrastingOnColor(background: Color): Color {
    return if (background.luminance() > 0.48f) Color(0xFF0B1020) else Color(0xFFFFFFFF)
}

fun buildStudioColorScheme(
    theme: ThemePackageEntity?,
    darkTheme: Boolean,
    amoledBlack: Boolean
): ColorScheme {
    val primarySeed = parseHexColor(theme?.primaryHex ?: "#3B82F6", StudioCobalt)
    val secondarySeed = parseHexColor(theme?.secondaryHex ?: "#7C5CFF", StudioAuroraViolet)
    val tertiarySeed = parseHexColor(theme?.tertiaryHex ?: "#06D6A0", StudioCyberCyan)
    val lightBgSeed = parseHexColor(theme?.lightBgHex ?: "#F3F6FC", StudioLightBg)
    val darkBgSeed = parseHexColor(theme?.darkBgHex ?: "#0A0E1A", StudioDarkBg)

    return if (darkTheme) {
        val bg = if (amoledBlack) Color(0xFF000000) else lerp(darkBgSeed, Color(0xFF070A12), 0.35f)
        val surface = if (amoledBlack) Color(0xFF07080D) else lerp(bg, Color(0xFF141B2D), 0.45f)
        val surfaceVariant = if (amoledBlack) Color(0xFF12151E) else lerp(surface, primarySeed, 0.14f)
        val primary = lerp(primarySeed, Color.White, 0.22f)
        val secondary = lerp(secondarySeed, Color.White, 0.20f)
        val tertiary = lerp(tertiarySeed, Color.White, 0.18f)
        val primaryContainer = lerp(primarySeed, bg, 0.62f)
        val secondaryContainer = lerp(secondarySeed, bg, 0.64f)
        val tertiaryContainer = lerp(tertiarySeed, bg, 0.64f)

        darkColorScheme(
            primary = primary,
            onPrimary = contrastingOnColor(primary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = Color(0xFFF0F4FF),
            secondary = secondary,
            onSecondary = contrastingOnColor(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = Color(0xFFF3EEFF),
            tertiary = tertiary,
            onTertiary = contrastingOnColor(tertiary),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = Color(0xFFE8FFF8),
            background = bg,
            onBackground = Color(0xFFF2F5FA),
            surface = surface,
            onSurface = Color(0xFFF2F5FA),
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = Color(0xFFB5C0D6),
            surfaceContainerLowest = if (amoledBlack) Color(0xFF000000) else lerp(bg, Color.Black, 0.2f),
            surfaceContainerLow = if (amoledBlack) Color(0xFF080A10) else lerp(bg, Color.White, 0.04f),
            surfaceContainer = if (amoledBlack) Color(0xFF0F121A) else lerp(bg, Color.White, 0.08f),
            surfaceContainerHigh = if (amoledBlack) Color(0xFF161A24) else lerp(bg, Color.White, 0.12f),
            surfaceContainerHighest = if (amoledBlack) Color(0xFF1E2330) else lerp(bg, Color.White, 0.16f),
            outline = Color(0xFF475569),
            outlineVariant = Color(0xFF283247),
            error = Color(0xFFFF6B6B),
            onError = Color(0xFF2A0005),
            errorContainer = Color(0xFF5C151F),
            onErrorContainer = Color(0xFFFFDAD9)
        )
    } else {
        val bg = lerp(lightBgSeed, Color(0xFFF7F9FD), 0.35f)
        val primary = lerp(primarySeed, Color(0xFF0A1020), 0.12f)
        val secondary = lerp(secondarySeed, Color(0xFF120E24), 0.10f)
        val tertiary = lerp(tertiarySeed, Color(0xFF082019), 0.12f)
        val primaryContainer = lerp(primarySeed, Color.White, 0.80f)
        val secondaryContainer = lerp(secondarySeed, Color.White, 0.82f)
        val tertiaryContainer = lerp(tertiarySeed, Color.White, 0.82f)

        lightColorScheme(
            primary = primary,
            onPrimary = contrastingOnColor(primary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = lerp(primarySeed, Color(0xFF070D1D), 0.65f),
            secondary = secondary,
            onSecondary = contrastingOnColor(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = lerp(secondarySeed, Color(0xFF100824), 0.65f),
            tertiary = tertiary,
            onTertiary = contrastingOnColor(tertiary),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = lerp(tertiarySeed, Color(0xFF052018), 0.65f),
            background = bg,
            onBackground = Color(0xFF0E1525),
            surface = Color(0xFFFCFDFF),
            onSurface = Color(0xFF0E1525),
            surfaceVariant = lerp(bg, primarySeed, 0.08f),
            onSurfaceVariant = Color(0xFF475569),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = lerp(bg, Color.White, 0.55f),
            surfaceContainer = lerp(bg, primarySeed, 0.04f),
            surfaceContainerHigh = lerp(bg, primarySeed, 0.08f),
            surfaceContainerHighest = lerp(bg, primarySeed, 0.12f),
            outline = Color(0xFF7B879E),
            outlineVariant = Color(0xFFD2DAE8),
            error = Color(0xFFDC2626),
            onError = Color.White,
            errorContainer = Color(0xFFFEE2E2),
            onErrorContainer = Color(0xFF7F1D1D)
        )
    }
}

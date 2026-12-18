package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.parseHexColor

private data class GlassMaterialPreset(
    val label: String,
    val blur: Float,
    val opacity: Float
)

private val GlassPresets = listOf(
    GlassMaterialPreset("Crystal", 0.25f, 0.38f),
    GlassMaterialPreset("Apple Frost", 0.68f, 0.62f),
    GlassMaterialPreset("Milky Glass", 0.88f, 0.84f),
    GlassMaterialPreset("Smoked", 0.50f, 0.78f)
)

@Composable
fun LiquidGlassMaterialPanel(
    previewTitle: String,
    wallpaperKey: String,
    primaryHex: String,
    secondaryHex: String,
    tertiaryHex: String,
    blurIntensity: Float,
    frostedOpacity: Float,
    onBlurChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val glass = LocalLiquidGlass.current
    val primaryColor = parseHexColor(primaryHex)
    val secondaryColor = parseHexColor(secondaryHex)
    val tertiaryColor = parseHexColor(tertiaryHex)

    val blurDp = (blurIntensity.coerceIn(0f, 1f) * 20f).dp
    val clampedOpacity = frostedOpacity.coerceIn(0.25f, 0.95f)
    val frostBaseColor = if (glass.isDark) Color(0xFF0E1526) else Color(0xFFF8FAFC)
    val frostGlazeAlpha = (0.04f + blurIntensity * 0.22f).coerceIn(0.04f, 0.28f)
    val borderTopAlpha = (0.28f + blurIntensity * 0.45f).coerceIn(0.25f, 0.85f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Live Dual-Layer Liquid Glass Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(RoundedCornerShape(20.dp))
        ) {
            // Backdrop Layer with real-time GPU blur (API 31+) + soft atmospheric haze
            val backdropModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurIntensity > 0.02f) {
                Modifier
                    .fillMaxSize()
                    .blur(blurDp)
            } else {
                Modifier.fillMaxSize()
            }
            WallpaperCanvasArtwork(
                assetKey = wallpaperKey,
                primaryHex = primaryHex,
                secondaryHex = secondaryHex,
                modifier = backdropModifier
            )

            // Fallback frosted diffusion sheen so blur intensity visibly softens backdrop on all API levels
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                primaryColor.copy(alpha = blurIntensity * 0.14f),
                                Color.White.copy(alpha = frostGlazeAlpha * 0.65f),
                                secondaryColor.copy(alpha = blurIntensity * 0.14f)
                            )
                        )
                    )
            )

            // Floating Frosted Liquid Glass Card Preview
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.88f)
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(18.dp),
                color = frostBaseColor.copy(alpha = clampedOpacity),
                border = BorderStroke(
                    width = (1f + blurIntensity * 0.7f).dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = borderTopAlpha),
                            primaryColor.copy(alpha = 0.45f)
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = previewTitle.ifBlank { "Liquid Glass Preview" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (glass.isDark) Color.White else Color(0xFF0F172A),
                                maxLines = 1
                            )
                            Text(
                                text = "Blur ${(blurIntensity * 100).toInt()}% • Frost ${(clampedOpacity * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (glass.isDark) Color.White.copy(alpha = 0.78f) else Color(0xFF334155)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(primaryColor, secondaryColor, tertiaryColor).forEach { col ->
                                Box(
                                    Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(col)
                                )
                            }
                        }
                    }

                    // Specular Frost Pill Indicator
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        primaryColor.copy(alpha = 0.35f),
                                        secondaryColor.copy(alpha = 0.30f)
                                    )
                                )
                            )
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Saved per theme • Live material optics",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Liquid Glass Material Sliders Header & Quick Presets
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.BlurOn,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text("Liquid Glass Material Panel", style = MaterialTheme.typography.titleSmall)
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GlassPresets) { preset ->
                val isSelected = kotlin.math.abs(blurIntensity - preset.blur) < 0.05f &&
                    kotlin.math.abs(frostedOpacity - preset.opacity) < 0.05f
                GlassFilterChip(
                    label = preset.label,
                    selected = isSelected,
                    onClick = {
                        onBlurChange(preset.blur)
                        onOpacityChange(preset.opacity)
                    },
                    modifier = Modifier.testTag("glass_preset_${preset.label.lowercase().replace(' ', '_')}")
                )
            }
        }

        // Blur Intensity Slider
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Blur Intensity", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "${(blurIntensity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.primary
                )
            }
            Slider(
                value = blurIntensity,
                onValueChange = onBlurChange,
                valueRange = 0f..1f,
                modifier = Modifier.testTag("composer_blur_slider")
            )
        }

        // Frosted Glass Opacity Slider
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Frosted Glass Opacity", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "${(clampedOpacity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.primary
                )
            }
            Slider(
                value = clampedOpacity,
                onValueChange = onOpacityChange,
                valueRange = 0.25f..0.95f,
                modifier = Modifier.testTag("composer_opacity_slider")
            )
        }
        Spacer(Modifier.height(2.dp))
    }
}

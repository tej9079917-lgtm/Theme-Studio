package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ProceduralEngine
import com.example.data.model.WallpaperTarget
import com.example.platform.ProceduralArtEngine
import com.example.platform.ProceduralSpec
import com.example.ui.components.ColorSwatchButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip

private val MakerPalettes = listOf(
    Triple("#3B82F6", "#7C5CFF", "#06D6A0"),
    Triple("#FF2E93", "#8B5CF6", "#00E5FF"),
    Triple("#D4AF37", "#F5D77F", "#1A140A"),
    Triple("#5BB99E", "#F2A2C6", "#F4C97A"),
    Triple("#FF8FA3", "#FFB38A", "#8ECAE6"),
    Triple("#00F5D4", "#FF3CA6", "#2B1055"),
    Triple("#10B981", "#D4AF37", "#061F18"),
    Triple("#9D8DF1", "#E598D8", "#7CC6FE")
)

@Composable
fun WallpaperMakerScreen(
    isWorking: Boolean,
    onSaveToLibrary: (String, ProceduralSpec) -> Unit,
    onApplyWallpaper: (String, ProceduralSpec, WallpaperTarget) -> Unit,
    onExportPng: (String, ProceduralSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("Aurora Glass Wave") }
    var engine by remember { mutableStateOf(ProceduralEngine.VAPORWAVE_GRID) }
    var color1 by remember { mutableStateOf("#FF2E93") }
    var color2 by remember { mutableStateOf("#8B5CF6") }
    var color3 by remember { mutableStateOf("#00E5FF") }
    var density by remember { mutableFloatStateOf(0.70f) }
    var glow by remember { mutableFloatStateOf(0.85f) }
    var angle by remember { mutableFloatStateOf(30f) }

    val spec = ProceduralSpec(
        engine = engine,
        color1Hex = color1,
        color2Hex = color2,
        color3Hex = color3,
        density = density,
        angleDeg = angle,
        glow = glow
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live Procedural Wallpaper Maker", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Generate original 1080×2340 wallpapers with 6 real-time shaders, apply directly, or export PNG.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = {
                        val nextEngine = ProceduralEngine.entries.random()
                        val palette = MakerPalettes.random()
                        engine = nextEngine
                        color1 = palette.first
                        color2 = palette.second
                        color3 = palette.third
                        density = (0.45f + Math.random().toFloat() * 0.45f)
                        angle = (Math.random().toFloat() * 180f)
                        title = "${nextEngine.label} ${(100..999).random()}"
                    },
                    modifier = Modifier.testTag("wallpaper_maker_surprise_button")
                ) {
                    Icon(Icons.Rounded.Casino, contentDescription = "Randomize wallpaper", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remix")
                }
            }
        }

        // Live Generative Canvas Preview
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    with(ProceduralArtEngine) {
                        drawProceduralArt(spec)
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x77070A12)
                ) {
                    Text(
                        text = "${engine.label} • 1080×2340",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Shader & Palette Controls
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(36) },
                    label = { Text("Wallpaper Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))

                Text("Procedural Art Engine", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProceduralEngine.entries) { item ->
                        GlassFilterChip(
                            label = item.label,
                            selected = engine == item,
                            onClick = { engine = item },
                            modifier = Modifier.testTag("maker_engine_${item.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Color Stop 1 (Primary)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#FF2E93", "#3B82F6", "#D4AF37", "#5BB99E", "#FF8FA3", "#00E5A0").forEach { hex ->
                        ColorSwatchButton(hex = hex, selected = color1 == hex, label = hex, onClick = { color1 = hex })
                    }
                }

                Text("Color Stop 2 (Midtone)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#8B5CF6", "#7C5CFF", "#F5D77F", "#F2A2C6", "#FF3CA6", "#38BDF8").forEach { hex ->
                        ColorSwatchButton(hex = hex, selected = color2 == hex, label = hex, onClick = { color2 = hex })
                    }
                }

                Text("Color Stop 3 (Highlight / Base)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#00E5FF", "#06D6A0", "#1A140A", "#F4C97A", "#8ECAE6", "#E07A5F").forEach { hex ->
                        ColorSwatchButton(hex = hex, selected = color3 == hex, label = hex, onClick = { color3 = hex })
                    }
                }

                Spacer(Modifier.height(8.dp))
                MakerSlider("Pattern Density", density, 0.25f..1.0f) { density = it }
                MakerSlider("Luminance Glow", glow, 0.35f..1.0f) { glow = it }
                MakerSlider("Flow Angle (${angle.toInt()}°)", angle, 0f..180f) { angle = it }

                Spacer(Modifier.height(10.dp))
                if (isWorking) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Rendering 1080×2340 artwork...")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onSaveToLibrary(title.ifBlank { engine.label }, spec) },
                            modifier = Modifier.weight(1f).testTag("maker_save_library_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save")
                        }
                        OutlinedButton(
                            onClick = { onExportPng(title.ifBlank { engine.label }, spec) },
                            modifier = Modifier.weight(1f).testTag("maker_export_png_button")
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export PNG")
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("Apply Directly to Device", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onApplyWallpaper(title, spec, WallpaperTarget.HOME) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Home")
                        }
                        FilledTonalButton(
                            onClick = { onApplyWallpaper(title, spec, WallpaperTarget.LOCK) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Lock")
                        }
                        Button(
                            onClick = { onApplyWallpaper(title, spec, WallpaperTarget.BOTH) },
                            modifier = Modifier.weight(1f).testTag("maker_apply_both_button"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Both")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MakerSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

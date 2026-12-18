package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StudioPreferences
import com.example.data.model.EdgeGlowStyle
import com.example.data.model.LockClockStyle
import com.example.data.model.ThemePackageEntity
import com.example.ui.components.ColorSwatchButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.WallpaperCanvasArtwork
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.parseHexColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreenAodScreen(
    prefs: StudioPreferences,
    activeTheme: ThemePackageEntity?,
    onSaveLockConfig: (LockClockStyle, Float, String, EdgeGlowStyle, Boolean, Boolean) -> Unit,
    onApplyLockWallpaper: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isAodMode by remember { mutableStateOf(false) }
    var clockStyle by remember(prefs.lockClockStyle) { mutableStateOf(prefs.lockClockStyle) }
    var clockScale by remember(prefs.lockClockScale) { mutableFloatStateOf(prefs.lockClockScale) }
    var accentHex by remember(prefs.lockAccentHex) { mutableStateOf(prefs.lockAccentHex) }
    var edgeGlow by remember(prefs.aodEdgeGlow) { mutableStateOf(prefs.aodEdgeGlow) }
    var showWeather by remember(prefs.aodShowWeather) { mutableStateOf(prefs.aodShowWeather) }
    var showBattery by remember(prefs.aodShowBattery) { mutableStateOf(prefs.aodShowBattery) }

    val accentColor = parseHexColor(accentHex)
    val hourText = remember { SimpleDateFormat("HH", Locale.getDefault()).format(Date()) }
    val minText = remember { SimpleDateFormat("mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Lock Screen & Always-On Display", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Preview stacked editorial, liquid glass, retro mono, or analog clocks across Lock Screen and pitch-black OLED AOD.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Mode Switcher (Lock Screen vs AMOLED AOD)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassFilterChip(
                    label = "Lock Screen",
                    selected = !isAodMode,
                    leadingIcon = Icons.Rounded.Lock,
                    onClick = { isAodMode = false },
                    modifier = Modifier.weight(1f).testTag("lock_mode_chip")
                )
                GlassFilterChip(
                    label = "Always-On Display",
                    selected = isAodMode,
                    leadingIcon = Icons.Rounded.NightlightRound,
                    onClick = { isAodMode = true },
                    modifier = Modifier.weight(1f).testTag("aod_mode_chip")
                )
            }
        }

        // Realistic Phone Lock Screen / AOD Bezel Simulator
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val glowBrush = when (edgeGlow) {
                    EdgeGlowStyle.AURORA_PULSE -> Brush.sweepGradient(listOf(accentColor, Color(0xFF7C5CFF), Color(0xFF06D6A0), accentColor))
                    EdgeGlowStyle.NEON_EDGE -> Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFFFF2E93), Color(0xFF00E5FF)))
                    EdgeGlowStyle.GOLD_SHIMMER -> Brush.linearGradient(listOf(Color(0xFFD4AF37), Color(0xFFFFF1B8), Color(0xFFB08D57)))
                    EdgeGlowStyle.SOFT_BREATH -> Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.65f), Color.White.copy(alpha = 0.35f)))
                    EdgeGlowStyle.NONE -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.12f)))
                }

                Box(
                    modifier = Modifier
                        .width(248.dp)
                        .height(446.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .border(
                            width = if (edgeGlow == EdgeGlowStyle.NONE) 2.dp else 3.5.dp,
                            brush = glowBrush,
                            shape = RoundedCornerShape(36.dp)
                        )
                        .background(Color.Black)
                ) {
                    if (!isAodMode) {
                        WallpaperCanvasArtwork(
                            assetKey = activeTheme?.wallpaperKey ?: "draw:liquid_aurora",
                            primaryHex = activeTheme?.primaryHex ?: accentHex,
                            secondaryHex = activeTheme?.secondaryHex ?: "#7C5CFF",
                            contentDescription = "Lock screen background preview",
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color(0x55000000), Color(0x22000000), Color(0x88000000))))
                        )
                    }

                    // Top punch-hole camera pill
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                            .size(width = 52.dp, height = 14.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0B0D12))
                    )

                    // Center Lock / AOD Clock Showcase
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 54.dp, start = 18.dp, end = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = dateText.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isAodMode) accentColor else Color.White.copy(alpha = 0.9f),
                            letterSpacing = 1.2.sp
                        )

                        LockClockPreviewRenderer(
                            style = clockStyle,
                            hourText = hourText,
                            minText = minText,
                            scale = clockScale,
                            accentColor = accentColor,
                            isAod = isAodMode
                        )

                        if (showWeather) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isAodMode) Color.White.copy(alpha = 0.08f) else Color(0x55000000),
                                border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(14.dp))
                                    Text("22° Clear", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }

                        if (!isAodMode) {
                            Spacer(Modifier.height(10.dp))
                            // Frosted Notification Pill
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0x660B1020),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                                    Column {
                                        Text("Theme Studio", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                        Text("Active: ${activeTheme?.name ?: "Liquid Aurora"}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Bar (Battery & Shortcuts)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (showBattery) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                                Text("88% • Fast Charging", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                        if (!isAodMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x66000000)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.FlashlightOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                Box(
                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x66000000)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Configuration Controls
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Clock Style", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LockClockStyle.entries) { item ->
                        GlassFilterChip(
                            label = item.label,
                            selected = clockStyle == item,
                            onClick = { clockStyle = item },
                            modifier = Modifier.testTag("clock_style_${item.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Notification Edge Lighting", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EdgeGlowStyle.entries) { item ->
                        GlassFilterChip(
                            label = item.label,
                            selected = edgeGlow == item,
                            onClick = { edgeGlow = item }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Clock Accent Color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#3B82F6", "#FF2E93", "#D4AF37", "#00E5A0", "#9D8DF1", "#FFFFFF").forEach { hex ->
                        ColorSwatchButton(hex = hex, selected = accentHex == hex, label = hex, onClick = { accentHex = hex })
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Clock Size Scale", style = MaterialTheme.typography.labelMedium)
                    Text("${(clockScale * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                }
                Slider(value = clockScale, onValueChange = { clockScale = it }, valueRange = 0.8f..1.25f)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Weather Pill", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = showWeather, onCheckedChange = { showWeather = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Battery Status", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = showBattery, onCheckedChange = { showBattery = it })
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveLockConfig(clockStyle, clockScale, accentHex, edgeGlow, showWeather, showBattery)
                        },
                        modifier = Modifier.weight(1f).testTag("save_lock_aod_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Style")
                    }
                    FilledTonalButton(
                        onClick = onApplyLockWallpaper,
                        modifier = Modifier.weight(1f).testTag("apply_lock_backdrop_button")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Apply Lock BG")
                    }
                }
            }
        }
    }
}

@Composable
private fun LockClockPreviewRenderer(
    style: LockClockStyle,
    hourText: String,
    minText: String,
    scale: Float,
    accentColor: Color,
    isAod: Boolean
) {
    when (style) {
        LockClockStyle.STACKED_EDITORIAL -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = hourText,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (54f * scale).sp,
                    lineHeight = (52f * scale).sp,
                    color = Color.White
                )
                Text(
                    text = minText,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (54f * scale).sp,
                    lineHeight = (52f * scale).sp,
                    color = accentColor
                )
            }
        }
        LockClockStyle.LIQUID_PILL -> {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = if (isAod) accentColor.copy(alpha = 0.14f) else Color(0x550D1321),
                border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "$hourText:$minText",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (42f * scale).sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                )
            }
        }
        LockClockStyle.RETRO_MONO -> {
            Text(
                text = "$hourText:$minText",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (42f * scale).sp,
                color = accentColor,
                letterSpacing = 3.sp
            )
        }
        LockClockStyle.ANALOG_RING -> {
            Box(
                modifier = Modifier.size((114 * scale).dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.25f),
                        style = Stroke(width = 8f)
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 240f,
                        useCenter = false,
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )
                    val c = Offset(size.width / 2f, size.height / 2f)
                    drawLine(Color.White, c, Offset(c.x, c.y - size.minDimension * 0.28f), strokeWidth = 6f, cap = StrokeCap.Round)
                    drawLine(accentColor, c, Offset(c.x + size.minDimension * 0.22f, c.y + size.minDimension * 0.10f), strokeWidth = 4f, cap = StrokeCap.Round)
                    drawCircle(Color.White, radius = 6f, center = c)
                }
            }
        }
        LockClockStyle.SPATIAL_BOLD -> {
            Text(
                text = "$hourText:$minText",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (56f * scale).sp,
                color = Color.White.copy(alpha = if (isAod) 0.92f else 0.96f),
                letterSpacing = (-2).sp
            )
        }
    }
}

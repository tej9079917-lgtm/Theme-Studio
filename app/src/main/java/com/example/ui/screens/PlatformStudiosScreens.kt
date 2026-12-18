package com.example.ui.screens

import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.StudioPreferences
import com.example.data.local.ThemePackageCodec
import com.example.data.model.FontPairing
import com.example.data.model.ThemeMode
import com.example.data.model.WindowsPresetEntity
import com.example.platform.DeviceCapabilities
import com.example.ui.components.ColorSwatchButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.WindowsDesktopMockup
import java.util.UUID

@Composable
fun WindowsStudioScreen(
    presets: List<WindowsPresetEntity>,
    onSavePreset: (WindowsPresetEntity) -> Unit,
    onExportThemeFile: (WindowsPresetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val initial = presets.firstOrNull()
    var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "Liquid Aurora Mica") }
    var targetOs by remember(initial?.id) { mutableStateOf(initial?.targetOs ?: "Windows 11 24H2") }
    var systemDark by remember(initial?.id) { mutableStateOf(initial?.systemDarkMode ?: true) }
    var appDark by remember(initial?.id) { mutableStateOf(initial?.appDarkMode ?: true) }
    var accentHex by remember(initial?.id) { mutableStateOf(initial?.accentHex ?: "#3B82F6") }
    var micaEnabled by remember(initial?.id) { mutableStateOf(initial?.transparencyMica ?: true) }
    var taskbarCenter by remember(initial?.id) { mutableStateOf(initial?.taskbarCenter ?: true) }
    var cursorScheme by remember(initial?.id) { mutableStateOf(initial?.cursorScheme ?: "Windows Aero Glass") }
    var soundScheme by remember(initial?.id) { mutableStateOf(initial?.soundScheme ?: "Windows Default (Calm)") }
    var multiMonitor by remember(initial?.id) { mutableStateOf(initial?.multiMonitorMode ?: "Span Across Displays") }
    var screensaver by remember(initial?.id) { mutableStateOf(initial?.screensaver ?: "None (Display Sleep)") }
    var showIniPreview by remember { mutableStateOf(false) }

    val draft = WindowsPresetEntity(
        id = "win_draft",
        name = name.ifBlank { "Studio Windows Theme" },
        targetOs = targetOs,
        systemDarkMode = systemDark,
        appDarkMode = appDark,
        accentHex = accentHex,
        transparencyMica = micaEnabled,
        taskbarCenter = taskbarCenter,
        cursorScheme = cursorScheme,
        soundScheme = soundScheme,
        multiMonitorMode = multiMonitor,
        wallpaperTitle = "Matched Studio Wallpaper",
        screensaver = screensaver
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Windows 10/11 Studio", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Design your Windows desktop theme and export a native .theme file ready to double-click on PC.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Interactive Desktop Live Preview
        item {
            WindowsDesktopMockup(preset = draft)
        }

        // Saved Presets Quick Switcher
        if (presets.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets, key = { it.id }) { preset ->
                        GlassFilterChip(
                            label = preset.name,
                            selected = name == preset.name,
                            leadingIcon = Icons.Rounded.DesktopWindows,
                            onClick = {
                                name = preset.name
                                targetOs = preset.targetOs
                                systemDark = preset.systemDarkMode
                                appDark = preset.appDarkMode
                                accentHex = preset.accentHex
                                micaEnabled = preset.transparencyMica
                                taskbarCenter = preset.taskbarCenter
                                cursorScheme = preset.cursorScheme
                                soundScheme = preset.soundScheme
                                multiMonitor = preset.multiMonitorMode
                                screensaver = preset.screensaver
                            }
                        )
                    }
                }
            }
        }

        // Configuration Controls
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Windows Theme Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                Text("Target Compatibility", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Windows 11 24H2", "Windows 10/11").forEach { os ->
                        GlassFilterChip(label = os, selected = targetOs == os, onClick = { targetOs = os })
                    }
                }

                Spacer(Modifier.height(10.dp))
                ToggleOptionRow("Windows System Dark Mode", systemDark) { systemDark = it }
                ToggleOptionRow("Windows App Dark Mode", appDark) { appDark = it }
                ToggleOptionRow("Mica / Acrylic Transparency", micaEnabled) { micaEnabled = it }
                ToggleOptionRow("Centered Win11 Taskbar", taskbarCenter) { taskbarCenter = it }

                Spacer(Modifier.height(8.dp))
                Text("Windows Accent Color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#3B82F6", "#0078D4", "#7C5CFF", "#00E5FF", "#10B981", "#FF3B5C").forEach { hex ->
                        ColorSwatchButton(hex = hex, selected = accentHex == hex, label = hex, onClick = { accentHex = hex })
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Multi-Monitor Wallpaper Mode", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Span Across Displays", "Per-Monitor Independent", "Dual Ultrawide Fit").forEach { mode ->
                        item {
                            GlassFilterChip(label = mode, selected = multiMonitor == mode, onClick = { multiMonitor = mode })
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Cursor & Sound Schemes", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Windows Aero Glass", "Windows Black (Large)", "Windows Standard Light").forEach { cur ->
                        item {
                            GlassFilterChip(label = cur, selected = cursorScheme == cur, onClick = { cursorScheme = cur })
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Windows Default (Calm)", "High-Tech Synth", "No Sounds").forEach { snd ->
                        item {
                            GlassFilterChip(label = snd, selected = soundScheme == snd, onClick = { soundScheme = snd })
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            onSavePreset(draft.copy(id = "win_${UUID.randomUUID().toString().take(8)}"))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Preset")
                    }
                    Button(
                        onClick = { onExportThemeFile(draft) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_windows_theme_button")
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export .theme")
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showIniPreview = !showIniPreview },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showIniPreview) "Hide .theme Manifest Preview" else "Inspect Generated .theme INI")
                }

                if (showIniPreview) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        Text(
                            text = ThemePackageCodec.generateWindowsThemeIni(draft),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Windows Permissions & Install Note
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Applying on Windows 10 & 11", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Transfer the exported .theme file to your PC (Quick Share, Drive, or USB) and double-click it to apply colors, dark/light modes, cursors, and sounds via official Windows Personalization—no admin hacks required. Deep taskbar/Start menu tweaks remain under Windows Settings > Personalization.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AndroidStudioScreen(
    prefs: StudioPreferences,
    capabilities: DeviceCapabilities,
    onSetThemeMode: (ThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSetFontPairing: (FontPairing) -> Unit,
    onSetSchedule: (Boolean, Int, Int) -> Unit,
    onOpenSystemSettings: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var startHour by remember(prefs.scheduleStartHour) { mutableIntStateOf(prefs.scheduleStartHour) }
    var endHour by remember(prefs.scheduleEndHour) { mutableIntStateOf(prefs.scheduleEndHour) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Android Customization Studio", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Native Material You integration, system dark/light sync, theme scheduling, and direct Android OS panels.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Real Hardware & OS Capability Telemetry
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                    Column {
                        Text("${capabilities.manufacturer} ${capabilities.model}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${capabilities.androidVersion} (API ${capabilities.sdkInt})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CapabilityStatusPill("Material You", capabilities.supportsDynamicColor, Modifier.weight(1f))
                    CapabilityStatusPill("Lock Wall", capabilities.supportsLockScreenWallpaper, Modifier.weight(1f))
                    CapabilityStatusPill("Shortcuts", capabilities.supportsPinnedShortcuts, Modifier.weight(1f))
                }
            }
        }

        // Live Dark/Light & Dynamic Color Engine
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("System Sync & Material You", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeMode.entries) { mode ->
                        val icon = when (mode) {
                            ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                            ThemeMode.LIGHT -> Icons.Rounded.LightMode
                            ThemeMode.DARK -> Icons.Rounded.DarkMode
                            ThemeMode.AMOLED -> Icons.Rounded.NightlightRound
                        }
                        GlassFilterChip(
                            label = mode.label,
                            selected = prefs.themeMode == mode,
                            leadingIcon = icon,
                            onClick = { onSetThemeMode(mode) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                ToggleOptionRow("Material You Dynamic Color (Android 12+)", prefs.dynamicColorEnabled) {
                    onToggleDynamicColor(it)
                }
                Spacer(Modifier.height(10.dp))
                Text("Studio Font Pairing", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FontPairing.entries) { pairing ->
                        GlassFilterChip(
                            label = pairing.label,
                            selected = prefs.fontPairing == pairing,
                            onClick = { onSetFontPairing(pairing) }
                        )
                    }
                }
            }
        }

        // Theme Scheduling
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Automatic Dark Theme Schedule", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Active when Mode is System Sync ($startHour:00 → $endHour:00)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = prefs.scheduledDarkEnabled,
                        onCheckedChange = { onSetSchedule(it, startHour, endHour) }
                    )
                }
                if (prefs.scheduledDarkEnabled) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("19:00–07:00" to (19 to 7), "20:00–07:00" to (20 to 7), "22:00–06:00" to (22 to 6)).forEach { (label, pair) ->
                            GlassFilterChip(
                                label = label,
                                selected = startHour == pair.first && endHour == pair.second,
                                onClick = {
                                    startHour = pair.first
                                    endHour = pair.second
                                    onSetSchedule(true, pair.first, pair.second)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Official Android Settings Bridges
        item {
            SectionHeader(
                title = "System Customization Bridges",
                subtitle = "Open native Android OEM settings directly"
            )
            Spacer(Modifier.height(10.dp))
            val bridges = listOf(
                Triple("Display & Dark Mode", Icons.Rounded.DisplaySettings, Settings.ACTION_DISPLAY_SETTINGS),
                Triple("Default Launcher Apps", Icons.Rounded.Home, Settings.ACTION_HOME_SETTINGS),
                Triple("Sound & Ringtones", Icons.Rounded.VolumeUp, Settings.ACTION_SOUND_SETTINGS),
                Triple("Notification Style", Icons.Rounded.Notifications, Settings.ACTION_NOTIFICATION_ASSISTANT_SETTINGS),
                Triple("System Wallpaper", Icons.Rounded.Wallpaper, android.content.Intent.ACTION_SET_WALLPAPER),
                Triple("Gesture & Accessibility", Icons.Rounded.AccessibilityNew, Settings.ACTION_ACCESSIBILITY_SETTINGS)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                bridges.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (label, icon, action) ->
                            SystemBridgeButton(
                                label = label,
                                icon = icon,
                                onClick = { onOpenSystemSettings(action) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleOptionRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CapabilityStatusPill(
    label: String,
    supported: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (supported) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
        else MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(
                if (supported) "Ready" else "Limited",
                style = MaterialTheme.typography.labelMedium,
                color = if (supported) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SystemBridgeButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

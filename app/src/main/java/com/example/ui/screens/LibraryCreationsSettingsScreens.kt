package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.PackageImportResult
import com.example.data.local.StudioPreferences
import com.example.data.model.FontPairing
import com.example.data.model.IconShape
import com.example.data.model.IconStyle
import com.example.data.model.SoundPackEntity
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WallpaperItemEntity
import com.example.platform.ThemeBundleImportResult
import com.example.ui.components.ColorSwatchButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.LiquidGlassMaterialPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.WallpaperCanvasArtwork
import com.example.ui.theme.parseHexColor
import java.util.UUID

@Composable
fun DownloadsScreen(
    themes: List<ThemePackageEntity>,
    wallpapers: List<WallpaperItemEntity>,
    activeThemeId: String,
    onApplyTheme: (ThemePackageEntity) -> Unit,
    onExportTheme: (ThemePackageEntity) -> Unit,
    onRemoveDownload: (ThemePackageEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val downloadedThemes = remember(themes) { themes.filter { it.isDownloaded } }
    val offlineWallpapers = remember(wallpapers) { wallpapers.filter { it.isDownloaded || it.isFavorite } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("My Downloads & Offline Library", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${downloadedThemes.size} offline themes • ${offlineWallpapers.size} saved wallpapers stored locally.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (downloadedThemes.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.DownloadDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("No Offline Themes Yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tap the download icon on any theme in Discover or Themes to keep it ready offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(downloadedThemes, key = { it.id }) { theme ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            ) {
                                WallpaperCanvasArtwork(
                                    assetKey = theme.wallpaperKey,
                                    primaryHex = theme.primaryHex,
                                    secondaryHex = theme.secondaryHex,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column {
                                Text(theme.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${theme.platforms} • v${theme.version}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onExportTheme(theme) }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Export ${theme.name}")
                        }
                        IconButton(onClick = { onRemoveDownload(theme) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove ${theme.name} from offline downloads")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onApplyTheme(theme) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (theme.id == activeThemeId) "Currently Active" else "Apply Offline Theme")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreationsComposerScreen(
    themes: List<ThemePackageEntity>,
    wallpapers: List<WallpaperItemEntity>,
    soundPacks: List<SoundPackEntity>,
    isPackingBundle: Boolean,
    onSaveCustomTheme: (ThemePackageEntity, Boolean) -> Unit,
    onDeleteCustomTheme: (ThemePackageEntity) -> Unit,
    onApplyTheme: (ThemePackageEntity) -> Unit,
    onExportTheme: (ThemePackageEntity) -> Unit,
    onImportJson: (String) -> PackageImportResult,
    onExportFullBackup: () -> Unit,
    onExportThemeBundle: (List<ThemePackageEntity>, String, String, String, SoundPackEntity?) -> Unit,
    onImportThemeBundleZip: (Uri, (ThemeBundleImportResult) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var primaryHex by remember { mutableStateOf("#3B82F6") }
    var secondaryHex by remember { mutableStateOf("#7C5CFF") }
    var tertiaryHex by remember { mutableStateOf("#06D6A0") }
    var selectedWallpaperKey by remember { mutableStateOf("draw:liquid_aurora") }
    var iconShape by remember { mutableStateOf(IconShape.SQUIRCLE) }
    var iconStyle by remember { mutableStateOf(IconStyle.GLASS) }
    var fontPairing by remember { mutableStateOf(FontPairing.STUDIO_DEFAULT) }
    var glassBlurIntensity by remember { mutableFloatStateOf(0.58f) }
    var glassOpacity by remember { mutableFloatStateOf(0.68f) }
    var selectedSoundPackId by remember { mutableStateOf("") }
    var importFeedback by remember { mutableStateOf<String?>(null) }
    var zipStatusMessage by remember { mutableStateOf<String?>(null) }
    var showBundleSheet by remember { mutableStateOf(false) }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val content = readTextFromUri(context, uri)
            if (content != null) {
                val res = onImportJson(content)
                importFeedback = when (res) {
                    is PackageImportResult.Success -> "Imported \"${res.theme.name}\" — ${res.scanSummary}"
                    is PackageImportResult.Error -> "Import blocked: ${res.reason}"
                }
            } else {
                importFeedback = "Could not read selected file."
            }
        }
    }

    val openZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportThemeBundleZip(uri) { result ->
                zipStatusMessage = when (result) {
                    is ThemeBundleImportResult.Success -> result.summary
                    is ThemeBundleImportResult.Error -> result.reason
                }
            }
        }
    }

    val customThemes = remember(themes) { themes.filter { it.isCustom } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("My Creations & Theme Composer", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Combine palettes, wallpapers, icon shapes, and typography into custom packages—plus verified .uts.json import & backup.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Theme Composer Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Compose New Theme Package", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))

                // Interactive Liquid Glass Material Panel (Live Blur + Frosted Opacity Stage)
                LiquidGlassMaterialPanel(
                    previewTitle = name.ifBlank { "Custom Liquid Glass Theme" },
                    wallpaperKey = selectedWallpaperKey,
                    primaryHex = primaryHex,
                    secondaryHex = secondaryHex,
                    tertiaryHex = tertiaryHex,
                    blurIntensity = glassBlurIntensity,
                    frostedOpacity = glassOpacity,
                    onBlurChange = { glassBlurIntensity = it },
                    onOpacityChange = { glassOpacity = it }
                )

                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Theme Name") },
                    placeholder = { Text("e.g., Midnight Sapphire Glass") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("composer_name_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(180) },
                    label = { Text("Description") },
                    placeholder = { Text("Describe the mood, lighting, and target devices") },
                    maxLines = 2,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))
                Text("Primary Seed Color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#3B82F6", "#7C5CFF", "#00E5A0", "#FF2E93", "#D97757", "#00E5FF").forEach { hex ->
                        ColorSwatchButton(hex = hex, selected = primaryHex == hex, label = hex, onClick = { primaryHex = hex })
                    }
                }

                Text("Secondary & Accent", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#7C5CFF", "#06D6A0", "#F59E0B", "#EC4899", "#38BDF8", "#84A98C").forEach { hex ->
                        ColorSwatchButton(hex = hex, selected = secondaryHex == hex, label = hex, onClick = { secondaryHex = hex })
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Bundled Backdrop", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(wallpapers.take(8), key = { it.id }) { wp ->
                        GlassFilterChip(
                            label = wp.title.take(16),
                            selected = selectedWallpaperKey == wp.assetKey,
                            onClick = { selectedWallpaperKey = wp.assetKey }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Icon Shape & Typography", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IconShape.entries) { s ->
                        GlassFilterChip(label = s.label, selected = iconShape == s, onClick = { iconShape = s })
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FontPairing.entries) { f ->
                        GlassFilterChip(label = f.label, selected = fontPairing == f, onClick = { fontPairing = f })
                    }
                }

                if (soundPacks.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text("Attach Custom Sound Pack (Bundled in ZIP)", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            GlassFilterChip(
                                label = "Default Chime",
                                selected = selectedSoundPackId.isBlank(),
                                onClick = { selectedSoundPackId = "" }
                            )
                        }
                        items(soundPacks, key = { "comp_sp_${it.id}" }) { sp ->
                            GlassFilterChip(
                                label = sp.name,
                                selected = selectedSoundPackId == sp.id,
                                onClick = { selectedSoundPackId = sp.id }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val linkedPack = soundPacks.find { it.id == selectedSoundPackId }
                        val created = ThemePackageEntity(
                            id = "custom_${UUID.randomUUID().toString().take(8)}",
                            name = name.ifBlank { "Custom Studio Theme" },
                            creator = "You",
                            description = description.ifBlank { "Custom composed Material 3 + Liquid Glass package." },
                            category = ThemeCategory.CUSTOM.name,
                            platforms = "Android 12+ • Windows 11",
                            primaryHex = primaryHex,
                            secondaryHex = secondaryHex,
                            tertiaryHex = tertiaryHex,
                            lightBgHex = "#F4F7FC",
                            darkBgHex = "#0A0E1A",
                            wallpaperKey = selectedWallpaperKey,
                            iconShape = iconShape.name,
                            iconStyle = iconStyle.name,
                            widgetPresetId = "widget_clock_glass",
                            fontPairing = fontPairing.name,
                            soundProfile = linkedPack?.name ?: "Studio Custom",
                            compatibilityNotes = "Created locally with Universal Theme Studio Composer.",
                            installSteps = "Tap Apply or Export .uts-bundle.zip to share.",
                            isDownloaded = true,
                            isCustom = true,
                            glassBlurIntensity = glassBlurIntensity,
                            glassOpacity = glassOpacity,
                            soundPackId = selectedSoundPackId
                        )
                        onSaveCustomTheme(created, true)
                        name = ""
                        description = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("composer_save_apply_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save & Apply Custom Theme")
                }
            }
        }

        // Shareable Theme Bundle ZIP Packer & Importer
        item {
            ThemeBundleZipCard(
                customCount = customThemes.size,
                totalCount = themes.size,
                isPacking = isPackingBundle,
                statusMessage = zipStatusMessage,
                onOpenPackerSheet = { showBundleSheet = true },
                onImportZipBundle = {
                    openZipLauncher.launch(
                        arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")
                    )
                }
            )
        }

        // JSON Package Import & Full Backup
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Validated JSON Import & Local Backup", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Imported .uts.json packages are scanned for schema integrity, hex validity, and unsafe payloads before loading.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { openJsonLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_json_button")
                    ) {
                        Icon(Icons.Rounded.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                    OutlinedButton(
                        onClick = onExportFullBackup,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_backup_button")
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Backup All")
                    }
                }
                importFeedback?.let { feedback ->
                    Spacer(Modifier.height(8.dp))
                    Text(feedback, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            SectionHeader(
                title = "Your Custom Creations (${customThemes.size})",
                subtitle = "Locally created, AI-generated, and imported themes"
            )
        }
        if (customThemes.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Create a theme above or save one from Gemini AI Studio to see it here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(customThemes, key = { it.id }) { theme ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(theme.name, style = MaterialTheme.typography.titleMedium)
                            Text(theme.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "Glass Blur ${(theme.glassBlurIntensity * 100).toInt()}% • Frost ${(theme.glassOpacity * 100).toInt()}% • ${theme.soundProfile}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onExportTheme(theme) }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Export ${theme.name}")
                        }
                        IconButton(onClick = { onDeleteCustomTheme(theme) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete ${theme.name}")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = { onApplyTheme(theme) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Apply Creation")
                    }
                }
            }
        }
    }

    if (showBundleSheet) {
        ModalBottomSheet(
            onDismissRequest = { if (!isPackingBundle) showBundleSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ThemeBundlePackerSheetContent(
                allThemes = themes,
                soundPacks = soundPacks,
                isPacking = isPackingBundle,
                onExportBundle = { selected, bundleName, author, notes, soundPack ->
                    onExportThemeBundle(selected, bundleName, author, notes, soundPack)
                    val audioSuffix = if (soundPack != null) " + ${soundPack.name} audio" else ""
                    zipStatusMessage = "Exporting ${selected.size} theme(s)$audioSuffix into \"$bundleName\" ZIP..."
                    showBundleSheet = false
                }
            )
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: StudioPreferences,
    onSetThemeMode: (ThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSetGlassIntensity: (Float) -> Unit,
    onSetFontPairing: (FontPairing) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Studio Settings", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Appearance & Liquid Glass", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeMode.entries) { mode ->
                        GlassFilterChip(
                            label = mode.label,
                            selected = prefs.themeMode == mode,
                            onClick = { onSetThemeMode(mode) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Material You Dynamic Color", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = prefs.dynamicColorEnabled, onCheckedChange = onToggleDynamicColor)
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Liquid Glass Intensity", style = MaterialTheme.typography.labelLarge)
                    Text("${(prefs.glassIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                }
                Slider(
                    value = prefs.glassIntensity,
                    onValueChange = onSetGlassIntensity,
                    valueRange = 0.25f..1.0f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reduced Motion Transitions", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = prefs.reducedMotion, onCheckedChange = onSetReducedMotion)
                }
                Spacer(Modifier.height(8.dp))
                Text("Typography Pairing", style = MaterialTheme.typography.labelLarge)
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

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Data & Privacy (Local-First)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "All themes, wallpapers, icon packs, widget presets, and Windows configurations stay locally on your device in SQLite + DataStore. Photo imports use Android's zero-permission Photo Picker. Only explicit prompts or reference photos you submit inside AI Studio are sent to Gemini via Firebase AI Logic.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export Backup")
                    }
                    OutlinedButton(onClick = onResetDefaults, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset Defaults")
                    }
                }
            }
        }
    }
}

private fun readTextFromUri(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
    }.getOrNull()
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SoundPackEntity
import com.example.data.model.ThemePackageEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.WallpaperCanvasArtwork
import com.example.ui.theme.parseHexColor

@Composable
fun ThemeBundleZipCard(
    customCount: Int,
    totalCount: Int,
    isPacking: Boolean,
    statusMessage: String?,
    onOpenPackerSheet: () -> Unit,
    onImportZipBundle: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.FolderZip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text("Shareable Theme Bundle ZIP", style = MaterialTheme.typography.titleMedium)
                Text(
                    "$customCount custom • $totalCount total themes ready to pack with PNG thumbnails & manifest.json",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Bundle multiple themes into a single .uts-bundle.zip containing validated JSON packages, 600×360 PNG preview cards, and bundle metadata—or import a shared ZIP in one tap.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        if (isPacking) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                Spacer(Modifier.width(10.dp))
                Text("Processing ZIP bundle & PNG thumbnails...", style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenPackerSheet,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_zip_packer_button")
                ) {
                    Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Bundle ZIP")
                }
                OutlinedButton(
                    onClick = onImportZipBundle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_zip_bundle_button")
                ) {
                    Icon(Icons.Rounded.Unarchive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import ZIP")
                }
            }
        }
        statusMessage?.let { msg ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ThemeBundlePackerSheetContent(
    allThemes: List<ThemePackageEntity>,
    soundPacks: List<SoundPackEntity> = emptyList(),
    isPacking: Boolean,
    onExportBundle: (List<ThemePackageEntity>, String, String, String, SoundPackEntity?) -> Unit
) {
    val customThemes = remember(allThemes) { allThemes.filter { it.isCustom } }
    var includeBuiltIn by remember(customThemes.isEmpty()) { mutableStateOf(customThemes.isEmpty()) }
    var bundleName by remember { mutableStateOf("My Studio Collection") }
    var author by remember { mutableStateOf("Studio Creator") }
    var notes by remember { mutableStateOf("") }
    var selectedSoundPackId by remember(soundPacks.firstOrNull()?.id) {
        mutableStateOf(soundPacks.firstOrNull()?.id.orEmpty())
    }

    val displayedThemes = remember(allThemes, customThemes, includeBuiltIn) {
        if (includeBuiltIn) allThemes else customThemes
    }

    var selectedIds by remember(allThemes.size) {
        val defaultSelection = if (customThemes.isNotEmpty()) {
            customThemes.map { it.id }.toSet()
        } else {
            allThemes.take(3).map { it.id }.toSet()
        }
        mutableStateOf(defaultSelection)
    }

    val selectedThemes = remember(allThemes, selectedIds) {
        allThemes.filter { it.id in selectedIds }
    }
    val selectedSoundPack = remember(soundPacks, selectedSoundPackId) {
        soundPacks.find { it.id == selectedSoundPackId }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Create Shareable Theme Bundle ZIP", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Select themes to package with rendered 600×360 PNG preview thumbnails and manifest.json metadata.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = bundleName,
                onValueChange = { bundleName = it.take(44) },
                label = { Text("Bundle Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("zip_bundle_name_input")
            )
            OutlinedTextField(
                value = author,
                onValueChange = { author = it.take(32) },
                label = { Text("Creator") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it.take(140) },
            label = { Text("Bundle Notes (Optional)") },
            placeholder = { Text("e.g., Dark AMOLED + Vaporwave icons for phone & PC") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // Filter Scope & Quick Select Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassFilterChip(
                    label = "Custom (${customThemes.size})",
                    selected = !includeBuiltIn,
                    onClick = { includeBuiltIn = false },
                    modifier = Modifier.testTag("zip_scope_custom")
                )
                GlassFilterChip(
                    label = "Include Built-In",
                    selected = includeBuiltIn,
                    onClick = { includeBuiltIn = true },
                    modifier = Modifier.testTag("zip_scope_all")
                )
            }
            TextButton(
                onClick = {
                    val visibleIds = displayedThemes.map { it.id }.toSet()
                    selectedIds = if (visibleIds.all { it in selectedIds }) {
                        selectedIds - visibleIds
                    } else {
                        selectedIds + visibleIds
                    }
                }
            ) {
                val allVisibleSelected = displayedThemes.isNotEmpty() && displayedThemes.all { it.id in selectedIds }
                Text(if (allVisibleSelected) "Clear" else "Select All")
            }
        }

        // Scrollable Multi-Select Theme List
        if (displayedThemes.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("No Custom Themes Created Yet", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Compose a custom theme first, or toggle \"Include Built-In\" above to bundle curated store themes right now.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(displayedThemes, key = { "zip_pick_${it.id}" }) { theme ->
                    val isChecked = theme.id in selectedIds
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedIds = if (isChecked) selectedIds - theme.id else selectedIds + theme.id
                            }
                            .testTag("zip_theme_row_${theme.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isChecked) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
                        },
                        border = BorderStroke(
                            width = if (isChecked) 1.5.dp else 1.dp,
                            color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                WallpaperCanvasArtwork(
                                    assetKey = theme.wallpaperKey,
                                    primaryHex = theme.primaryHex,
                                    secondaryHex = theme.secondaryHex,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = theme.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    listOf(theme.primaryHex, theme.secondaryHex, theme.tertiaryHex).forEach { hex ->
                                        Box(Modifier.size(10.dp).clip(CircleShape).background(parseHexColor(hex)))
                                    }
                                    Text(
                                        text = if (theme.isCustom) "Custom • ${theme.iconShape}" else "Curated • ${theme.iconShape}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (isChecked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (isChecked) "Selected" else "Not selected",
                                tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Optional Custom Sound Pack Attachment
        if (soundPacks.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Include Custom Sound Pack Audio", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        GlassFilterChip(
                            label = "None",
                            selected = selectedSoundPackId.isBlank(),
                            onClick = { selectedSoundPackId = "" }
                        )
                    }
                    items(soundPacks, key = { "zip_sp_${it.id}" }) { sp ->
                        GlassFilterChip(
                            label = sp.name,
                            selected = selectedSoundPackId == sp.id,
                            onClick = { selectedSoundPackId = sp.id },
                            leadingIcon = Icons.Rounded.AudioFile
                        )
                    }
                }
            }
        }

        // Package Contents Summary Bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            val audioNote = if (selectedSoundPack != null) " + ${selectedSoundPack.name} audio" else ""
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${selectedThemes.size} theme(s) • ${selectedThemes.size} PNGs$audioNote + manifest.json",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Button(
            onClick = { onExportBundle(selectedThemes, bundleName, author, notes, selectedSoundPack) },
            enabled = selectedThemes.isNotEmpty() && !isPacking,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("export_zip_bundle_confirm_button")
        ) {
            if (isPacking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text("Rendering Thumbnails & Packing ZIP...")
            } else {
                Icon(Icons.Rounded.FolderZip, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Export & Share ZIP Bundle (${selectedThemes.size})")
            }
        }
    }
}

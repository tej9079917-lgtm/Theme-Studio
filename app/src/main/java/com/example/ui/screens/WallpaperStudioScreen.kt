package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.WallpaperAdjustments
import com.example.data.model.WallpaperCategory
import com.example.data.model.WallpaperItemEntity
import com.example.data.model.WallpaperTarget
import com.example.ui.components.ColorSwatchButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.WallpaperCanvasArtwork

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperStudioScreen(
    wallpapers: List<WallpaperItemEntity>,
    rotationMode: String,
    isApplying: Boolean,
    onToggleFavorite: (WallpaperItemEntity) -> Unit,
    onImportPhoto: (String) -> Unit,
    onSaveEdits: (WallpaperItemEntity, WallpaperAdjustments) -> Unit,
    onApplyWallpaper: (WallpaperItemEntity, WallpaperAdjustments, WallpaperTarget) -> Unit,
    onSetRotationMode: (String) -> Unit,
    onOpenMaker: () -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(WallpaperCategory.ALL) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var editingWallpaper by remember { mutableStateOf<WallpaperItemEntity?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportPhoto(uri.toString())
        }
    }

    val filtered = remember(wallpapers, search, selectedCategory, favoritesOnly) {
        wallpapers.filter { wp ->
            val catOk = selectedCategory == WallpaperCategory.ALL || wp.category == selectedCategory.name
            val favOk = !favoritesOnly || wp.isFavorite
            val qOk = search.isBlank() || wp.title.contains(search, ignoreCase = true) ||
                wp.category.contains(search, ignoreCase = true)
            catOk && favOk && qOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Wallpaper Studio & Editor", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Adjust filters, overlays & text, design procedural shaders, or apply directly via Android WallpaperManager.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenMaker,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_procedural_maker_button")
                        ) {
                            Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Procedural Maker")
                        }
                        FilledTonalButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_wallpaper_photo_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Import photo", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import Photo")
                        }
                    }
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search 4K, AMOLED, Nature, Space, Live...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Rotation schedule & Favorites bar
                GlassCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Auto Rotation", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Off", "Daily", "Favorites").forEach { mode ->
                                GlassFilterChip(
                                    label = mode,
                                    selected = rotationMode == mode,
                                    onClick = { onSetRotationMode(mode) }
                                )
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        GlassFilterChip(
                            label = "Favorites",
                            selected = favoritesOnly,
                            leadingIcon = Icons.Rounded.Favorite,
                            onClick = { favoritesOnly = !favoritesOnly }
                        )
                    }
                    items(WallpaperCategory.entries) { cat ->
                        GlassFilterChip(
                            label = cat.label,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }
        }

        // 2-column gallery grid inside LazyColumn
        items(filtered.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { wp ->
                    WallpaperGridTile(
                        wallpaper = wp,
                        onOpenEditor = { editingWallpaper = wp },
                        onToggleFavorite = { onToggleFavorite(wp) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    editingWallpaper?.let { current ->
        ModalBottomSheet(
            onDismissRequest = { editingWallpaper = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            WallpaperEditorSheet(
                wallpaper = current,
                isApplying = isApplying,
                onSaveEdits = { adj -> onSaveEdits(current, adj) },
                onApply = { adj, target -> onApplyWallpaper(current, adj, target) }
            )
        }
    }
}

@Composable
private fun WallpaperGridTile(
    wallpaper: WallpaperItemEntity,
    onOpenEditor: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.64f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenEditor)
            .testTag("wallpaper_tile_${wallpaper.id}")
    ) {
        WallpaperCanvasArtwork(
            assetKey = wallpaper.assetKey,
            primaryHex = wallpaper.accentHex,
            secondaryHex = wallpaper.secondaryHex,
            adjustments = WallpaperAdjustments(
                blurRadius = wallpaper.blurRadius,
                brightness = wallpaper.brightness,
                contrast = wallpaper.contrast,
                saturation = wallpaper.saturation,
                overlayText = wallpaper.overlayText
            ),
            contentDescription = wallpaper.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x22000000), Color(0xCC060912))))
        )
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = if (wallpaper.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite ${wallpaper.title}",
                tint = if (wallpaper.isFavorite) Color(0xFFFF6B6B) else Color.White
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = wallpaper.title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = wallpaper.resolutionLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WallpaperEditorSheet(
    wallpaper: WallpaperItemEntity,
    isApplying: Boolean,
    onSaveEdits: (WallpaperAdjustments) -> Unit,
    onApply: (WallpaperAdjustments, WallpaperTarget) -> Unit
) {
    var blur by remember(wallpaper.id) { mutableFloatStateOf(wallpaper.blurRadius) }
    var brightness by remember(wallpaper.id) { mutableFloatStateOf(wallpaper.brightness) }
    var contrast by remember(wallpaper.id) { mutableFloatStateOf(wallpaper.contrast) }
    var saturation by remember(wallpaper.id) { mutableFloatStateOf(wallpaper.saturation) }
    var tintHex by remember(wallpaper.id) { mutableStateOf(wallpaper.accentHex) }
    var tintAlpha by remember(wallpaper.id) { mutableFloatStateOf(0f) }
    var gradientEnabled by remember(wallpaper.id) { mutableStateOf(false) }
    var overlayText by remember(wallpaper.id) { mutableStateOf(wallpaper.overlayText) }

    val currentAdj = WallpaperAdjustments(
        blurRadius = blur,
        brightness = brightness,
        contrast = contrast,
        saturation = saturation,
        tintHex = tintHex,
        tintAlpha = tintAlpha,
        overlayText = overlayText,
        gradientEnabled = gradientEnabled
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(wallpaper.title, style = MaterialTheme.typography.titleLarge)
                Text(wallpaper.resolutionLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = { onSaveEdits(currentAdj) }) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Edits")
            }
        }

        // Live Edited Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(22.dp))
        ) {
            WallpaperCanvasArtwork(
                assetKey = wallpaper.assetKey,
                primaryHex = wallpaper.accentHex,
                secondaryHex = wallpaper.secondaryHex,
                adjustments = currentAdj,
                contentDescription = "Edited preview of ${wallpaper.title}",
                modifier = Modifier.fillMaxSize()
            )
            // Mini Lock Clock preview overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x66000000)
                ) {
                    Text(
                        text = "09:41 • Live Preview",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Filter Sliders
        EditorSliderRow("Frost / Blur", blur, 0f..25f) { blur = it }
        EditorSliderRow("Brightness", brightness, -0.5f..0.5f) { brightness = it }
        EditorSliderRow("Contrast", contrast, 0.6f..1.6f) { contrast = it }
        EditorSliderRow("Saturation", saturation, 0f..1.8f) { saturation = it }
        EditorSliderRow("Tint Overlay", tintAlpha, 0f..0.75f) { tintAlpha = it }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Gradient Scrim Overlay", style = MaterialTheme.typography.titleSmall)
            Switch(checked = gradientEnabled, onCheckedChange = { gradientEnabled = it })
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("#3B82F6", "#7C5CFF", "#06D6A0", "#FF2E93", "#D97757", "#000000").forEach { hex ->
                ColorSwatchButton(
                    hex = hex,
                    selected = tintHex == hex,
                    label = hex,
                    onClick = {
                        tintHex = hex
                        if (tintAlpha < 0.15f) tintAlpha = 0.25f
                    }
                )
            }
        }

        OutlinedTextField(
            value = overlayText,
            onValueChange = { overlayText = it.take(28) },
            label = { Text("Custom Text Overlay (Optional)") },
            placeholder = { Text("e.g., Stay Inspired") },
            leadingIcon = { Icon(Icons.Rounded.AutoFixHigh, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (isApplying) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                Spacer(Modifier.width(10.dp))
                Text("Applying wallpaper to Android...")
            }
        } else {
            Text("Apply via Android WallpaperManager", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { onApply(currentAdj, WallpaperTarget.HOME) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("apply_wallpaper_home"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Home")
                }
                FilledTonalButton(
                    onClick = { onApply(currentAdj, WallpaperTarget.LOCK) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("apply_wallpaper_lock"),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Lock")
                }
                Button(
                    onClick = { onApply(currentAdj, WallpaperTarget.BOTH) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("apply_wallpaper_both"),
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

@Composable
private fun EditorSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(
                text = String.format("%.2f", value),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

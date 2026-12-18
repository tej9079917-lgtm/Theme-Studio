package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemePackageEntity
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.RatingPill
import com.example.ui.components.ThemeLightDarkComparisonCard
import com.example.ui.components.WallpaperCanvasArtwork
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemesDiscoverScreen(
    themes: List<ThemePackageEntity>,
    activeThemeId: String,
    isDiscoverMode: Boolean,
    onApplyTheme: (ThemePackageEntity) -> Unit,
    onToggleFavorite: (ThemePackageEntity) -> Unit,
    onToggleDownload: (ThemePackageEntity) -> Unit,
    onExportJson: (ThemePackageEntity) -> Unit,
    onPreviewSound: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ThemeCategory.ALL) }
    var selectedTheme by remember { mutableStateOf<ThemePackageEntity?>(null) }

    val filtered = remember(themes, searchQuery, selectedCategory) {
        themes.filter { item ->
            val matchesCategory = selectedCategory == ThemeCategory.ALL || item.category == selectedCategory.name
            val matchesSearch = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isDiscoverMode) "Discover Curated Collections" else "Universal Theme Store",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Offline-ready Material You, AMOLED, Glassmorphism, Cyberpunk, iOS & Windows 11 themes with live previews.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search AMOLED, Cyberpunk, Glass, Minimal...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("themes_search_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeCategory.entries) { cat ->
                        GlassFilterChip(
                            label = cat.label,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            modifier = Modifier.testTag("theme_cat_${cat.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No themes match \"$searchQuery\"",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Try switching categories or generate a bespoke theme in AI Studio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { theme ->
                ThemeStoreCard(
                    theme = theme,
                    isActive = theme.id == activeThemeId,
                    onOpenDetail = { selectedTheme = theme },
                    onApply = { onApplyTheme(theme) },
                    onToggleFavorite = { onToggleFavorite(theme) },
                    onToggleDownload = { onToggleDownload(theme) }
                )
            }
        }
    }

    selectedTheme?.let { detail ->
        val latest = themes.find { it.id == detail.id } ?: detail
        ModalBottomSheet(
            onDismissRequest = { selectedTheme = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ThemeDetailSheetContent(
                theme = latest,
                isActive = latest.id == activeThemeId,
                onApply = {
                    onApplyTheme(latest)
                    selectedTheme = null
                },
                onToggleDownload = { onToggleDownload(latest) },
                onExportJson = { onExportJson(latest) },
                onPreviewSound = { onPreviewSound(latest.soundProfile) }
            )
        }
    }
}

@Composable
private fun ThemeStoreCard(
    theme: ThemePackageEntity,
    isActive: Boolean,
    onOpenDetail: () -> Unit,
    onApply: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleDownload: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_card_${theme.id}"),
        onClick = onOpenDetail
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            WallpaperCanvasArtwork(
                assetKey = theme.wallpaperKey,
                primaryHex = theme.primaryHex,
                secondaryHex = theme.secondaryHex,
                contentDescription = "${theme.name} theme artwork",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0x22000000), Color(0xBB070A12))))
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RatingPill(theme.rating)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0x990D1321)
                ) {
                    Text(
                        text = runCatching { ThemeCategory.valueOf(theme.category).label }.getOrDefault(theme.category),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (theme.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (theme.isFavorite) "Remove favorite" else "Favorite theme",
                        tint = if (theme.isFavorite) Color(0xFFFF6B6B) else Color.White
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(theme.primaryHex, theme.secondaryHex, theme.tertiaryHex).forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                    )
                }
                Text(
                    text = theme.platforms,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = theme.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "by ${theme.creator} • v${theme.version}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleDownload) {
                Icon(
                    imageVector = if (theme.isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                    contentDescription = if (theme.isDownloaded) "Saved offline" else "Save offline",
                    tint = if (theme.isDownloaded) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = theme.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onOpenDetail,
                modifier = Modifier.weight(1f)
            ) {
                Text("Preview & Info")
            }
            Button(
                onClick = onApply,
                modifier = Modifier
                    .weight(1f)
                    .testTag("apply_theme_${theme.id}")
            ) {
                if (isActive) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Active")
                } else {
                    Text("Apply Theme")
                }
            }
        }
    }
}

@Composable
private fun ThemeDetailSheetContent(
    theme: ThemePackageEntity,
    isActive: Boolean,
    onApply: () -> Unit,
    onToggleDownload: () -> Unit,
    onExportJson: () -> Unit,
    onPreviewSound: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = theme.name, style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompatibilityBadge(theme.platforms, isWindows = theme.platforms.contains("Windows"))
            RatingPill(theme.rating)
        }
        Text(
            text = theme.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Color Palette Swatches
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Primary" to theme.primaryHex,
                "Secondary" to theme.secondaryHex,
                "Accent" to theme.tertiaryHex,
                "Dark BG" to theme.darkBgHex
            ).forEach { (label, hex) ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                        )
                        Text(label, style = MaterialTheme.typography.labelSmall)
                        Text(hex, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Side-by-Side Light vs Dark / AMOLED Live Comparison
        ThemeLightDarkComparisonCard(theme = theme)

        // Soundscape & Haptics Live Preview
        FilledTonalButton(
            onClick = onPreviewSound,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sheet_preview_sound_button")
        ) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Preview Sound & Haptics • ${theme.soundProfile}")
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Compatibility & Installation", style = MaterialTheme.typography.titleSmall)
                Text(theme.compatibilityNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(theme.installSteps, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Export JSON")
            }
            FilledTonalButton(onClick = onToggleDownload, modifier = Modifier.weight(1f)) {
                Icon(
                    if (theme.isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (theme.isDownloaded) "Offline" else "Download")
            }
        }

        Button(
            onClick = onApply,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sheet_apply_theme_button")
        ) {
            Text(if (isActive) "Re-Apply Active Theme" else "Apply Theme Now")
        }
    }
}

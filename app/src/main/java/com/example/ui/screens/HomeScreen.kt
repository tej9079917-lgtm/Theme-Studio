package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WallpaperItemEntity
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.RatingPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemeLightDarkComparisonCard
import com.example.ui.components.WallpaperCanvasArtwork
import com.example.ui.theme.parseHexColor
import com.example.viewmodel.StudioUiState

@Composable
fun HomeScreen(
    uiState: StudioUiState,
    supportsDynamicColor: Boolean,
    onSetThemeMode: (ThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onApplyTheme: (ThemePackageEntity) -> Unit,
    onRevertTheme: () -> Unit,
    onOpenRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTheme = uiState.activeTheme
    val trendingThemes = uiState.themes.filter { it.isTrending }.ifEmpty { uiState.themes.take(5) }
    val featuredWallpapers = uiState.wallpapers.take(6)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Active Theme & Liquid Glass Deck
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_quick_controls_card"),
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACTIVE PERSONALIZATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = activeTheme?.name ?: "Liquid Aurora Glass",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeTheme?.platforms ?: "Android 12+ • Windows 11",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (uiState.canRevertTheme) {
                        OutlinedButton(
                            onClick = onRevertTheme,
                            modifier = Modifier.testTag("revert_theme_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "Revert previous theme",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Revert")
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Mode Switcher (System Sync / Light / Dark / AMOLED)
                Text(
                    text = "Appearance & System Sync",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                            selected = uiState.preferences.themeMode == mode,
                            leadingIcon = icon,
                            onClick = { onSetThemeMode(mode) },
                            modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Dynamic Color Toggle Row
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ColorLens,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "Material You Dynamic Color",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (supportsDynamicColor) {
                                        "Syncs accent tokens with your Android wallpaper"
                                    } else {
                                        "Adaptive Studio palette active on Android < 12"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.preferences.dynamicColorEnabled,
                            onCheckedChange = onToggleDynamicColor,
                            modifier = Modifier.testTag("dynamic_color_switch")
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onOpenRoute("ai_studio") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_ai_studio_cta")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Theme Lab")
                    }
                    FilledTonalButton(
                        onClick = { onOpenRoute("creations") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_compose_theme_cta")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Compose")
                    }
                }
            }
        }

        // Active Theme Live Side-by-Side Light vs Dark / AMOLED Preview
        if (activeTheme != null) {
            item {
                ThemeLightDarkComparisonCard(theme = activeTheme)
            }
        }

        // Studio Modules Quick Hub
        item {
            SectionHeader(
                title = "Personalization Studios",
                subtitle = "Jump straight into any Android or Windows module"
            )
            Spacer(Modifier.height(10.dp))
            val quickModules = listOf(
                Triple("Themes", Icons.Rounded.Palette, "themes"),
                Triple("Wallpapers", Icons.Rounded.Wallpaper, "wallpapers"),
                Triple("Lock & AOD", Icons.Rounded.LockClock, "lock_aod"),
                Triple("Wallpaper Maker", Icons.Rounded.Brush, "wallpaper_maker"),
                Triple("Remix Lab", Icons.Rounded.AutoFixHigh, "remix_lab"),
                Triple("Sound & Haptics", Icons.Rounded.GraphicEq, "sound_haptics"),
                Triple("Icons", Icons.Rounded.GridView, "icons"),
                Triple("Widgets", Icons.Rounded.Widgets, "widgets"),
                Triple("App Profiles", Icons.Rounded.Apps, "app_customization"),
                Triple("Windows PC", Icons.Rounded.DesktopWindows, "windows_studio"),
                Triple("Android OS", Icons.Rounded.PhoneAndroid, "android_studio"),
                Triple("Downloads", Icons.Rounded.DownloadDone, "downloads")
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                quickModules.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { (title, icon, route) ->
                            QuickModuleTile(
                                title = title,
                                icon = icon,
                                onClick = { onOpenRoute(route) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_tile_$route")
                            )
                        }
                    }
                }
            }
        }

        // Trending Themes
        item {
            SectionHeader(
                title = "Trending Themes",
                subtitle = "Tap Apply for live Material 3 + Liquid Glass re-theming",
                actionLabel = "Explore All",
                onActionClick = { onOpenRoute("discover") }
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(trendingThemes, key = { it.id }) { theme ->
                    TrendingThemeCard(
                        theme = theme,
                        isActive = theme.id == activeTheme?.id,
                        onApply = { onApplyTheme(theme) },
                        onOpenStore = { onOpenRoute("themes") }
                    )
                }
            }
        }

        // Featured Wallpapers
        item {
            SectionHeader(
                title = "Featured Wallpapers",
                subtitle = "4K studio art & procedural backdrops ready to edit or apply",
                actionLabel = "Studio",
                onActionClick = { onOpenRoute("wallpapers") }
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(featuredWallpapers, key = { it.id }) { wp ->
                    FeaturedWallpaperCard(
                        wallpaper = wp,
                        onClick = { onOpenRoute("wallpapers") }
                    )
                }
            }
        }

        // Cross-Platform Continuity Banner
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenRoute("windows_studio") }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DesktopWindows,
                            contentDescription = "Windows Studio",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Windows 10/11 .theme Designer",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Match your PC accent, Mica glass, cursor, and sound scheme—then export a native .theme file.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuickModuleTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TrendingThemeCard(
    theme: ThemePackageEntity,
    isActive: Boolean,
    onApply: () -> Unit,
    onOpenStore: () -> Unit
) {
    GlassCard(
        modifier = Modifier.width(236.dp),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(12.dp),
        onClick = onOpenStore
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            WallpaperCanvasArtwork(
                assetKey = theme.wallpaperKey,
                primaryHex = theme.primaryHex,
                secondaryHex = theme.secondaryHex,
                contentDescription = "${theme.name} preview",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA070A12)))
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RatingPill(theme.rating)
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(theme.primaryHex, theme.secondaryHex, theme.tertiaryHex).forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = theme.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = theme.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompatibilityBadge(
                label = if (theme.platforms.contains("Windows")) "Universal" else "Android",
                isWindows = theme.platforms.contains("Windows")
            )
            if (isActive) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = "Active",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            } else {
                FilledTonalButton(
                    onClick = onApply,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("apply_trending_${theme.id}")
                ) {
                    Text("Apply")
                }
            }
        }
    }
}

@Composable
private fun FeaturedWallpaperCard(
    wallpaper: WallpaperItemEntity,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(136.dp)
            .height(210.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        WallpaperCanvasArtwork(
            assetKey = wallpaper.assetKey,
            primaryHex = wallpaper.accentHex,
            secondaryHex = wallpaper.secondaryHex,
            contentDescription = wallpaper.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC070A12)))
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = wallpaper.title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = wallpaper.resolutionLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}

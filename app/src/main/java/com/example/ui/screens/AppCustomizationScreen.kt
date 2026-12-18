package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCategory
import com.example.data.model.AppProfileEntity
import com.example.data.model.IconShape
import com.example.data.model.IconStyle
import com.example.ui.components.ColorSwatchButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.StyledAppIconTile
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppCustomizationScreen(
    profiles: List<AppProfileEntity>,
    supportsPinnedShortcuts: Boolean,
    onSaveProfile: (AppProfileEntity) -> Unit,
    onPinShortcut: (AppProfileEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(AppCategory.ALL) }
    var editingProfile by remember { mutableStateOf<AppProfileEntity?>(null) }

    val filtered = remember(profiles, selectedCategory) {
        profiles.filter { selectedCategory == AppCategory.ALL || it.category == selectedCategory.name }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Individual App Customization", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Build per-app visual profiles and pin custom-styled home-screen shortcuts using Android ShortcutManager.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Honest Platform Transparency Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Android platform capability notice",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Android Security & API Transparency", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Supported: custom pinned launcher shortcuts (${if (supportsPinnedShortcuts) "Available" else "Launcher-dependent"}), per-app profile metadata & icon pack exports. Android's sandbox does not permit modifying internal UI of third-party apps like WhatsApp or Instagram.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppCategory.entries) { cat ->
                        GlassFilterChip(
                            label = cat.label,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { profile ->
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_profile_card_${profile.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StyledAppIconTile(
                        label = profile.customLabel,
                        icon = iconForApp(profile.id),
                        accentColor = parseHexColor(profile.accentHex),
                        shape = runCatching { IconShape.valueOf(profile.iconShape) }.getOrDefault(IconShape.SQUIRCLE),
                        style = runCatching { IconStyle.valueOf(profile.iconStyle) }.getOrDefault(IconStyle.GLASS),
                        tileSize = 52.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(profile.appName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Profile: ${profile.profileThemeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Tone: ${profile.notificationTone} • ${profile.iconStyle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { editingProfile = profile },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Customize")
                    }
                    FilledTonalButton(
                        onClick = { onPinShortcut(profile) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pin_shortcut_${profile.id}")
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pin Shortcut")
                    }
                }
            }
        }
    }

    editingProfile?.let { current ->
        ModalBottomSheet(
            onDismissRequest = { editingProfile = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            AppProfileEditSheet(
                profile = current,
                onSave = { updated ->
                    onSaveProfile(updated)
                    editingProfile = null
                }
            )
        }
    }
}

@Composable
private fun AppProfileEditSheet(
    profile: AppProfileEntity,
    onSave: (AppProfileEntity) -> Unit
) {
    var customLabel by remember(profile.id) { mutableStateOf(profile.customLabel) }
    var accentHex by remember(profile.id) { mutableStateOf(profile.accentHex) }
    var shape by remember(profile.id) {
        mutableStateOf(runCatching { IconShape.valueOf(profile.iconShape) }.getOrDefault(IconShape.SQUIRCLE))
    }
    var style by remember(profile.id) {
        mutableStateOf(runCatching { IconStyle.valueOf(profile.iconStyle) }.getOrDefault(IconStyle.GLASS))
    }
    var autoSwitch by remember(profile.id) { mutableStateOf(profile.autoSwitchEnabled) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Customize ${profile.appName}", style = MaterialTheme.typography.headlineSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            StyledAppIconTile(
                label = customLabel.ifBlank { profile.appName },
                icon = iconForApp(profile.id),
                accentColor = parseHexColor(accentHex),
                shape = shape,
                style = style,
                tileSize = 68.dp
            )
        }
        OutlinedTextField(
            value = customLabel,
            onValueChange = { customLabel = it.take(18) },
            label = { Text("Custom Shortcut Label") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Text("Icon Shape", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(IconShape.entries) { item ->
                GlassFilterChip(label = item.label, selected = shape == item, onClick = { shape = item })
            }
        }
        Text("Icon Style", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(IconStyle.entries) { item ->
                GlassFilterChip(label = item.label, selected = style == item, onClick = { style = item })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("#25D366", "#E1306C", "#FF3B30", "#3B82F6", "#8B5CF6", "#00E5A0").forEach { hex ->
                ColorSwatchButton(hex = hex, selected = accentHex == hex, label = hex, onClick = { accentHex = hex })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Auto-apply with Studio Profile", style = MaterialTheme.typography.titleSmall)
            Switch(checked = autoSwitch, onCheckedChange = { autoSwitch = it })
        }
        Button(
            onClick = {
                onSave(
                    profile.copy(
                        customLabel = customLabel.ifBlank { profile.appName },
                        accentHex = accentHex,
                        iconShape = shape.name,
                        iconStyle = style.name,
                        autoSwitchEnabled = autoSwitch
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save App Profile")
        }
    }
}

private fun iconForApp(id: String): ImageVector = when (id) {
    "app_whatsapp", "app_telegram", "app_messenger" -> Icons.Rounded.Chat
    "app_youtube" -> Icons.Rounded.PlayCircle
    "app_spotify" -> Icons.Rounded.MusicNote
    "app_chrome" -> Icons.Rounded.Public
    "app_gmail" -> Icons.Rounded.Email
    "app_games" -> Icons.Rounded.SportsEsports
    else -> Icons.Rounded.Apps
}

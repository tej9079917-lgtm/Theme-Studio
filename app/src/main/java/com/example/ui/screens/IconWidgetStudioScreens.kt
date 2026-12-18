package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.IconPackEntity
import com.example.data.model.IconShape
import com.example.data.model.IconStyle
import com.example.data.model.WidgetPresetEntity
import com.example.data.model.WidgetType
import com.example.ui.components.ColorSwatchButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StyledAppIconTile
import com.example.ui.components.toComposeShape
import com.example.ui.theme.parseHexColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun IconStudioScreen(
    iconPacks: List<IconPackEntity>,
    onSavePack: (IconPackEntity) -> Unit,
    onActivatePack: (IconPackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePack = iconPacks.find { it.isActive } ?: iconPacks.firstOrNull()
    var packName by remember(activePack?.id) { mutableStateOf(activePack?.name ?: "My Liquid Pack") }
    var shape by remember(activePack?.id) {
        mutableStateOf(runCatching { IconShape.valueOf(activePack?.shape ?: "SQUIRCLE") }.getOrDefault(IconShape.SQUIRCLE))
    }
    var style by remember(activePack?.id) {
        mutableStateOf(runCatching { IconStyle.valueOf(activePack?.style ?: "GLASS") }.getOrDefault(IconStyle.GLASS))
    }
    var primaryHex by remember(activePack?.id) { mutableStateOf(activePack?.primaryHex ?: "#3B82F6") }
    var secondaryHex by remember(activePack?.id) { mutableStateOf(activePack?.secondaryHex ?: "#7C5CFF") }
    var scalePercent by remember(activePack?.id) { mutableIntStateOf(activePack?.scalePercent ?: 92) }
    var customGlyphUri by remember(activePack?.id) { mutableStateOf(activePack?.customImageUri ?: "") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) customGlyphUri = uri.toString()
    }

    val sampleApps = listOf(
        "Phone" to Icons.Rounded.Phone,
        "Messages" to Icons.Rounded.Chat,
        "Camera" to Icons.Rounded.CameraAlt,
        "Music" to Icons.Rounded.MusicNote,
        "Browser" to Icons.Rounded.Public,
        "Mail" to Icons.Rounded.Mail,
        "Calendar" to Icons.Rounded.CalendarMonth,
        "Files" to Icons.Rounded.Folder
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Icon Customization Studio", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Craft Squircle, Teardrop, Cylinder, Leaf, Pebble & Hexagon adaptive icon packs with live geometric masking.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live Interactive Icon Grid Preview
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Live Icon Pack Preview", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${shape.label} • ${style.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(14.dp))
                val tileSize = (44 + ((scalePercent - 75) * 0.45f)).coerceIn(44f, 60f).dp
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    sampleApps.chunked(4).forEachIndexed { rowIdx, row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEachIndexed { colIdx, (label, icon) ->
                                val tint = if ((rowIdx + colIdx) % 2 == 0) parseHexColor(primaryHex) else parseHexColor(secondaryHex)
                                StyledAppIconTile(
                                    label = label,
                                    icon = icon,
                                    accentColor = tint,
                                    shape = shape,
                                    style = style,
                                    tileSize = tileSize
                                )
                            }
                        }
                    }
                }

                if (customGlyphUri.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val maskShape = shape.toComposeShape()
                        AsyncImage(
                            model = customGlyphUri,
                            contentDescription = "Custom imported icon preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(maskShape)
                                .border(1.5.dp, parseHexColor(primaryHex), maskShape)
                        )
                        Column {
                            Text("Custom Masked Icon Asset", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Imported image masked to ${shape.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Controls Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = packName,
                    onValueChange = { packName = it.take(36) },
                    label = { Text("Icon Pack Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Adaptive Icon Shape Presets", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = shape.tagline,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(IconShape.entries) { item ->
                        AdaptiveShapePresetCard(
                            shapePreset = item,
                            selected = shape == item,
                            primaryColor = parseHexColor(primaryHex),
                            secondaryColor = parseHexColor(secondaryHex),
                            onClick = { shape = item },
                            modifier = Modifier.testTag("icon_shape_${item.name.lowercase()}")
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Surface Style", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IconStyle.entries) { item ->
                        GlassFilterChip(
                            label = item.label,
                            selected = style == item,
                            onClick = { style = item },
                            modifier = Modifier.testTag("icon_style_${item.name.lowercase()}")
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Primary Accent Tint", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#3B82F6", "#7C5CFF", "#06D6A0", "#00E5FF", "#FF2E93", "#F59E0B").forEach { hex ->
                        ColorSwatchButton(
                            hex = hex,
                            selected = primaryHex == hex,
                            label = hex,
                            onClick = { primaryHex = hex }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Icon Size Scale", style = MaterialTheme.typography.labelMedium)
                    Text("$scalePercent%", style = MaterialTheme.typography.labelSmall)
                }
                Slider(
                    value = scalePercent.toFloat(),
                    onValueChange = { scalePercent = it.toInt() },
                    valueRange = 75f..105f
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import PNG")
                    }
                    Button(
                        onClick = {
                            val newPack = IconPackEntity(
                                id = "icons_custom_${UUID.randomUUID().toString().take(8)}",
                                name = packName.ifBlank { "Custom Icon Pack" },
                                shape = shape.name,
                                style = style.name,
                                primaryHex = primaryHex,
                                secondaryHex = secondaryHex,
                                scalePercent = scalePercent,
                                customImageUri = customGlyphUri,
                                isCustom = true,
                                isActive = true
                            )
                            onSavePack(newPack)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_icon_pack_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Pack")
                    }
                }
            }
        }

        // Saved Icon Packs List
        item {
            SectionHeader(title = "Saved Icon Packs", subtitle = "Tap any pack to preview & activate")
        }
        items(iconPacks, key = { it.id }) { pack ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onActivatePack(pack) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StyledAppIconTile(
                            label = "",
                            icon = Icons.Rounded.CameraAlt,
                            accentColor = parseHexColor(pack.primaryHex),
                            shape = runCatching { IconShape.valueOf(pack.shape) }.getOrDefault(IconShape.SQUIRCLE),
                            style = runCatching { IconStyle.valueOf(pack.style) }.getOrDefault(IconStyle.GLASS),
                            tileSize = 44.dp
                        )
                        Column {
                            Text(pack.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${pack.shape} • ${pack.style} • ${pack.scalePercent}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (pack.isActive) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Active pack",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptiveShapePresetCard(
    shapePreset: IconShape,
    selected: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val composeShape = shapePreset.toComposeShape()
    Surface(
        modifier = modifier
            .width(86.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            scheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            scheme.surfaceContainerLowest.copy(alpha = 0.65f)
        },
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) scheme.primary else scheme.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(composeShape)
                    .background(
                        Brush.linearGradient(
                            if (selected) {
                                listOf(primaryColor, secondaryColor)
                            } else {
                                listOf(primaryColor.copy(alpha = 0.55f), secondaryColor.copy(alpha = 0.35f))
                            }
                        )
                    )
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = Color.White.copy(alpha = if (selected) 0.85f else 0.38f),
                        shape = composeShape
                    )
            )
            Text(
                text = shapePreset.label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WidgetStudioScreen(
    widgets: List<WidgetPresetEntity>,
    onSaveWidget: (WidgetPresetEntity) -> Unit,
    onDeleteWidget: (WidgetPresetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedType by remember { mutableStateOf(WidgetType.CLOCK) }
    var widgetName by remember { mutableStateOf("Frosted Studio Clock") }
    var sizeLabel by remember { mutableStateOf("4x2") }
    var accentHex by remember { mutableStateOf("#3B82F6") }
    var glassAlpha by remember { mutableFloatStateOf(0.28f) }
    var cornerDp by remember { mutableIntStateOf(24) }
    var customText by remember { mutableStateOf("Focus • Create • Personalize") }
    var isTransparent by remember { mutableStateOf(false) }

    val draftWidget = WidgetPresetEntity(
        id = "draft",
        name = widgetName,
        widgetType = selectedType.name,
        sizeLabel = sizeLabel,
        accentHex = accentHex,
        glassAlpha = if (isTransparent) 0.04f else glassAlpha,
        cornerDp = cornerDp,
        customText = customText,
        isTransparent = isTransparent
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Widget Studio", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Customize live Clock, Weather, Music, Battery, Calendar, Notes, System HUD, Photo & Transparent widgets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Widget Type Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WidgetType.entries) { type ->
                    GlassFilterChip(
                        label = type.label,
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                            widgetName = "Studio ${type.label}"
                            isTransparent = (type == WidgetType.TRANSPARENT)
                        },
                        modifier = Modifier.testTag("widget_type_${type.name.lowercase()}")
                    )
                }
            }
        }

        // Live Interactive Widget Canvas Preview
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF0A0E1B),
                                parseHexColor(accentHex).copy(alpha = 0.45f),
                                Color(0xFF131B2E)
                            )
                        )
                    )
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                LiveWidgetPreviewCard(widget = draftWidget)
            }
        }

        // Widget Inspector Controls
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = widgetName,
                    onValueChange = { widgetName = it.take(36) },
                    label = { Text("Widget Preset Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = customText,
                    onValueChange = { customText = it.take(48) },
                    label = { Text("Widget Caption / Note Text") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("2x2", "4x2", "4x4").forEach { size ->
                        GlassFilterChip(
                            label = size,
                            selected = sizeLabel == size,
                            onClick = { sizeLabel = size }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("#3B82F6", "#7C5CFF", "#06D6A0", "#FF2E93", "#F59E0B", "#E2E8F0").forEach { hex ->
                        ColorSwatchButton(
                            hex = hex,
                            selected = accentHex == hex,
                            label = hex,
                            onClick = { accentHex = hex }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Transparent Glass Mode", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isTransparent, onCheckedChange = { isTransparent = it })
                }
                if (!isTransparent) {
                    Text("Glass Opacity (${(glassAlpha * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
                    Slider(value = glassAlpha, onValueChange = { glassAlpha = it }, valueRange = 0.08f..0.72f)
                }
                Text("Corner Radius (${cornerDp}dp)", style = MaterialTheme.typography.labelMedium)
                Slider(value = cornerDp.toFloat(), onValueChange = { cornerDp = it.toInt() }, valueRange = 8f..34f)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onSaveWidget(
                            draftWidget.copy(
                                id = "widget_custom_${UUID.randomUUID().toString().take(8)}",
                                isPinnedPreview = true
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_widget_preset_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Widget Preset to Studio")
                }
            }
        }

        item {
            SectionHeader(
                title = "Saved Widget Library",
                subtitle = "${widgets.size} presets available for Theme Composer"
            )
        }

        items(widgets, key = { it.id }) { item ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${item.widgetType} • ${item.sizeLabel} • ${item.cornerDp}dp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteWidget(item) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete ${item.name}")
                    }
                }
                Spacer(Modifier.height(8.dp))
                LiveWidgetPreviewCard(widget = item)
            }
        }
    }
}

@Composable
fun LiveWidgetPreviewCard(
    widget: WidgetPresetEntity,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(widget.accentHex)
    val type = runCatching { WidgetType.valueOf(widget.widgetType) }.getOrDefault(WidgetType.CLOCK)
    val shape = RoundedCornerShape(widget.cornerDp.dp)
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date()) }

    Surface(
        modifier = modifier
            .fillMaxWidth(if (widget.sizeLabel == "2x2") 0.62f else 1f),
        shape = shape,
        color = if (widget.isTransparent) Color.White.copy(alpha = 0.06f) else Color(0xFF0E1424).copy(alpha = widget.glassAlpha.coerceIn(0.12f, 0.85f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when (type) {
                WidgetType.CLOCK -> {
                    Text(timeText, style = MaterialTheme.typography.displayLarge, color = Color.White)
                    Text("$dateText • ${widget.customText}", style = MaterialTheme.typography.labelMedium, color = accent)
                }
                WidgetType.WEATHER -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(34.dp))
                        Column {
                            Text("22° Clear", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Text("H: 25°  L: 16° • ${widget.customText}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                        }
                    }
                }
                WidgetType.MUSIC -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White)
                            }
                            Column {
                                Text("Midnight Glass", style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(widget.customText, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f), maxLines = 1)
                            }
                        }
                        Row {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                            Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = accent)
                        }
                    }
                }
                WidgetType.BATTERY -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = accent)
                        Text("88%", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    }
                    LinearProgressIndicator(progress = { 0.88f }, color = accent, trackColor = Color.White.copy(alpha = 0.16f), modifier = Modifier.fillMaxWidth().clip(CircleShape))
                    Text("Optimized OLED Power", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                }
                WidgetType.CALENDAR -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accent)
                        Text(dateText.uppercase(), style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                    Text(widget.customText, style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                WidgetType.SYSTEM_INFO -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = accent)
                        Text("SYSTEM TELEMETRY", style = MaterialTheme.typography.labelMedium, color = accent)
                    }
                    Text("${Build.MODEL} • Android ${Build.VERSION.RELEASE}", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    Text("API ${Build.VERSION.SDK_INT} • Liquid Engine Ready", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                }
                WidgetType.PHOTO -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
                        Column {
                            Text("Pinned Gallery Frame", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text(widget.customText, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                        }
                    }
                }
                WidgetType.NOTES -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.StickyNote2, contentDescription = null, tint = accent)
                        Text("Quick Note", style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                    Text(widget.customText, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
                WidgetType.CUSTOM_TEXT, WidgetType.TRANSPARENT -> {
                    Text(
                        text = widget.customText.ifBlank { "Universal Theme Studio" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(dateText, style = MaterialTheme.typography.labelSmall, color = accent)
                }
            }
        }
    }
}

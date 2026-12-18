package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.IconShape
import com.example.data.model.IconStyle
import com.example.data.model.WallpaperAdjustments
import com.example.data.model.WindowsPresetEntity
import com.example.platform.AndroidCustomizationBridge
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.parseHexColor

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val glass = LocalLiquidGlass.current
    val glowAlpha = if (glass.isAmoled) 0.10f else if (glass.isDark) 0.22f else 0.16f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(scheme.primary.copy(alpha = glowAlpha), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.maxDimension * 0.55f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(scheme.secondary.copy(alpha = glowAlpha * 0.9f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.34f),
                    radius = size.maxDimension * 0.50f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(scheme.tertiary.copy(alpha = glowAlpha * 0.7f), Color.Transparent),
                    center = Offset(size.width * 0.35f, size.height * 0.92f),
                    radius = size.maxDimension * 0.45f
                )
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    accentTint: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val glass = LocalLiquidGlass.current

    val combinedOpacity = ((glass.frostedOpacity * 0.75f) + (glass.intensity * 0.25f)).coerceIn(0.25f, 0.95f)
    val baseAlpha = when {
        glass.isAmoled -> (combinedOpacity * 0.78f).coerceIn(0.24f, 0.88f)
        glass.isDark -> (combinedOpacity * 0.92f).coerceIn(0.26f, 0.94f)
        else -> (0.48f + combinedOpacity * 0.48f).coerceIn(0.36f, 0.96f)
    }

    val containerColor = if (accentTint != null) {
        scheme.surfaceContainer.copy(alpha = baseAlpha)
    } else {
        scheme.surfaceContainerHigh.copy(alpha = baseAlpha)
    }

    val frostRimBoost = 0.72f + (glass.blurIntensity * 0.48f)
    val specularTop = if (glass.isDark) {
        Color.White.copy(alpha = (0.15f * glass.intensity * frostRimBoost).coerceIn(0.08f, 0.36f))
    } else {
        Color.White.copy(alpha = (0.72f + glass.blurIntensity * 0.24f).coerceIn(0.65f, 0.96f))
    }
    val specularBottom = if (glass.isDark) {
        (accentTint ?: scheme.primary).copy(alpha = (0.12f + glass.blurIntensity * 0.14f).coerceIn(0.10f, 0.30f))
    } else {
        scheme.outlineVariant.copy(alpha = (0.50f + glass.blurIntensity * 0.25f).coerceIn(0.45f, 0.80f))
    }

    val cardModifier = if (onClick != null) {
        modifier.clip(shape).clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = containerColor,
        tonalElevation = if (glass.isAmoled) 0.dp else (1.dp + (glass.blurIntensity * 3f).dp),
        border = BorderStroke(
            width = (0.9f + glass.blurIntensity * 0.5f).dp,
            brush = Brush.linearGradient(listOf(specularTop, specularBottom))
        )
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun GlassFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val scheme = MaterialTheme.colorScheme
    val glass = LocalLiquidGlass.current
    val bg = if (selected) {
        scheme.primary
    } else {
        scheme.surfaceContainerHigh.copy(alpha = if (glass.isDark) 0.65f else 0.85f)
    }
    val fg = if (selected) scheme.onPrimary else scheme.onSurface

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) scheme.primary else scheme.outlineVariant.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ColorSwatchButton(
    hex: String,
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = parseHexColor(hex)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = "Select color $label ($hex)" }
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.4f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun WallpaperCanvasArtwork(
    assetKey: String,
    primaryHex: String,
    secondaryHex: String,
    modifier: Modifier = Modifier,
    adjustments: WallpaperAdjustments? = null,
    contentDescription: String = "Wallpaper preview"
) {
    val drawableRes = AndroidCustomizationBridge.resolveDrawableRes(assetKey)
    val c1 = parseHexColor(primaryHex)
    val c2 = parseHexColor(secondaryHex)

    val colorFilter = adjustments?.let { adj ->
        val sat = ColorMatrix().apply { setToSaturation(adj.saturation.coerceIn(0f, 2f)) }
        val contrast = adj.contrast.coerceIn(0.5f, 1.8f)
        val translate = ((-0.5f * contrast + 0.5f) * 255f) + (adj.brightness * 110f)
        val bc = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        sat.timesAssign(bc)
        ColorFilter.colorMatrix(sat)
    }

    Box(modifier = modifier) {
        when {
            drawableRes != null -> {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            assetKey.startsWith("uri:") -> {
                AsyncImage(
                    model = assetKey.removePrefix("uri:"),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                val spec = com.example.platform.ProceduralArtEngine.parseSpec(assetKey, primaryHex, secondaryHex)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    with(com.example.platform.ProceduralArtEngine) {
                        drawProceduralArt(spec)
                    }
                }
            }
        }

        if (adjustments != null) {
            if (adjustments.tintAlpha > 0.02f || adjustments.gradientEnabled) {
                val tint = parseHexColor(adjustments.tintHex, c1)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (adjustments.gradientEnabled) {
                                Brush.verticalGradient(
                                    listOf(
                                        tint.copy(alpha = adjustments.tintAlpha.coerceIn(0.18f, 0.75f)),
                                        Color(0x88080C18)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        tint.copy(alpha = adjustments.tintAlpha),
                                        tint.copy(alpha = adjustments.tintAlpha)
                                    )
                                )
                            }
                        )
                )
            }
            if (adjustments.blurRadius > 0.5f) {
                // Soft frost simulation compatible across all API 24+ devices
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = (adjustments.blurRadius / 40f).coerceIn(0f, 0.24f)))
                )
            }
            if (adjustments.overlayText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 34.dp, start = 16.dp, end = 16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = adjustments.overlayText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun StyledAppIconTile(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    shape: IconShape,
    style: IconStyle,
    tileSize: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val cornerShape = shape.toComposeShape()

    val bgBrush = when (style) {
        IconStyle.GLASS -> Brush.linearGradient(
            listOf(accentColor.copy(alpha = 0.75f), accentColor.copy(alpha = 0.35f))
        )
        IconStyle.NEON -> Brush.linearGradient(
            listOf(Color(0xFF0A0E1A), Color(0xFF141B2D))
        )
        IconStyle.THREE_D -> Brush.verticalGradient(
            listOf(accentColor.copy(alpha = 0.95f), accentColor.copy(alpha = 0.55f))
        )
        IconStyle.MINIMALIST -> Brush.linearGradient(
            listOf(accentColor.copy(alpha = 0.20f), accentColor.copy(alpha = 0.14f))
        )
        IconStyle.TRANSPARENT -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.05f))
        )
    }

    val borderColor = when (style) {
        IconStyle.NEON -> accentColor
        IconStyle.GLASS -> Color.White.copy(alpha = 0.45f)
        IconStyle.TRANSPARENT -> Color.White.copy(alpha = 0.32f)
        IconStyle.THREE_D -> Color.White.copy(alpha = 0.35f)
        IconStyle.MINIMALIST -> accentColor.copy(alpha = 0.45f)
    }

    val glyphTint = when (style) {
        IconStyle.NEON -> accentColor
        IconStyle.MINIMALIST -> accentColor
        else -> Color.White
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(cornerShape)
                .background(bgBrush)
                .border(
                    width = if (style == IconStyle.NEON) 1.8.dp else 1.dp,
                    color = borderColor,
                    shape = cornerShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = glyphTint,
                modifier = Modifier.size(tileSize * 0.48f)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun WindowsDesktopMockup(
    preset: WindowsPresetEntity,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(preset.accentHex)
    val desktopBg = if (preset.systemDarkMode) Color(0xFF0A0F1D) else Color(0xFFE7EEF8)
    val windowBg = if (preset.appDarkMode) {
        Color(0xFF171C28).copy(alpha = if (preset.transparencyMica) 0.84f else 0.98f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = if (preset.transparencyMica) 0.86f else 0.98f)
    }
    val textColor = if (preset.appDarkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        desktopBg,
                        accent.copy(alpha = if (preset.systemDarkMode) 0.42f else 0.25f),
                        desktopBg
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
    ) {
        // Floating Explorer / Settings Window
        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 26.dp)
                .fillMaxWidth(0.76f)
                .height(114.dp),
            shape = RoundedCornerShape(14.dp),
            color = windowBg,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DesktopWindows,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981)))
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent.copy(alpha = 0.20f))
                            .padding(8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = if (preset.transparencyMica) "Mica Glass ON" else "Solid Surface",
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.accentHex,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "${preset.targetOs} • ${preset.multiMonitorMode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
        }

        // Taskbar
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(34.dp)
                .background(
                    if (preset.systemDarkMode) Color(0xCC0D121F) else Color(0xDDF1F5F9)
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (preset.taskbarCenter) Arrangement.Center else Arrangement.Start
        ) {
            repeat(5) { idx ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (idx == 0) accent else accent.copy(alpha = 0.45f))
                )
            }
        }
    }
}

@Composable
fun CompatibilityBadge(
    label: String,
    isWindows: Boolean = false,
    isAi: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    val icon = when {
        isAi -> Icons.Rounded.AutoAwesome
        isWindows -> Icons.Rounded.DesktopWindows
        else -> Icons.Rounded.PhoneAndroid
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = scheme.primaryContainer.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.onPrimaryContainer,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun RatingPill(rating: Float) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = String.format("%.1f", rating),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

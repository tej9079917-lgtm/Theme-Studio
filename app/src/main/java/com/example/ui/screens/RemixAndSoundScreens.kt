package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import android.net.Uri
import com.example.data.local.StudioPreferences
import com.example.data.model.HapticPattern
import com.example.data.model.SoundPackEntity
import com.example.data.model.SoundSlot
import com.example.data.model.SoundSynthPreset
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemePackageEntity
import com.example.platform.ImportedAudioSlot
import com.example.platform.SoundHapticsEngine
import com.example.platform.SoundscapeProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemeLightDarkComparisonCard
import com.example.ui.theme.parseHexColor
import com.example.ui.theme.toHexString
import java.util.UUID

@Composable
fun ThemeRemixLabScreen(
    themes: List<ThemePackageEntity>,
    onSaveAndApplyRemix: (ThemePackageEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (themes.size < 2) {
        GlassCard(modifier = modifier.fillMaxWidth()) {
            Text("Loading themes for Remix Lab...")
        }
        return
    }

    var themeAId by remember(themes.first().id) { mutableStateOf(themes.first().id) }
    var themeBId by remember(themes.getOrNull(1)?.id) {
        mutableStateOf(themes.find { it.id == "theme_vapor_1984" }?.id ?: themes[1].id)
    }
    var blendRatio by remember { mutableFloatStateOf(0.5f) }
    var wallpaperFromB by remember { mutableStateOf(true) }
    var iconsFromB by remember { mutableStateOf(false) }
    var fontFromB by remember { mutableStateOf(false) }
    var soundFromB by remember { mutableStateOf(true) }
    var customRemixName by remember { mutableStateOf("") }

    val themeA = themes.find { it.id == themeAId } ?: themes[0]
    val themeB = themes.find { it.id == themeBId } ?: themes[1]

    val blendedPrimary = lerp(parseHexColor(themeA.primaryHex), parseHexColor(themeB.primaryHex), blendRatio).toHexString()
    val blendedSecondary = lerp(parseHexColor(themeA.secondaryHex), parseHexColor(themeB.secondaryHex), blendRatio).toHexString()
    val blendedTertiary = lerp(parseHexColor(themeA.tertiaryHex), parseHexColor(themeB.tertiaryHex), blendRatio).toHexString()
    val blendedLightBg = lerp(parseHexColor(themeA.lightBgHex), parseHexColor(themeB.lightBgHex), blendRatio).toHexString()
    val blendedDarkBg = lerp(parseHexColor(themeA.darkBgHex), parseHexColor(themeB.darkBgHex), blendRatio).toHexString()

    val defaultRemixName = "${themeA.name.substringBefore(" ")} × ${themeB.name.substringBefore(" ")}"
    val previewRemix = ThemePackageEntity(
        id = "remix_preview",
        name = customRemixName.ifBlank { defaultRemixName },
        creator = "Theme Remix Lab",
        description = "Hybrid remix blending ${themeA.name} (${((1f - blendRatio) * 100).toInt()}%) with ${themeB.name} (${(blendRatio * 100).toInt()}%).",
        category = ThemeCategory.CUSTOM.name,
        platforms = "Android 12+ • Windows 11",
        primaryHex = blendedPrimary,
        secondaryHex = blendedSecondary,
        tertiaryHex = blendedTertiary,
        lightBgHex = blendedLightBg,
        darkBgHex = blendedDarkBg,
        wallpaperKey = if (wallpaperFromB) themeB.wallpaperKey else themeA.wallpaperKey,
        iconShape = if (iconsFromB) themeB.iconShape else themeA.iconShape,
        iconStyle = if (iconsFromB) themeB.iconStyle else themeA.iconStyle,
        widgetPresetId = themeA.widgetPresetId,
        fontPairing = if (fontFromB) themeB.fontPairing else themeA.fontPairing,
        soundProfile = if (soundFromB) themeB.soundProfile else themeA.soundProfile,
        compatibilityNotes = "Remixed locally from ${themeA.name} & ${themeB.name}.",
        installSteps = "Tap Apply to re-skin Studio immediately.",
        isDownloaded = true,
        isCustom = true
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Theme Remix Lab", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Blend palettes and mix wallpapers, icons, typography, and soundscapes from any two themes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = {
                        val shuffled = themes.shuffled()
                        themeAId = shuffled[0].id
                        themeBId = shuffled[1].id
                        blendRatio = 0.5f
                    },
                    modifier = Modifier.testTag("remix_shuffle_button")
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle pair", modifier = Modifier.size(18.dp))
                }
            }
        }

        // Live Side-by-Side Light vs Dark Comparison of the Remixed Theme
        item {
            ThemeLightDarkComparisonCard(theme = previewRemix)
        }

        // Theme A & B Selectors + Ingredient Mixer
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Theme A (Base)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(themes, key = { "a_${it.id}" }) { t ->
                        GlassFilterChip(
                            label = t.name,
                            selected = themeAId == t.id,
                            onClick = { themeAId = t.id }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Theme B (Donor)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(themes, key = { "b_${it.id}" }) { t ->
                        GlassFilterChip(
                            label = t.name,
                            selected = themeBId == t.id,
                            onClick = { themeBId = t.id }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Palette Blend Ratio", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${((1f - blendRatio) * 100).toInt()}% A  •  ${(blendRatio * 100).toInt()}% B",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Slider(value = blendRatio, onValueChange = { blendRatio = it }, valueRange = 0f..1f)

                Spacer(Modifier.height(8.dp))
                Text("Component Sources", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                IngredientToggleRow("Wallpaper Backdrop", themeA.name, themeB.name, wallpaperFromB) { wallpaperFromB = it }
                IngredientToggleRow("Icon Shape & Style", themeA.iconStyle, themeB.iconStyle, iconsFromB) { iconsFromB = it }
                IngredientToggleRow("Typography Pairing", themeA.fontPairing, themeB.fontPairing, fontFromB) { fontFromB = it }
                IngredientToggleRow("Soundscape Profile", themeA.soundProfile, themeB.soundProfile, soundFromB) { soundFromB = it }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = customRemixName,
                    onValueChange = { customRemixName = it.take(40) },
                    label = { Text("Remix Name") },
                    placeholder = { Text(defaultRemixName) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        onSaveAndApplyRemix(
                            previewRemix.copy(
                                id = "remix_${UUID.randomUUID().toString().take(8)}",
                                createdAt = System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_apply_remix_button")
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save & Apply Hybrid Theme")
                }
            }
        }
    }
}

@Composable
private fun IngredientToggleRow(
    label: String,
    sourceA: String,
    sourceB: String,
    useB: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = if (useB) "From B: $sourceB" else "From A: $sourceA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = useB, onCheckedChange = onToggle)
    }
}

@Composable
fun SoundHapticsScreen(
    prefs: StudioPreferences,
    soundPacks: List<SoundPackEntity>,
    onPreviewSound: (SoundscapeProfile, HapticPattern) -> Unit,
    onPreviewHaptic: (HapticPattern) -> Unit,
    onSaveSoundHaptics: (String, HapticPattern, Boolean) -> Unit,
    onPreviewSynthSlot: (SoundSynthPreset, SoundSlot, Float, Float) -> Unit,
    onPreviewSoundFile: (String) -> Unit,
    onImportSlotAudio: (SoundSlot, Uri, (ImportedAudioSlot) -> Unit) -> Unit,
    onSaveCustomSoundPack: (String, SoundSynthPreset, Float, Float, ImportedAudioSlot?, ImportedAudioSlot?, ImportedAudioSlot?, () -> Unit) -> Unit,
    onExportSoundPackZip: (SoundPackEntity) -> Unit,
    onDeleteSoundPack: (SoundPackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSound by remember(prefs.activeSoundProfile) { mutableStateOf(prefs.activeSoundProfile) }
    var selectedHaptic by remember(prefs.hapticPattern) { mutableStateOf(prefs.hapticPattern) }
    var hapticsEnabled by remember(prefs.hapticsEnabled) { mutableStateOf(prefs.hapticsEnabled) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Soundscape & Haptic Studio", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Generate custom WAV sound packs (Notification, Ringtone & UI Click), import your own audio files, and audition tactile waveforms.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Custom Sound Pack Generator (Synth + Audio File Import)
        item {
            CustomSoundPackGeneratorCard(
                onPreviewSynth = onPreviewSynthSlot,
                onPreviewFile = onPreviewSoundFile,
                onImportSlotUri = onImportSlotAudio,
                onSaveSoundPack = onSaveCustomSoundPack
            )
        }

        if (soundPacks.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Saved Custom Sound Packs (${soundPacks.size})",
                    subtitle = "Attachable in Theme Composer & Shareable ZIP Bundles"
                )
            }
            items(soundPacks, key = { it.id }) { pack ->
                SavedSoundPackItemCard(
                    pack = pack,
                    onPlayFile = onPreviewSoundFile,
                    onExportZip = onExportSoundPackZip,
                    onDelete = onDeleteSoundPack
                )
            }
        }

        // Tactile Haptic Pattern Selector
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Haptic Feedback Engine", style = MaterialTheme.typography.titleMedium)
                            Text("Tap any pattern below to feel it instantly", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = {
                            hapticsEnabled = it
                            onSaveSoundHaptics(selectedSound, selectedHaptic, it)
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HapticPattern.entries) { pattern ->
                        GlassFilterChip(
                            label = pattern.label,
                            selected = selectedHaptic == pattern,
                            onClick = {
                                selectedHaptic = pattern
                                if (hapticsEnabled) onPreviewHaptic(pattern)
                                onSaveSoundHaptics(selectedSound, pattern, hapticsEnabled)
                            },
                            modifier = Modifier.testTag("haptic_chip_${pattern.name.lowercase()}")
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = selectedHaptic.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionHeader(
                title = "Theme Soundscapes",
                subtitle = "Synthesized polyphonic chimes paired with tactile responses"
            )
        }

        items(SoundHapticsEngine.profiles, key = { it.id }) { profile ->
            val isActive = selectedSound.equals(profile.name, ignoreCase = true)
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
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(profile.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${profile.moodTag} • Haptic: ${profile.recommendedHaptic.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (isActive) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Active soundscape", tint = MaterialTheme.colorScheme.tertiary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = profile.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onPreviewSound(profile, selectedHaptic) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("play_sound_${profile.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Play Preview")
                    }
                    OutlinedButton(
                        onClick = {
                            selectedSound = profile.name
                            selectedHaptic = profile.recommendedHaptic
                            onSaveSoundHaptics(profile.name, profile.recommendedHaptic, hapticsEnabled)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isActive) "Active" else "Set Active")
                    }
                }
            }
        }
    }
}

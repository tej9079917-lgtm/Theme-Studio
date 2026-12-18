package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SoundPackEntity
import com.example.data.model.SoundSlot
import com.example.data.model.SoundSynthPreset
import com.example.platform.ImportedAudioSlot
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip

@Composable
fun CustomSoundPackGeneratorCard(
    onPreviewSynth: (SoundSynthPreset, SoundSlot, Float, Float) -> Unit,
    onPreviewFile: (String) -> Unit,
    onImportSlotUri: (SoundSlot, Uri, (ImportedAudioSlot) -> Unit) -> Unit,
    onSaveSoundPack: (
        packName: String,
        preset: SoundSynthPreset,
        pitch: Float,
        decay: Float,
        notif: ImportedAudioSlot?,
        ringtone: ImportedAudioSlot?,
        click: ImportedAudioSlot?,
        onDone: () -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var packName by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf(SoundSynthPreset.CRYSTAL_GLASS) }
    var pitch by remember { mutableFloatStateOf(1.0f) }
    var decay by remember { mutableFloatStateOf(1.0f) }
    var importedNotif by remember { mutableStateOf<ImportedAudioSlot?>(null) }
    var importedRingtone by remember { mutableStateOf<ImportedAudioSlot?>(null) }
    var importedClick by remember { mutableStateOf<ImportedAudioSlot?>(null) }
    var pendingImportSlot by remember { mutableStateOf(SoundSlot.NOTIFICATION) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val targetSlot = pendingImportSlot
            onImportSlotUri(targetSlot, uri) { imported ->
                when (targetSlot) {
                    SoundSlot.NOTIFICATION -> importedNotif = imported
                    SoundSlot.RINGTONE -> importedRingtone = imported
                    SoundSlot.UI_CLICK -> importedClick = imported
                }
            }
        }
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AudioFile,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text("Custom Sound Pack Generator", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Synthesize WAV audio or import your own files for Notification, Ringtone & UI Click—ready to bundle into theme ZIP exports.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = packName,
            onValueChange = { packName = it.take(40) },
            label = { Text("Sound Pack Name") },
            placeholder = { Text("e.g., Aurora Chimes Pack") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sound_pack_name_input")
        )

        Spacer(Modifier.height(10.dp))
        Text("Built-In Synth Character", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SoundSynthPreset.entries) { preset ->
                GlassFilterChip(
                    label = preset.label,
                    selected = selectedPreset == preset,
                    onClick = {
                        selectedPreset = preset
                        onPreviewSynth(preset, SoundSlot.NOTIFICATION, pitch, decay)
                    },
                    modifier = Modifier.testTag("synth_preset_${preset.name.lowercase()}")
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = selectedPreset.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Synth Pitch", style = MaterialTheme.typography.labelMedium)
            Text("${String.format("%.2f", pitch)}×", style = MaterialTheme.typography.labelSmall)
        }
        Slider(
            value = pitch,
            onValueChange = { pitch = it },
            valueRange = 0.65f..1.55f
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Decay Tightness", style = MaterialTheme.typography.labelMedium)
            Text("${String.format("%.2f", decay)}×", style = MaterialTheme.typography.labelSmall)
        }
        Slider(
            value = decay,
            onValueChange = { decay = it },
            valueRange = 0.6f..1.6f
        )

        Spacer(Modifier.height(8.dp))
        Text("Audio Slots (Synth WAV or Custom File)", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SoundSlotRow(
                slot = SoundSlot.NOTIFICATION,
                icon = Icons.Rounded.NotificationsActive,
                imported = importedNotif,
                synthLabel = "Synth WAV • ${selectedPreset.label}",
                onPlay = {
                    val file = importedNotif
                    if (file != null) onPreviewFile(file.filePath)
                    else onPreviewSynth(selectedPreset, SoundSlot.NOTIFICATION, pitch, decay)
                },
                onImport = {
                    pendingImportSlot = SoundSlot.NOTIFICATION
                    audioPickerLauncher.launch(arrayOf("audio/*"))
                },
                onClearImport = { importedNotif = null }
            )
            SoundSlotRow(
                slot = SoundSlot.RINGTONE,
                icon = Icons.Rounded.MusicNote,
                imported = importedRingtone,
                synthLabel = "Synth WAV • ${selectedPreset.label} Arpeggio",
                onPlay = {
                    val file = importedRingtone
                    if (file != null) onPreviewFile(file.filePath)
                    else onPreviewSynth(selectedPreset, SoundSlot.RINGTONE, pitch, decay)
                },
                onImport = {
                    pendingImportSlot = SoundSlot.RINGTONE
                    audioPickerLauncher.launch(arrayOf("audio/*"))
                },
                onClearImport = { importedRingtone = null }
            )
            SoundSlotRow(
                slot = SoundSlot.UI_CLICK,
                icon = Icons.Rounded.TouchApp,
                imported = importedClick,
                synthLabel = "Synth WAV • Tactile Micro-Click",
                onPlay = {
                    val file = importedClick
                    if (file != null) onPreviewFile(file.filePath)
                    else onPreviewSynth(selectedPreset, SoundSlot.UI_CLICK, pitch, decay)
                },
                onImport = {
                    pendingImportSlot = SoundSlot.UI_CLICK
                    audioPickerLauncher.launch(arrayOf("audio/*"))
                },
                onClearImport = { importedClick = null }
            )
        }

        Spacer(Modifier.height(14.dp))
        Button(
            onClick = {
                onSaveSoundPack(
                    packName,
                    selectedPreset,
                    pitch,
                    decay,
                    importedNotif,
                    importedRingtone,
                    importedClick
                ) {
                    packName = ""
                    importedNotif = null
                    importedRingtone = null
                    importedClick = null
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_sound_pack_button")
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Generate & Save Custom Sound Pack")
        }
    }
}

@Composable
private fun SoundSlotRow(
    slot: SoundSlot,
    icon: ImageVector,
    imported: ImportedAudioSlot?,
    synthLabel: String,
    onPlay: () -> Unit,
    onImport: () -> Unit,
    onClearImport: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainerLowest.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(slot.label, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = imported?.displayLabel ?: synthLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (imported != null) scheme.tertiary else scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (imported != null) {
                IconButton(onClick = onClearImport) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Revert ${slot.label} to Synth"
                    )
                }
            }
            IconButton(
                onClick = onImport,
                modifier = Modifier.testTag("import_slot_${slot.key}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.UploadFile,
                    contentDescription = "Import custom audio file for ${slot.label}"
                )
            }
            IconButton(
                onClick = onPlay,
                modifier = Modifier.testTag("play_slot_${slot.key}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Preview ${slot.label} sound",
                    tint = scheme.primary
                )
            }
        }
    }
}

@Composable
fun SavedSoundPackItemCard(
    pack: SoundPackEntity,
    onPlayFile: (String) -> Unit,
    onExportZip: (SoundPackEntity) -> Unit,
    onDelete: (SoundPackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(pack.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Notif: ${pack.notificationSource} • Ring: ${pack.ringtoneSource}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { onExportZip(pack) },
                modifier = Modifier.testTag("export_sound_pack_${pack.id}")
            ) {
                Icon(Icons.Rounded.FolderZip, contentDescription = "Share ${pack.name} ZIP")
            }
            IconButton(
                onClick = { onDelete(pack) },
                modifier = Modifier.testTag("delete_sound_pack_${pack.id}")
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete ${pack.name}")
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = { onPlayFile(pack.notificationPath) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(3.dp))
                Text("Notif", maxLines = 1)
            }
            FilledTonalButton(
                onClick = { onPlayFile(pack.ringtonePath) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(3.dp))
                Text("Ring", maxLines = 1)
            }
            FilledTonalButton(
                onClick = { onPlayFile(pack.uiClickPath) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(3.dp))
                Text("Click", maxLines = 1)
            }
        }
    }
}

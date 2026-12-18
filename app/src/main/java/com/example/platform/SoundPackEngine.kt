package com.example.platform

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.data.model.SoundPackEntity
import com.example.data.model.SoundSlot
import com.example.data.model.SoundSynthPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class ImportedAudioSlot(
    val filePath: String,
    val displayLabel: String
)

object SoundPackEngine {

    private const val SAMPLE_RATE = 22050
    private const val MAX_AUDIO_IMPORT_BYTES = 8 * 1024 * 1024 // 8 MB safety limit
    private val ALLOWED_AUDIO_EXTS = setOf("wav", "mp3", "ogg", "m4a", "aac")

    @Volatile
    private var activePlayer: MediaPlayer? = null

    fun soundPacksRootDir(context: Context): File =
        File(context.filesDir, "sound_packs").apply { mkdirs() }

    fun synthesizePcmForSlot(
        preset: SoundSynthPreset,
        slot: SoundSlot,
        pitchMultiplier: Float = 1.0f,
        decaySpeed: Float = 1.0f
    ): ShortArray {
        val safePitch = pitchMultiplier.coerceIn(0.6f, 1.6f).toDouble()
        val safeDecay = decaySpeed.coerceIn(0.5f, 1.8f).toDouble()

        return when (slot) {
            SoundSlot.UI_CLICK -> {
                val durationSec = 0.068
                val totalSamples = (SAMPLE_RATE * durationSec).toInt()
                val pcm = ShortArray(totalSamples)
                val baseFreq = preset.clickHz * safePitch
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val env = exp(-t * 58.0 * safeDecay)
                    val sweep = baseFreq * (1.0 - 0.35 * (t / durationSec))
                    val fundamental = sin(2.0 * PI * sweep * t)
                    val overtone = sin(2.0 * PI * sweep * 2.15 * t) * preset.harmonicRichness * 0.45
                    val clickTransient = if (t < 0.004) sin(2.0 * PI * 3600.0 * t) * 0.4 else 0.0
                    val sample = ((fundamental + overtone + clickTransient) * env * 0.55 * Short.MAX_VALUE)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcm[i] = sample.toShort()
                }
                pcm
            }

            SoundSlot.NOTIFICATION -> {
                synthesizeMelodyPcm(
                    notesHz = preset.notifNotesHz.map { it * safePitch },
                    noteDurationSec = 0.18 / safeDecay.coerceIn(0.7, 1.35),
                    tailSec = 0.24,
                    harmonicRichness = preset.harmonicRichness,
                    decayFactor = 7.5 * safeDecay
                )
            }

            SoundSlot.RINGTONE -> {
                synthesizeMelodyPcm(
                    notesHz = preset.ringtoneNotesHz.map { it * safePitch },
                    noteDurationSec = 0.22 / safeDecay.coerceIn(0.75, 1.35),
                    tailSec = 0.36,
                    harmonicRichness = preset.harmonicRichness,
                    decayFactor = 5.4 * safeDecay
                )
            }
        }
    }

    private fun synthesizeMelodyPcm(
        notesHz: List<Double>,
        noteDurationSec: Double,
        tailSec: Double,
        harmonicRichness: Double,
        decayFactor: Double
    ): ShortArray {
        val totalDuration = notesHz.size * noteDurationSec + tailSec
        val totalSamples = (SAMPLE_RATE * totalDuration).toInt().coerceAtLeast(1)
        val mix = DoubleArray(totalSamples)

        notesHz.forEachIndexed { idx, freq ->
            val startSample = (idx * noteDurationSec * SAMPLE_RATE).toInt()
            val ringLen = ((noteDurationSec + tailSec) * SAMPLE_RATE).toInt()
            for (i in 0 until ringLen) {
                val outIdx = startSample + i
                if (outIdx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = (t / 0.012).coerceIn(0.0, 1.0)
                val decay = exp(-t * decayFactor)
                val env = attack * decay
                val fundamental = sin(2.0 * PI * freq * t)
                val secondHarmonic = sin(2.0 * PI * freq * 2.0 * t) * (0.28 * harmonicRichness)
                val thirdHarmonic = sin(2.0 * PI * freq * 3.0 * t) * (0.14 * harmonicRichness)
                val shimmer = sin(2.0 * PI * (freq * 1.5) * t) * (0.09 * harmonicRichness)
                mix[outIdx] += (fundamental + secondHarmonic + thirdHarmonic + shimmer) * env * 0.34
            }
        }

        val pcm = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val clamped = mix[i].coerceIn(-0.95, 0.95)
            pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    fun encodePcmToWavBytes(pcm: ShortArray, sampleRate: Int = SAMPLE_RATE): ByteArray {
        val byteCount = pcm.size * 2
        val totalDataLen = byteCount + 36
        val byteRate = sampleRate * 2 // 16-bit mono
        val out = ByteArrayOutputStream(44 + byteCount)

        fun writeAscii(text: String) {
            out.write(text.toByteArray(Charsets.US_ASCII))
        }

        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }

        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }

        writeAscii("RIFF")
        writeIntLE(totalDataLen)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16) // PCM subchunk size
        writeShortLE(1) // PCM audio format
        writeShortLE(1) // Mono
        writeIntLE(sampleRate)
        writeIntLE(byteRate)
        writeShortLE(2) // Block align
        writeShortLE(16) // Bits per sample
        writeAscii("data")
        writeIntLE(byteCount)

        for (sample in pcm) {
            val s = sample.toInt()
            out.write(s and 0xFF)
            out.write((s shr 8) and 0xFF)
        }
        return out.toByteArray()
    }

    suspend fun playSynthPreview(
        preset: SoundSynthPreset,
        slot: SoundSlot,
        pitchMultiplier: Float = 1.0f,
        decaySpeed: Float = 1.0f
    ) = withContext(Dispatchers.Default) {
        runCatching {
            stopActiveMediaPlayer()
            val pcm = synthesizePcmForSlot(preset, slot, pitchMultiplier, decaySpeed)
            val bufferSize = (pcm.size * 2).coerceAtLeast(
                AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = ((pcm.size.toDouble() / SAMPLE_RATE) * 1000).toLong() + 120L
            kotlinx.coroutines.delay(durationMs)
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    suspend fun playAudioFile(filePath: String): Result<Unit> = withContext(Dispatchers.Main) {
        runCatching {
            val file = File(filePath)
            require(file.exists() && file.length() > 0L) { "Audio file not found." }
            stopActiveMediaPlayer()
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                    if (activePlayer === mp) activePlayer = null
                }
                prepare()
                start()
            }
            activePlayer = player
        }
    }

    private fun stopActiveMediaPlayer() {
        val current = activePlayer
        activePlayer = null
        if (current != null) {
            runCatching {
                if (current.isPlaying) current.stop()
                current.release()
            }
        }
    }

    suspend fun importAudioUriToStaging(
        context: Context,
        slot: SoundSlot,
        uri: Uri
    ): Result<ImportedAudioSlot> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = resolveDisplayName(context, uri)
            val ext = resolveSafeAudioExtension(context, uri, displayName)
            val stagingDir = File(soundPacksRootDir(context), "staging").apply { mkdirs() }
            val destFile = File(stagingDir, "${slot.fileStem}_${UUID.randomUUID().toString().take(6)}.$ext")

            val input = context.contentResolver.openInputStream(uri)
                ?: error("Could not read selected audio file.")

            input.use { ins ->
                FileOutputStream(destFile).use { fos ->
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = ins.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_AUDIO_IMPORT_BYTES) {
                            destFile.delete()
                            error("Audio file exceeds 8 MB safety limit.")
                        }
                        fos.write(buffer, 0, read)
                    }
                    if (total == 0) {
                        destFile.delete()
                        error("Selected audio file is empty.")
                    }
                }
            }
            ImportedAudioSlot(
                filePath = destFile.absolutePath,
                displayLabel = displayName.take(36)
            )
        }
    }

    suspend fun buildAndPersistSoundPackFiles(
        context: Context,
        packName: String,
        preset: SoundSynthPreset,
        pitchMultiplier: Float,
        decaySpeed: Float,
        importedNotif: ImportedAudioSlot?,
        importedRingtone: ImportedAudioSlot?,
        importedClick: ImportedAudioSlot?
    ): Result<SoundPackEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val packId = "sp_${UUID.randomUUID().toString().take(8)}"
            val cleanName = packName.trim().ifBlank { "${preset.label} Pack" }.take(40)
            val packDir = File(soundPacksRootDir(context), packId).apply { mkdirs() }

            fun resolveSlotFile(slot: SoundSlot, imported: ImportedAudioSlot?): Pair<String, String> {
                if (imported != null) {
                    val src = File(imported.filePath)
                    if (src.exists() && src.length() > 0L) {
                        val ext = src.extension.lowercase(Locale.US).takeIf { it in ALLOWED_AUDIO_EXTS } ?: "wav"
                        val target = File(packDir, "${slot.fileStem}.$ext")
                        src.copyTo(target, overwrite = true)
                        return target.absolutePath to imported.displayLabel
                    }
                }
                val pcm = synthesizePcmForSlot(preset, slot, pitchMultiplier, decaySpeed)
                val wavBytes = encodePcmToWavBytes(pcm)
                val target = File(packDir, "${slot.fileStem}.wav")
                target.writeBytes(wavBytes)
                return target.absolutePath to "Synth • ${preset.label}"
            }

            val (notifPath, notifSource) = resolveSlotFile(SoundSlot.NOTIFICATION, importedNotif)
            val (ringPath, ringSource) = resolveSlotFile(SoundSlot.RINGTONE, importedRingtone)
            val (clickPath, clickSource) = resolveSlotFile(SoundSlot.UI_CLICK, importedClick)

            SoundPackEntity(
                id = packId,
                name = cleanName,
                creator = "You",
                synthPreset = preset.name,
                pitchMultiplier = pitchMultiplier.coerceIn(0.6f, 1.6f),
                decaySpeed = decaySpeed.coerceIn(0.5f, 1.8f),
                notificationPath = notifPath,
                notificationSource = notifSource,
                ringtonePath = ringPath,
                ringtoneSource = ringSource,
                uiClickPath = clickPath,
                uiClickSource = clickSource
            )
        }
    }

    fun resolveSlotBytesForExport(pack: SoundPackEntity, slot: SoundSlot): Pair<String, ByteArray> {
        val path = when (slot) {
            SoundSlot.NOTIFICATION -> pack.notificationPath
            SoundSlot.RINGTONE -> pack.ringtonePath
            SoundSlot.UI_CLICK -> pack.uiClickPath
        }
        val file = if (path.isNotBlank()) File(path) else null
        if (file != null && file.exists() && file.length() in 1L..MAX_AUDIO_IMPORT_BYTES.toLong()) {
            val ext = file.extension.lowercase(Locale.US).takeIf { it in ALLOWED_AUDIO_EXTS } ?: "wav"
            return "${slot.fileStem}.$ext" to file.readBytes()
        }
        val preset = runCatching { SoundSynthPreset.valueOf(pack.synthPreset) }
            .getOrDefault(SoundSynthPreset.CRYSTAL_GLASS)
        val pcm = synthesizePcmForSlot(preset, slot, pack.pitchMultiplier, pack.decaySpeed)
        return "${slot.fileStem}.wav" to encodePcmToWavBytes(pcm)
    }

    fun buildSoundManifestJson(
        pack: SoundPackEntity,
        notifFileName: String,
        ringtoneFileName: String,
        uiClickFileName: String
    ): JSONObject {
        return JSONObject().apply {
            put("format", "universal-theme-studio-soundpack")
            put("schemaVersion", 1)
            put("id", pack.id)
            put("name", pack.name)
            put("creator", pack.creator)
            put("synthPreset", pack.synthPreset)
            put("pitchMultiplier", pack.pitchMultiplier.toDouble())
            put("decaySpeed", pack.decaySpeed.toDouble())
            put("slots", JSONObject().apply {
                put("notification", JSONObject().apply {
                    put("file", notifFileName)
                    put("source", pack.notificationSource)
                })
                put("ringtone", JSONObject().apply {
                    put("file", ringtoneFileName)
                    put("source", pack.ringtoneSource)
                })
                put("uiClick", JSONObject().apply {
                    put("file", uiClickFileName)
                    put("source", pack.uiClickSource)
                })
            })
        }
    }

    suspend fun exportStandaloneSoundPackZip(
        context: Context,
        pack: SoundPackEntity
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val slug = pack.name.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "sound_pack" }
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val zipFile = File(exportDir, "${slug}.uts-soundpack.zip")

            val (notifName, notifBytes) = resolveSlotBytesForExport(pack, SoundSlot.NOTIFICATION)
            val (ringName, ringBytes) = resolveSlotBytesForExport(pack, SoundSlot.RINGTONE)
            val (clickName, clickBytes) = resolveSlotBytesForExport(pack, SoundSlot.UI_CLICK)

            ZipOutputStream(zipFile.outputStream().buffered()).use { zos ->
                zos.putNextEntry(ZipEntry(notifName))
                zos.write(notifBytes)
                zos.closeEntry()

                zos.putNextEntry(ZipEntry(ringName))
                zos.write(ringBytes)
                zos.closeEntry()

                zos.putNextEntry(ZipEntry(clickName))
                zos.write(clickBytes)
                zos.closeEntry()

                val manifest = buildSoundManifestJson(pack, notifName, ringName, clickName).toString(2)
                zos.putNextEntry(ZipEntry("sound_manifest.json"))
                zos.write(manifest.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", zipFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/zip"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${pack.name} Sound Pack")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Universal Theme Studio Sound Pack: ${pack.name} (Notification, Ringtone & UI Click audio files)."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share ${pack.name} Sound Pack").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

            "Exported ${pack.name} (${zipFile.name})"
        }
    }

    fun deletePackFiles(context: Context, packId: String) {
        runCatching {
            File(soundPacksRootDir(context), packId).deleteRecursively()
        }
    }

    fun isAllowedAudioExtension(ext: String): Boolean = ext.lowercase(Locale.US) in ALLOWED_AUDIO_EXTS

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        val queried = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        return queried?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "custom_audio.wav"
    }

    private fun resolveSafeAudioExtension(context: Context, uri: Uri, displayName: String): String {
        val fromName = displayName.substringAfterLast('.', "").lowercase(Locale.US)
        if (fromName in ALLOWED_AUDIO_EXTS) return fromName
        val mime = context.contentResolver.getType(uri)?.lowercase(Locale.US).orEmpty()
        return when {
            mime.contains("wav") -> "wav"
            mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
            mime.contains("ogg") -> "ogg"
            mime.contains("mp4") || mime.contains("m4a") -> "m4a"
            mime.contains("aac") -> "aac"
            else -> "wav"
        }
    }
}

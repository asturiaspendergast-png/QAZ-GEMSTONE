package com.example.qaz.engines

import android.content.Context
import android.media.MediaCodecList
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class AudioCodecEntry(
    val formatName: String,
    val mimeType: String,
    val extensions: String,
    val description: String,
    val supportedByDevice: Boolean,
    val decodersSummary: String,
    val category: String = "Lossy",
    val hardwareAccelerated: Boolean = false,
    val sampleRatesSummary: String = "8kHz–48kHz",
    val bitrateSummary: String = "32–320 kbps",
)

data class SafTrackMetadata(
    val title: String,
    val durationSec: Int,
    val mimeType: String,
    val codecLabel: String = "AUDIO",
    val sampleRateHz: Int? = null,
    val bitrateKbps: Int? = null,
    val artist: String? = null,
    val album: String? = null,
    val albumArtBytes: ByteArray? = null,
) {
    fun toBitrateSummary(): String {
        val sr = sampleRateHz?.let { "${it / 1000f}kHz" } ?: "Auto"
        val br = bitrateKbps?.let { "${it}kbps" } ?: codecLabel
        return "$sr · $br"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SafTrackMetadata) return false
        return title == other.title &&
            durationSec == other.durationSec &&
            mimeType == other.mimeType &&
            codecLabel == other.codecLabel &&
            sampleRateHz == other.sampleRateHz &&
            bitrateKbps == other.bitrateKbps &&
            artist == other.artist &&
            album == other.album &&
            (albumArtBytes?.contentEquals(other.albumArtBytes) ?: (other.albumArtBytes == null))
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + durationSec
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + codecLabel.hashCode()
        result = 31 * result + (sampleRateHz ?: 0)
        result = 31 * result + (bitrateKbps ?: 0)
        result = 31 * result + (artist?.hashCode() ?: 0)
        result = 31 * result + (album?.hashCode() ?: 0)
        result = 31 * result + (albumArtBytes?.contentHashCode() ?: 0)
        return result
    }
}

/**
 * Inspects Android MediaCodec decoders, extracts SAF audio metadata + embedded ID3 album art,
 * and exports device codec codex audits for SkullGems QAZ Music Player v1.0.
 */
object QazMediaCodecProbe {

    private data class CodecSpec(
        val formatName: String,
        val mimeType: String,
        val extensions: String,
        val description: String,
        val category: String,
        val sampleRatesSummary: String,
        val bitrateSummary: String,
        val alwaysSupportedPcm: Boolean = false,
    )

    private val knownAudioCodecs = listOf(
        CodecSpec("MP3", "audio/mpeg", ".mp3", "MPEG-1/2 Audio Layer III universal music playback", "Lossy", "8kHz–48kHz", "32–320 kbps"),
        CodecSpec("AAC / M4A", "audio/mp4a-latm", ".m4a, .aac", "Advanced Audio Coding high-efficiency mobile stereo", "Lossy", "8kHz–96kHz", "48–512 kbps"),
        CodecSpec("FLAC", "audio/flac", ".flac", "Free Lossless Audio Codec bit-exact studio archive", "Lossless", "8kHz–192kHz", "700–1411+ kbps"),
        CodecSpec("Ogg Vorbis", "audio/vorbis", ".ogg, .oga", "Open-source perceptual audio compression", "Lossy", "8kHz–48kHz", "64–500 kbps"),
        CodecSpec("Opus", "audio/opus", ".opus, .webm", "Low-latency interactive speech & studio audio", "Lossy", "8kHz–48kHz", "6–510 kbps"),
        CodecSpec("WAV / LPCM", "audio/raw", ".wav", "Uncompressed linear PCM & SkullGems synth bounce", "Uncompressed", "8kHz–192kHz", "1411+ kbps", alwaysSupportedPcm = true),
        CodecSpec("MIDI", "audio/midi", ".mid, .midi", "Musical Instrument Digital Interface event sequencing", "Synthesizer", "N/A (Events)", "Control Stream"),
        CodecSpec("AMR-WB", "audio/amr-wb", ".awb", "Adaptive Multi-Rate Wideband voice audio", "Speech", "16kHz", "6.6–23.85 kbps"),
        CodecSpec("ALAC", "audio/alac", ".m4a (ALAC)", "Apple Lossless container support via device codecs", "Lossless", "44.1kHz–96kHz", "700–1411 kbps"),
    )

    fun inspectDeviceCodecCodex(): List<AudioCodecEntry> {
        val codecInfos = runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { !it.isEncoder }
        }.getOrDefault(emptyList())

        return knownAudioCodecs.map { spec ->
            val matching = codecInfos.filter { info ->
                info.supportedTypes.any { it.equals(spec.mimeType, ignoreCase = true) }
            }
            val supported = matching.isNotEmpty() || spec.alwaysSupportedPcm
            val hwAccel = matching.any { info ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    info.isHardwareAccelerated
                } else {
                    !info.name.contains("google", ignoreCase = true) && !info.name.contains(".sw", ignoreCase = true)
                }
            }
            val summary = when {
                matching.isNotEmpty() -> matching.take(2).joinToString(", ") { it.name }
                spec.alwaysSupportedPcm -> "AudioTrack PCM_16BIT + SkullGems DSP"
                else -> "Fallback / container-dependent"
            }
            AudioCodecEntry(
                formatName = spec.formatName,
                mimeType = spec.mimeType,
                extensions = spec.extensions,
                description = spec.description,
                supportedByDevice = supported,
                decodersSummary = summary,
                category = spec.category,
                hardwareAccelerated = hwAccel,
                sampleRatesSummary = spec.sampleRatesSummary,
                bitrateSummary = spec.bitrateSummary,
            )
        }
    }

    fun probeSafTrack(context: Context, uri: Uri, displayNameHint: String? = null): SafTrackMetadata =
        inspectSafAudioMetadata(context, uri, displayNameHint)

    fun inspectSafAudioMetadata(context: Context, uri: Uri, displayNameHint: String? = null): SafTrackMetadata {
        val displayName = displayNameHint?.takeIf { it.isNotBlank() } ?: resolveDisplayName(context, uri)
        val fallbackTitle = displayName.substringBeforeLast('.').ifBlank { "Imported Audio" }
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull() ?: inferMimeFromName(displayName)
        val codecLabel = when {
            mime.contains("flac", true) || displayName.endsWith(".flac", true) -> "FLAC"
            mime.contains("opus", true) || displayName.endsWith(".opus", true) -> "OPUS"
            mime.contains("vorbis", true) || displayName.endsWith(".ogg", true) -> "OGG"
            mime.contains("mp4", true) || mime.contains("aac", true) || displayName.endsWith(".m4a", true) -> "AAC"
            mime.contains("wav", true) || mime.contains("raw", true) || displayName.endsWith(".wav", true) -> "WAV"
            mime.contains("mpeg", true) || displayName.endsWith(".mp3", true) -> "MP3"
            else -> mime.substringAfter('/').uppercase().ifBlank { "AUDIO" }
        }

        var title = fallbackTitle
        var artist: String? = null
        var album: String? = null
        var durationSec = 180
        var sampleRateHz: Int? = null
        var bitrateKbps: Int? = null
        var artBytes: ByteArray? = null

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.trim()?.takeIf { it.isNotEmpty() }?.let { title = it }
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.trim()?.takeIf { it.isNotEmpty() }
            album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                ?.trim()?.takeIf { it.isNotEmpty() }
            val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            if (ms > 0L) durationSec = (ms / 1000L).toInt().coerceAtLeast(1)
            val br = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull()
            if (br != null && br > 0) bitrateKbps = (br / 1000).coerceAtLeast(8)
            val sr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)?.toIntOrNull()
            } else null
            if (sr != null && sr > 0) sampleRateHz = sr
            val embedded = runCatching { retriever.embeddedPicture }.getOrNull()
            if (embedded != null && embedded.size <= 768_000) {
                artBytes = embedded
            }
        } catch (_: Throwable) {
        } finally {
            runCatching { retriever.release() }
        }

        return SafTrackMetadata(
            title = title,
            durationSec = durationSec,
            mimeType = mime,
            codecLabel = codecLabel,
            sampleRateHz = sampleRateHz,
            bitrateKbps = bitrateKbps,
            artist = artist,
            album = album,
            albumArtBytes = artBytes,
        )
    }

    fun exportCodecCodexReport(entries: List<AudioCodecEntry>, tier4Root: File): File {
        val outDir = File(tier4Root, "volumes").apply { mkdirs() }
        val mdFile = File(outDir, "skullgems_codec_codex.md")
        val jsonFile = File(outDir, "skullgems_codec_codex.json")

        val md = buildString {
            appendLine("# SkullGems QAZ Codec Codex Report")
            appendLine("Device SDK: ${Build.VERSION.SDK_INT} · Active Codecs: ${entries.count { it.supportedByDevice }}/${entries.size}")
            appendLine()
            entries.forEach { e ->
                val badge = if (e.supportedByDevice) "SUPPORTED" else "LIMITED"
                val hw = if (e.hardwareAccelerated) "HW" else "SW/PCM"
                appendLine("- **${e.formatName}** [${e.category} · $badge · $hw] (`${e.mimeType}`) ${e.extensions}")
                appendLine("  - Sample Rates: ${e.sampleRatesSummary} · Bitrate: ${e.bitrateSummary}")
                appendLine("  - Decoders: ${e.decodersSummary}")
            }
        }
        mdFile.writeText(md)

        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("formatName", e.formatName)
                    put("mimeType", e.mimeType)
                    put("category", e.category)
                    put("supportedByDevice", e.supportedByDevice)
                    put("hardwareAccelerated", e.hardwareAccelerated)
                    put("decodersSummary", e.decodersSummary)
                }
            )
        }
        jsonFile.writeText(arr.toString(2))
        return mdFile
    }

    fun isAudioFileName(name: String): Boolean = isAudioDocument(name, null)

    fun isAudioDocument(name: String, mimeType: String?): Boolean {
        if (mimeType != null && mimeType.startsWith("audio/", ignoreCase = true)) return true
        val ext = name.substringAfterLast('.', "").lowercase()
        return ext in setOf("mp3", "m4a", "aac", "flac", "ogg", "oga", "opus", "wav", "mid", "midi", "webm")
    }

    private fun inferMimeFromName(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "mp3" -> "audio/mpeg"
        "m4a", "aac" -> "audio/mp4a-latm"
        "flac" -> "audio/flac"
        "ogg", "oga" -> "audio/vorbis"
        "opus" -> "audio/opus"
        "wav" -> "audio/raw"
        "mid", "midi" -> "audio/midi"
        else -> "audio/*"
    }

    fun resolveDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "audio_track"
    }
}

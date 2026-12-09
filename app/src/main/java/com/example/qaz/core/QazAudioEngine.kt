package com.example.qaz.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ThreadFactory
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Semantic Sound Event Registry shared across all QAZ modules (Roadmap 176-180, 192).
 */
enum class SoundChannel(val label: String) {
    STARTUP("Startup Chime"),
    UI("Desktop & UI"),
    COMPANION("QAZ Companion"),
}

enum class QazSoundEffect(
    val semanticId: String,
    val label: String,
    val channel: SoundChannel,
) {
    BOOT_CHIME("qaz.sfx.boot_chime", "Gemstone Boot Chime", SoundChannel.STARTUP),
    DESKTOP_REVEAL("qaz.sfx.desktop_reveal", "Desktop Reveal Shimmer", SoundChannel.UI),
    COIN_TAP("qaz.sfx.coin_tap", "Single Tap Coin Ring", SoundChannel.UI),
    DOUBLE_TAP_FLOAT("qaz.sfx.double_tap_float", "Double-Tap Float Window", SoundChannel.UI),
    FOLDER_OPEN("qaz.sfx.folder_open", "Folder Bubble Open", SoundChannel.UI),
    FOLDER_CLOSE("qaz.sfx.folder_close", "Folder Bubble Close", SoundChannel.UI),
    DRAG_DROP("qaz.sfx.drag_drop", "Drag & Drop Settle", SoundChannel.UI),
    FOLDER_PAGE_FLIP("qaz.sfx.folder_page_flip", "Folder / Page Flip", SoundChannel.UI),
    WINDOW_OPEN("qaz.sfx.window_open", "Window Open", SoundChannel.UI),
    WINDOW_CLOSE("qaz.sfx.window_close", "Window Close", SoundChannel.UI),
    TERMINAL_FOCUS("qaz.sfx.terminal_focus", "Terminal Focus", SoundChannel.UI),
    TERMINAL_BELL("qaz.sfx.terminal_bell", "Terminal Bell", SoundChannel.UI),
    FILE_SAVE("qaz.sfx.file_save", "File Save Confirmed", SoundChannel.UI),
    MODEL_READY("qaz.sfx.model_ready", "AI Model Ready", SoundChannel.COMPANION),
    POWER_PROFILE_CHANGE("qaz.sfx.power_profile_change", "Power Profile Changed", SoundChannel.UI),
    PKG_INSTALLED("qaz.sfx.pkg_installed", "Package Installed", SoundChannel.UI),
    COMPANION_CHIRP("qaz.sfx.companion_chirp", "QAZ Companion Chirp", SoundChannel.COMPANION),
    MESSAGE_CHIME("qaz.sfx.message_chime", "Messenger Ping", SoundChannel.UI),
    ERROR_BLIP("qaz.sfx.error_blip", "Command Error Blip", SoundChannel.UI),
    ;

    companion object {
        fun fromSemanticId(id: String): QazSoundEffect? =
            entries.firstOrNull { it.semanticId == id }
    }
}

/**
 * Audio Pack Themes retaining all baseline presets while adding Cyber Synth,
 * Retro Chime, and Stealth Low (Roadmap 188).
 */
enum class AudioPackTheme(val label: String) {
    CYBERDECK_COIN("Cyberdeck Coin"),
    CRYSTAL_GLASS("Crystal Glass"),
    RETRO_8BIT("Retro 8-Bit"),
    CYBER_SYNTH("Cyber Synth"),
    RETRO_CHIME("Retro Chime"),
    STEALTH_LOW("Stealth Low"),
    ;

    companion object {
        fun fromNameOrDefault(name: String?): AudioPackTheme =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: CYBERDECK_COIN
    }
}

/**
 * Self-contained synthesized PCM sound-effect engine for QAZ Gemstone (Phase 04 upgraded).
 * Features:
 * - Independent Startup Chime, Companion Chirp, and UI sound controls (media playback stays independent).
 * - Quiet Mode & Mute that suppress UI cues without affecting SkullGems media playback.
 * - Per-event enable/disable overrides, transient audio focus handling, cooldown debounce,
 *   loudness normalization, and immediate stop control for Sound Preview.
 */
class QazAudioEngine(private val context: Context? = null) {
    private val executor = ThreadPoolExecutor(
        1,
        1,
        0L,
        TimeUnit.MILLISECONDS,
        ArrayBlockingQueue(2),
        ThreadFactory { runnable -> Thread(runnable, "qaz-audio-synth").apply { isDaemon = true } },
        ThreadPoolExecutor.DiscardOldestPolicy(),
    )
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()
    private val lastPlayedByEffect = ConcurrentHashMap<QazSoundEffect, Long>()
    private val trackLock = Any()

    @Volatile
    private var activeTrack: AudioTrack? = null

    @Volatile
    private var shuttingDown: Boolean = false

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var quietMode: Boolean = false

    @Volatile
    var silentBoot: Boolean = false

    @Volatile
    var startupChimeEnabled: Boolean = true

    @Volatile
    var companionChirpEnabled: Boolean = true

    @Volatile
    var volume: Float = 0.65f

    @Volatile
    var packTheme: AudioPackTheme = AudioPackTheme.CYBERDECK_COIN

    @Volatile
    var disabledEvents: Set<QazSoundEffect> = emptySet()

    @Volatile
    var debounceWindowMs: Long = DEFAULT_DEBOUNCE_MS

    @Volatile
    var lastBlockedReason: String? = null
        private set

    @Volatile
    var playedEventCount: Int = 0
        private set

    /**
     * Pure decision gate tested directly in unit tests (Roadmap 179-184, 190-191).
     */
    fun canPlay(effect: QazSoundEffect, nowMs: Long = System.currentTimeMillis(), bypassDebounce: Boolean = false): Boolean {
        if (shuttingDown) {
            lastBlockedReason = "SHUTTING_DOWN"
            return false
        }
        if (!enabled || volume <= 0.01f) {
            lastBlockedReason = "MUTED"
            return false
        }
        if (effect in disabledEvents) {
            lastBlockedReason = "EVENT_DISABLED"
            return false
        }
        when (effect.channel) {
            SoundChannel.STARTUP -> {
                if (silentBoot || !startupChimeEnabled || quietMode) {
                    lastBlockedReason = "STARTUP_SUPPRESSED"
                    return false
                }
            }
            SoundChannel.COMPANION -> {
                if (!companionChirpEnabled || quietMode) {
                    lastBlockedReason = "COMPANION_SUPPRESSED"
                    return false
                }
            }
            SoundChannel.UI -> {
                if (quietMode) {
                    lastBlockedReason = "QUIET_MODE"
                    return false
                }
            }
        }
        if (!bypassDebounce && debounceWindowMs > 0L) {
            val prev = lastPlayedByEffect[effect]
            if (prev != null && (nowMs - prev) < debounceWindowMs) {
                lastBlockedReason = "DEBOUNCED"
                return false
            }
        }
        lastBlockedReason = null
        return true
    }

    fun play(effect: QazSoundEffect, bypassDebounce: Boolean = false): Boolean {
        val now = System.currentTimeMillis()
        if (!canPlay(effect, nowMs = now, bypassDebounce = bypassDebounce)) return false
        lastPlayedByEffect[effect] = now
        playedEventCount += 1
        val vol = volume.coerceIn(0f, 1f)
        val theme = packTheme
        runCatching {
            executor.execute {
                if (shuttingDown || !enabled) return@execute
                runCatching {
                    val pcm = cachedPcm(effect, vol, theme)
                    playPcmBuffer(pcm)
                }
            }
        }
        return true
    }

    fun playOcarinaFrequency(
        frequencyHz: Float,
        breathIntensity: Float = 0.85f,
        timbre: com.example.qaz.companion.OcarinaTimbre = com.example.qaz.companion.OcarinaTimbre.CERAMIC_VESSEL,
        durationMs: Int = 240,
        vibratoEnabled: Boolean = true,
    ): Boolean {
        if (shuttingDown) {
            lastBlockedReason = "SHUTTING_DOWN"
            return false
        }
        if (!enabled || volume <= 0.01f) {
            lastBlockedReason = "MUTED"
            return false
        }
        if (quietMode) {
            lastBlockedReason = "QUIET_MODE"
            return false
        }
        if (frequencyHz < 60f) {
            lastBlockedReason = "INVALID_FREQUENCY"
            return false
        }
        lastBlockedReason = null
        playedEventCount += 1
        val clampedFreq = frequencyHz.coerceIn(120f, 2600f)
        val clampedBreath = breathIntensity.coerceIn(0.1f, 1f)
        val clampedDur = durationMs.coerceIn(120, 520)
        val vol = volume.coerceIn(0f, 1f)
        val theme = packTheme
        runCatching {
            executor.execute {
                if (shuttingDown || !enabled || quietMode) return@execute
                runCatching {
                    val pcm = synthesizeOcarinaPcm(
                        frequencyHz = clampedFreq,
                        breathIntensity = clampedBreath,
                        volume = vol,
                        theme = theme,
                        timbre = timbre,
                        durationMs = clampedDur,
                        vibratoEnabled = vibratoEnabled,
                    )
                    playPcmBuffer(pcm)
                }
            }
        }
        return true
    }

    fun stopActive() {
        synchronized(trackLock) {
            runCatching { activeTrack?.stop() }
            runCatching { activeTrack?.release() }
            activeTrack = null
        }
    }

    private fun cachedPcm(effect: QazSoundEffect, volume: Float, theme: AudioPackTheme): ShortArray {
        val volStep = (volume * 20f).toInt().coerceIn(1, 20)
        val key = "${effect.name}:${theme.name}:$volStep"
        pcmCache[key]?.let { return it }
        if (pcmCache.size >= 96) pcmCache.clear()
        val rendered = synthesizePcm(effect, volStep / 20f, theme)
        pcmCache[key] = rendered
        return rendered
    }

    private fun playPcmBuffer(pcm: ShortArray) {
        if (pcm.isEmpty() || shuttingDown) return
        val sampleRate = SAMPLE_RATE
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuf <= 0) return
        val bufBytes = minBuf.coerceAtLeast(pcm.size * 2)

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        // Request transient ducking focus so UI cues never interrupt calls or other apps (Roadmap 183)
        val audioManager = context?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val focusRequest = if (audioManager != null) {
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(audioAttrs)
                .setAcceptsDelayedFocusGain(false)
                .build()
        } else null

        if (audioManager != null && focusRequest != null) {
            val mode = runCatching { audioManager.mode }.getOrDefault(AudioManager.MODE_NORMAL)
            if (mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION) {
                return
            }
            val granted = runCatching { audioManager.requestAudioFocus(focusRequest) }
                .getOrDefault(AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
            if (granted != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(audioAttrs)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track.release() }
            if (audioManager != null && focusRequest != null) {
                runCatching { audioManager.abandonAudioFocusRequest(focusRequest) }
            }
            return
        }

        synchronized(trackLock) {
            runCatching {
                activeTrack?.stop()
                activeTrack?.release()
            }
            activeTrack = track
        }

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = ((pcm.size * 1000L) / sampleRate).coerceAtMost(450L)
            Thread.sleep(durationMs + 16L)
        } finally {
            synchronized(trackLock) {
                runCatching { track.stop() }
                runCatching { track.release() }
                if (activeTrack === track) activeTrack = null
            }
            if (audioManager != null && focusRequest != null) {
                runCatching { audioManager.abandonAudioFocusRequest(focusRequest) }
            }
        }
    }

    companion object {
        const val SAMPLE_RATE = 22050
        const val DEFAULT_DEBOUNCE_MS = 55L
        private const val TARGET_NORMALIZED_RMS = 0.16

        /**
         * Pure DSP synthesis helper normalized to consistent RMS loudness across cues so
         * ERROR_BLIP is never startlingly louder than COIN_TAP (Roadmap 177, 178, 185, 188).
         */
        fun synthesizePcm(
            effect: QazSoundEffect,
            volume: Float = 0.7f,
            theme: AudioPackTheme = AudioPackTheme.CYBERDECK_COIN,
        ): ShortArray {
            val pitchScale = when (theme) {
                AudioPackTheme.CYBERDECK_COIN -> 1.0
                AudioPackTheme.CRYSTAL_GLASS -> 1.18
                AudioPackTheme.RETRO_8BIT -> 0.92
                AudioPackTheme.CYBER_SYNTH -> 1.08
                AudioPackTheme.RETRO_CHIME -> 1.04
                AudioPackTheme.STEALTH_LOW -> 0.74
            }
            val squareBlend = theme == AudioPackTheme.RETRO_8BIT
            val themeAttenuation = if (theme == AudioPackTheme.STEALTH_LOW) 0.65f else 1.0f
            val effectiveVol = (volume.coerceIn(0f, 1f) * themeAttenuation)

            val raw = when (effect) {
                QazSoundEffect.BOOT_CHIME -> renderArpeggio(
                    notes = doubleArrayOf(392.0, 523.25, 659.25, 783.99, 1046.5),
                    stepMs = 58,
                    tailMs = 150,
                    gain = 0.45f,
                    pitchScale = pitchScale,
                    square = squareBlend,
                )
                QazSoundEffect.DESKTOP_REVEAL -> renderArpeggio(
                    notes = doubleArrayOf(440.0, 554.37, 659.25, 880.0),
                    stepMs = 40,
                    tailMs = 110,
                    gain = 0.36f,
                    pitchScale = pitchScale,
                    square = false,
                )
                QazSoundEffect.COIN_TAP -> {
                    val strike1 = renderHarmonicPing(doubleArrayOf(987.77, 1975.53, 2963.3), 48, 0.40f, pitchScale, squareBlend)
                    val strike2 = renderHarmonicPing(doubleArrayOf(1318.51, 2637.02, 3955.5), 115, 0.42f, pitchScale, squareBlend)
                    strike1 + strike2
                }
                QazSoundEffect.DOUBLE_TAP_FLOAT -> renderArpeggio(
                    notes = doubleArrayOf(880.0, 1174.66, 1567.98),
                    stepMs = 34,
                    tailMs = 75,
                    gain = 0.38f,
                    pitchScale = pitchScale,
                    square = squareBlend,
                )
                QazSoundEffect.FOLDER_OPEN -> renderArpeggio(
                    notes = doubleArrayOf(493.88, 659.25, 987.77),
                    stepMs = 34,
                    tailMs = 68,
                    gain = 0.36f,
                    pitchScale = pitchScale,
                    square = false,
                )
                QazSoundEffect.FOLDER_CLOSE -> renderArpeggio(
                    notes = doubleArrayOf(783.99, 587.33, 440.0),
                    stepMs = 30,
                    tailMs = 55,
                    gain = 0.34f,
                    pitchScale = pitchScale,
                    square = false,
                )
                QazSoundEffect.DRAG_DROP -> renderHarmonicPing(
                    freqsHz = doubleArrayOf(329.63, 659.25),
                    durationMs = 72,
                    gain = 0.38f,
                    pitchScale = pitchScale,
                    square = false,
                )
                QazSoundEffect.FOLDER_PAGE_FLIP -> renderPageFlipBurst(durationMs = 95, gain = 0.38f)
                QazSoundEffect.WINDOW_OPEN -> renderArpeggio(
                    notes = doubleArrayOf(587.33, 880.0),
                    stepMs = 38,
                    tailMs = 45,
                    gain = 0.36f,
                    pitchScale = pitchScale,
                    square = squareBlend,
                )
                QazSoundEffect.WINDOW_CLOSE -> renderArpeggio(
                    notes = doubleArrayOf(659.25, 440.0),
                    stepMs = 36,
                    tailMs = 45,
                    gain = 0.34f,
                    pitchScale = pitchScale,
                    square = squareBlend,
                )
                QazSoundEffect.TERMINAL_FOCUS -> renderHarmonicPing(
                    freqsHz = doubleArrayOf(622.25, 1244.5),
                    durationMs = 55,
                    gain = 0.34f,
                    pitchScale = pitchScale,
                    square = false,
                )
                QazSoundEffect.TERMINAL_BELL -> renderHarmonicPing(doubleArrayOf(880.0, 1760.0), 85, 0.38f, pitchScale, squareBlend)
                QazSoundEffect.FILE_SAVE -> renderArpeggio(
                    notes = doubleArrayOf(523.25, 783.99),
                    stepMs = 42,
                    tailMs = 65,
                    gain = 0.36f,
                    pitchScale = pitchScale,
                    square = false,
                )
                QazSoundEffect.MODEL_READY -> renderArpeggio(
                    notes = doubleArrayOf(440.0, 659.25, 880.0, 1318.51),
                    stepMs = 45,
                    tailMs = 95,
                    gain = 0.38f,
                    pitchScale = pitchScale,
                    square = false,
                )
                QazSoundEffect.POWER_PROFILE_CHANGE -> renderArpeggio(
                    notes = doubleArrayOf(349.23, 523.25, 698.46),
                    stepMs = 36,
                    tailMs = 55,
                    gain = 0.36f,
                    pitchScale = pitchScale,
                    square = false,
                )
                QazSoundEffect.PKG_INSTALLED -> renderArpeggio(
                    notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5),
                    stepMs = 48,
                    tailMs = 90,
                    gain = 0.40f,
                    pitchScale = pitchScale,
                    square = squareBlend,
                )
                QazSoundEffect.COMPANION_CHIRP -> renderArpeggio(
                    notes = doubleArrayOf(783.99, 987.77, 1174.66),
                    stepMs = 42,
                    tailMs = 70,
                    gain = 0.38f,
                    pitchScale = pitchScale,
                    square = squareBlend,
                )
                QazSoundEffect.MESSAGE_CHIME -> renderArpeggio(
                    notes = doubleArrayOf(659.25, 987.77),
                    stepMs = 52,
                    tailMs = 80,
                    gain = 0.38f,
                    pitchScale = pitchScale,
                    square = squareBlend,
                )
                QazSoundEffect.ERROR_BLIP -> renderHarmonicPing(
                    freqsHz = doubleArrayOf(240.0, 185.0),
                    durationMs = 115,
                    gain = 0.30f,
                    pitchScale = if (theme == AudioPackTheme.STEALTH_LOW) 0.85 else 1.0,
                    square = false,
                )
            }
            return normalizeLoudness(raw, targetVolume = effectiveVol)
        }

        /**
         * Pure DSP synthesis for QAZ Bubble Ocarina notes at [frequencyHz] modulated by
         * in-memory [breathIntensity], selectable [timbre], optional [vibratoEnabled],
         * and normalized to QazAudioEngine loudness.
         */
        fun synthesizeOcarinaPcm(
            frequencyHz: Float,
            breathIntensity: Float = 0.85f,
            volume: Float = 0.7f,
            theme: AudioPackTheme = AudioPackTheme.CYBERDECK_COIN,
            timbre: com.example.qaz.companion.OcarinaTimbre = com.example.qaz.companion.OcarinaTimbre.CERAMIC_VESSEL,
            durationMs: Int = 240,
            vibratoEnabled: Boolean = true,
        ): ShortArray {
            val clampedFreq = frequencyHz.coerceIn(120f, 2600f).toDouble()
            val breath = breathIntensity.coerceIn(0.1f, 1f).toDouble()
            val clampedDurationMs = durationMs.coerceIn(120, 520)
            val themeAttenuation = if (theme == AudioPackTheme.STEALTH_LOW) 0.65f else 1.0f
            val effectiveVol = (volume.coerceIn(0f, 1f) * breath.toFloat() * themeAttenuation).coerceIn(0f, 1f)
            val count = (SAMPLE_RATE * clampedDurationMs) / 1000
            if (count <= 0) return ShortArray(0)
            val attackSamples = ((SAMPLE_RATE * 16) / 1000).coerceAtLeast(1)
            val raw = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / count
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decayRate = when (timbre) {
                    com.example.qaz.companion.OcarinaTimbre.CERAMIC_VESSEL -> 2.1
                    com.example.qaz.companion.OcarinaTimbre.CRYSTAL_GLASS -> 2.9
                    com.example.qaz.companion.OcarinaTimbre.NEBULA_SYNTH -> 1.7
                    com.example.qaz.companion.OcarinaTimbre.STARLIGHT_CHIME -> 3.6
                }
                val release = exp(-decayRate * progress)
                val endFade = if (progress > 0.88) ((1.0 - progress) / 0.12).coerceIn(0.0, 1.0) else 1.0
                val env = attack * release * endFade
                val vibratoDepth = if (vibratoEnabled && progress > 0.18) {
                    val vibLfo = sin(2.0 * PI * 5.4 * t)
                    1.0 + vibLfo * 0.0048
                } else {
                    1.0
                }
                val instFreq = clampedFreq * vibratoDepth
                phase += (2.0 * PI * instFreq) / SAMPLE_RATE

                val signal = when (timbre) {
                    com.example.qaz.companion.OcarinaTimbre.CERAMIC_VESSEL -> {
                        val fundamental = sin(phase)
                        val second = 0.22 * sin(phase * 2.0)
                        val third = (0.07 * breath) * sin(phase * 3.0)
                        val chiff = if (i < attackSamples * 2) 0.08 * breath * sin(phase * 4.5) else 0.0
                        (fundamental + second + third + chiff) * 0.68
                    }
                    com.example.qaz.companion.OcarinaTimbre.CRYSTAL_GLASS -> {
                        val fundamental = sin(phase)
                        val shimmer2 = 0.34 * sin(phase * 2.0)
                        val bellPartial = (0.18 * breath) * sin(2.0 * PI * clampedFreq * 4.02 * t)
                        (fundamental + shimmer2 + bellPartial) * 0.62
                    }
                    com.example.qaz.companion.OcarinaTimbre.NEBULA_SYNTH -> {
                        val detuneA = sin(phase * 0.996)
                        val detuneB = sin(phase * 1.004)
                        val sub = 0.28 * sin(phase * 0.5)
                        val over = (0.14 * breath) * sin(phase * 3.0)
                        ((detuneA + detuneB) * 0.52 + sub + over) * 0.64
                    }
                    com.example.qaz.companion.OcarinaTimbre.STARLIGHT_CHIME -> {
                        val fundamental = sin(phase)
                        val chimePartial = 0.30 * sin(2.0 * PI * clampedFreq * 2.756 * t) * exp(-4.8 * progress)
                        val sparkle = 0.14 * sin(phase * 4.0) * exp(-6.0 * progress)
                        (fundamental + chimePartial + sparkle) * 0.66
                    }
                }
                val v = (signal * env).coerceIn(-0.98, 0.98)
                raw[i] = (v * Short.MAX_VALUE).toInt().toShort()
            }
            return normalizeLoudness(raw, targetVolume = effectiveVol)
        }

        fun computeRmsNormalized(pcm: ShortArray): Double {
            if (pcm.isEmpty()) return 0.0
            var acc = 0.0
            for (s in pcm) {
                val n = s.toDouble() / Short.MAX_VALUE
                acc += n * n
            }
            return sqrt(acc / pcm.size)
        }

        private fun normalizeLoudness(pcm: ShortArray, targetVolume: Float): ShortArray {
            if (pcm.isEmpty() || targetVolume <= 0.001f) return ShortArray(pcm.size)
            val rms = computeRmsNormalized(pcm)
            if (rms <= 1e-6) return pcm
            val targetRms = TARGET_NORMALIZED_RMS * targetVolume
            var scale = targetRms / rms
            var peak = 0
            for (s in pcm) {
                val a = abs(s.toInt())
                if (a > peak) peak = a
            }
            val maxSafeScale = if (peak > 0) (0.92 * Short.MAX_VALUE) / peak else 1.0
            scale = scale.coerceAtMost(maxSafeScale)
            return ShortArray(pcm.size) { i ->
                (pcm[i] * scale).toInt().coerceIn(-Short.MAX_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }

        private fun renderHarmonicPing(
            freqsHz: DoubleArray,
            durationMs: Int,
            gain: Float,
            pitchScale: Double,
            square: Boolean,
        ): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            if (count <= 0) return ShortArray(0)
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = exp(-5.2 * i.toDouble() / count)
                var sum = 0.0
                for (k in freqsHz.indices) {
                    val weight = 1.0 / (k + 1.0)
                    val s = sin(2.0 * PI * freqsHz[k] * pitchScale * t)
                    sum += (if (square) (if (s >= 0.0) 0.7 else -0.7) else s) * weight
                }
                val v = ((sum / freqsHz.size) * env * gain).coerceIn(-0.98, 0.98)
                pcm[i] = (v * Short.MAX_VALUE).toInt().toShort()
            }
            return pcm
        }

        private fun renderArpeggio(
            notes: DoubleArray,
            stepMs: Int,
            tailMs: Int,
            gain: Float,
            pitchScale: Double,
            square: Boolean,
        ): ShortArray {
            val stepSamples = (SAMPLE_RATE * stepMs) / 1000
            val tailSamples = (SAMPLE_RATE * tailMs) / 1000
            val total = notes.size * stepSamples + tailSamples
            val pcm = ShortArray(total)
            for (i in 0 until total) {
                val idx = (i / stepSamples).coerceAtMost(notes.lastIndex)
                val localI = i - idx * stepSamples
                val localDur = if (idx == notes.lastIndex) stepSamples + tailSamples else stepSamples
                val env = exp(-3.8 * localI.toDouble() / localDur.coerceAtLeast(1))
                val t = i.toDouble() / SAMPLE_RATE
                val freq = notes[idx] * pitchScale
                val raw = sin(2.0 * PI * freq * t) + 0.35 * sin(2.0 * PI * freq * 2.0 * t)
                val shaped = if (square) (if (raw >= 0.0) 0.65 else -0.65) else raw * 0.75
                pcm[i] = ((shaped * env * gain).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
            }
            return pcm
        }

        private fun renderPageFlipBurst(durationMs: Int, gain: Float): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            val pcm = ShortArray(count)
            val rng = Random(42)
            var lp = 0.0
            for (i in 0 until count) {
                val p = i.toDouble() / count
                val env = sin(PI * p) * exp(-2.5 * p)
                val noise = rng.nextDouble(-1.0, 1.0)
                lp = lp * 0.65 + noise * 0.35
                val thud = sin(2.0 * PI * 185.0 * (i.toDouble() / SAMPLE_RATE)) * exp(-12.0 * p)
                val v = ((lp * 0.72 + thud * 0.45) * env * gain).coerceIn(-0.98, 0.98)
                pcm[i] = (v * Short.MAX_VALUE).toInt().toShort()
            }
            return pcm
        }
    }

    fun shutdown() {
        shuttingDown = true
        stopActive()
        pcmCache.clear()
        executor.shutdownNow()
    }
}

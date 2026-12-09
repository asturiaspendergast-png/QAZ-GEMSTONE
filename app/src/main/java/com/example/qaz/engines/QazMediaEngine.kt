package com.example.qaz.engines

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.net.Uri
import android.os.Build
import androidx.documentfile.provider.DocumentFile
import com.example.qaz.core.IsolationPolicyGuard
import com.example.qaz.data.SafWorkspaceRepository
import com.example.qaz.model.IsolationTier
import com.example.qaz.model.RepeatMode
import com.example.qaz.model.SkullGemsLibraryTab
import com.example.qaz.model.SkullGemsSkin
import com.example.qaz.model.VisualizerStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

data class MediaTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSec: Int,
    val bitrateLabel: String,
    val baseFreqHz: Double,
    val tempoBpm: Int,
    val genre: SynthesisGenre = SynthesisGenre.SYNTHWAVE_OUTRUN,
    val codecMime: String = "audio/pcm-synth",
    val safUri: String? = null,
    val albumArtBytes: ByteArray? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MediaTrack) return false
        return id == other.id &&
            title == other.title &&
            artist == other.artist &&
            album == other.album &&
            durationSec == other.durationSec &&
            bitrateLabel == other.bitrateLabel &&
            baseFreqHz == other.baseFreqHz &&
            tempoBpm == other.tempoBpm &&
            genre == other.genre &&
            codecMime == other.codecMime &&
            safUri == other.safUri &&
            (albumArtBytes?.contentEquals(other.albumArtBytes) ?: (other.albumArtBytes == null))
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + artist.hashCode()
        result = 31 * result + album.hashCode()
        result = 31 * result + durationSec
        result = 31 * result + bitrateLabel.hashCode()
        result = 31 * result + baseFreqHz.hashCode()
        result = 31 * result + tempoBpm
        result = 31 * result + genre.hashCode()
        result = 31 * result + codecMime.hashCode()
        result = 31 * result + (safUri?.hashCode() ?: 0)
        result = 31 * result + (albumArtBytes?.contentHashCode() ?: 0)
        return result
    }
}

enum class EqPreset(val label: String, val bandsDb: List<Float>) {
    FLAT("Flat", listOf(0f, 0f, 0f, 0f, 0f)),
    SYNTHWAVE("Synthwave", listOf(4.5f, 2f, -1f, 3.5f, 5f)),
    BASS_BOOST("Bass Boost", listOf(7f, 4.5f, 0f, -1f, 1f)),
    ROCK("Rock", listOf(4f, 1.5f, -1.5f, 3f, 4.5f)),
    VOCAL("Vocal", listOf(-2f, 0f, 4.5f, 4f, 1.5f)),
    CLUB("Club", listOf(5f, 3f, 1f, 2.5f, 4f)),
}

data class MediaPlayerUiState(
    val playlist: List<MediaTrack> = QazMediaEngine.defaultTracks(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionSec: Float = 0f,
    val volume: Float = 0.78f,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: RepeatMode = RepeatMode.ALL,
    val shuffleEnabled: Boolean = false,
    val visualizerStyle: VisualizerStyle = VisualizerStyle.SPECTRUM_BARS,
    val eqPreset: EqPreset = EqPreset.SYNTHWAVE,
    val eqBandsDb: List<Float> = EqPreset.SYNTHWAVE.bandsDb,
    val eqExpanded: Boolean = true,
    val playlistExpanded: Boolean = true,
    val spectrumBars: List<Float> = List(28) { 0.08f },
    val waveformSamples: List<Float> = List(48) { 0f },
    val spectrogramHistory: List<List<Float>> = emptyList(),
    val vuLeft: Float = 0.05f,
    val vuRight: Float = 0.05f,
    val statusLine: String = "STOPPED · SkullGems QAZ Music Player v1.0 Ready",
    val codecCodex: List<AudioCodecEntry> = emptyList(),
    val codecDialogOpen: Boolean = false,
    val lastImportNotice: String? = null,
    val bassBoost: Float = 0f,
    val reverbMix: Float = 0f,
    val loopA: Float? = null,
    val loopB: Float? = null,
    val sleepTimerMinutes: Int? = null,
    val sleepRemainingSec: Int? = null,
    // Upgraded SkullGems v1.0 VLC / Winamp / Google Play Music state:
    val peakHoldBars: List<Float> = List(28) { 0.1f },
    val beatEnergy: Float = 0f,
    val lufsApproxDb: Float = -24f,
    val skin: SkullGemsSkin = SkullGemsSkin.GEMSTONE_NEON,
    val libraryTab: SkullGemsLibraryTab = SkullGemsLibraryTab.DECK,
    val tenBandMode: Boolean = false,
    val eqBands10Db: List<Float> = QazMediaEngine.expand5To10(EqPreset.SYNTHWAVE.bandsDb),
    val customEqPresets: List<CustomEqPreset> = emptyList(),
    val eqAutoGainEnabled: Boolean = false,
    val stereoBalance: Float = 0f,
    val monoFoldDown: Boolean = false,
    val bitcrushMix: Float = 0f,
    val ambientBed: AmbientNoiseBed = AmbientNoiseBed.NONE,
    val favoriteIds: Set<String> = emptySet(),
    val recentTrackIds: List<String> = emptyList(),
    val outputDeviceLabel: String = "Speaker · 22.05kHz/Stereo",
    val activePresetName: String = EqPreset.SYNTHWAVE.label,
) {
    val currentTrack: MediaTrack?
        get() = playlist.getOrNull(currentIndex)
}

class QazMediaEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val persisted = SkullGemsLibraryStore.loadState(context)
    private val initialPlaylist = defaultTracks()
    private val initialIndex = persisted.lastTrackId
        ?.let { id -> initialPlaylist.indexOfFirst { it.id == id } }
        ?.takeIf { it >= 0 } ?: 0

    private val _state = MutableStateFlow(
        MediaPlayerUiState(
            playlist = initialPlaylist,
            currentIndex = initialIndex,
            positionSec = persisted.lastPositionSec.coerceIn(
                0f,
                initialPlaylist.getOrNull(initialIndex)?.durationSec?.toFloat() ?: 100f
            ),
            visualizerStyle = persisted.visualizerStyle,
            skin = persisted.skin,
            tenBandMode = persisted.tenBandMode,
            favoriteIds = persisted.favoriteIds,
            recentTrackIds = persisted.recentIds,
            customEqPresets = persisted.customPresets,
            codecCodex = QazMediaCodecProbe.inspectDeviceCodecCodex(),
            outputDeviceLabel = SkullGemsLibraryStore.inspectOutputRouteLabel(context),
        )
    )
    val state: StateFlow<MediaPlayerUiState> = _state.asStateFlow()

    private val backendLock = Any()
    private var playJob: Job? = null
    private var sleepJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var hardwareEqualizer: Equalizer? = null
    private var hardwareBassBoost: BassBoost? = null
    private var synthTrack: AudioTrack? = null
    private val synthState = SynthRenderState()

    private var audioManager: AudioManager? = runCatching {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }.getOrNull()
    private var focusRequest: AudioFocusRequest? = null
    private var noisyReceiverRegistered = false

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY && _state.value.isPlaying) {
                pause()
                _state.update {
                    it.copy(
                        outputDeviceLabel = SkullGemsLibraryStore.inspectOutputRouteLabel(context),
                        lastImportNotice = "Output disconnected — playback paused cleanly",
                    )
                }
            }
        }
    }

    init {
        runCatching {
            val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(becomingNoisyReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                context.registerReceiver(becomingNoisyReceiver, filter)
            }
            noisyReceiverRegistered = true
        }
    }

    @Volatile
    private var visualizerEnabled: Boolean = true

    @Volatile
    private var visualizerDelayMs: Long = 36L

    private var lastVizEmitMs: Long = 0L

    fun configurePowerPolicy(visualizerActive: Boolean, frameDelayMs: Long) {
        visualizerEnabled = visualizerActive
        visualizerDelayMs = frameDelayMs.coerceIn(20L, 250L)
        if (!visualizerActive && _state.value.isPlaying) {
            _state.update {
                it.copy(
                    spectrumBars = List(28) { 0.04f },
                    peakHoldBars = List(28) { 0.05f },
                    waveformSamples = List(48) { 0f },
                    vuLeft = 0.04f,
                    vuRight = 0.04f,
                    beatEnergy = 0f,
                )
            }
        }
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) pause() else playCurrent()
    }

    fun playTrack(index: Int) {
        val list = _state.value.playlist
        if (index !in list.indices) return
        stopAudioBackends()
        val trackSwitched = index != _state.value.currentIndex
        synthState.reset()
        _state.update {
            it.copy(
                currentIndex = index,
                positionSec = 0f,
                isPlaying = false,
                loopA = if (trackSwitched) null else it.loopA,
                loopB = if (trackSwitched) null else it.loopB,
            )
        }
        playCurrent()
    }

    fun playCurrent() {
        val track = _state.value.currentTrack ?: return
        stopAudioBackends()
        requestAudioFocusSafely()
        val recent = (listOf(track.id) + _state.value.recentTrackIds.filterNot { it == track.id }).take(25)
        val route = SkullGemsLibraryStore.inspectOutputRouteLabel(context)
        _state.update {
            it.copy(
                isPlaying = true,
                recentTrackIds = recent,
                outputDeviceLabel = route,
                statusLine = "PLAYING · ${track.genre.badge} · ${track.bitrateLabel} · ${_state.value.playbackSpeed}x",
            )
        }
        persistCurrentLibraryState()
        if (track.safUri != null) {
            startSafMediaPlayer(track)
        } else {
            startSynthLoop(track)
        }
    }

    fun pause() {
        stopAudioBackends()
        abandonAudioFocusSafely()
        _state.update {
            it.copy(
                isPlaying = false,
                statusLine = "PAUSED · ${it.currentTrack?.title ?: "No track"}",
                vuLeft = 0.04f,
                vuRight = 0.04f,
                beatEnergy = 0f,
            )
        }
        persistCurrentLibraryState()
    }

    fun stop() {
        stopAudioBackends()
        abandonAudioFocusSafely()
        _state.update {
            it.copy(
                isPlaying = false,
                positionSec = 0f,
                spectrumBars = List(28) { 0.06f },
                peakHoldBars = List(28) { 0.08f },
                waveformSamples = List(48) { 0f },
                vuLeft = 0.03f,
                vuRight = 0.03f,
                beatEnergy = 0f,
                lufsApproxDb = -36f,
                statusLine = "STOPPED · Ready",
            )
        }
        persistCurrentLibraryState()
    }

    fun nextTrack() {
        val cur = _state.value
        if (cur.playlist.isEmpty()) return
        val nextIdx = if (cur.shuffleEnabled && cur.playlist.size > 1) {
            ((cur.currentIndex + 1 + (System.currentTimeMillis() % (cur.playlist.size - 1)).toInt()) % cur.playlist.size)
        } else {
            (cur.currentIndex + 1) % cur.playlist.size
        }
        playTrack(nextIdx)
    }

    fun prevTrack() {
        val cur = _state.value
        if (cur.playlist.isEmpty()) return
        if (cur.positionSec > 4f) {
            seekTo(0f)
            return
        }
        val prevIdx = if (cur.currentIndex - 1 < 0) cur.playlist.lastIndex else cur.currentIndex - 1
        playTrack(prevIdx)
    }

    fun seekTo(sec: Float) {
        val track = _state.value.currentTrack ?: return
        val clamped = sec.coerceIn(0f, track.durationSec.toFloat().coerceAtLeast(1f))
        synthState.elapsedSec = clamped.toDouble()
        synthState.sampleCursor = (clamped * 22050f).toLong()
        _state.update { it.copy(positionSec = clamped) }
        runCatching { mediaPlayer?.seekTo((clamped * 1000).toInt()) }
    }

    fun setVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = v) }
        applyHardwarePlayerVolume()
    }

    fun setStereoBalance(balance: Float) {
        val clamped = balance.coerceIn(-1f, 1f)
        _state.update { it.copy(stereoBalance = clamped) }
        applyHardwarePlayerVolume()
    }

    fun toggleMonoFoldDown() {
        _state.update { it.copy(monoFoldDown = !it.monoFoldDown) }
    }

    fun setBitcrushMix(mix: Float) {
        _state.update { it.copy(bitcrushMix = mix.coerceIn(0f, 1f)) }
    }

    fun setAmbientBed(bed: AmbientNoiseBed) {
        _state.update { it.copy(ambientBed = bed) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        _state.update {
            it.copy(
                playbackSpeed = clamped,
                statusLine = if (it.isPlaying) {
                    "PLAYING · ${it.currentTrack?.bitrateLabel ?: ""} · ${clamped}x"
                } else {
                    "SPEED ${clamped}x · ${it.currentTrack?.title ?: ""}"
                },
            )
        }
        runCatching {
            val mp = mediaPlayer ?: return@runCatching
            mp.playbackParams = mp.playbackParams.setSpeed(clamped)
        }
    }

    fun setVisualizerStyle(style: VisualizerStyle) {
        _state.update { it.copy(visualizerStyle = style) }
        persistCurrentLibraryState()
    }

    fun setSkin(skin: SkullGemsSkin) {
        _state.update { it.copy(skin = skin) }
        persistCurrentLibraryState()
    }

    fun setLibraryTab(tab: SkullGemsLibraryTab) {
        _state.update { it.copy(libraryTab = tab) }
    }

    fun toggleFavorite(trackId: String) {
        _state.update { cur ->
            val next = if (trackId in cur.favoriteIds) cur.favoriteIds - trackId else cur.favoriteIds + trackId
            cur.copy(favoriteIds = next)
        }
        persistCurrentLibraryState()
    }

    fun setRepeatMode(mode: RepeatMode) {
        _state.update { it.copy(repeatMode = mode) }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun toggleEqExpanded() {
        _state.update { it.copy(eqExpanded = !it.eqExpanded) }
    }

    fun togglePlaylistExpanded() {
        _state.update { it.copy(playlistExpanded = !it.playlistExpanded) }
    }

    fun toggleTenBandEq() {
        _state.update { it.copy(tenBandMode = !it.tenBandMode) }
        persistCurrentLibraryState()
    }

    fun toggleEqAutoGain() {
        _state.update { it.copy(eqAutoGainEnabled = !it.eqAutoGainEnabled) }
    }

    fun setCodecDialogOpen(open: Boolean) {
        _state.update {
            it.copy(
                codecDialogOpen = open,
                codecCodex = if (open) QazMediaCodecProbe.inspectDeviceCodecCodex() else it.codecCodex,
            )
        }
    }

    fun applyEqPreset(preset: EqPreset) {
        val ten = expand5To10(preset.bandsDb)
        _state.update {
            it.copy(
                eqPreset = preset,
                eqBandsDb = preset.bandsDb,
                eqBands10Db = ten,
                activePresetName = preset.label,
            )
        }
        syncHardwareEqualizer()
    }

    fun updateEqBand(index: Int, valueDb: Float) {
        _state.update { state ->
            val updated5 = state.eqBandsDb.toMutableList()
            if (index in updated5.indices) updated5[index] = valueDb.coerceIn(-12f, 12f)
            state.copy(
                eqBandsDb = updated5,
                eqBands10Db = expand5To10(updated5),
                activePresetName = "Custom",
            )
        }
        syncHardwareEqualizer()
    }

    fun updateEq10Band(index: Int, valueDb: Float) {
        _state.update { state ->
            val updated10 = state.eqBands10Db.toMutableList()
            if (index in updated10.indices) updated10[index] = valueDb.coerceIn(-12f, 12f)
            val collapsed5 = List(5) { idx ->
                (updated10.getOrElse(idx * 2) { 0f } + updated10.getOrElse(idx * 2 + 1) { 0f }) * 0.5f
            }
            state.copy(
                eqBands10Db = updated10,
                eqBandsDb = collapsed5,
                activePresetName = "Custom 10B",
            )
        }
        syncHardwareEqualizer()
    }

    fun saveCustomEqPreset(name: String) {
        val clean = name.trim().ifBlank { return }
        _state.update { cur ->
            val filtered = cur.customEqPresets.filterNot { it.name.equals(clean, ignoreCase = true) }
            val saved = CustomEqPreset(clean, cur.eqBands10Db)
            cur.copy(
                customEqPresets = filtered + saved,
                activePresetName = clean,
                lastImportNotice = "Saved EQ preset \"$clean\"",
            )
        }
        persistCurrentLibraryState()
    }

    fun applyCustomEqPreset(name: String) {
        val preset = _state.value.customEqPresets.firstOrNull { it.name == name } ?: return
        val collapsed5 = List(5) { idx ->
            (preset.bands10Db.getOrElse(idx * 2) { 0f } + preset.bands10Db.getOrElse(idx * 2 + 1) { 0f }) * 0.5f
        }
        _state.update {
            it.copy(
                eqBands10Db = preset.bands10Db,
                eqBandsDb = collapsed5,
                activePresetName = preset.name,
            )
        }
        syncHardwareEqualizer()
    }

    fun setBassBoost(amount: Float) {
        val clamped = amount.coerceIn(0f, 1f)
        _state.update { it.copy(bassBoost = clamped) }
        runCatching {
            hardwareBassBoost?.let { bb ->
                bb.setStrength((clamped * 1000f).toInt().coerceIn(0, 1000).toShort())
                bb.enabled = clamped > 0.02f
            }
        }
    }

    fun setReverbMix(amount: Float) {
        _state.update { it.copy(reverbMix = amount.coerceIn(0f, 1f)) }
    }

    fun markLoopA() {
        _state.update { cur ->
            val a = cur.positionSec
            val b = cur.loopB?.takeIf { it > a + 0.5f }
            cur.copy(loopA = a, loopB = b)
        }
    }

    fun markLoopB() {
        _state.update { cur ->
            val b = cur.positionSec
            val a = cur.loopA ?: 0f
            if (b > a + 0.5f) cur.copy(loopA = a, loopB = b) else cur
        }
    }

    fun clearAbLoop() {
        _state.update { it.copy(loopA = null, loopB = null) }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepJob?.cancel()
        sleepJob = null
        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepTimerMinutes = null, sleepRemainingSec = null) }
            return
        }
        val totalSec = minutes * 60
        _state.update { it.copy(sleepTimerMinutes = minutes, sleepRemainingSec = totalSec) }
        sleepJob = scope.launch {
            var remaining = totalSec
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining -= 1
                _state.update { it.copy(sleepRemainingSec = remaining) }
            }
            if (isActive && remaining <= 0) {
                _state.update { it.copy(sleepTimerMinutes = null, sleepRemainingSec = null) }
                pause()
            }
        }
    }

    fun moveTrack(index: Int, delta: Int) {
        val list = _state.value.playlist.toMutableList()
        val target = index + delta
        if (index !in list.indices || target !in list.indices || delta == 0) return
        val item = list.removeAt(index)
        list.add(target, item)
        val curIdx = _state.value.currentIndex
        val nextCurIdx = when (curIdx) {
            index -> target
            in minOf(index, target)..maxOf(index, target) -> if (index < target) curIdx - 1 else curIdx + 1
            else -> curIdx
        }
        _state.update { it.copy(playlist = list, currentIndex = nextCurIdx) }
    }

    fun playNextTrack(index: Int) {
        val cur = _state.value
        val list = cur.playlist.toMutableList()
        if (index !in list.indices || index == cur.currentIndex) return
        val item = list.removeAt(index)
        val adjustedCurIdx = if (index < cur.currentIndex) cur.currentIndex - 1 else cur.currentIndex
        val insertIdx = (adjustedCurIdx + 1).coerceIn(0, list.size)
        list.add(insertIdx, item)
        _state.update {
            it.copy(
                playlist = list,
                currentIndex = adjustedCurIdx,
                lastImportNotice = "Up next: \"${item.title}\"",
            )
        }
    }

    fun deduplicatePlaylist(): Int {
        val cur = _state.value
        val seen = HashSet<String>()
        val deduped = mutableListOf<MediaTrack>()
        var nextCurrentIdx = 0
        val activeId = cur.currentTrack?.id
        cur.playlist.forEach { t ->
            val key = t.safUri ?: "${t.title.lowercase()}::${t.artist.lowercase()}"
            if (seen.add(key)) {
                if (t.id == activeId) nextCurrentIdx = deduped.size
                deduped += t
            }
        }
        val removed = cur.playlist.size - deduped.size
        _state.update {
            it.copy(
                playlist = deduped,
                currentIndex = nextCurrentIdx.coerceIn(0, (deduped.size - 1).coerceAtLeast(0)),
                lastImportNotice = if (removed > 0) "Removed $removed duplicate track(s)" else "Queue already has zero duplicates",
            )
        }
        return removed
    }

    fun bounceCurrentTrackToWav(): Result<File> = runCatching {
        val cur = _state.value
        val track = cur.currentTrack ?: error("No active track to bounce")
        val tier4 = IsolationPolicyGuard.resolveTierRoot(context, IsolationTier.TIER_4_PYTHON_STORAGE)
        val slug = track.title.replace(Regex("[^A-Za-z0-9._-]"), "_").take(36)
        val outFile = File(tier4, "audio/bounce_${slug}.wav")
        QazSynthTrackRenderer.renderToWavFile(
            track = track,
            outFile = outFile,
            volume = cur.volume,
            bassBoost = cur.bassBoost,
            reverbMix = cur.reverbMix,
            eqBandsDb = if (cur.tenBandMode) cur.eqBands10Db else cur.eqBandsDb,
            bitcrushMix = cur.bitcrushMix,
            ambientBed = cur.ambientBed,
        )
        _state.update { it.copy(lastImportNotice = "Bounced 16-bit WAV -> tier4/audio/${outFile.name}") }
        outFile
    }

    fun exportQueueToM3u(): Result<File> {
        val res = SkullGemsLibraryStore.saveM3uToTier4(context, _state.value.playlist)
        res.onSuccess { file ->
            _state.update { it.copy(lastImportNotice = "Exported M3U8 playlist -> tier4/audio/${file.name}") }
        }
        return res
    }

    fun importM3uContent(rawText: String, sourceLabel: String = "playlist.m3u"): Int {
        val entries = SkullGemsLibraryStore.parseM3u(rawText)
        if (entries.isEmpty()) return 0
        val existingUris = _state.value.playlist.mapNotNull { it.safUri }.toSet()
        val added = entries.mapIndexedNotNull { idx, e ->
            val isUri = e.pathOrUri.startsWith("content://") || e.pathOrUri.startsWith("file://")
            if (isUri && e.pathOrUri in existingUris) return@mapIndexedNotNull null
            MediaTrack(
                id = "m3u_${System.currentTimeMillis()}_${idx}",
                title = e.title,
                artist = e.artist,
                album = sourceLabel,
                durationSec = e.durationSec,
                bitrateLabel = "M3U · Import",
                baseFreqHz = 146.83 + (idx % 5) * 22.0,
                tempoBpm = 116,
                genre = SynthesisGenre.entries[idx % SynthesisGenre.entries.size],
                codecMime = if (isUri) "audio/*" else "audio/pcm-synth",
                safUri = if (isUri) e.pathOrUri else null,
            )
        }
        if (added.isNotEmpty()) {
            _state.update {
                it.copy(
                    playlist = it.playlist + added,
                    lastImportNotice = "Imported ${added.size} track(s) from $sourceLabel",
                )
            }
        }
        return added.size
    }

    fun exportCodecCodexReport(): Result<File> = runCatching {
        val tier4 = IsolationPolicyGuard.resolveTierRoot(context, IsolationTier.TIER_4_PYTHON_STORAGE)
        val file = QazMediaCodecProbe.exportCodecCodexReport(_state.value.codecCodex, tier4)
        _state.update { it.copy(lastImportNotice = "Exported Codec Codex report -> volumes/${file.name}") }
        file
    }

    fun refreshOutputDeviceLabel() {
        _state.update { it.copy(outputDeviceLabel = SkullGemsLibraryStore.inspectOutputRouteLabel(context)) }
    }

    fun addSafAudioTrack(uri: Uri, displayName: String, autoPlay: Boolean = true) {
        val meta = QazMediaCodecProbe.probeSafTrack(context, uri, displayName)
        val title = meta.title.ifBlank { displayName.substringBeforeLast('.').ifBlank { "Local Audio" } }
        val newTrack = MediaTrack(
            id = "saf_${System.currentTimeMillis()}_${uri.hashCode()}",
            title = title,
            artist = meta.artist ?: "Android SAF · ${meta.codecLabel}",
            album = meta.album ?: "Local Media",
            durationSec = meta.durationSec,
            bitrateLabel = meta.toBitrateSummary(),
            baseFreqHz = 220.0,
            tempoBpm = 120,
            genre = SynthesisGenre.SYNTHWAVE_OUTRUN,
            codecMime = meta.mimeType,
            safUri = uri.toString(),
            albumArtBytes = meta.albumArtBytes,
        )
        val newIndex = _state.value.playlist.size
        _state.update {
            it.copy(
                playlist = it.playlist + newTrack,
                lastImportNotice = "Added \"$title\" (${meta.codecLabel})",
            )
        }
        if (autoPlay) playTrack(newIndex)
    }

    fun addSafAudioBatch(uris: List<Uri>): Int {
        if (uris.isEmpty()) return 0
        val startIndex = _state.value.playlist.size
        val added = uris.mapIndexed { idx, uri ->
            val name = SafWorkspaceRepository.resolveDisplayName(context, uri)
            val meta = QazMediaCodecProbe.probeSafTrack(context, uri, name)
            val title = meta.title.ifBlank { name.substringBeforeLast('.').ifBlank { "Track ${idx + 1}" } }
            MediaTrack(
                id = "saf_${System.currentTimeMillis()}_${idx}_${uri.hashCode()}",
                title = title,
                artist = meta.artist ?: "SAF · ${meta.codecLabel}",
                album = meta.album ?: "Multi-File Selection",
                durationSec = meta.durationSec,
                bitrateLabel = meta.toBitrateSummary(),
                baseFreqHz = 220.0,
                tempoBpm = 120,
                codecMime = meta.mimeType,
                safUri = uri.toString(),
                albumArtBytes = meta.albumArtBytes,
            )
        }
        _state.update {
            it.copy(
                playlist = it.playlist + added,
                lastImportNotice = "Queued ${added.size} audio file(s)",
            )
        }
        playTrack(startIndex)
        return added.size
    }

    fun scanSafAudioFolder(treeUri: Uri): Result<Int> = runCatching {
        val root = DocumentFile.fromTreeUri(context, treeUri)
            ?: error("Unable to open selected music folder.")
        val folderName = root.name ?: "SAF Music Folder"
        val found = mutableListOf<DocumentFile>()

        fun collect(dir: DocumentFile, depth: Int) {
            if (depth > 3 || found.size >= 150) return
            dir.listFiles().forEach { child ->
                if (child.isDirectory) {
                    collect(child, depth + 1)
                } else {
                    val name = child.name.orEmpty()
                    val mime = child.type.orEmpty()
                    if (QazMediaCodecProbe.isAudioFileName(name) || mime.startsWith("audio/", ignoreCase = true)) {
                        found.add(child)
                    }
                }
            }
        }
        collect(root, 0)
        if (found.isEmpty()) {
            error("No supported audio files found inside \"$folderName\".")
        }

        val existingUris = _state.value.playlist.mapNotNull { it.safUri }.toSet()
        val uniqueNew = found
            .filter { it.uri.toString() !in existingUris }
            .sortedBy { it.name?.lowercase().orEmpty() }
        if (uniqueNew.isEmpty()) {
            error("All audio tracks inside \"$folderName\" are already queued.")
        }

        val startIndex = _state.value.playlist.size
        val tracks = uniqueNew.mapIndexed { idx, doc ->
            val name = doc.name ?: "Audio ${idx + 1}"
            val meta = QazMediaCodecProbe.probeSafTrack(context, doc.uri, name)
            MediaTrack(
                id = "folder_${System.currentTimeMillis()}_${idx}_${doc.uri.hashCode()}",
                title = meta.title.ifBlank { name.substringBeforeLast('.').ifBlank { name } },
                artist = meta.artist ?: "Folder · ${meta.codecLabel}",
                album = meta.album ?: folderName,
                durationSec = meta.durationSec,
                bitrateLabel = meta.toBitrateSummary(),
                baseFreqHz = 220.0,
                tempoBpm = 120,
                codecMime = meta.mimeType,
                safUri = doc.uri.toString(),
                albumArtBytes = meta.albumArtBytes,
            )
        }
        val capNotice = if (found.size >= 150) " (capped at 150)" else ""
        _state.update {
            it.copy(
                playlist = it.playlist + tracks,
                lastImportNotice = "Imported ${tracks.size} track(s) from \"$folderName\"$capNotice",
            )
        }
        playTrack(startIndex)
        tracks.size
    }

    fun removeTrackAt(index: Int) {
        val list = _state.value.playlist
        if (index !in list.indices || list.size <= 1) return
        val wasCurrent = index == _state.value.currentIndex
        if (wasCurrent) stopAudioBackends()
        val updated = list.filterIndexed { i, _ -> i != index }
        val nextIdx = when {
            index < _state.value.currentIndex -> _state.value.currentIndex - 1
            _state.value.currentIndex >= updated.size -> updated.lastIndex
            else -> _state.value.currentIndex
        }
        _state.update {
            it.copy(
                playlist = updated,
                currentIndex = nextIdx,
                isPlaying = if (wasCurrent) false else it.isPlaying,
                statusLine = if (wasCurrent) "Track removed from queue" else it.statusLine,
            )
        }
    }

    fun clearCustomTracks() {
        stop()
        _state.update {
            it.copy(
                playlist = defaultTracks(),
                currentIndex = 0,
                statusLine = "Queue reset to QAZ 10-Genre Synth Library",
                lastImportNotice = null,
            )
        }
    }

    private fun startSafMediaPlayer(track: MediaTrack) {
        val uri = track.safUri?.let { Uri.parse(it) }
        if (uri == null) {
            startSynthLoop(track)
            return
        }
        val started = runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, uri)
                prepare()
                val (lVol, rVol) = computeChannelVolumes(_state.value.volume, _state.value.stereoBalance)
                setVolume(lVol, rVol)
                runCatching { playbackParams = playbackParams.setSpeed(_state.value.playbackSpeed) }
                setOnCompletionListener { handleTrackCompleted() }
                setOnErrorListener { _, what, _ ->
                    _state.update { it.copy(statusLine = "Decoder err ($what) · switching to synth fallback") }
                    startSynthLoop(track)
                    true
                }
                start()
            }
            synchronized(backendLock) {
                mediaPlayer = mp
                attachHardwareAudioFx(mp.audioSessionId)
            }
            val rawDur = mp.duration
            val durSec = if (rawDur > 0) (rawDur / 1000).coerceAtLeast(1) else track.durationSec
            _state.update { state ->
                val list = state.playlist.toMutableList()
                val idx = state.currentIndex
                if (idx in list.indices) {
                    list[idx] = list[idx].copy(durationSec = durSec)
                }
                state.copy(playlist = list)
            }
        }.isSuccess

        if (!started) {
            _state.update { it.copy(statusLine = "Codec fallback (${track.codecMime}) · playing synth proxy") }
            startSynthLoop(track)
            return
        }

        synchronized(backendLock) {
            playJob = scope.launch {
                while (isActive && _state.value.isPlaying) {
                    val posSec = runCatching { (mediaPlayer?.currentPosition ?: 0) / 1000f }.getOrDefault(_state.value.positionSec)
                    val cur = _state.value
                    val la = cur.loopA
                    val lb = cur.loopB
                    if (la != null && lb != null && lb > la + 0.5f && posSec >= lb) {
                        seekTo(la)
                    } else if (visualizerEnabled) {
                        updateVisualizerFrames(track, posSec)
                        delay(visualizerDelayMs)
                    } else {
                        _state.update { it.copy(positionSec = posSec) }
                        delay(250L)
                    }
                }
            }
        }
    }

    private fun attachHardwareAudioFx(audioSessionId: Int) {
        if (audioSessionId == 0) return
        runCatching {
            val eq = Equalizer(0, audioSessionId).apply { enabled = true }
            hardwareEqualizer = eq
            syncHardwareEqualizer()
        }
        runCatching {
            val bb = BassBoost(0, audioSessionId).apply {
                val strength = (_state.value.bassBoost * 1000f).toInt().coerceIn(0, 1000).toShort()
                setStrength(strength)
                enabled = strength > 0
            }
            hardwareBassBoost = bb
        }
    }

    private fun syncHardwareEqualizer() {
        val eq = hardwareEqualizer ?: return
        runCatching {
            val numBands = eq.numberOfBands.toInt().coerceAtLeast(1)
            val range = eq.bandLevelRange
            val minMb = range.getOrElse(0) { -1200 }.toInt()
            val maxMb = range.getOrElse(1) { 1200 }.toInt()
            val activeBands = if (_state.value.tenBandMode) _state.value.eqBands10Db else _state.value.eqBandsDb
            for (b in 0 until numBands) {
                val mappedIdx = (b * activeBands.size) / numBands
                val db = activeBands.getOrElse(mappedIdx) { 0f }
                val mb = (db * 100f).toInt().coerceIn(minMb, maxMb).toShort()
                eq.setBandLevel(b.toShort(), mb)
            }
        }
    }

    private fun applyHardwarePlayerVolume() {
        val cur = _state.value
        val (l, r) = computeChannelVolumes(cur.volume, cur.stereoBalance)
        runCatching { mediaPlayer?.setVolume(l, r) }
    }

    private fun computeChannelVolumes(volume: Float, balance: Float): Pair<Float, Float> {
        val v = volume.coerceIn(0f, 1f)
        val b = balance.coerceIn(-1f, 1f)
        val left = if (b > 0f) v * (1f - b) else v
        val right = if (b < 0f) v * (1f + b) else v
        return left.coerceIn(0f, 1f) to right.coerceIn(0f, 1f)
    }

    private fun startSynthLoop(track: MediaTrack) {
        val sampleRate = 22050
        val chunkFrames = 735
        val audioTrack = runCatching {
            val minBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(chunkFrames * 4)
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build().apply { play() }
        }.getOrNull()
        synthTrack = audioTrack

        playJob = scope.launch(Dispatchers.IO) {
            val pcm = ShortArray(chunkFrames)
            while (isActive && _state.value.isPlaying) {
                val cur = _state.value
                val speed = cur.playbackSpeed
                val activeEq = if (cur.tenBandMode) cur.eqBands10Db else cur.eqBandsDb
                val avgBoostDb = activeEq.filter { it > 0f }.average().takeIf { !it.isNaN() }?.toFloat() ?: 0f
                val autoGainComp = if (cur.eqAutoGainEnabled) (1f - (avgBoostDb / 24f)).coerceIn(0.6f, 1f) else 1f
                val vol = (cur.volume * autoGainComp).coerceIn(0f, 1f)

                QazSynthTrackRenderer.renderChunk(
                    genre = track.genre,
                    baseFreqHz = track.baseFreqHz,
                    tempoBpm = track.tempoBpm,
                    sampleRate = sampleRate,
                    chunkFrames = chunkFrames,
                    speed = speed,
                    volume = vol,
                    eqBandsDb = activeEq,
                    state = synthState,
                    outPcm = pcm,
                    bassBoost = cur.bassBoost,
                    reverbMix = cur.reverbMix,
                    bitcrushMix = cur.bitcrushMix,
                    ambientBed = cur.ambientBed,
                    monoFoldDown = cur.monoFoldDown,
                    stereoBalance = cur.stereoBalance,
                )

                if (audioTrack != null) {
                    runCatching { audioTrack.write(pcm, 0, pcm.size) }
                } else {
                    delay(33L)
                }

                val nextPos = cur.positionSec + (chunkFrames.toFloat() / sampleRate) * speed
                val la = cur.loopA
                val lb = cur.loopB
                if (la != null && lb != null && lb > la + 0.5f && nextPos >= lb) {
                    seekTo(la)
                } else if (nextPos >= track.durationSec) {
                    handleTrackCompleted()
                    break
                } else if (visualizerEnabled) {
                    val now = System.currentTimeMillis()
                    if (now - lastVizEmitMs >= visualizerDelayMs) {
                        lastVizEmitMs = now
                        updateVisualizerFrames(track, nextPos, pcm)
                    } else {
                        _state.update { it.copy(positionSec = nextPos) }
                    }
                } else {
                    _state.update { it.copy(positionSec = nextPos) }
                }
            }
        }
    }

    private fun updateVisualizerFrames(
        track: MediaTrack,
        posSec: Float,
        pcm: ShortArray? = null,
    ) {
        val state = _state.value
        val eq = if (state.tenBandMode) state.eqBands10Db else state.eqBandsDb
        val vol = state.volume.coerceAtLeast(0.15f)
        val beatPhase = posSec * (track.tempoBpm / 60f) * state.playbackSpeed

        val bars = if (pcm != null && pcm.isNotEmpty()) {
            val sliceSize = (pcm.size / 28).coerceAtLeast(1)
            List(28) { idx ->
                val bandIdx = (idx * eq.size) / 28
                val eqGain = (1f + (eq.getOrElse(bandIdx) { 0f } / 18f)).coerceIn(0.4f, 1.6f)
                val start = idx * sliceSize
                val end = (start + sliceSize).coerceAtMost(pcm.size)
                var sq = 0.0
                for (j in start until end) {
                    val norm = pcm[j].toDouble() / Short.MAX_VALUE
                    sq += norm * norm
                }
                val rms = sqrt(sq / (end - start).coerceAtLeast(1)).toFloat()
                val mod = abs(sin(beatPhase * 1.4 + idx * 0.35)).toFloat() * 0.25f
                val prev = state.spectrumBars.getOrElse(idx) { 0.1f }
                val target = ((rms * 2.2f + mod) * eqGain * vol.coerceAtLeast(0.4f)).coerceIn(0.06f, 1f)
                (prev * 0.38f + target * 0.62f).coerceIn(0.05f, 1f)
            }
        } else {
            List(28) { idx ->
                val bandIdx = (idx * eq.size) / 28
                val eqGain = (1f + (eq.getOrElse(bandIdx) { 0f } / 16f)).coerceIn(0.35f, 1.65f)
                val harmonic = abs(sin(beatPhase * 1.9 + idx * 0.42) * 0.55 + cos(beatPhase * 0.8 - idx * 0.25) * 0.45)
                val prev = state.spectrumBars.getOrElse(idx) { 0.1f }
                val target = (harmonic.toFloat() * eqGain * vol).coerceIn(0.06f, 1f)
                (prev * 0.42f + target * 0.58f).coerceIn(0.05f, 1f)
            }
        }

        val nextPeakHold = List(28) { idx ->
            val current = bars[idx]
            val decayed = (state.peakHoldBars.getOrElse(idx) { current } - 0.025f).coerceAtLeast(0.06f)
            maxOf(current, decayed)
        }

        // Spectral-flux transient beat detector on low-to-mid bins (0..9)
        var flux = 0f
        for (idx in 0 until 10) {
            val delta = bars[idx] - state.spectrumBars.getOrElse(idx) { bars[idx] }
            if (delta > 0f) flux += delta
        }
        val nextBeat = (state.beatEnergy * 0.58f + (flux * 0.48f).coerceIn(0f, 1f)).coerceIn(0f, 1f)

        val wave = if (pcm != null && pcm.size >= 48) {
            val step = pcm.size / 48
            List(48) { i ->
                (pcm[(i * step).coerceAtMost(pcm.lastIndex)].toFloat() / Short.MAX_VALUE).coerceIn(-1f, 1f)
            }
        } else {
            List(48) { i ->
                sin(beatPhase * 4.2 + i * 0.34).toFloat() * 0.72f * vol
            }
        }

        val (lRatio, rRatio) = computeChannelVolumes(1f, state.stereoBalance)
        val vuBaseL = (bars.take(14).average().toFloat() * 1.15f)
        val vuBaseR = (bars.drop(14).average().toFloat() * 1.15f)
        val vuL = if (state.monoFoldDown) ((vuBaseL + vuBaseR) * 0.5f).coerceIn(0.05f, 1f) else (vuBaseL * lRatio).coerceIn(0.05f, 1f)
        val vuR = if (state.monoFoldDown) ((vuBaseL + vuBaseR) * 0.5f).coerceIn(0.05f, 1f) else (vuBaseR * rRatio).coerceIn(0.05f, 1f)
        val rmsAll = ((vuL + vuR) * 0.5f).coerceAtLeast(0.01f)
        val lufs = (20.0 * log10(rmsAll.toDouble()) - 6.0).toFloat().coerceIn(-48f, -1f)
        val nextHistory = (state.spectrogramHistory + listOf(bars)).takeLast(18)

        _state.update {
            it.copy(
                positionSec = posSec,
                spectrumBars = bars,
                peakHoldBars = nextPeakHold,
                beatEnergy = nextBeat,
                lufsApproxDb = lufs,
                waveformSamples = wave,
                spectrogramHistory = nextHistory,
                vuLeft = vuL,
                vuRight = vuR,
            )
        }
    }

    private fun handleTrackCompleted() {
        val cur = _state.value
        when (cur.repeatMode) {
            RepeatMode.ONE -> playTrack(cur.currentIndex)
            RepeatMode.ALL -> nextTrack()
            RepeatMode.OFF -> {
                if (cur.currentIndex < cur.playlist.lastIndex) nextTrack() else stop()
            }
        }
    }

    private fun requestAudioFocusSafely() {
        val am = audioManager ?: return
        runCatching {
            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener { change ->
                    when (change) {
                        AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                            if (_state.value.isPlaying) pause()
                        }
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                            runCatching { mediaPlayer?.setVolume(0.25f, 0.25f) }
                        }
                        AudioManager.AUDIOFOCUS_GAIN -> applyHardwarePlayerVolume()
                    }
                }
                .build().also { focusRequest = it }
            am.requestAudioFocus(req)
        }
    }

    private fun abandonAudioFocusSafely() {
        val am = audioManager ?: return
        val req = focusRequest ?: return
        runCatching { am.abandonAudioFocusRequest(req) }
    }

    private fun persistCurrentLibraryState() {
        val cur = _state.value
        SkullGemsLibraryStore.saveState(
            context,
            PersistedSkullGemsState(
                favoriteIds = cur.favoriteIds,
                recentIds = cur.recentTrackIds,
                customPresets = cur.customEqPresets,
                skin = cur.skin,
                visualizerStyle = cur.visualizerStyle,
                lastTrackId = cur.currentTrack?.id,
                lastPositionSec = cur.positionSec,
                tenBandMode = cur.tenBandMode,
            )
        )
    }

    private fun stopAudioBackends() {
        synchronized(backendLock) {
            playJob?.cancel()
            playJob = null
            runCatching {
                hardwareEqualizer?.release()
            }
            hardwareEqualizer = null
            runCatching {
                hardwareBassBoost?.release()
            }
            hardwareBassBoost = null
            runCatching {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            }
            mediaPlayer = null
            runCatching {
                synthTrack?.pause()
                synthTrack?.flush()
                synthTrack?.release()
            }
            synthTrack = null
        }
    }

    fun shutdown() {
        persistCurrentLibraryState()
        sleepJob?.cancel()
        sleepJob = null
        stopAudioBackends()
        abandonAudioFocusSafely()
        if (noisyReceiverRegistered) {
            runCatching { context.unregisterReceiver(becomingNoisyReceiver) }
            noisyReceiverRegistered = false
        }
        scope.cancel()
    }

    companion object {
        fun expand5To10(bands5: List<Float>): List<Float> = List(10) { idx ->
            val a = bands5.getOrElse(idx / 2) { 0f }
            val b = bands5.getOrElse((idx + 1) / 2) { a }
            ((a + b) * 0.5f).coerceIn(-12f, 12f)
        }

        fun defaultTracks(): List<MediaTrack> = listOf(
            MediaTrack("trk_1", "Neon Fuji Outrun", "QAZ Synthwave", "Neon District", 88, "22.05kHz · SAW+ARP", 110.0, 118, SynthesisGenre.SYNTHWAVE_OUTRUN),
            MediaTrack("trk_2", "Cybercat Breakbeat", "Rootless DnB", "Tier 4 Amen", 84, "22.05kHz · FM+BRK", 98.0, 172, SynthesisGenre.DRUM_AND_BASS),
            MediaTrack("trk_3", "8-Bit Cartridge Hero", "Chip QAZ 64", "Pixel Deck", 76, "22.05kHz · SQ+TRI", 261.63, 136, SynthesisGenre.CHIPTUNE_8BIT),
            MediaTrack("trk_4", "Midnight Rhodes Rain", "Lo-Fi Signal", "Chillhop Vol.2", 96, "22.05kHz · RHODES", 220.0, 82, SynthesisGenre.LOFI_CHILLHOP),
            MediaTrack("trk_5", "Gemstone Refraction", "StitchReaper Pad", "Crystal Drone", 110, "22.05kHz · DRONE", 146.83, 72, SynthesisGenre.AMBIENT_GEMSTONE),
            MediaTrack("trk_6", "Kernel Acid 303", "QAZ Industrial", "Display :0", 80, "22.05kHz · ACID4x4", 130.81, 132, SynthesisGenre.DARK_TECHNO),
            MediaTrack("trk_7", "Cobalt Sector 09", "Neon Forge", "Circuit Breach", 92, "22.05kHz · FM-IND", 116.54, 128, SynthesisGenre.CYBERPUNK_INDUSTRIAL),
            MediaTrack("trk_8", "VHS Mall Mirage 1984", "Tangerine VHS", "Cassette Echo", 104, "22.05kHz · TAPE-84", 174.61, 86, SynthesisGenre.VAPORWAVE_TAPE),
            MediaTrack("trk_9", "Packet Jitter 7/8", "Rootless Glitch", "Bytecode Chop", 78, "22.05kHz · GLITCH", 164.81, 154, SynthesisGenre.BREAKBEAT_GLITCH),
            MediaTrack("trk_10", "Obsidian Strings", "Karplus Acoustic", "Chamber Synth", 98, "22.05kHz · PLUCK", 196.0, 96, SynthesisGenre.ACOUSTIC_PLUCK),
        )
    }
}

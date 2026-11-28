package com.example.core.audio

import android.content.Context
import android.content.Intent
import android.content.res.AssetFileDescriptor
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.source.MantraCatalogDataSource
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.MantraAudioAsset
import com.example.domain.model.MantraDetail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MantraAudioManager(
    private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var audioFocusRequest: AudioFocusRequest? = null

    private val audioCacheDir: File by lazy {
        File(context.filesDir, "mantra_audio").apply { mkdirs() }
    }

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private var primaryPlayer: MediaPlayer? = null
    private var ambientPlayer: MediaPlayer? = null
    private var endingChimePlayer: MediaPlayer? = null
    private var progressTickerJob: Job? = null
    private var primaryLoadJob: Job? = null
    private var ambientLoadJob: Job? = null
    private var endingChimeJob: Job? = null

    private var currentPrimaryAsset: MantraAudioAsset? = null
    private var currentAmbientAsset: MantraAudioAsset? = null

    init {
        refreshCachedTrackIds()
    }

    fun refreshCachedTrackIds() {
        val ids = audioCacheDir.listFiles()
            ?.filter { it.isFile && it.length() > 0L && !it.name.endsWith(".tmp") }
            ?.map { it.nameWithoutExtension }
            ?.toMutableSet() ?: mutableSetOf()

        // Bundled raw assets are always available offline
        MantraCatalogDataSource.allAudioTracks.forEach { track ->
            if (track.rawResId != null) {
                ids.add(track.id)
            }
        }
        _playbackState.update { it.copy(cachedTrackIds = ids) }
    }

    fun isTrackCached(trackId: String): Boolean {
        val isBundled = MantraCatalogDataSource.allAudioTracks.any { it.id == trackId && it.rawResId != null }
        return isBundled || _playbackState.value.cachedTrackIds.contains(trackId)
    }

    // === Audio Focus ===

    private fun requestAudioFocus(): Boolean {
        val am = audioManager ?: return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val playbackAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(playbackAttributes)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener { focusChange ->
                    handleAudioFocusChange(focusChange)
                }
                .build()
            audioFocusRequest = request
            am.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(
                { focusChange -> handleAudioFocusChange(focusChange) },
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN,
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            audioFocusRequest = null
        } else {
            @Suppress("DEPRECATION")
            am.abandonAudioFocus(null)
        }
    }

    private fun handleAudioFocusChange(focusChange: Int) {
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                pausePrimary()
                stopAmbientBowl()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                if (_playbackState.value.isPlaying) {
                    primaryPlayer?.pause()
                    ambientPlayer?.pause()
                }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                if (_playbackState.value.isPlaying) {
                    primaryPlayer?.start()
                    ambientPlayer?.start()
                }
            }
        }
    }

    // === Primary Mantra Playback ===

    fun playOrToggleMantra(mantra: MantraDetail) {
        val asset = mantra.audioAsset ?: MantraCatalogDataSource.ambientBowlAudio
        val current = _playbackState.value
        if (current.activeMantraId == mantra.id && current.activeTrackId == asset.id) {
            if (current.isLoading) return
            if (current.isPlaying) {
                pausePrimary()
            } else {
                resumeOrReplayPrimary(mantra, asset)
            }
            return
        }
        startNewPrimaryTrack(
            mantraId = mantra.id,
            title = mantra.titleRu,
            subtitle = asset.performerOrAuthor,
            asset = asset,
        )
    }

    fun playOrToggleAsset(
        asset: MantraAudioAsset,
        mantraId: String? = null,
        subtitle: String = asset.performerOrAuthor,
    ) {
        val current = _playbackState.value
        if (current.activeTrackId == asset.id && current.activeMantraId == mantraId) {
            if (current.isLoading) return
            if (current.isPlaying) {
                pausePrimary()
            } else {
                resumeOrReplayPrimary(null, asset)
            }
            return
        }
        startNewPrimaryTrack(
            mantraId = mantraId,
            title = asset.titleRu,
            subtitle = subtitle,
            asset = asset,
        )
    }

    private fun startNewPrimaryTrack(
        mantraId: String?,
        title: String,
        subtitle: String,
        asset: MantraAudioAsset,
    ) {
        primaryLoadJob?.cancel()
        releasePrimaryPlayer()
        currentPrimaryAsset = asset

        _playbackState.update {
            it.copy(
                activeTrackId = asset.id,
                activeMantraId = mantraId,
                activeTitle = title,
                activeSubtitle = subtitle,
                isLoading = true,
                isPlaying = false,
                currentPositionMs = 0L,
                durationMs = asset.durationSecondsEstimate * 1000L,
                errorMessage = null,
            )
        }

        primaryLoadJob = scope.launch {
            requestAudioFocus()
            prepareAndStartPrimaryAsset(asset)
        }
    }

    private fun prepareAndStartPrimaryAsset(asset: MantraAudioAsset) {
        try {
            val state = _playbackState.value
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build(),
                )
            }

            if (asset.rawResId != null) {
                val afd: AssetFileDescriptor = context.resources.openRawResourceFd(asset.rawResId)
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            } else {
                // If local file exists, use it; otherwise fallback to bundled raw bowl
                val cachedFile = File(audioCacheDir, "${asset.id}.${asset.fileExtension}")
                if (cachedFile.exists() && cachedFile.length() > 0L) {
                    mp.setDataSource(cachedFile.absolutePath)
                } else {
                    val afd = context.resources.openRawResourceFd(R.raw.ambient_tibetan_bowl)
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
            }

            mp.isLooping = state.isLooping
            mp.setVolume(state.volume, state.volume)
            mp.prepare()
            applySpeedSafely(mp, state.playbackSpeed)

            mp.setOnCompletionListener { player ->
                if (!player.isLooping) {
                    _playbackState.update {
                        it.copy(
                            isPlaying = false,
                            currentPositionMs = it.durationMs,
                        )
                    }
                    stopProgressTickerIfIdle()
                    syncForegroundServiceState()
                }
            }

            mp.setOnErrorListener { _, what, extra ->
                Log.w(TAG, "MediaPlayer error what=$what extra=$extra")
                _playbackState.update {
                    it.copy(
                        isLoading = false,
                        isPlaying = false,
                        errorMessage = "Аудио переведено в режим тишины ($what).",
                    )
                }
                syncForegroundServiceState()
                true
            }

            mp.start()
            primaryPlayer = mp

            val realDuration = runCatching { mp.duration.toLong() }.getOrDefault(0L)
                .takeIf { it > 0L } ?: (asset.durationSecondsEstimate * 1000L)

            _playbackState.update {
                it.copy(
                    isLoading = false,
                    isPlaying = true,
                    currentPositionMs = 0L,
                    durationMs = realDuration,
                    errorMessage = null,
                )
            }
            startProgressTicker()
            syncForegroundServiceState()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start primary audio asset", e)
            releasePrimaryPlayer()
            _playbackState.update {
                it.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorMessage = "Не удалось запустить аудио: ${e.localizedMessage ?: "ошибка"}.",
                )
            }
        }
    }

    private fun resumeOrReplayPrimary(mantra: MantraDetail?, asset: MantraAudioAsset) {
        val player = primaryPlayer
        if (player != null) {
            try {
                requestAudioFocus()
                if (player.currentPosition >= (player.duration - 150).coerceAtLeast(0)) {
                    player.seekTo(0)
                }
                player.start()
                _playbackState.update { it.copy(isPlaying = true, errorMessage = null) }
                startProgressTicker()
                syncForegroundServiceState()
                return
            } catch (_: Exception) {
                releasePrimaryPlayer()
            }
        }
        startNewPrimaryTrack(
            mantraId = mantra?.id ?: _playbackState.value.activeMantraId,
            title = mantra?.titleRu ?: asset.titleRu,
            subtitle = asset.performerOrAuthor,
            asset = asset,
        )
    }

    fun pausePrimary() {
        runCatching {
            if (primaryPlayer?.isPlaying == true) {
                primaryPlayer?.pause()
            }
        }
        _playbackState.update { it.copy(isPlaying = false) }
        stopProgressTickerIfIdle()
        syncForegroundServiceState()
    }

    fun togglePlayPauseActive() {
        val state = _playbackState.value
        val asset = currentPrimaryAsset ?: return
        if (state.isPlaying) {
            pausePrimary()
        } else {
            resumeOrReplayPrimary(null, asset)
        }
    }

    fun toggleLooping() {
        val nextLoop = !_playbackState.value.isLooping
        runCatching { primaryPlayer?.isLooping = nextLoop }
        _playbackState.update { it.copy(isLooping = nextLoop) }
    }

    fun setLooping(enabled: Boolean) {
        runCatching { primaryPlayer?.isLooping = enabled }
        _playbackState.update { it.copy(isLooping = enabled) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 1.75f)
        primaryPlayer?.let { applySpeedSafely(it, clamped) }
        _playbackState.update { it.copy(playbackSpeed = clamped) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        runCatching { primaryPlayer?.setVolume(clamped, clamped) }
        runCatching {
            val ambientVol = (clamped * 0.45f).coerceIn(0f, 1f)
            ambientPlayer?.setVolume(ambientVol, ambientVol)
        }
        _playbackState.update { it.copy(volume = clamped) }
    }

    fun seekTo(positionMs: Long) {
        val player = primaryPlayer ?: return
        val maxDur = _playbackState.value.durationMs.coerceAtLeast(0L)
        val clamped = positionMs.coerceIn(0L, maxDur)
        runCatching { player.seekTo(clamped.toInt()) }
        _playbackState.update { it.copy(currentPositionMs = clamped) }
    }

    // === Ambient Background Soundscape ===

    fun toggleAmbientBowl(ambientAsset: MantraAudioAsset = MantraCatalogDataSource.ambientBowlAudio) {
        if (_playbackState.value.ambientBowlEnabled || _playbackState.value.ambientBowlPlaying) {
            stopAmbientBowl()
            return
        }
        startAmbientBowl(ambientAsset)
    }

    fun startAmbientBowl(ambientAsset: MantraAudioAsset = MantraCatalogDataSource.ambientBowlAudio) {
        ambientLoadJob?.cancel()
        releaseAmbientPlayer()
        currentAmbientAsset = ambientAsset

        _playbackState.update {
            it.copy(
                ambientBowlEnabled = true,
                ambientBowlLoading = true,
                ambientBowlPlaying = false,
                errorMessage = null,
            )
        }

        ambientLoadJob = scope.launch {
            try {
                requestAudioFocus()
                val ambientVol = (_playbackState.value.volume * 0.5f).coerceIn(0.1f, 1f)
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build(),
                    )
                }

                if (ambientAsset.rawResId != null) {
                    val afd = context.resources.openRawResourceFd(ambientAsset.rawResId)
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                } else {
                    val afd = context.resources.openRawResourceFd(R.raw.ambient_tibetan_bowl)
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }

                mp.isLooping = true
                mp.setVolume(ambientVol, ambientVol)
                mp.prepare()
                mp.start()
                ambientPlayer = mp

                _playbackState.update {
                    it.copy(
                        ambientBowlEnabled = true,
                        ambientBowlLoading = false,
                        ambientBowlPlaying = true,
                    )
                }
                syncForegroundServiceState()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start ambient bowl", e)
                releaseAmbientPlayer()
                _playbackState.update {
                    it.copy(
                        ambientBowlEnabled = false,
                        ambientBowlLoading = false,
                        ambientBowlPlaying = false,
                    )
                }
            }
        }
    }

    fun stopAmbientBowl() {
        ambientLoadJob?.cancel()
        releaseAmbientPlayer()
        _playbackState.update {
            it.copy(
                ambientBowlEnabled = false,
                ambientBowlLoading = false,
                ambientBowlPlaying = false,
            )
        }
        syncForegroundServiceState()
    }

    // === Synchronized Meditation Session Control ===

    /**
     * Starts or synchronizes audio playback for a meditation session.
     * Starts the selected mantra or soundscape in looping mode.
     */
    fun startMeditationSession(
        mantra: MantraDetail? = null,
        soundscape: MantraAudioAsset? = MantraCatalogDataSource.ambientBowlAudio,
        isLooping: Boolean = true,
    ) {
        setLooping(isLooping)
        if (mantra != null) {
            playOrToggleMantra(mantra)
            if (soundscape != null && soundscape.id != mantra.audioAsset?.id) {
                startAmbientBowl(soundscape)
            }
        } else if (soundscape != null) {
            startAmbientBowl(soundscape)
        }
    }

    fun pauseMeditationSession() {
        pausePrimary()
        runCatching {
            if (ambientPlayer?.isPlaying == true) {
                ambientPlayer?.pause()
            }
        }
        _playbackState.update { it.copy(ambientBowlPlaying = false) }
    }

    fun resumeMeditationSession() {
        requestAudioFocus()
        val asset = currentPrimaryAsset
        if (asset != null) {
            resumeOrReplayPrimary(null, asset)
        }
        if (_playbackState.value.ambientBowlEnabled && ambientPlayer != null) {
            runCatching {
                ambientPlayer?.start()
                _playbackState.update { it.copy(ambientBowlPlaying = true) }
            }
        } else if (_playbackState.value.ambientBowlEnabled && currentAmbientAsset != null) {
            startAmbientBowl(currentAmbientAsset ?: MantraCatalogDataSource.ambientBowlAudio)
        }
    }

    fun stopMeditationSession(playEndingBell: Boolean = true) {
        stopAll()
        if (playEndingBell) {
            playGradualEndingBell()
        }
    }

    // === Ending Chime / Bell ===

    fun playGradualEndingBell(bellAsset: MantraAudioAsset = MantraCatalogDataSource.meditationBellAudio) {
        endingChimeJob?.cancel()
        releaseEndingChimePlayer()
        endingChimeJob = scope.launch {
            try {
                val targetVol = (_playbackState.value.volume * 0.75f).coerceIn(0.25f, 0.85f)
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build(),
                    )
                }

                val afd = context.resources.openRawResourceFd(bellAsset.rawResId ?: R.raw.meditation_bell)
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()

                mp.isLooping = false
                mp.setVolume(targetVol, targetVol)
                mp.prepare()
                mp.start()
                endingChimePlayer = mp

                delay(4_000L)
                releaseEndingChimePlayer()
            } catch (e: Exception) {
                Log.w(TAG, "Error playing ending bell", e)
                releaseEndingChimePlayer()
            }
        }
    }

    fun stopAll() {
        primaryLoadJob?.cancel()
        ambientLoadJob?.cancel()
        endingChimeJob?.cancel()
        releasePrimaryPlayer()
        releaseAmbientPlayer()
        releaseEndingChimePlayer()
        currentPrimaryAsset = null
        progressTickerJob?.cancel()
        abandonAudioFocus()

        _playbackState.update {
            it.copy(
                activeTrackId = null,
                activeMantraId = null,
                activeTitle = "",
                activeSubtitle = "",
                isLoading = false,
                isPlaying = false,
                currentPositionMs = 0L,
                durationMs = 0L,
                ambientBowlEnabled = false,
                ambientBowlLoading = false,
                ambientBowlPlaying = false,
            )
        }
        stopForegroundService()
    }

    fun clearError() {
        _playbackState.update { it.copy(errorMessage = null) }
    }

    private fun applySpeedSafely(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = player.playbackParams
                params.speed = speed
                player.playbackParams = params
            }
        }
    }

    private fun startProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = scope.launch {
            while (isActive) {
                val player = primaryPlayer
                if (player != null && _playbackState.value.isPlaying) {
                    val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
                    val dur = runCatching { player.duration.toLong() }.getOrDefault(_playbackState.value.durationMs)
                    _playbackState.update {
                        it.copy(
                            currentPositionMs = pos.coerceAtLeast(0L),
                            durationMs = dur.coerceAtLeast(it.durationMs),
                        )
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressTickerIfIdle() {
        if (!_playbackState.value.isPlaying) {
            progressTickerJob?.cancel()
        }
    }

    private fun releasePrimaryPlayer() {
        runCatching { primaryPlayer?.stop() }
        runCatching { primaryPlayer?.release() }
        primaryPlayer = null
    }

    private fun releaseAmbientPlayer() {
        runCatching { ambientPlayer?.stop() }
        runCatching { ambientPlayer?.release() }
        ambientPlayer = null
    }

    private fun releaseEndingChimePlayer() {
        runCatching { endingChimePlayer?.stop() }
        runCatching { endingChimePlayer?.release() }
        endingChimePlayer = null
    }

    private fun syncForegroundServiceState() {
        val state = _playbackState.value
        val anyPlaying = state.isPlaying || state.ambientBowlPlaying
        if (anyPlaying) {
            val title = state.activeTitle.ifBlank { "Медитативная практика" }
            val intent = Intent(context, MantraPlaybackService::class.java).apply {
                action = MantraPlaybackService.ACTION_START_OR_UPDATE
                putExtra(MantraPlaybackService.EXTRA_TITLE, title)
                putExtra(MantraPlaybackService.EXTRA_IS_PLAYING, true)
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        } else {
            stopForegroundService()
        }
    }

    private fun stopForegroundService() {
        runCatching {
            val intent = Intent(context, MantraPlaybackService::class.java).apply {
                action = MantraPlaybackService.ACTION_STOP
            }
            context.startService(intent)
        }
    }

    companion object {
        private const val TAG = "MantraAudioManager"

        @Volatile
        private var INSTANCE: MantraAudioManager? = null

        fun getInstance(context: Context): MantraAudioManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: MantraAudioManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}

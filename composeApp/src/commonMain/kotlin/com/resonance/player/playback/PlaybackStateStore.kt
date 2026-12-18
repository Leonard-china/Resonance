package com.resonance.player.playback

import androidx.compose.runtime.mutableStateOf
import com.resonance.player.model.PlayerState
import com.resonance.player.model.Track
import com.resonance.player.platform.PlatformServices
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

/** Owns track audio work independently of composition. All calls run on the UI dispatcher. */
class PlaybackStateStore(
    private val services: PlatformServices,
    private val scope: CoroutineScope,
    private val onError: (Throwable) -> Unit = {},
) {
    val state = mutableStateOf(PlayerState())
    val currentGeneration: Long get() = generation
    private var generation = 0L
    private var userPlayIntent = true
    private var volumeRevision = 0L
    private var gainRevision = 0L
    private var audioJob: Job? = null
    private data class StartAction(
        val prepare: suspend () -> Unit,
        val ready: () -> Unit,
        val startsNativePlayback: Boolean,
    )
    private var pendingStart: StartAction? = null
    private var closed = false
    private var expectedNativeTrack: String? = null

    fun activate(
        track: Track,
        playlistId: String?,
        resetGain: Boolean = true,
        expectNativeTrack: Boolean = false,
        autoPlay: Boolean = true,
        prepare: suspend () -> Unit = {},
        analyzeLoudness: Boolean = true,
        onReady: () -> Unit = {},
    ) {
        if (closed) return
        userPlayIntent = autoPlay
        if (expectNativeTrack) expectedNativeTrack = track.id
        else if (expectedNativeTrack != track.id) expectedNativeTrack = null
        services.cancelVolumeCalibration()
        val request = ++generation
        val volumeVersion = volumeRevision
        val gainVersion = gainRevision
        audioJob?.cancel()
        val start = StartAction(prepare, onReady, startsNativePlayback = expectNativeTrack)
        pendingStart = start
        state.value = state.value.copy(
            currentTrack = track,
            isPreparing = true,
            isBuffering = false,
            isPlaying = false,
            progress = 0f,
            positionMs = null,
            trackGainDb = 0f,
            isCurrentTrackCalibrated = false,
        )
        if (resetGain) services.setTrackGain(0f)
        audioJob = scope.launch {
            var started = false
            try {
                val volume = services.loadGlobalVolume()
                val calibrated: Float? = null
                val automatic = services.isAutoLoudnessEnabled()
                val cached = if (automatic) services.loadAutoLoudnessGain(track) else null
                val initialGain = if (automatic) cached ?: 0f else 0f
                coroutineContext.ensureActive()
                if (request != generation) return@launch
                if (volumeVersion == volumeRevision) {
                    services.setVolume(volume)
                    state.value = state.value.copy(volume = volume)
                }
                if (gainVersion == gainRevision) applyGain(initialGain, calibrated != null)
                state.value = state.value.copy(autoLoudnessEnabled = automatic)
                start.prepare()
                coroutineContext.ensureActive()
                if (request != generation) return@launch
                state.value = state.value.copy(isPreparing = false)
                started = true
                pendingStart = null
                if (userPlayIntent) {
                    onReady()
                } else {
                    // User requested pause or lost focus while preparing; do not resume playback on ready.
                    services.setPlaying(false)
                }
                if (analyzeLoudness && !track.id.startsWith("together:") && calibrated == null && automatic && cached == null) {
                    val analyzed = services.analyzeAndCacheLoudnessGain(track)
                    coroutineContext.ensureActive()
                    if (request == generation && gainVersion == gainRevision) applyGain(analyzed, false)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (request == generation) {
                    state.value = state.value.copy(isPreparing = false, isBuffering = false, isPlaying = false)
                    if (!started) {
                        // Persistence/preparation failures must not start an obsolete queue.
                        pendingStart = null
                        expectedNativeTrack = null
                    }
                    onError(error)
                }
            }
        }
    }

    /**
     * Synchronizes UI track & loudness state after the native player (e.g. Bluetooth/wired headset,
     * notification, or auto-advance) has already transitioned to [track].
     * Never calls services.setPlaying(false): transient buffering during a native track switch must
     * never pause ExoPlayer.
     */
    fun followNativeTrack(
        track: Track,
        playlistId: String?,
        currentlyPlaying: Boolean,
        analyzeLoudness: Boolean = true,
    ) {
        if (closed) return
        userPlayIntent = currentlyPlaying
        if (expectedNativeTrack == track.id) expectedNativeTrack = null
        else if (expectedNativeTrack != null) expectedNativeTrack = null
        services.cancelVolumeCalibration()
        val request = ++generation
        val volumeVersion = volumeRevision
        val gainVersion = gainRevision
        audioJob?.cancel()
        pendingStart = null
        state.value = state.value.copy(
            currentTrack = track,
            isPreparing = false,
            isBuffering = false,
            isPlaying = currentlyPlaying,
            progress = 0f,
            positionMs = 0L,
            isCurrentTrackCalibrated = false,
        )
        audioJob = scope.launch {
            try {
                val volume = services.loadGlobalVolume()
                val automatic = services.isAutoLoudnessEnabled()
                val cached = if (automatic) services.loadAutoLoudnessGain(track) else null
                val initialGain = if (automatic) cached ?: 0f else 0f
                coroutineContext.ensureActive()
                if (request != generation) return@launch
                if (volumeVersion == volumeRevision) {
                    services.setVolume(volume)
                    state.value = state.value.copy(volume = volume)
                }
                if (gainVersion == gainRevision) applyGain(initialGain, false)
                state.value = state.value.copy(autoLoudnessEnabled = automatic)
                if (analyzeLoudness && !track.id.startsWith("together:") && automatic && cached == null) {
                    val analyzed = services.analyzeAndCacheLoudnessGain(track)
                    coroutineContext.ensureActive()
                    if (request == generation && gainVersion == gainRevision) applyGain(analyzed, false)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (request == generation) onError(error)
            }
        }
    }

    fun setUserPlayIntent(playing: Boolean) {
        if (closed) return
        userPlayIntent = playing
        if (!playing) {
            state.value = state.value.copy(isPlaying = false)
        }
    }

    fun setPlaying(playing: Boolean) {
        if (closed) return
        // Until onReady submits the new track, native status still belongs to the previous media.
        // Explicit user actions go through setUserPlayIntent and must remain authoritative.
        if (pendingStart?.startsNativePlayback == true) return
        userPlayIntent = playing
        state.value = state.value.copy(
            isPlaying = playing,
            isBuffering = if (playing) false else state.value.isBuffering,
        )
    }

    fun setBuffering(buffering: Boolean) {
        if (closed) return
        state.value = state.value.copy(isBuffering = buffering)
    }

    /** Cancels pending starts before releasing a temporary peer-owned playback item. */
    fun clearCurrentTrack() {
        ++generation
        userPlayIntent = false
        audioJob?.cancel()
        audioJob = null
        pendingStart = null
        expectedNativeTrack = null
        services.setPlaying(false)
        state.value = state.value.copy(
            currentTrack = null,
            progress = 0f,
            positionMs = null,
            isPlaying = false,
            isBuffering = false,
            isPreparing = false,
        )
    }

    private fun applyGain(gain: Float, calibrated: Boolean) {
        services.setTrackGain(gain)
        state.value = state.value.copy(trackGainDb = gain, isCurrentTrackCalibrated = calibrated)
    }

    fun setVolume(volume: Float) {
        ++volumeRevision
        services.setVolume(volume)
        state.value = state.value.copy(volume = volume)
    }

    fun setGain(gain: Float, calibrated: Boolean = false) {
        ++gainRevision
        services.setTrackGain(gain, userInitiated = true)
        state.value = state.value.copy(trackGainDb = gain, isCurrentTrackCalibrated = calibrated)
    }

    fun setAudioEffectPreset(preset: com.resonance.player.model.AudioEffectPreset) {
        services.setAudioEffectPreset(preset)
        state.value = state.value.copy(audioEffectPreset = preset)
    }

    fun refreshAudio(playlistId: String?) {
        val current = state.value
        current.currentTrack?.let {
            val pending = pendingStart
            activate(
                it,
                playlistId,
                resetGain = false,
                expectNativeTrack = pending?.startsNativePlayback == true,
                autoPlay = userPlayIntent,
                prepare = pending?.prepare ?: {},
                onReady = pending?.ready ?: {},
            )
            state.value = state.value.copy(progress = current.progress, positionMs = current.positionMs, isPlaying = current.isPlaying)
        }
    }

    /** Ignore old controller events until the latest user-requested track is acknowledged. */
    fun acceptNativeTrack(trackId: String): Boolean {
        if (closed) return false
        expectedNativeTrack?.let { expected ->
            if (trackId != expected) return false
            expectedNativeTrack = null
        }
        return pendingStart == null && trackId != state.value.currentTrack?.id
    }

    fun playbackFailed() {
        expectedNativeTrack = null
        userPlayIntent = false
        state.value = state.value.copy(isPlaying = false, isBuffering = false, isPreparing = false)
    }

    fun close() {
        closed = true
        ++generation
        userPlayIntent = false
        pendingStart = null
        expectedNativeTrack = null
        audioJob?.cancel()
        state.value = state.value.copy(isPreparing = false, isBuffering = false, isPlaying = false)
    }
}

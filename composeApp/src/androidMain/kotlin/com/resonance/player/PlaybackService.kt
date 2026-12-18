package com.resonance.player

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import com.resonance.player.audio.AndroidLoudnessAnalyzer
import com.resonance.player.model.durationTextToSeconds
import com.resonance.player.model.resolveSkipTrackIndex
import com.resonance.player.playback.PlaybackSnapshot
import com.resonance.player.playback.PlaybackSnapshotCodec
import kotlinx.coroutines.*

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class PlaybackService : MediaSessionService() {
    private var overlay: com.resonance.player.features.AndroidLyricsOverlay? = null
    private var exoPlayer: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private val preamp = com.resonance.player.audio.PreampAudioProcessor()
    private var baseMasterVolume = 1f
    private var appliedGainDb = 0f
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sleep = com.resonance.player.playback.PlaybackSleepTimer(audioScope,
        onExpire = { exoPlayer?.let { player -> player.pause(); player.pauseAtEndOfMediaItems = false } }, nowMs = android.os.SystemClock::elapsedRealtime,
        mutableState = sleepTimerState)
    private var trackAudioJob: Job? = null
    private val handler = Handler(Looper.getMainLooper())
    private val stats by lazy {
        com.resonance.player.playback.ListeningStatsRepository.get(filesDir.toPath()).recorder(android.os.SystemClock::elapsedRealtime)
    }
    private var listeningTrackId: String? = null
    private fun sampleListening(player: Player, discontinuity: Boolean = false) {
        stats.sample(player.currentMediaItem?.mediaId, player.currentPosition.coerceAtLeast(0),
            player.duration.coerceAtLeast(0), player.isPlaying, player.playbackParameters.speed, discontinuity)
    }
    private val listeningTick = object : Runnable {
        override fun run() {
            exoPlayer?.let { sampleListening(it) }
            handler.postDelayed(this, 1_000)
        }
    }
    private val snapshotTick = object : Runnable {
        override fun run() { persistPlayback(); handler.postDelayed(this, 5_000) }
    }

    /**
     * Wraps ExoPlayer for MediaSession so Bluetooth/wired headsets, notifications and lockscreen
     * controls follow the exact same rules as the app UI:
     * - In shuffle mode, BOTH next and previous pick a random different track.
     * - Skipping via headset never gets stuck rewinding to 0:00 or pausing playback.
     * - Together guests forward headset skip actions to the shared room.
     */
    private inner class ResonanceSessionPlayer(private val delegate: ExoPlayer) : ForwardingPlayer(delegate) {
        private fun isTogetherGuest(): Boolean =
            com.resonance.player.together.AndroidTogetherRuntime.get(this@PlaybackService).service.state.value.isGuest

        private fun canSkipTracks(): Boolean = delegate.mediaItemCount > 1 || isTogetherGuest()

        override fun getAvailableCommands(): Player.Commands {
            val base = super.getAvailableCommands()
            if (!canSkipTracks()) return base
            return base.buildUpon()
                .add(Player.COMMAND_SEEK_TO_NEXT)
                .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                .add(Player.COMMAND_SEEK_TO_PREVIOUS)
                .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                .build()
        }

        override fun isCommandAvailable(command: Int): Boolean {
            if (command == Player.COMMAND_SEEK_TO_NEXT ||
                command == Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM ||
                command == Player.COMMAND_SEEK_TO_PREVIOUS ||
                command == Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM
            ) {
                if (canSkipTracks()) return true
            }
            return super.isCommandAvailable(command)
        }

        override fun hasNextMediaItem(): Boolean = canSkipTracks() || super.hasNextMediaItem()
        override fun hasPreviousMediaItem(): Boolean = canSkipTracks() || super.hasPreviousMediaItem()

        override fun seekToNext() = skipBy(1)
        override fun seekToNextMediaItem() = skipBy(1)
        override fun seekToPrevious() = skipBy(-1)
        override fun seekToPreviousMediaItem() = skipBy(-1)

        private fun skipBy(direction: Int) {
            val togetherService = com.resonance.player.together.AndroidTogetherRuntime.get(this@PlaybackService).service
            val room = togetherService.state.value
            if (room.isGuest) {
                if (direction > 0) togetherService.requestControl(com.resonance.player.platform.TogetherControl.Next)
                else if (room.equalControls) togetherService.requestControl(com.resonance.player.platform.TogetherControl.Previous)
                return
            }
            val count = delegate.mediaItemCount
            if (count <= 0) return
            sleepTimerStoppedAtEnd = false
            if (count == 1) {
                delegate.seekTo(0, 0L)
                if (delegate.playbackState == Player.STATE_IDLE || delegate.playbackState == Player.STATE_ENDED) delegate.prepare()
                delegate.playWhenReady = true
                return
            }
            val target = resolveSkipTrackIndex(
                size = count,
                currentIndex = delegate.currentMediaItemIndex,
                direction = direction,
                shuffleEnabled = delegate.shuffleModeEnabled,
            )
            if (target !in 0 until count) return
            delegate.seekTo(target, 0L)
            if (delegate.playbackState == Player.STATE_IDLE || delegate.playbackState == Player.STATE_ENDED) delegate.prepare()
            delegate.playWhenReady = true
        }
    }

    override fun onCreate() {
        super.onCreate()
        activeService = this
        val renderers = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(context: android.content.Context, enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean): AudioSink = DefaultAudioSink.Builder(context)
                .setEnableFloatOutput(false).setAudioProcessors(arrayOf(preamp)).build()
        }
        val player = ExoPlayer.Builder(this, renderers).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
            setHandleAudioBecomingNoisy(true)
            val prefs = getSharedPreferences("resonance_ui_state", MODE_PRIVATE)
            shuffleModeEnabled = prefs.getBoolean("playback.shuffleEnabled", false)
            repeatMode = when (prefs.getString("playback.repeatMode", null)) {
                "All" -> Player.REPEAT_MODE_ALL
                "One" -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
            addListener(object : Player.Listener {
                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    if (playWhenReady) {
                        val together = com.resonance.player.together.AndroidTogetherRuntime.get(this@PlaybackService).service
                        if (together.state.value.isGuest && together.state.value.localAudioPaused) {
                            if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) together.resumeGuestAudio()
                            else { pause(); return }
                        }
                    }
                    if (!playWhenReady && reason == Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM && sleep.trackEnded()) sleepTimerStoppedAtEnd = true
                    if (!playWhenReady && reason in setOf(Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS,
                            Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY)) {
                        val together = com.resonance.player.together.AndroidTogetherRuntime.get(this@PlaybackService).service
                        if (together.state.value.isGuest) together.pauseGuestAudio(
                            if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY) "音频输出已改变，本机声音已暂停" else "其它应用正在使用声音，本机跟听已暂停")
                    }
                }
                override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
                    if (playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS) {
                        val together = com.resonance.player.together.AndroidTogetherRuntime.get(this@PlaybackService).service
                        if (together.state.value.isGuest) together.pauseGuestAudio("其它应用正在使用声音，本机跟听已暂停")
                    }
                }
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || reason == Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) stats.finish()
                    if (mediaItem?.mediaId != listeningTrackId || currentPosition == 0L ||
                        reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || reason == Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) {
                        stats.start(mediaItem?.mediaId, currentPosition.coerceAtLeast(0))
                    } else sampleListening(this@apply, discontinuity = true)
                    listeningTrackId = mediaItem?.mediaId
                    if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || reason == Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) {
                        if (sleep.trackEnded()) sleepTimerStoppedAtEnd = true
                    }
                    activeMusicId = mediaItem?.mediaId
                    mediaItem?.let(::updateTrackAudio)
                    persistPlayback()
                }
                override fun onIsPlayingChanged(isPlaying: Boolean) { persistPlayback() }
                override fun onEvents(player: Player, events: Player.Events) { sampleListening(player) }
                override fun onPositionDiscontinuity(oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int) {
                    if (reason == Player.DISCONTINUITY_REASON_SEEK || reason == Player.DISCONTINUITY_REASON_SEEK_ADJUSTMENT) {
                        // Settle only the old real position; the seek jump itself contributes nothing.
                        stats.sample(oldPosition.mediaItem?.mediaId, oldPosition.positionMs, duration.coerceAtLeast(0),
                            false, playbackParameters.speed)
                        sampleListening(this@apply, discontinuity = true)
                    }
                }
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) { sampleListening(this@apply); stats.finish() }
                    if (playbackState == Player.STATE_ENDED && sleep.trackEnded()) sleepTimerStoppedAtEnd = true
                    if (playbackState == Player.STATE_ENDED || playbackState == Player.STATE_IDLE) activeMusicId = null
                    else activeMusicId = currentMediaItem?.mediaId
                }
            })
        }
        exoPlayer = player
        val sessionPlayer = ResonanceSessionPlayer(player)
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        mediaSession = MediaSession.Builder(this, sessionPlayer).setSessionActivity(pendingIntent)
            .setCallback(object : MediaSession.Callback {
                override fun onConnect(session: MediaSession, controller: MediaSession.ControllerInfo): MediaSession.ConnectionResult =
                    MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                        .setAvailableSessionCommands(AudioSessionCommands.available()).build()

                override fun onPlaybackResumption(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    isForPlayback: Boolean,
                ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
                    val future = SettableFuture.create<MediaSession.MediaItemsWithStartPosition>()
                    audioScope.launch(Dispatchers.IO) {
                        try {
                            val prefs = getSharedPreferences("resonance_ui_state", MODE_PRIVATE)
                            val snapshot = PlaybackSnapshotCodec.decode(prefs.getString("playback.snapshot", null))
                            if (snapshot == null) {
                                future.setException(UnsupportedOperationException("No saved playback snapshot"))
                                return@launch
                            }
                            val access = com.resonance.player.features.AndroidMusicAccess(this@PlaybackService)
                            val byId = access.tracks().associateBy { it.id }
                            val candidates = snapshot.queueIds.mapNotNull { id -> byId[id] }
                                .ifEmpty { listOfNotNull(byId[snapshot.trackId]) }
                            val queue = mutableListOf<com.resonance.player.model.Track>()
                            for (candidate in candidates) {
                                if (!candidate.sourceUri.isNullOrBlank() && access.audioAvailable(candidate)) {
                                    queue += candidate
                                }
                            }
                            if (queue.isEmpty()) {
                                future.setException(UnsupportedOperationException("No available tracks to resume"))
                                return@launch
                            }
                            val startIndex = queue.indexOfFirst { it.id == snapshot.trackId }.coerceAtLeast(0)
                            val startTrack = queue[startIndex]
                            val durationSec = durationTextToSeconds(startTrack.durationText)
                            val startPositionMs = if (durationSec > 0 && snapshot.progress > 0f) {
                                (durationSec * 1000L * snapshot.progress.coerceIn(0f, 0.99f)).toLong()
                            } else 0L
                            val items = queue.map { track ->
                                val metadata = MediaMetadata.Builder()
                                    .setTitle(track.title)
                                    .setArtist(track.artist)
                                    .setAlbumTitle(track.album)
                                    .apply { track.artworkPath?.let { setArtworkUri(Uri.parse(it)) } }
                                    .build()
                                MediaItem.Builder()
                                    .setMediaId(track.id)
                                    .setUri(requireNotNull(track.sourceUri))
                                    .setMediaMetadata(metadata)
                                    .build()
                            }
                            future.set(MediaSession.MediaItemsWithStartPosition(items, startIndex, startPositionMs))
                        } catch (error: Exception) {
                            future.setException(error)
                        }
                    }
                    return future
                }

                override fun onCustomCommand(session: MediaSession, controller: MediaSession.ControllerInfo,
                    customCommand: SessionCommand, args: Bundle): ListenableFuture<SessionResult> {
                    when (customCommand.customAction) {
                        AudioSessionCommands.SLEEP_TIMER -> {
                            val option = com.resonance.player.model.SleepTimerOption.entries.firstOrNull { it.name == args.getString("option") }
                                ?: return Futures.immediateFuture(SessionResult(androidx.media3.session.SessionError.ERROR_BAD_VALUE))
                            sleepTimerStoppedAtEnd = false
                            player.pauseAtEndOfMediaItems = option == com.resonance.player.model.SleepTimerOption.EndOfTrack
                            sleep.set(option)
                        }
                        AudioSessionCommands.GAIN -> {
                            if (args.getBoolean("userInitiated", false)) trackAudioJob?.cancel()
                            val gain = args.getFloat("gainDb", 0f)
                            if (!gain.isFinite()) return Futures.immediateFuture(SessionResult(androidx.media3.session.SessionError.ERROR_BAD_VALUE))
                            rampAudioGain(player, gain.coerceIn(-60f, 18f))
                        }
                        AudioSessionCommands.VOLUME -> {
                            val volume = args.getFloat("volume", 1f)
                            if (!volume.isFinite()) return Futures.immediateFuture(SessionResult(androidx.media3.session.SessionError.ERROR_BAD_VALUE))
                            baseMasterVolume = volume.coerceIn(0f, 1f)
                            applyAudioGain(player, appliedGainDb)
                        }
                        else -> return super.onCustomCommand(session, controller, customCommand, args)
                    }
                    return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                }
            }).build()
        overlay = com.resonance.player.features.AndroidLyricsOverlay(this, player, audioScope)
        com.resonance.player.together.AndroidTogetherRuntime.get(this).bind(player)
        handler.post(snapshotTick)
        handler.post(listeningTick)
    }

    /** Also follows track changes when no Activity/controller is connected. */
    private fun updateTrackAudio(item: MediaItem) {
        trackAudioJob?.cancel()
        val player = exoPlayer ?: return
        val prefs = getSharedPreferences("resonance_ui_state", MODE_PRIVATE)
        val id = item.mediaId
        baseMasterVolume = prefs.getFloat("vol.global", 1f)
        if (id.startsWith("together:")) { appliedGainDb = 0f; applyAudioGain(player, 0f); return }
        val analyzer = AndroidLoudnessAnalyzer(this)
        val calibrated = false
        val automatic = prefs.getBoolean("gain.auto_enabled", true)
        val cached = if (automatic) analyzer.cached(id) else null
        val gain = if (automatic) cached ?: 0f else 0f
        appliedGainDb = gain
        applyAudioGain(player, gain)
        if (!calibrated && automatic && cached == null) {
            val source = item.localConfiguration?.uri?.toString() ?: return
            trackAudioJob = audioScope.launch {
                try {
                    val measured = analyzer.analyze(id, source)
                    if (player.currentMediaItem?.mediaId == id && prefs.getBoolean("gain.auto_enabled", true)
                       ) rampAudioGain(player, measured)
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (error: Exception) { Log.w("ResonanceAudio", "Loudness analysis failed", error) }
            }
        }
    }

    private fun persistPlayback() {
        val player = exoPlayer ?: return
        val id = player.currentMediaItem?.mediaId ?: return
        if (id.startsWith("together:")) return
        val prefs = getSharedPreferences("resonance_ui_state", MODE_PRIVATE)
        val previous = PlaybackSnapshotCodec.decode(prefs.getString("playback.snapshot", null))
        val progress = if (player.duration > 0) (player.currentPosition.toFloat() / player.duration).coerceIn(0f, 1f) else 0f
        val snapshot = PlaybackSnapshot(id, (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId },
            progress, previous?.playlistId)
        prefs.edit().putString("playback.snapshot", PlaybackSnapshotCodec.encode(snapshot)).apply()
    }

    private fun rampAudioGain(player: ExoPlayer, target: Float) {
        appliedGainDb = target
        applyAudioGain(player, target)
    }

    private fun applyAudioGain(player: ExoPlayer, gainDb: Float) {
        preamp.setGainDb(gainDb)
        player.volume = baseMasterVolume
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession
    override fun onDestroy() {
        com.resonance.player.together.AndroidTogetherRuntime.get(this).unbind(exoPlayer)
        sleep.close()
        persistPlayback()
        handler.removeCallbacks(snapshotTick)
        handler.removeCallbacks(listeningTick)
        exoPlayer?.let { sampleListening(it) }
        stats.flushSoon()
        overlay?.close()
        activeService = null
        activeMusicId = null
        audioScope.cancel()
        mediaSession?.release()
        mediaSession = null
        exoPlayer?.release()
        exoPlayer = null
        super.onDestroy()
    }
    companion object {
        val sleepTimerState = kotlinx.coroutines.flow.MutableStateFlow(com.resonance.player.model.SleepTimerState())
        val vocalSuppressionState = kotlinx.coroutines.flow.MutableStateFlow(false)
        val audioEffectPresetState = kotlinx.coroutines.flow.MutableStateFlow(com.resonance.player.model.AudioEffectPreset.Off)
        @Volatile var sleepTimerStoppedAtEnd: Boolean = false
        @Volatile private var activeService: PlaybackService? = null
        @Volatile var activeMusicId: String? = null
            private set
        fun setVocalSuppression(enabled: Boolean) {
            vocalSuppressionState.value = enabled
            val service = activeService ?: return
            service.handler.post {
                service.preamp.setVocalSuppression(enabled)
            }
        }
        fun setAudioEffectPreset(preset: com.resonance.player.model.AudioEffectPreset) {
            audioEffectPresetState.value = preset
            vocalSuppressionState.value = (preset == com.resonance.player.model.AudioEffectPreset.Karaoke)
            val service = activeService ?: return
            service.handler.post {
                service.preamp.setPreset(preset)
            }
        }
        fun stopTrack(id: String) {
            val service = activeService ?: return
            service.handler.post {
                val player = service.exoPlayer ?: return@post
                if (player.currentMediaItem?.mediaId == id) { player.pause(); player.clearMediaItems() }
            }
        }
    }

}

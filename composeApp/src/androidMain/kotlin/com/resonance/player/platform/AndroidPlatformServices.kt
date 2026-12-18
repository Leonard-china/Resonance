package com.resonance.player.platform

import android.Manifest
import android.content.ContentUris
import android.content.ComponentName
import android.content.pm.PackageManager
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.IntentSenderRequest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.media.AudioManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.resonance.player.PlaybackService
import com.resonance.player.model.ImportReport
import com.resonance.player.model.DeleteTrackReport
import com.resonance.player.model.LyricsFetchResult
import com.resonance.player.model.RepeatMode
import com.resonance.player.model.Playlist
import com.resonance.player.model.SyncReport
import com.resonance.player.model.ExportedPackage
import com.resonance.player.model.syncPackageFileName
import com.resonance.player.model.uniqueSyncPackageFileName
import com.resonance.player.model.Track
import com.resonance.player.model.CalibrationStatus
import com.resonance.player.model.durationTextToSeconds
import com.resonance.player.lyrics.LrclibLyricsRepository
import com.resonance.player.sync.PlainSyncPackage
import com.resonance.player.conversion.KgmaCipher
import com.resonance.player.conversion.NativeAudioFormat
import com.resonance.player.io.readUpTo
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.ensureActive
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.nio.charset.StandardCharsets
import java.util.Properties
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.resonance.player.model.*
import com.resonance.player.weather.AppearanceStorage
import com.resonance.player.weather.WeatherClient
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

class AndroidPlatformServices(private val activity: ComponentActivity) : PlatformServices {
    override val togetherInvitations = MutableStateFlow<String?>(null)
    fun offerTogetherInvitation(value: String) {
        if (listenTogether.inspectInvitation(value) != null) togetherInvitations.value = value
    }
    override fun dismissTogetherInvitation() { togetherInvitations.value = null }
    override fun shareTogetherInvitation(text: String): Boolean {
        if (text.length > 4096) return false
        return runCatching {
            activity.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }, "邀请朋友一起听"))
            true
        }.getOrDefault(false)
    }
    override val listenTogether by lazy {
        com.resonance.player.together.AndroidTogetherRuntime.get(activity).service
    }
    override var togetherLocalSnapshot: Any?
        get() = com.resonance.player.together.AndroidTogetherRuntime.get(activity).localPlaybackSnapshot
        set(value) { com.resonance.player.together.AndroidTogetherRuntime.get(activity).localPlaybackSnapshot = value }
    override val managesTogetherPlayback: Boolean get() = true

    override fun playSynchronized(track: Track, progress: Float, playing: Boolean, speed: Float) {
        beginPlaybackRequest()
        stopAudioPreview()
        withPlayer { activePlayer ->
            val position = (com.resonance.player.model.durationTextToSeconds(track.durationText) * 1000L * progress.coerceIn(0f, 1f)).toLong()
            activePlayer.setMediaItems(listOf(mediaItemFor(track)), 0, position)
            applyPlaybackMode(activePlayer, false, RepeatMode.Off)
            activePlayer.setPlaybackSpeed(speed)
            activePlayer.playWhenReady = playing
            activePlayer.prepare()
        }
    }
    override suspend fun awaitSynchronizedReady(trackId: String): Boolean = kotlinx.coroutines.withTimeoutOrNull(15_000) {
        while (true) {
            val ready = withContext(Dispatchers.Main.immediate) {
                player?.let { it.currentMediaItem?.mediaId == trackId && it.playbackState == Player.STATE_READY } == true
            }
            if (ready) return@withTimeoutOrNull true
            delay(25)
        }
        @Suppress("UNREACHABLE_CODE") false
    } ?: false
    override val supportsWebLogin: Boolean get() = true
    private val currentImport = java.util.concurrent.atomic.AtomicReference<com.resonance.player.io.ImportControl?>()
    private var conversionSession: Long? = null
    override val importProgress = MutableStateFlow<ImportProgress?>(null)
    override fun cancelImport() { currentImport.get()?.cancel(); conversionSession?.let(FFmpegKit::cancel) }
    override val musicAssistant by lazy { com.resonance.player.features.AndroidMusicAccess.runtime(activity) { track ->
        com.resonance.player.PlaybackService.stopTrack(track.id)
        deleteLocalTrack(track)
    } }
    private var assistantImageResult: ((List<Uri>) -> Unit)? = null
    override suspend fun chooseMusicSourceFile(): String? {
        val uri = withContext(Dispatchers.Main.immediate) { pickSyncPackage() } ?: return null
        return withContext(Dispatchers.IO) {
            val bytes = activity.contentResolver.openInputStream(uri)?.use { it.readUpTo(2_000_001) } ?: error("无法读取歌源")
            require(bytes.size <= 2_000_000) { "歌源文件超过 2 MB" }
            bytes.toString(Charsets.UTF_8)
        }
    }
    private val assistantImagePicker = activity.registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { result ->
        assistantImageResult?.invoke(result); assistantImageResult = null
    }
    private var coverImageResult: ((Uri?) -> Unit)? = null
    private val coverImagePicker = activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { result ->
        coverImageResult?.invoke(result); coverImageResult = null
    }
    override suspend fun chooseAssistantImages(): List<AiImage> {
        val uris = withContext(Dispatchers.Main.immediate) { suspendCancellableCoroutine<List<Uri>> { continuation ->
            assistantImageResult = { if (continuation.isActive) continuation.resume(it) }
            continuation.invokeOnCancellation { assistantImageResult = null }
            assistantImagePicker.launch(arrayOf("image/*"))
        } }
        return withContext(Dispatchers.IO) { com.resonance.player.features.AndroidAssistantImages.slices(activity, uris) }
    }
    override suspend fun chooseCoverImage(): String? {
        val uri = withContext(Dispatchers.Main.immediate) { suspendCancellableCoroutine<Uri?> { continuation ->
            coverImageResult = { if (continuation.isActive) continuation.resume(it) }
            continuation.invokeOnCancellation { coverImageResult = null }
            coverImagePicker.launch(arrayOf("image/*"))
        } } ?: return null
        return withContext(Dispatchers.IO) {
            val bytes = activity.contentResolver.openInputStream(uri)?.use { it.readUpTo(10_000_001) } ?: error("无法读取图片")
            require(bytes.size <= 10_000_000) { "封面超过 10 MB" }
            val directory = activity.filesDir.toPath().resolve("artwork"); Files.createDirectories(directory)
            directory.resolve("custom-${java.util.UUID.randomUUID()}.cover").also { Files.write(it, bytes) }.toString()
        }
    }
    private var recommendationSchedule: Triple<Boolean, Int, Boolean>? = null
    override suspend fun configureBackgroundRecommendations(settings: MusicFeatureSettings) {
        val schedule = Triple(settings.recommendationsEnabled && settings.backgroundRecommendations, settings.intervalHours, settings.recommendationsUnmeteredOnly)
        if (recommendationSchedule == schedule) return
        recommendationSchedule = schedule
        com.resonance.player.features.RecommendationWorker.configure(activity, settings)
    }
    override fun canDrawOverlays(): Boolean = android.provider.Settings.canDrawOverlays(activity)
    override fun requestOverlayPermission(): Boolean {
        if (!canDrawOverlays()) {
            activity.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${activity.packageName}")))
            return true
        }
        return false
    }
    override fun updateFloatingLyrics(player: PlayerState, lyrics: LyricsUiState, settings: MusicFeatureSettings) {
        com.resonance.player.features.AndroidOverlayBus.frame.value = com.resonance.player.features.OverlayFrame(player, lyrics, settings)
    }
    private val loudnessAnalyzer = com.resonance.player.audio.AndroidLoudnessAnalyzer(activity)
    override suspend fun loadPlaybackSnapshot() = withContext(Dispatchers.IO) {
        com.resonance.player.playback.PlaybackSnapshotCodec.decode(
            activity.getSharedPreferences("resonance_ui_state", Context.MODE_PRIVATE).getString("playback.snapshot", null))
    }
    override suspend fun savePlaybackSnapshot(snapshot: com.resonance.player.playback.PlaybackSnapshot): Unit = withContext(Dispatchers.IO) {
        check(activity.getSharedPreferences("resonance_ui_state", Context.MODE_PRIVATE).edit()
            .putString("playback.snapshot", com.resonance.player.playback.PlaybackSnapshotCodec.encode(snapshot)).commit())
    }
    override suspend fun resumePlayback(queue: List<Track>): com.resonance.player.playback.PlaybackResume? = withContext(Dispatchers.Main.immediate) {
        val controller = suspendCancellableCoroutine<MediaController> { continuation ->
            controllerFuture.addListener({
                if (continuation.isActive) {
                    try { continuation.resume(controllerFuture.get()) }
                    catch (error: Exception) { continuation.resumeWith(Result.failure(error)) }
                }
            }, ContextCompat.getMainExecutor(activity))
        }
        val saved = loadPlaybackSnapshot()
        val id = controller.currentMediaItem?.mediaId
        if (id != null && queue.any { it.id == id }) {
            val progress = if (controller.duration > 0) (controller.currentPosition.toFloat() / controller.duration).coerceIn(0f, 1f) else 0f
            com.resonance.player.playback.PlaybackResume(com.resonance.player.playback.PlaybackSnapshot(id,
                (0 until controller.mediaItemCount).map { controller.getMediaItemAt(it).mediaId }, progress, saved?.playlistId),
                controller.isPlaying, attached = true)
        } else saved?.let { com.resonance.player.playback.PlaybackResume(it) }
    }
    override fun restorePausedPlayback(track: Track, queue: List<Track>, progress: Float, shuffle: Boolean, repeatMode: RepeatMode) {
        withPlayer { controller ->
            val playable = queue.filter { it.sourceUri != null }
            controller.setMediaItems(playable.map(::mediaItemFor), playable.indexOfFirst { it.id == track.id }.coerceAtLeast(0),
                (durationTextToSeconds(track.durationText) * 1000L * progress).toLong())
            applyPlaybackMode(controller, shuffle, repeatMode)
            controller.prepare()
            controller.pause()
        }
    }
    override val foreground = MutableStateFlow(false)
    override val togetherNotificationsBlocked = MutableStateFlow(areTogetherNotificationsBlocked())
    private var togetherNotificationRequested = false
    private fun areTogetherNotificationsBlocked(): Boolean =
        !androidx.core.app.NotificationManagerCompat.from(activity).areNotificationsEnabled() ||
            (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) ||
            activity.getSystemService(android.app.NotificationManager::class.java)
                ?.getNotificationChannel("together-messages")?.importance == android.app.NotificationManager.IMPORTANCE_NONE
    override fun requestTogetherNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            (!togetherNotificationRequested || ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS))) {
            togetherNotificationRequested = true
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val channel = activity.getSystemService(android.app.NotificationManager::class.java)?.getNotificationChannel("together-messages")
            val intent = Intent(if (channel?.importance == android.app.NotificationManager.IMPORTANCE_NONE)
                android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS else android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, activity.packageName)
            if (channel != null) intent.putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, channel.id)
            runCatching { activity.startActivity(intent) }
        }
    }
    override val systemReduceMotion: Boolean get() = false
    override fun updateSystemBars(isDark: Boolean) {
        androidx.core.view.WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }
    private val foregroundObserver = LifecycleEventObserver { _, event ->
        foreground.value = activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        if (event == Lifecycle.Event.ON_RESUME) togetherNotificationsBlocked.value = areTogetherNotificationsBlocked()
        if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
            cancelVolumeCalibration()
        }
    }
    private var pendingLocationPermission: ((Boolean) -> Unit)? = null
    private val locationPermissionLauncher = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        pendingLocationPermission?.invoke(it)
        pendingLocationPermission = null
    }
    private val lyricsRepository = LrclibLyricsRepository(activity.filesDir.toPath().resolve("lyrics-cache"))
    private val deepSeekClient = com.resonance.player.ai.DeepSeekClient { messages, tokens -> musicAssistant.completeText(messages.map { AssistantMessage(it.getValue("role"), it.getValue("content")) }, tokens) }
    // The connection can outlive Activity destruction while accepted writes are draining.
    // An Activity context is automatically unbound by Android before deferred release.
    private val controllerFuture = MediaController.Builder(
        activity.applicationContext,
        SessionToken(activity.applicationContext, ComponentName(activity, PlaybackService::class.java)),
    ).setListener(object : MediaController.Listener {
        override fun onAvailableSessionCommandsChanged(controller: MediaController, commands: androidx.media3.session.SessionCommands) {
            flushAudioCommands(controller)
        }
        override fun onDisconnected(controller: MediaController) {
            if (!disposed && player === controller) {
                player = null
                pendingAudioCommands.clear()
                pendingAudioTimeouts.values.forEach { it.cancel() }
                pendingAudioTimeouts.clear()
                if (listenTogether.state.value.isGuest) listenTogether.pauseGuestAudio("播放连接已中断，本机声音已暂停")
                errorEvents.tryEmit(PlaybackIssue("播放器连接已中断，请重新打开应用后重试", requestId = playbackRequest))
            }
        }
    }).buildAsync()
    private var player: MediaController? = null
    private var disposed = false
    private val pendingPlayerActions = mutableListOf<(MediaController) -> Unit>()
    private val pendingAudioCommands = mutableMapOf<String, android.os.Bundle>()
    private val pendingAudioTimeouts = mutableMapOf<String, Job>()
    private var pendingDocumentResult: ((Uri?) -> Unit)? = null
    private var pendingTreeResult: ((Uri?) -> Unit)? = null
    private var pendingDocumentsResult: ((List<Uri>) -> Unit)? = null
    private var pendingAudioPermissionResult: ((Boolean) -> Unit)? = null
    private var pendingNotificationPermissionResult: ((Boolean) -> Unit)? = null
    private var pendingDeleteConfirmationResult: ((Boolean) -> Unit)? = null
    private var pendingDeleteTrack: Track? = null
    private val openSyncDocument = activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        pendingDocumentResult?.invoke(uri)
        pendingDocumentResult = null
    }
    private val openMusicTree = activity.registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        pendingTreeResult?.invoke(uri)
        pendingTreeResult = null
    }
    private val openKgmaDocuments = activity.registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        pendingDocumentsResult?.invoke(uris)
        pendingDocumentsResult = null
    }
    private val requestAudioPermission = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        pendingAudioPermissionResult?.invoke(granted)
        pendingAudioPermissionResult = null
    }
    private val requestNotificationPermission = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        togetherNotificationsBlocked.value = areTogetherNotificationsBlocked()
        pendingNotificationPermissionResult?.invoke(granted)
        pendingNotificationPermissionResult = null
    }
    private val requestDeleteConfirmation = activity.registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        pendingDeleteConfirmationResult?.invoke(result.resultCode == android.app.Activity.RESULT_OK)
        pendingDeleteConfirmationResult = null
    }
    private val requestLegacyDeletePermission = activity.registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        val track = pendingDeleteTrack
        pendingDeleteTrack = null
        pendingDeleteConfirmationResult?.invoke(result.resultCode == android.app.Activity.RESULT_OK && track != null)
        pendingDeleteConfirmationResult = null
    }
    private var cachedTracks = emptyList<Track>()
    private val endedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val progressEvents = MutableSharedFlow<Float>(extraBufferCapacity = 1)
    private val isPlayingEvents = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    private val errorEvents = MutableSharedFlow<PlaybackIssue>(extraBufferCapacity = 8)
    private var playbackRequest = 0L
    private var playbackRequestedAt = Long.MIN_VALUE
    private fun beginPlaybackRequest() { playbackRequest++; playbackRequestedAt = android.os.SystemClock.elapsedRealtime() }
    override val playbackErrors: Flow<String> get() = playbackIssues.map { it.message }
    override val playbackIssues: Flow<PlaybackIssue> get() = merge(errorEvents,
        listeningStatsRepository.errors.filterNotNull().map { PlaybackIssue(it, PlaybackIssue.Source.Statistics) })
    override fun isCurrentPlaybackIssue(issue: PlaybackIssue): Boolean =
        !disposed && issue.matches(player?.currentMediaItem?.mediaId, playbackRequest)
    private val trackEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val playbackEnded: Flow<Unit> = endedEvents
    override val sleepTimer get() = com.resonance.player.PlaybackService.sleepTimerState
    override val isVocalSuppressionEnabled get() = com.resonance.player.PlaybackService.vocalSuppressionState
    override fun setVocalSuppression(enabled: Boolean) {
        com.resonance.player.PlaybackService.setVocalSuppression(enabled)
    }
    private val listeningStatsRepository by lazy { com.resonance.player.playback.ListeningStatsRepository.get(activity.filesDir.toPath()) }
    override val listeningStats get() = listeningStatsRepository.snapshots
    override val currentAudioEffectPreset get() = com.resonance.player.PlaybackService.audioEffectPresetState

    override fun setAudioEffectPreset(preset: com.resonance.player.model.AudioEffectPreset) {
        com.resonance.player.PlaybackService.setAudioEffectPreset(preset)
    }

    override suspend fun loadAudioEffectPreset(): com.resonance.player.model.AudioEffectPreset = withContext(Dispatchers.IO) {
        com.resonance.player.model.AudioEffectPreset.fromId(activity.getSharedPreferences("ui_state", android.content.Context.MODE_PRIVATE).getString("audio.effect_preset", null))
    }

    override suspend fun saveAudioEffectPreset(preset: com.resonance.player.model.AudioEffectPreset): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("ui_state", android.content.Context.MODE_PRIVATE).edit().putString("audio.effect_preset", preset.id).apply()
    }

    override suspend fun recordListeningDuration(trackId: String, deltaSeconds: Int, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        listeningStatsRepository.record(trackId, deltaSeconds, isCompleted)
        listeningStatsRepository.flush()
    }

    override suspend fun flushListeningStats() = withContext(Dispatchers.IO) { listeningStatsRepository.flush() }

    override fun getTrackListeningStats(trackId: String): com.resonance.player.model.TrackListeningStats? {
        return listeningStatsRepository.getTrackStats(trackId)
    }

    override fun getAllListeningStats(): com.resonance.player.model.AllListeningStats {
        return listeningStatsRepository.getAllStats()
    }
    override suspend fun saveReplacementAudio(track: Track): Unit = withContext(Dispatchers.IO) {
        check(audioFileAvailable(track)) { "所选音频已不可读取，未替换来源" }
        // Unlike metadata-only updateTracks, this also adopts previously external catalog entries.
        com.resonance.player.features.AndroidMusicAccess(activity).update(track)
    }
    override fun formatDateTime(epochMillis: Long): String = java.time.Instant.ofEpochMilli(epochMillis).atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm"))
    private var replacementResult: ((Uri?) -> Unit)? = null
    private val replacementPicker = activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> replacementResult?.invoke(uri); replacementResult = null }
    override suspend fun chooseReplacementAudio(track: Track): Track? {
        val uri = withContext(Dispatchers.Main.immediate) { suspendCancellableCoroutine<Uri?> { continuation ->
            replacementResult = { if (continuation.isActive) continuation.resume(it) }
            continuation.invokeOnCancellation { replacementResult = null }
            replacementPicker.launch(arrayOf("audio/*"))
        } } ?: return null
        runCatching { activity.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        val updated = track.copy(sourceUri = uri.toString(), mimeType = activity.contentResolver.getType(uri) ?: track.mimeType)
        check(audioFileAvailable(updated)) { "无法读取所选音频，请检查文件或授权" }
        return updated
    }
    override fun updateWindowBackground(argb: Int) {
        activity.window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(argb))
    }
    override fun setSleepTimer(option: com.resonance.player.model.SleepTimerOption) {
        withPlayer { controller -> sendAudioCommand(controller, com.resonance.player.AudioSessionCommands.SLEEP_TIMER,
            android.os.Bundle().apply { putString("option", option.name) }) }
    }
    private var previewPlayer: androidx.media3.exoplayer.ExoPlayer? = null
    override fun previewAudio(path: String) {
        stopAudioPreview()
        previewPlayer = androidx.media3.exoplayer.ExoPlayer.Builder(activity).build().apply {
            setAudioAttributes(androidx.media3.common.AudioAttributes.Builder().setUsage(androidx.media3.common.C.USAGE_MEDIA)
                .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
            setHandleAudioBecomingNoisy(true)
            addListener(object : Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    errorEvents.tryEmit(PlaybackIssue("试听失败：" + error.message, PlaybackIssue.Source.Preview)); stopAudioPreview() }
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) stopAudioPreview() }
            })
            setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(java.io.File(path))))
            prepare(); play()
        }
    }
    override fun stopAudioPreview() { previewPlayer?.release(); previewPlayer = null }
    override suspend fun audioFileAvailable(track: Track): Boolean = withContext(Dispatchers.IO) {
        val source = track.sourceUri ?: return@withContext false
        try {
            if (source.startsWith("content:")) activity.contentResolver.openAssetFileDescriptor(android.net.Uri.parse(source), "r")?.use { true } ?: false
            else java.io.File(if (source.startsWith("file:")) java.net.URI(source).path else source).isFile
        } catch (_: Exception) { false }
    }
    override suspend fun automaticRecommendationAllowed(unmeteredOnly: Boolean): Boolean {
        val manager = activity.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED) && (!unmeteredOnly || !manager.isActiveNetworkMetered)
    }
    override val playbackPositionMs: Long? get() = player?.currentPosition?.coerceAtLeast(0L)
    override val playbackProgress: Flow<Float> = progressEvents
    override val isPlayingChanges: Flow<Boolean> = isPlayingEvents
    override val isNativePlaying: Boolean get() = player?.let { it.isPlaying || it.playWhenReady } == true
    private val isBufferingEvents = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    override val isBufferingChanges: Flow<Boolean> = isBufferingEvents
    override val activeTrackChanges: Flow<String> = trackEvents

    init {
        activity.lifecycle.addObserver(foregroundObserver)
        AndroidArtworkResolver.application = activity.application
        controllerFuture.addListener({
            if (disposed) return@addListener
            val controller = runCatching(controllerFuture::get).getOrNull() ?: return@addListener
            player = controller
            controller.addListener(object : Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    isBufferingEvents.tryEmit(false)
                    if (disposed || player !== controller || error.timestampMs < playbackRequestedAt) return
                    errorEvents.tryEmit(PlaybackIssue(error.message ?: "音频解码失败",
                        trackId = controller.currentMediaItem?.mediaId, requestId = playbackRequest))
                }
                override fun onPlaybackStateChanged(playbackState: Int) {
                    isBufferingEvents.tryEmit(playbackState == Player.STATE_BUFFERING)
                    if (playbackState == Player.STATE_ENDED) {
                        isPlayingEvents.tryEmit(false)
                        if (!com.resonance.player.PlaybackService.sleepTimerStoppedAtEnd) endedEvents.tryEmit(Unit)
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    isPlayingEvents.tryEmit(isPlaying)
                }

                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    if (!playWhenReady) isBufferingEvents.tryEmit(false)
                    if (!playWhenReady && reason in setOf(Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS,
                            Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY) && listenTogether.state.value.isGuest) {
                        // A remote heartbeat must never undo a call interruption or unplugged headphones.
                        if (!listenTogether.state.value.localAudioPaused) listenTogether.pauseGuestAudio("音频输出已改变，本机跟听已暂停")
                    }
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    if (disposed || player !== controller) return
                    // A native error can be created before this transition callback is delivered.
                    // Only explicit commands advance the timestamp cutoff, not delayed callbacks.
                    playbackRequest++
                    mediaItem?.mediaId?.takeIf(String::isNotBlank)?.let(trackEvents::tryEmit)
                }
            })
            val prefs = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            val shuffle = prefs.getBoolean("playback.shuffleEnabled", false)
            val repeatRaw = prefs.getString("playback.repeatMode", null)
            val repeatMode = when (repeatRaw) {
                "All" -> RepeatMode.All
                "One" -> RepeatMode.One
                else -> RepeatMode.Off
            }
            applyPlaybackMode(controller, shuffle, repeatMode)
            val pending = synchronized(pendingPlayerActions) { pendingPlayerActions.toList().also { pendingPlayerActions.clear() } }
            pending.forEach { if (!disposed && controller.isConnected) it(controller) }
            flushAudioCommands(controller)
        }, ContextCompat.getMainExecutor(activity))
        uiScope.launch {
            while (isActive) {
                delay(500)
                val activePlayer = player ?: continue
                val duration = activePlayer.duration
                progressEvents.tryEmit(if (duration > 0) (activePlayer.currentPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f)
            }
        }
    }

    override suspend fun loadLibrary(): List<Track> {
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        if (ActivityCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED) {
            cachedTracks = withContext(Dispatchers.IO) { applyFavorites(loadSyncedTracks()) }
            return cachedTracks
        }
        cachedTracks = withContext(Dispatchers.IO) {
            applyFavorites((scanMediaStore() + loadSyncedTracks()).associateBy(Track::id).values.toList())
        }
        return cachedTracks
    }

    override suspend fun loadPlaylists(): List<Playlist> = withContext(Dispatchers.IO) {
        synchronized(com.resonance.player.features.AndroidMusicAccess.lock(activity)) { loadPlaylistsNow() }
    }

    private fun loadPlaylistsNow(): List<Playlist> {
        val preferences = recoverPlaylistPreferences()
        val favorites = favoriteIds()
        val tracksById = cachedTracks.associateBy(Track::id)
        val count = preferences.getInt("count", 0)
        return (0 until count).mapNotNull { index ->
            val prefix = "playlist.$index."
            val id = preferences.getString(prefix + "id", null) ?: return@mapNotNull null
            val trackIds = preferences.getString(prefix + "tracks", "").orEmpty().split(',').filter(String::isNotBlank)
            Playlist(
                id = id,
                name = preferences.getString(prefix + "name", null) ?: "未命名歌单",
                subtitle = preferences.getString(prefix + "subtitle", null) ?: "${trackIds.size} 首",
                tracks = trackIds.mapIndexedNotNull { trackIndex, trackId ->
                    val snapshot = readCatalogTrack(preferences, prefix, trackIndex, trackId)
                    val resolved = tracksById[trackId]?.let { local ->
                        local.copy(
                            artworkPath = local.artworkPath ?: snapshot?.artworkPath,
                            artworkSeed = if (local.artworkPath == null && snapshot != null) snapshot.artworkSeed else local.artworkSeed,
                        )
                    } ?: snapshot
                    resolved?.let { track ->
                        if (track.id in favorites && !track.isFavorite) track.copy(isFavorite = true) else track
                    }
                },
                artworkSeed = preferences.getInt(prefix + "seed", id.hashCode()),
            )
        }
    }

    override suspend fun savePlaylists(playlists: List<Playlist>): Unit = withContext(Dispatchers.IO) {
        synchronized(com.resonance.player.features.AndroidMusicAccess.lock(activity)) { savePlaylistsNow(playlists) }
    }

    private fun savePlaylistsNow(playlists: List<Playlist>) {
        val current = recoverPlaylistPreferences()
        if (current.contains("count")) copyPlaylistPreferences(current,
            activity.getSharedPreferences("resonance_playlists_backup", Context.MODE_PRIVATE))
        val editor = current.edit().clear()
        editor.putInt("count", playlists.size)
        playlists.forEachIndexed { index, playlist ->
            val prefix = "playlist.$index."
            editor.putString(prefix + "id", playlist.id)
            editor.putString(prefix + "name", playlist.name)
            editor.putString(prefix + "subtitle", playlist.subtitle)
            editor.putInt(prefix + "seed", playlist.artworkSeed)
            editor.putString(prefix + "tracks", playlist.tracks.joinToString(",", transform = Track::id))
            playlist.tracks.forEachIndexed { trackIndex, track -> writeCatalogTrack(editor, prefix, trackIndex, track) }
        }
        check(editor.commit()) { "歌单保存失败" }
    }

    private fun recoverPlaylistPreferences(): android.content.SharedPreferences {
        val current = activity.getSharedPreferences("resonance_playlists", Context.MODE_PRIVATE)
        val backup = activity.getSharedPreferences("resonance_playlists_backup", Context.MODE_PRIVATE)
        fun valid(prefs: android.content.SharedPreferences): Boolean = try {
            val count = prefs.getInt("count", -1)
            count in 0..100_000 && (0 until count).all { prefs.contains("playlist.$it.id") }
        } catch (_: Exception) { false }
        if (!valid(current) && valid(backup)) copyPlaylistPreferences(backup, current)
        else if (current.contains("count") && !valid(current)) error("歌单数据损坏且没有可恢复备份")
        return current
    }

    private fun copyPlaylistPreferences(source: android.content.SharedPreferences, target: android.content.SharedPreferences) {
        val editor = target.edit().clear()
        source.all.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Int -> editor.putInt(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
            }
        }
        check(editor.commit()) { "歌单备份/恢复失败" }
    }

    override suspend fun loadLastSelectedPlaylistId(): String? = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .getString("library.selectedPlaylistId", null)
            ?.takeIf(String::isNotBlank)
    }

    override suspend fun saveLastSelectedPlaylistId(playlistId: String?): Unit = withContext(Dispatchers.IO) {
        val editor = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE).edit()
        if (playlistId.isNullOrBlank()) editor.remove("library.selectedPlaylistId")
        else editor.putString("library.selectedPlaylistId", playlistId)
        editor.commitChecked("无法保存上次歌单")
        Unit
    }

    override suspend fun loadThemeMode(): com.resonance.player.model.ThemeMode = withContext(Dispatchers.IO) {
        val raw = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .getString("app.themeMode", null)
        when (raw) {
            "Dark" -> com.resonance.player.model.ThemeMode.Dark
            "Light" -> com.resonance.player.model.ThemeMode.Light
            "System" -> com.resonance.player.model.ThemeMode.System
            else -> com.resonance.player.model.ThemeMode.Light
        }
    }

    override suspend fun saveThemeMode(mode: com.resonance.player.model.ThemeMode): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .edit()
            .putString("app.themeMode", mode.name)
            .commitChecked("主题保存失败")
        Unit
    }

    override suspend fun loadTutorialProgress() = withContext(Dispatchers.IO) {
        com.resonance.player.features.TutorialProgressCodec.decode(
            activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
                .getString(com.resonance.player.features.TutorialProgressCodec.KEY, null))
    }

    override suspend fun saveTutorialProgress(progress: com.resonance.player.tutorial.TutorialProgress): Unit = withContext(Dispatchers.IO) {
        check(activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE).edit()
            .putString(com.resonance.player.features.TutorialProgressCodec.KEY, com.resonance.player.features.TutorialProgressCodec.encode(progress))
            .commit()) { "无法保存教程进度" }
    }

    override suspend fun loadPlaybackMode(): com.resonance.player.model.PlaybackModePreference = withContext(Dispatchers.IO) {
        val prefs = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
        val shuffle = prefs.getBoolean("playback.shuffleEnabled", false)
        val repeatRaw = prefs.getString("playback.repeatMode", null)
        val repeatMode = when (repeatRaw) {
            "All" -> RepeatMode.All
            "One" -> RepeatMode.One
            else -> RepeatMode.Off
        }
        com.resonance.player.model.PlaybackModePreference(shuffleEnabled = shuffle, repeatMode = repeatMode)
    }

    override suspend fun savePlaybackMode(shuffle: Boolean, repeatMode: RepeatMode): Unit = withContext(Dispatchers.IO) {
        val saved = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .edit()
            .putBoolean("playback.shuffleEnabled", shuffle)
            .putString("playback.repeatMode", repeatMode.name)
            .commitChecked("设置保存失败")
        check(saved) { "播放模式未能保存，请检查存储空间" }
    }

    override suspend fun loadTrackVolume(trackId: String): Float? = withContext(Dispatchers.IO) {
        val prefs = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
        val key = "vol.track.$trackId"
        if (prefs.contains(key)) prefs.getFloat(key, 1.0f) else null
    }

    override suspend fun saveTrackVolume(trackId: String, volume: Float): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .edit()
            .putFloat("vol.track.$trackId", volume.coerceIn(0f, 1f))
            .apply()
    }

    override suspend fun loadPlaylistVolume(playlistId: String): Float? = withContext(Dispatchers.IO) {
        val prefs = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
        val key = "vol.playlist.$playlistId"
        if (prefs.contains(key)) prefs.getFloat(key, 1.0f) else null
    }

    override suspend fun savePlaylistVolume(playlistId: String, volume: Float): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .edit()
            .putFloat("vol.playlist.$playlistId", volume.coerceIn(0f, 1f))
            .apply()
    }

    override suspend fun loadGlobalVolume(): Float = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .getFloat("vol.global", 1.0f)
    }

    override suspend fun saveGlobalVolume(volume: Float): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .edit()
            .putFloat("vol.global", volume.coerceIn(0f, 1f))
            .apply()
    }

    override suspend fun loadTrackGain(trackId: String): Float? = withContext(Dispatchers.IO) {
        val prefs = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
        val key = "gain.track.$trackId"
        if (prefs.contains(key)) prefs.getFloat(key, 0.0f) else null
    }

    override suspend fun saveTrackGain(trackId: String, gainDb: Float): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .edit()
            .putFloat("gain.track.$trackId", gainDb.coerceIn(-12f, 12f))
            .apply()
    }

    override fun setTrackGain(gainDb: Float, userInitiated: Boolean) {
        withPlayer { controller ->
            val args = android.os.Bundle().apply {
                putFloat("gainDb", gainDb.coerceIn(-60f, 18f)); putBoolean("userInitiated", userInitiated)
            }
            sendAudioCommand(controller, com.resonance.player.AudioSessionCommands.GAIN, args)
        }
    }

    private val _calibrationStatus = MutableStateFlow(CalibrationStatus())
    override val calibrationStatus: StateFlow<CalibrationStatus> = _calibrationStatus
    private var volumeReceiver: BroadcastReceiver? = null
    private var calibrationBaseVol: Int = 0

    override fun startVolumeCalibration(trackId: String): Boolean {
        try {
            val audioManager = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val baseVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            calibrationBaseVol = baseVol
            _calibrationStatus.value = CalibrationStatus(
                isActive = true,
                trackId = trackId,
                baseVolume = baseVol,
                currentVolume = baseVol,
                maxVolume = maxVol,
                deltaDb = 0.0f,
            )
            runCatching {
                volumeReceiver?.let { activity.unregisterReceiver(it) }
            }
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                    val ratio = curVol.toFloat() / calibrationBaseVol.toFloat()
                    val deltaDb = if (ratio > 0f) (20.0 * Math.log10(ratio.toDouble())).toFloat().coerceIn(-18f, 18f) else -18f
                    _calibrationStatus.value = CalibrationStatus(
                        isActive = true,
                        trackId = trackId,
                        baseVolume = calibrationBaseVol,
                        currentVolume = curVol,
                        maxVolume = maxVol,
                        deltaDb = deltaDb,
                    )
                }
            }
            val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
            if (Build.VERSION.SDK_INT >= 33) {
                activity.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                activity.registerReceiver(receiver, filter)
            }
            volumeReceiver = receiver
            return true
        } catch (_: Throwable) {
            return false
        }
    }

    override fun finishVolumeCalibration(trackId: String): Float? {
        val cur = _calibrationStatus.value
        if (!cur.isActive) return null
        try {
            runCatching { volumeReceiver?.let { activity.unregisterReceiver(it) } }
            volumeReceiver = null
            val audioManager = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val ratio = curVol.toFloat() / calibrationBaseVol.toFloat()
            val deltaDb = if (ratio > 0f) (20.0 * Math.log10(ratio.toDouble())).toFloat().coerceIn(-18f, 18f) else 0f
            runCatching {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, calibrationBaseVol, 0)
            }
            activity.getSharedPreferences("resonance_ui_state", Context.MODE_PRIVATE)
                .edit()
                .putFloat("gain.calibrated.$trackId", deltaDb)
                .apply()
            setTrackGain(deltaDb)
            _calibrationStatus.value = CalibrationStatus(isActive = false)
            return deltaDb
        } catch (_: Throwable) {
            _calibrationStatus.value = CalibrationStatus(isActive = false)
            return null
        }
    }

    override fun cancelVolumeCalibration() {
        if (!_calibrationStatus.value.isActive) return
        try {
            runCatching { volumeReceiver?.let { activity.unregisterReceiver(it) } }
            volumeReceiver = null
            val audioManager = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            runCatching {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, calibrationBaseVol, 0)
            }
        } catch (_: Throwable) {}
        _calibrationStatus.value = CalibrationStatus(isActive = false)
    }

    override suspend fun loadTrackCalibratedGain(trackId: String): Float? = withContext(Dispatchers.IO) {
        val prefs = activity.getSharedPreferences("resonance_ui_state", Context.MODE_PRIVATE)
        val key = "gain.calibrated.$trackId"
        if (prefs.contains(key)) prefs.getFloat(key, 0.0f) else null
    }

    override suspend fun saveTrackCalibratedGain(trackId: String, gainDb: Float): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", Context.MODE_PRIVATE)
            .edit()
            .putFloat("gain.calibrated.$trackId", gainDb.coerceIn(-18f, 18f))
            .apply()
    }

    override suspend fun clearTrackCalibratedGain(trackId: String): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", Context.MODE_PRIVATE)
            .edit()
            .remove("gain.calibrated.$trackId")
            .apply()
    }

    override suspend fun isAutoLoudnessEnabled(): Boolean = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", Context.MODE_PRIVATE)
            .getBoolean("gain.auto_enabled", true)
    }

    override suspend fun setAutoLoudnessEnabled(enabled: Boolean): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("gain.auto_enabled", enabled)
            .apply()
    }

    override suspend fun loadAutoLoudnessGain(track: Track): Float? = withContext(Dispatchers.IO) {
        loudnessAnalyzer.cached(track.id)
    }

    override suspend fun analyzeAndCacheLoudnessGain(track: Track): Float = withContext(Dispatchers.IO) {
        val source = track.sourceUri ?: return@withContext 0f
        loudnessAnalyzer.analyze(track.id, source)
    }

    override fun currentTimeMillis(): Long = System.currentTimeMillis()
    private val appearancePreferences get() = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
    override suspend fun loadAppearance(): AppearancePreferences = withContext(Dispatchers.IO) {
        AppearanceStorage.preferences(appearancePreferences.getString("app.appearance", null))
    }
    override suspend fun saveAppearance(preferences: AppearancePreferences): Unit = withContext(Dispatchers.IO) {
        appearancePreferences.edit().putString("app.appearance", AppearanceStorage.encode(preferences)).commitChecked("外观保存失败")
        Unit
    }
    override suspend fun loadWeatherSnapshot(): WeatherSnapshot? = withContext(Dispatchers.IO) {
        AppearanceStorage.snapshot(appearancePreferences.getString("app.weather", null))
    }
    override suspend fun saveWeatherSnapshot(snapshot: WeatherSnapshot): Unit = withContext(Dispatchers.IO) {
        appearancePreferences.edit().putString("app.weather", AppearanceStorage.encode(snapshot)).commitChecked("天气缓存保存失败")
        Unit
    }
    override suspend fun searchWeatherCities(query: String) = WeatherClient.cities(query)
    override suspend fun fetchWeather(location: WeatherLocation, previous: WeatherPalette) = WeatherClient.current(location, previous)

    override suspend fun weatherLocation(requestPermission: Boolean): WeatherLocation? = withContext(Dispatchers.Main.immediate) {
        if (!foreground.value) return@withContext null
        val permission = Manifest.permission.ACCESS_COARSE_LOCATION
        if (ActivityCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED) {
            if (!requestPermission) return@withContext null
            val granted = suspendCancellableCoroutine<Boolean> { continuation ->
                pendingLocationPermission = { if (continuation.isActive) continuation.resume(it) }
                continuation.invokeOnCancellation { pendingLocationPermission = null }
                locationPermissionLauncher.launch(permission)
            }
            if (!granted || !foreground.value) return@withContext null
        }
        val manager = activity.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        try {
            val providers = manager.getProviders(true).filter { it != android.location.LocationManager.PASSIVE_PROVIDER }
            val last = providers.mapNotNull { manager.getLastKnownLocation(it) }
                .filter { System.currentTimeMillis() - it.time in 0..1_800_000 }
                .maxByOrNull { it.time }
            val location = last ?: kotlinx.coroutines.withTimeoutOrNull(8_000) {
                val provider = providers.firstOrNull { it == android.location.LocationManager.NETWORK_PROVIDER }
                    ?: providers.firstOrNull() ?: return@withTimeoutOrNull null
                suspendCancellableCoroutine<android.location.Location?> { continuation ->
                    val listener = object : android.location.LocationListener {
                        override fun onLocationChanged(location: android.location.Location) {
                            manager.removeUpdates(this)
                            if (continuation.isActive) continuation.resume(location)
                        }
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                        @Deprecated("Legacy Android callback")
                        override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                    }
                    continuation.invokeOnCancellation { manager.removeUpdates(listener) }
                    manager.requestSingleUpdate(provider, listener, android.os.Looper.getMainLooper())
                }
            }
            location?.let { WeatherLocation(it.latitude, it.longitude, "当前位置") }?.takeIf { it.valid }
        } catch (_: SecurityException) { null }
    }

    override suspend fun chooseLyricsFolder(): String? = withContext(Dispatchers.Main.immediate) {
        pickMusicTree()?.toString()
    }

    private suspend fun resolveLyricsFolder(): String? = withContext(Dispatchers.IO) {
        val folder = loadCustomLyricsFolder() ?: return@withContext null
        if (!folder.startsWith("content://")) return@withContext folder
        val tree = DocumentFile.fromTreeUri(activity, Uri.parse(folder)) ?: return@withContext null
        val cache = activity.filesDir.resolve("selected-lyrics/${folder.hashCode()}").apply { mkdirs() }
        var count = 0
        fun copyLyrics(directory: DocumentFile, depth: Int) {
            if (depth > 2 || count >= 1000) return
            directory.listFiles().forEach { document ->
                if (count >= 1000) return@forEach
                if (document.isDirectory) copyLyrics(document, depth + 1)
                else {
                    val name = document.name.orEmpty().substringAfterLast('/').substringAfterLast('\\')
                    if ((name.endsWith(".lrc", true) || name.endsWith(".krc", true)) && document.length() <= 2_000_000) {
                        count++
                        activity.contentResolver.openInputStream(document.uri)?.use { input ->
                            cache.resolve(name).outputStream().use { output -> input.copyTo(output) }
                        }
                    }
                }
            }
        }
        copyLyrics(tree, 0)
        cache.absolutePath
    }


    override val libraryLocation: String
        get() = (activity.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: activity.filesDir)
            .resolve("Resonance").absolutePath

    override suspend fun setTrackFavorite(trackId: String, favorite: Boolean): Unit = withContext(Dispatchers.IO) {
        synchronized(com.resonance.player.features.AndroidMusicAccess.lock(activity)) {
        val preferences = activity.getSharedPreferences("resonance_favorites", android.content.Context.MODE_PRIVATE)
        val ids = preferences.getStringSet("ids", emptySet()).orEmpty().toMutableSet()
        if (favorite) ids += trackId else ids -= trackId
        check(preferences.edit().putStringSet("ids", ids).commit()) { "收藏保存失败" }
        val synced = loadSyncedTracks()
        if (synced.any { it.id == trackId }) {
            saveSyncedTracks(synced.map { track ->
                if (track.id == trackId) track.copy(isFavorite = favorite) else track
            })
        }
        cachedTracks = cachedTracks.map { track ->
            if (track.id == trackId) track.copy(isFavorite = favorite) else track
        }
        Unit
        }
    }

    override suspend fun loadDeepSeekConfig(): com.resonance.player.model.DeepSeekConfig = withContext(Dispatchers.IO) {
        val settings = musicAssistant.settings()
        (settings.connections.firstOrNull { it.provider == settings.assistantProvider && it.configured }
            ?: settings.connections.firstOrNull { it.configured })?.let {
            return@withContext DeepSeekConfig(it.apiKey, it.baseUrl, it.model, true)
        }
        val prefs = activity.getSharedPreferences("resonance_deepseek", android.content.Context.MODE_PRIVATE)
        com.resonance.player.model.DeepSeekConfig(
            apiKey = prefs.getString("apiKey", "") ?: "",
            baseUrl = prefs.getString("baseUrl", "https://api.deepseek.com/v1") ?: "https://api.deepseek.com/v1",
            model = prefs.getString("model", "deepseek-chat") ?: "deepseek-chat",
            enabled = prefs.getBoolean("enabled", true),
        )
    }

    override suspend fun saveDeepSeekConfig(config: com.resonance.player.model.DeepSeekConfig): Unit = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_deepseek", android.content.Context.MODE_PRIVATE)
            .edit()
            .putString("apiKey", config.apiKey)
            .putString("baseUrl", config.baseUrl)
            .putString("model", config.model)
            .putBoolean("enabled", config.enabled)
            .commitChecked("设置保存失败")
        Unit
    }

    override suspend fun testDeepSeek(config: com.resonance.player.model.DeepSeekConfig): com.resonance.player.model.DeepSeekTestResult =
        deepSeekClient.testConnection(config)

    override suspend fun loadCustomLyricsFolder(): String? = withContext(Dispatchers.IO) {
        activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE)
            .getString("lyrics.customFolder", null)
            ?.takeIf(String::isNotBlank)
    }

    override suspend fun saveCustomLyricsFolder(folder: String?): Unit = withContext(Dispatchers.IO) {
        val editor = activity.getSharedPreferences("resonance_ui_state", android.content.Context.MODE_PRIVATE).edit()
        if (folder.isNullOrBlank()) editor.remove("lyrics.customFolder")
        else editor.putString("lyrics.customFolder", folder)
        editor.commitChecked("歌词目录保存失败")
        Unit
    }

    override suspend fun loadLyrics(track: Track, forceRefresh: Boolean): LyricsFetchResult =
        lyricsRepository.fetch(
            track = track,
            forceRefresh = forceRefresh,
            customLyricsFolder = resolveLyricsFolder(),
            aiFallback = null,
            sourceFallback = musicAssistant::findSourceLyrics,
        )

    override suspend fun requestAiLyrics(track: Track): LyricsFetchResult = withContext(Dispatchers.IO) {
        val config = loadDeepSeekConfig()
        val result = deepSeekClient.generateLyrics(config, track)
        if (result is LyricsFetchResult.Found) {
            lyricsRepository.writeCache(track, result)
        }
        result
    }

    private fun favoriteIds(): Set<String> =
        activity.getSharedPreferences("resonance_favorites", android.content.Context.MODE_PRIVATE)
            .getStringSet("ids", emptySet()).orEmpty()

    private fun applyFavorites(tracks: List<Track>): List<Track> {
        val ids = favoriteIds()
        if (ids.isEmpty()) return tracks
        return tracks.map { track -> if (track.id in ids && !track.isFavorite) track.copy(isFavorite = true) else track }
    }

    override suspend fun exportSyncPackage(playlistId: String?): SyncReport = withContext(Dispatchers.IO) {
        val allPlaylists = loadPlaylists()
        val allTracks = tracksWithPlaylistArtwork(loadLibrary(), allPlaylists)
        val selectedPlaylists = if (playlistId == null) allPlaylists else allPlaylists.filter { it.id == playlistId }
        val tracks = if (playlistId == null) {
            allTracks
        } else {
            val byId = allTracks.associateBy(Track::id)
            selectedPlaylists.flatMap(Playlist::tracks).map { track -> byId[track.id] ?: track }.distinctBy(Track::id)
        }
        require(tracks.isNotEmpty()) { "所选歌单没有可导出的本地音频" }
        val temporary = Files.createTempFile(activity.cacheDir.toPath(), "resonance-sync-", ".resonance")
        try {
            val exported = PlainSyncPackage().export(
                target = temporary,
                tracks = tracks,
                playlists = selectedPlaylists,
                openAudio = { track -> openTrackSource(track.sourceUri) },
                openArtwork = { track -> openArtworkSource(track) },
            )
            require(exported.tracks.isNotEmpty()) { "所选歌单中的本地音频均无法读取，请确认文件未被移动或重新授予读取权限" }
            val destination = saveToDownloads(temporary, syncPackageFileName(if (playlistId == null) null else selectedPlaylists.single().name))
            val skippedNote = if (exported.skippedTrackCount > 0) "（跳过 ${exported.skippedTrackCount} 首无法读取的离线条目）" else ""
            SyncReport(
                success = true,
                message = "已导出 ${exported.tracks.size} 首歌曲到 ${destination.directory}：${destination.fileName}$skippedNote",
                trackCount = exported.tracks.size,
                playlistCount = exported.playlists.size,
                exportedPackage = destination,
            )
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    override suspend fun openExportLocation(directory: String): Boolean = withContext(Dispatchers.Main) {
        if (Build.VERSION.SDK_INT < 29) return@withContext false
        openAndroidExportDirectory(activity, directory)
    }

    override suspend fun shareExportedPackage(uriOrPath: String): Boolean = withContext(Dispatchers.Main) {
        runCatching {
            val shareUri = when {
                uriOrPath.startsWith("content://") -> Uri.parse(uriOrPath)
                else -> return@runCatching false
            }
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, shareUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.startActivity(Intent.createChooser(send, "分享 Resonance 歌单文件"))
            true
        }.getOrDefault(false)
    }

    override suspend fun listLocalSyncPackages(): List<com.resonance.player.model.LocalSyncPackage> = withContext(Dispatchers.IO) {
        val result = mutableListOf<com.resonance.player.model.LocalSyncPackage>()
        if (Build.VERSION.SDK_INT >= 29) {
            val relativePath = "${Environment.DIRECTORY_DOWNLOADS}/Resonance/"
            val projection = arrayOf(
                MediaStore.Downloads._ID,
                MediaStore.Downloads.DISPLAY_NAME,
                MediaStore.Downloads.SIZE,
                MediaStore.Downloads.DATE_MODIFIED,
            )
            runCatching {
                activity.contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    "${MediaStore.Downloads.RELATIVE_PATH} = ? AND ${MediaStore.Downloads.IS_PENDING} = 0",
                    arrayOf(relativePath),
                    "${MediaStore.Downloads.DATE_MODIFIED} DESC",
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.SIZE)
                    val modCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DATE_MODIFIED)
                    while (cursor.moveToNext() && result.size < 30) {
                        val name = cursor.getString(nameCol).orEmpty()
                        if (!name.endsWith(".resonance", ignoreCase = true)) continue
                        val uri = ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cursor.getLong(idCol))
                        result += com.resonance.player.model.LocalSyncPackage(
                            fileName = name,
                            sizeBytes = cursor.getLong(sizeCol).coerceAtLeast(0L),
                            modifiedAtMs = cursor.getLong(modCol).coerceAtLeast(0L) * 1000L,
                            uriOrPath = uri.toString(),
                            directory = "内部存储 / Download / Resonance",
                        )
                    }
                }
            }
        } else {
            val directory = (activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: activity.filesDir)
                .toPath().resolve("Resonance")
            if (Files.isDirectory(directory)) {
                runCatching {
                    Files.list(directory).use { stream ->
                        stream.filter { Files.isRegularFile(it) && it.fileName.toString().endsWith(".resonance", ignoreCase = true) }
                            .sorted(compareByDescending<Path> { runCatching { Files.getLastModifiedTime(it).toMillis() }.getOrDefault(0L) })
                            .limit(30)
                            .forEach { file ->
                                result += com.resonance.player.model.LocalSyncPackage(
                                    fileName = file.fileName.toString(),
                                    sizeBytes = runCatching { Files.size(file) }.getOrDefault(0L),
                                    modifiedAtMs = runCatching { Files.getLastModifiedTime(file).toMillis() }.getOrDefault(0L),
                                    uriOrPath = file.toAbsolutePath().toString(),
                                    directory = directory.toAbsolutePath().toString(),
                                )
                            }
                    }
                }
            }
        }
        result
    }

    override suspend fun importSyncPackage(): SyncReport = withContext(Dispatchers.IO) {
        val sourceUri = pickSyncPackage() ?: return@withContext SyncReport(false, "已取消导入", cancelled = true)
        val sourceName = resolveDocumentDisplayName(sourceUri)
        importSyncPackageUri(sourceUri, sourceName)
    }

    override suspend fun importSyncPackageFrom(uriOrPath: String): SyncReport = withContext(Dispatchers.IO) {
        if (uriOrPath.startsWith("content://")) {
            val uri = Uri.parse(uriOrPath)
            importSyncPackageUri(uri, resolveDocumentDisplayName(uri))
        } else {
            val file = Paths.get(uriOrPath)
            importSyncPackageFile(file, file.fileName?.toString() ?: "歌单文件")
        }
    }

    private fun resolveDocumentDisplayName(uri: Uri): String {
        runCatching {
            DocumentFile.fromSingleUri(activity, uri)?.name?.takeIf(String::isNotBlank)?.let { return it }
        }
        runCatching {
            activity.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0)?.takeIf(String::isNotBlank)?.let { return it }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf(String::isNotBlank) ?: "歌单文件"
    }

    private suspend fun importSyncPackageUri(sourceUri: Uri, sourceName: String): SyncReport {
        val temporary = Files.createTempFile(activity.cacheDir.toPath(), "resonance-import-", ".resonance")
        val importContext = kotlin.coroutines.coroutineContext
        try {
            activity.contentResolver.openInputStream(sourceUri).use { input ->
                requireNotNull(input) { "无法读取所选歌单文件" }
                Files.newOutputStream(temporary).use { output ->
                    val buffer = ByteArray(256 * 1024)
                    var copied = 0L
                    while (true) {
                        importContext.ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        copied += count
                        require(copied <= 512L * 1024 * 1024 * 1024) { "歌单文件过大" }
                        if (copied % (4 * 1024 * 1024) < count) {
                            // Use statvfs via File.usableSpace instead of Files.getFileStore (blocked by Android SELinux/FUSE).
                            require(com.resonance.player.io.usableSpaceBytes(temporary) >= 16L * 1024 * 1024 + count) { "空间不足，无法暂存歌单文件" }
                        }
                        output.write(buffer, 0, count)
                    }
                }
            }
            return importSyncPackageFile(temporary, sourceName)
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    private suspend fun importSyncPackageFile(sourceFile: Path, sourceName: String): SyncReport {
        val importContext = kotlin.coroutines.coroutineContext
        val managed = (activity.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: activity.filesDir)
            .toPath().resolve("Resonance")
        val imported = synchronized(com.resonance.player.features.AndroidMusicAccess.lock(activity)) {
            val previousCache = cachedTracks
            try {
                PlainSyncPackage().import(sourceFile, managed, onCommit = { archive ->
                    val managedIndex = activity.filesDir.toPath().resolve("synced-library.properties")
                    val metadata = listOf(managedIndex, managedIndex.resolveSibling("${managedIndex.fileName}.bak"))
                    val normalizedTracks = archive.tracks.map { it.copy(sourceUri = Paths.get(it.sourceUri!!).toUri().toString()) }
                    val byId = normalizedTracks.associateBy(Track::id)
                    val normalizedPlaylists = archive.playlists.map { playlist ->
                        playlist.copy(tracks = playlist.tracks.map { byId[it.id] ?: it })
                    }
                    com.resonance.player.io.FileRollback.run(metadata) {
                        withPreferenceRollback(listOf("resonance_playlists", "resonance_playlists_backup").map {
                            activity.getSharedPreferences(it, Context.MODE_PRIVATE)
                        }) {
                            mergeSyncedTracks(normalizedTracks)
                            mergeSyncedPlaylists(normalizedPlaylists)
                        }
                    }
                }, checkCancelled = { importContext.ensureActive() })
            } catch (error: Throwable) { cachedTracks = previousCache; throw error }
        }
        return SyncReport(
            success = true,
            message = "已导入 $sourceName（${imported.tracks.size} 首歌曲 · ${imported.playlists.size} 个歌单）",
            trackCount = imported.tracks.size,
            playlistCount = imported.playlists.size,
        )
    }

    override suspend fun importMusic(convertToMp3: Boolean): ImportReport {
        if (convertToMp3) {
            val treeUri = pickMusicTree() ?: return ImportReport(emptyList())
            val control = com.resonance.player.io.ImportControl()
            check(currentImport.compareAndSet(null, control)) { "已有导入任务正在运行" }
            val report = try { withContext(Dispatchers.IO) { scanDocumentTree(treeUri) } }
                finally { currentImport.set(null); importProgress.value = null }

            withContext(Dispatchers.IO) { mergeSyncedTracks(report.tracks) }
            return report
        }
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        if (ActivityCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED) {
            if (!requestAudioPermission(permission)) {
                return ImportReport(emptyList(), warnings = listOf("未获得系统音频读取权限；请在系统设置中允许应用读取音频，或使用“选择文件夹”授权音乐目录"))
            }
        }
        val mediaTracks = withContext(Dispatchers.IO) { scanMediaStore() }
        val syncedTracks = withContext(Dispatchers.IO) { loadSyncedTracks() }
        val combined = (mediaTracks + syncedTracks).associateBy(Track::id).values.toList()
        cachedTracks = withContext(Dispatchers.IO) { applyFavorites(combined) }
        val warnings = if (cachedTracks.isEmpty()) {
            listOf("未在系统媒体库中扫描到音频；若音乐存放在下载目录、微信/QQ或特定文件夹，请点击“选择文件夹”授权扫描该目录")
        } else {
            emptyList()
        }
        return ImportReport(
            tracks = cachedTracks,
            warnings = warnings,
        )
    }

    override suspend fun deleteLocalTrack(track: Track): DeleteTrackReport = withContext(Dispatchers.IO) {
        val fileDeleted = try {
            val raw = track.sourceUri?.takeIf(String::isNotBlank)
            if (raw == null) false else {
                val uri = Uri.parse(raw)
                when (uri.scheme?.lowercase()) {
                    "content" -> {
                        val deleted = if (Build.VERSION.SDK_INT >= 29) deleteContentUriWithRecovery(uri, track) else deleteContentUri(uri)
                        check(deleted) { "文件删除未获确认或提供方拒绝删除" }
                        true
                    }
                    "file", null -> {
                        val path = if (uri.scheme == "file") Paths.get(requireNotNull(uri.path)) else Paths.get(raw)
                        val deleted = Files.deleteIfExists(path)
                        runCatching { activity.contentResolver.delete(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            "${MediaStore.Audio.Media.DATA} = ?", arrayOf(path.toAbsolutePath().toString())) }
                        deleted
                    }
                    else -> error("不支持删除该存储位置")
                }
            }
        } catch (error: Exception) {
            return@withContext DeleteTrackReport(false, false, "未能删除「${track.title}」，曲库记录已保留：${error.message.orEmpty()}")
        }
        try {
            synchronized(com.resonance.player.features.AndroidMusicAccess.lock(activity)) {
                saveSyncedTracks(loadSyncedTracks().filterNot { it.id == track.id })
                cachedTracks = cachedTracks.filterNot { it.id == track.id }
                savePlaylistsNow(loadPlaylistsNow().map { it.copy(tracks = it.tracks.filterNot { t -> t.id == track.id }) })
                val prefs = activity.getSharedPreferences("resonance_favorites", Context.MODE_PRIVATE)
                prefs.edit().putStringSet("ids", prefs.getStringSet("ids", emptySet()).orEmpty() - track.id).commitChecked("收藏更新失败")
            }
        } catch (error: Exception) {
            return@withContext DeleteTrackReport(false, fileDeleted, "音频处理后曲库更新失败：${error.message.orEmpty()}")
        }
        // Shared directory artwork and user-selected images are retained; no ownership inference.
        DeleteTrackReport(true, fileDeleted, if (fileDeleted) "已删除「${track.title}」的本地音频文件" else "音频已不存在，已移除曲库记录", setOf(track.id))
    }

    private fun hasReadableCoverImage(track: Track): Boolean {
        val value = track.artworkPath?.takeIf(String::isNotBlank) ?: return false
        return runCatching {
            when {
                value.startsWith("content://") -> {
                    activity.contentResolver.openInputStream(Uri.parse(value))?.use { stream ->
                        val probe = ByteArray(12)
                        stream.read(probe) >= 12
                    } ?: false
                }
                value.startsWith("https://") || value.startsWith("http://") -> true
                value.startsWith("file://") -> {
                    val path = runCatching { Paths.get(java.net.URI(value)) }.getOrElse { Paths.get(Uri.parse(value).path!!) }
                    Files.isRegularFile(path) && Files.size(path) >= 12
                }
                else -> {
                    val path = Paths.get(value)
                    Files.isRegularFile(path) && Files.size(path) >= 12
                }
            }
        }.getOrDefault(false)
    }

    private val enricher by lazy {
        com.resonance.player.enrich.MetadataEnricher(
            artworkDirectory = activity.filesDir.toPath().resolve("artwork"),
            lyricsRepository = lyricsRepository,
            deepSeekClient = deepSeekClient,
            hasReadableCover = ::hasReadableCoverImage,
        )
    }

    override suspend fun updateTracks(tracks: List<Track>): Unit = withContext(Dispatchers.IO) {
        if (tracks.isEmpty()) return@withContext
        synchronized(com.resonance.player.features.AndroidMusicAccess.lock(activity)) {
        val updatedById = tracks.associateBy(Track::id)
        // Upsert into synced-library.properties so MediaStore tracks also persist enriched covers & tags.
        val existingSynced = loadSyncedTracks()
        val synced = existingSynced.map { current -> updatedById[current.id] ?: current } +
            tracks.filter { updated -> existingSynced.none { it.id == updated.id } }
        saveSyncedTracks(synced)
        cachedTracks = cachedTracks.map { current -> updatedById[current.id] ?: current } +
            tracks.filter { updated -> cachedTracks.none { it.id == updated.id } }
        val playlists = loadPlaylistsNow().map { playlist ->
            playlist.copy(
                tracks = playlist.tracks.map { track ->
                    updatedById[track.id]?.let { u ->
                        track.copy(
                            title = u.title,
                            artist = u.artist,
                            album = u.album,
                            sourceUri = u.sourceUri,
                            artworkPath = u.artworkPath ?: track.artworkPath,
                            artworkSeed = if (u.artworkPath != null) u.artworkSeed else track.artworkSeed,
                        )
                    } ?: track
                }
            )
        }
        savePlaylistsNow(playlists)
        }
    }

    override suspend fun batchEnrichTracks(
        options: com.resonance.player.model.BatchEnrichOptions,
        tracks: List<Track>,
        onProgress: (com.resonance.player.model.BatchEnrichProgress) -> Unit,
    ): com.resonance.player.model.BatchEnrichReport = withContext(Dispatchers.IO) {
        val config = loadDeepSeekConfig()
        val customFolder = resolveLyricsFolder()
        val report = enricher.batchEnrich(options, tracks, config, customFolder, onProgress) { updated -> updateTracks(listOf(updated)) }
        if (report.updatedTracks.isNotEmpty()) {
            updateTracks(report.updatedTracks)
        }
        report
    }

    override suspend fun batchDeleteTracks(tracks: List<Track>): DeleteTrackReport = withContext(Dispatchers.IO) {
        val reports = tracks.distinctBy(Track::id).map { deleteLocalTrack(it) }
        val removed = reports.flatMap { it.removedTrackIds }.toSet()
        val failed = reports.filterNot { it.success }
        DeleteTrackReport(failed.isEmpty(), reports.any { it.fileDeleted },
            "已移除 ${removed.size} 首" + if (failed.isEmpty()) "" else "；${failed.size} 首未完成：" + failed.take(5).joinToString("；") { it.message },
            removed)
    }

    private suspend fun deleteContentUri(uri: Uri): Boolean {
        if (Build.VERSION.SDK_INT >= 30 && uri.authority?.contains("media", ignoreCase = true) == true) {
            val request = MediaStore.createDeleteRequest(activity.contentResolver, listOf(uri))
            val confirmed = requestDeleteConfirmation(request.intentSender)
            require(confirmed) { "已取消删除" }
            return true
        }
        val document = DocumentFile.fromSingleUri(activity, uri)
        if (document != null && document.canWrite()) {
            require(document.delete()) { "系统未能删除该音频" }
            return true
        }
        val deleted = activity.contentResolver.delete(uri, null, null)
        require(deleted > 0) { "系统未允许删除该音频；请重新授权文件夹后再试" }
        return true
    }

    @androidx.annotation.RequiresApi(29)
    private suspend fun deleteContentUriWithRecovery(uri: Uri, track: Track): Boolean = try {
        deleteContentUri(uri)
    } catch (recoverable: android.app.RecoverableSecurityException) {
        requestLegacyDeleteConfirmation(track, recoverable.userAction.actionIntent.intentSender)
    }

    private suspend fun requestDeleteConfirmation(intentSender: android.content.IntentSender): Boolean =
        suspendCancellableCoroutine { continuation ->
            check(pendingDeleteConfirmationResult == null) { "已有删除确认正在进行" }
            pendingDeleteConfirmationResult = { confirmed -> if (continuation.isActive) continuation.resume(confirmed) }
            continuation.invokeOnCancellation { pendingDeleteConfirmationResult = null }
            activity.runOnUiThread {
                requestDeleteConfirmation.launch(IntentSenderRequest.Builder(intentSender).build())
            }
        }

    private suspend fun requestLegacyDeleteConfirmation(track: Track, intentSender: android.content.IntentSender): Boolean =
        suspendCancellableCoroutine { continuation ->
            check(pendingDeleteConfirmationResult == null) { "已有删除确认正在进行" }
            pendingDeleteTrack = track
            pendingDeleteConfirmationResult = { confirmed -> if (continuation.isActive) continuation.resume(confirmed) }
            continuation.invokeOnCancellation {
                pendingDeleteTrack = null
                pendingDeleteConfirmationResult = null
            }
            activity.runOnUiThread {
                requestLegacyDeletePermission.launch(IntentSenderRequest.Builder(intentSender).build())
            }
        }

    private fun readCatalogTrack(
        preferences: android.content.SharedPreferences,
        playlistPrefix: String,
        trackIndex: Int,
        id: String,
    ): Track? {
        val prefix = "${playlistPrefix}catalog.$trackIndex."
        val title = preferences.getString(prefix + "title", null) ?: return null
        return Track(
            id = id,
            title = title,
            artist = preferences.getString(prefix + "artist", null) ?: "未知歌手",
            album = preferences.getString(prefix + "album", null) ?: "未知专辑",
            durationText = preferences.getString(prefix + "duration", null) ?: "0:00",
            artworkSeed = preferences.getInt(prefix + "seed", id.hashCode()),
            isFavorite = preferences.getBoolean(prefix + "favorite", false),
            artworkPath = preferences.getString(prefix + "artwork", null)?.takeIf(String::isNotBlank),
            mimeType = preferences.getString(prefix + "mime", null) ?: "application/vnd.resonance.catalog+audio",
        )
    }

    private fun writeCatalogTrack(
        editor: android.content.SharedPreferences.Editor,
        playlistPrefix: String,
        trackIndex: Int,
        track: Track,
    ) {
        val prefix = "${playlistPrefix}catalog.$trackIndex."
        editor.putString(prefix + "title", track.title)
        editor.putString(prefix + "artist", track.artist)
        editor.putString(prefix + "album", track.album)
        editor.putString(prefix + "duration", track.durationText)
        editor.putInt(prefix + "seed", track.artworkSeed)
        editor.putBoolean(prefix + "favorite", track.isFavorite)
        editor.putString(prefix + "artwork", track.artworkPath)
        editor.putString(prefix + "mime", track.mimeType)
    }

    override fun play(track: Track, queue: List<Track>, shuffle: Boolean, repeatMode: RepeatMode) {
        beginPlaybackRequest()
        stopAudioPreview()
        com.resonance.player.PlaybackService.sleepTimerStoppedAtEnd = false
        val uri = track.sourceUri ?: return
        if (Build.VERSION.SDK_INT >= 33 &&
            ActivityCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        withPlayer { activePlayer ->
            val playableQueue = queue.filter { it.sourceUri != null }
            val items = playableQueue.map(::mediaItemFor)
            val index = playableQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
            activePlayer.setMediaItems(items, index, 0L)
            applyPlaybackMode(activePlayer, shuffle, repeatMode)
            activePlayer.prepare()
            activePlayer.play()
        }
    }

    override fun syncQueue(queue: List<Track>, currentTrackId: String?) {
        withPlayer { controller ->
            val playable = queue.filter { it.sourceUri != null }
            if (playable.isEmpty()) {
                controller.pause()
                controller.clearMediaItems()
                return@withPlayer
            }
            val activeId = currentTrackId ?: controller.currentMediaItem?.mediaId
            if (activeId == null || controller.currentMediaItem?.mediaId != activeId) return@withPlayer
            if (playable.none { it.id == activeId }) return@withPlayer
            for ((index, track) in playable.withIndex()) {
                if (index < controller.mediaItemCount && controller.getMediaItemAt(index).mediaId == track.id) continue
                val existing = (index until controller.mediaItemCount).firstOrNull { controller.getMediaItemAt(it).mediaId == track.id }
                if (existing != null) controller.moveMediaItem(existing, index)
                else controller.addMediaItem(index, mediaItemFor(track))
            }
            if (controller.mediaItemCount > playable.size) {
                controller.removeMediaItems(playable.size, controller.mediaItemCount)
            }
        }
    }

    override fun setPlaying(isPlaying: Boolean) {
        if (!isPlaying) isBufferingEvents.tryEmit(false)
        if (isPlaying) stopAudioPreview()
        withPlayer { if (isPlaying) it.play() else it.pause() }
    }

    override fun setPlaybackMode(shuffle: Boolean, repeatMode: RepeatMode) {
        withPlayer { applyPlaybackMode(it, shuffle, repeatMode) }
    }

    override fun setVolume(volume: Float) {
        withPlayer { controller ->
            val args = android.os.Bundle().apply { putFloat("volume", volume.coerceIn(0f, 1f)) }
            sendAudioCommand(controller, com.resonance.player.AudioSessionCommands.VOLUME, args)
        }
    }

    private fun sendAudioCommand(controller: MediaController, action: String, args: android.os.Bundle) {
        if (disposed || !controller.isConnected) return
        val command = com.resonance.player.AudioSessionCommands.command(action)
        if (!controller.isSessionCommandAvailable(command)) {
            val snapshot = android.os.Bundle(args)
            pendingAudioCommands[action] = snapshot
            pendingAudioTimeouts.remove(action)?.cancel()
            pendingAudioTimeouts[action] = uiScope.launch {
                delay(5_000)
                if (!disposed && pendingAudioCommands[action] === snapshot) {
                    pendingAudioCommands.remove(action)
                    pendingAudioTimeouts.remove(action)
                    android.util.Log.w("ResonanceAudio", "Session command unavailable after timeout: $action")
                    errorEvents.tryEmit(PlaybackIssue("播放器尚未准备好接收此操作，请稍后重试", requestId = playbackRequest))
                }
            }
            return
        }
        pendingAudioCommands.remove(action)
        pendingAudioTimeouts.remove(action)?.cancel()
        val result = controller.sendCustomCommand(command, args)
        result.addListener({
            try {
                if (result.get().resultCode != androidx.media3.session.SessionResult.RESULT_SUCCESS)
                    android.util.Log.e("ResonanceAudio", "Audio command failed: $action")
            } catch (error: Exception) { android.util.Log.e("ResonanceAudio", "Audio command failed: $action", error) }
        }, ContextCompat.getMainExecutor(activity))
    }

    private fun flushAudioCommands(controller: MediaController) {
        if (disposed || player !== controller || !controller.isConnected) return
        pendingAudioCommands.toMap().forEach { (action, args) ->
            if (controller.isSessionCommandAvailable(com.resonance.player.AudioSessionCommands.command(action))) sendAudioCommand(controller, action, args)
        }
    }

    override fun setPlaybackSpeed(speed: Float) {
        withPlayer { it.setPlaybackSpeed(speed.coerceIn(0.25f, 3f)) }
    }

    override suspend fun saveLyricsOffset(track: Track, offsetMs: Long): com.resonance.player.model.Lyrics? = withContext(Dispatchers.IO) {
        lyricsRepository.updateOffset(track, offsetMs)
    }

    override suspend fun embedLyricsToAudioFile(track: Track, lyrics: com.resonance.player.model.Lyrics): Boolean {
        return false
    }

    override suspend fun editTrackMetadata(track: Track, newTitle: String, newArtist: String, newAlbum: String): Track = withContext(Dispatchers.IO) {
        val cleanTitle = newTitle.trim().ifBlank { track.title }
        val cleanArtist = newArtist.trim().ifBlank { track.artist }
        val cleanAlbum = newAlbum.trim().ifBlank { track.album }
        val updated = track.copy(
            title = cleanTitle,
            artist = cleanArtist,
            album = cleanAlbum,
        )
        cachedTracks = cachedTracks.map { if (it.id == track.id) updated else it }
        synchronized(com.resonance.player.features.AndroidMusicAccess.lock(activity)) {
            saveSyncedTracks((loadSyncedTracks().filterNot { it.id == updated.id } + updated))
        }
        val playlists = loadPlaylists()
        val updatedPlaylists = playlists.map { pl ->
            pl.copy(tracks = pl.tracks.map { if (it.id == track.id) updated else it })
        }
        savePlaylists(updatedPlaylists)
        updated
    }

    override fun seekTo(fraction: Float) {
        withPlayer { activePlayer ->
            val duration = activePlayer.duration
            if (duration > 0) activePlayer.seekTo((duration * fraction.coerceIn(0f, 1f)).toLong())
        }
    }

    override fun close() {
        // Application shutdown drains IO writers off-thread; Android controller and lifecycle
        // teardown still belongs to the Activity's main looper.
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            activity.runOnUiThread { close() }
            return
        }
        if (disposed) return
        disposed = true
        synchronized(pendingPlayerActions) { pendingPlayerActions.clear() }
        pendingAudioCommands.clear()
        pendingAudioTimeouts.values.forEach { it.cancel() }
        pendingAudioTimeouts.clear()
        stopAudioPreview()
        cancelVolumeCalibration()
        activity.lifecycle.removeObserver(foregroundObserver)
        pendingLocationPermission?.invoke(false)
        pendingLocationPermission = null
        pendingDocumentResult?.invoke(null)
        pendingDocumentResult = null
        pendingTreeResult?.invoke(null)
        pendingTreeResult = null
        pendingDocumentsResult?.invoke(emptyList())
        pendingDocumentsResult = null
        pendingAudioPermissionResult?.invoke(false)
        pendingAudioPermissionResult = null
        pendingNotificationPermissionResult?.invoke(false)
        pendingNotificationPermissionResult = null
        pendingDeleteConfirmationResult?.invoke(false)
        pendingDeleteConfirmationResult = null
        pendingDeleteTrack = null
        uiScope.cancel()
        player = null
        MediaController.releaseFuture(controllerFuture)
    }

    private fun mediaItemFor(track: Track): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.album)
            .apply { track.artworkPath?.let { setArtworkUri(Uri.parse(it)) } }
            .build()
        return MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(requireNotNull(track.sourceUri))
            .setMediaMetadata(metadata)
            .build()
    }

    private fun applyPlaybackMode(player: MediaController, shuffle: Boolean, repeatMode: RepeatMode) {
        player.shuffleModeEnabled = shuffle
        player.repeatMode = when (repeatMode) {
            RepeatMode.Off -> Player.REPEAT_MODE_OFF
            RepeatMode.All -> Player.REPEAT_MODE_ALL
            RepeatMode.One -> Player.REPEAT_MODE_ONE
        }
    }

    private fun withPlayer(action: (MediaController) -> Unit) {
        if (disposed) return
        val activePlayer = player
        if (activePlayer != null) {
            action(activePlayer)
        } else {
            synchronized(pendingPlayerActions) { pendingPlayerActions += action }
        }
    }

    private suspend fun pickSyncPackage(): Uri? = suspendCancellableCoroutine { continuation ->
        check(pendingDocumentResult == null) { "已有文件选择操作正在进行" }
        pendingDocumentResult = { uri -> if (continuation.isActive) continuation.resume(uri) }
        continuation.invokeOnCancellation { pendingDocumentResult = null }
        activity.runOnUiThread {
            // Several Android document providers label the custom .resonance
            // extension as */*; a narrow MIME filter made valid packages vanish.
            openSyncDocument.launch(arrayOf("application/octet-stream", "application/zip", "*/*"))
        }
    }

    private suspend fun requestAudioPermission(permission: String): Boolean = suspendCancellableCoroutine { continuation ->
        check(pendingAudioPermissionResult == null) { "已有权限请求正在进行" }
        pendingAudioPermissionResult = { granted -> if (continuation.isActive) continuation.resume(granted) }
        continuation.invokeOnCancellation { pendingAudioPermissionResult = null }
        activity.runOnUiThread { requestAudioPermission.launch(permission) }
    }

    private suspend fun pickMusicTree(): Uri? {
        val uri = suspendCancellableCoroutine { continuation ->
            check(pendingTreeResult == null) { "已有文件夹选择操作正在进行" }
            pendingTreeResult = { selected -> if (continuation.isActive) continuation.resume(selected) }
            continuation.invokeOnCancellation { pendingTreeResult = null }
            activity.runOnUiThread { openMusicTree.launch(null) }
        }
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { activity.contentResolver.takePersistableUriPermission(uri, flags) }
        }
        return uri
    }

    private suspend fun pickKgmaDocuments(): List<Uri> = suspendCancellableCoroutine { continuation ->
        check(pendingDocumentsResult == null) { "已有 KGMA 文件选择操作正在进行" }
        pendingDocumentsResult = { uris -> if (continuation.isActive) continuation.resume(uris) }
        continuation.invokeOnCancellation { pendingDocumentsResult = null }
        activity.runOnUiThread { openKgmaDocuments.launch(arrayOf("application/octet-stream", "audio/*", "*/*")) }
    }

    private fun convertSelectedKgmaDocuments(documents: List<Uri>): ImportReport {
        val tracks = mutableListOf<Track>()
        val warnings = mutableListOf<String>()
        var skipped = 0
        documents.distinct().forEachIndexed { index, uri ->
            val document = DocumentFile.fromSingleUri(activity, uri)
            val name = document?.name ?: uri.lastPathSegment ?: "KGMA 文件"
            runCatching {
                val readableDocument = requireNotNull(document) { "无法读取所选文件" }
                decryptKgmaMp3(readableDocument)
            }
                .onSuccess { converted ->
                    tracks += converted
                }
                .onFailure {
                    skipped++
                    if (warnings.size < 5) warnings += "转换失败 ${index + 1}/${documents.size} $name：${it.message.orEmpty()}"
                }
        }
        return ImportReport(
            tracks = tracks.sortedWith(compareBy(Track::artist, Track::title)),
            skippedCount = skipped,
            warnings = warnings,
        )
    }

    private fun scanDocumentTree(treeUri: Uri): ImportReport {
        val root = DocumentFile.fromTreeUri(activity, treeUri)
            ?: return ImportReport(emptyList(), warnings = listOf("无法读取所选文件夹"))
        val tracks = mutableListOf<Track>()
        val warnings = mutableListOf<String>()
        var skipped = 0
        val queue = ArrayDeque<DocumentFile>().apply { add(root) }
        val kgmaFiles = mutableListOf<DocumentFile>()
        val seenDocumentIds = hashSetOf<String>()
        var visited = 0
        val control = currentImport.get()
        while (queue.isNotEmpty() && control?.isCancelled != true) {
            if (visited % 50 == 0) importProgress.value = ImportProgress("扫描目录", completed = visited, detail = "已检查 $visited 项")
            val document = queue.removeFirst()
            require(++visited <= MAX_DOCUMENTS) { "文件夹中的项目过多，请选择更小的目录" }
            if (document.isDirectory) {
                runCatching(document::listFiles)
                    .onSuccess { queue.addAll(it) }
                    .onFailure { if (warnings.size < 5) warnings += "无法读取目录 ${document.name.orEmpty()}" }
                continue
            }
            if (!document.isFile) continue
            if (!seenDocumentIds.add(document.uri.toString())) continue
            val extension = document.name.orEmpty().substringAfterLast('.', "").lowercase()
            when (extension) {
                "mp3", "flac", "wav", "m4a", "aac", "ogg", "ape", "wma", "opus" -> runCatching { readAndroidTrack(document) }
                    .onSuccess(tracks::add)
                    .onFailure {
                        skipped++
                        if (warnings.size < 5) warnings += "无法读取 ${document.name}: ${it.message.orEmpty()}"
                    }
                "kgma", "kgm", "kgg" -> kgmaFiles += document
            }
        }
        for ((index, document) in kgmaFiles.withIndex()) {
            if (control?.isCancelled == true) break
            importProgress.value = ImportProgress("转换音频", document.name.orEmpty(), index, kgmaFiles.size, index.toFloat() / kgmaFiles.size.coerceAtLeast(1))
            runCatching { decryptKgmaMp3(document) }
                .onSuccess { converted ->
                    tracks += converted
                }
                .onFailure {
                    skipped++
                    if (control?.isCancelled == true) skipped--
                    else if (warnings.size < 5) warnings += "转换失败 ${index + 1}/${kgmaFiles.size} ${document.name}: ${it.message.orEmpty()}"
                }
        }
        return ImportReport(
            tracks = tracks.sortedWith(compareBy(Track::artist, Track::title)),
            skippedCount = skipped,
            warnings = warnings,
            cancelled = control?.isCancelled == true,
        )
    }

    private fun readAndroidTrack(document: DocumentFile): Track =
        readAndroidTrack(document.uri, document.name.orEmpty(), document.length(), document.lastModified())

    private fun readAndroidTrack(uri: Uri, name: String = "", size: Long = 0L, modified: Long = 0L): Track {
        val cleanName = name.ifBlank { uri.lastPathSegment?.substringAfterLast('/').orEmpty() }
        val id = md5Hex("${uri}:$size:$modified:$cleanName")
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(activity, uri)
            val rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.takeIf(String::isNotBlank)
            val rawArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() && it != "<unknown>" }
            val rawAlbum = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.takeIf { it.isNotBlank() && it != "<unknown>" }
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.coerceAtLeast(0) ?: 0

            var title = rawTitle
            var artist = rawArtist
            if (title == null || artist == null) {
                val cleanBaseName = cleanName.substringBeforeLast('.').trim()
                if (cleanBaseName.contains(" - ")) {
                    val parsedArtist = cleanBaseName.substringBefore(" - ").trim()
                    val parsedTitle = cleanBaseName.substringAfter(" - ").trim()
                    if (artist == null && parsedArtist.isNotBlank()) artist = parsedArtist
                    if (title == null && parsedTitle.isNotBlank()) title = parsedTitle
                } else if (title == null && cleanBaseName.isNotBlank()) {
                    title = cleanBaseName
                }
            }
            val finalTitle = title ?: "未知歌曲"
            val finalArtist = artist ?: "未知歌手"
            val finalAlbum = rawAlbum ?: "本地音乐"

            val artworkPath = retriever.embeddedPicture?.takeIf(ByteArray::isNotEmpty)?.let { bytes ->
                val directory = activity.filesDir.toPath().resolve("artwork")
                Files.createDirectories(directory)
                directory.resolve("$id.cover").also { Files.write(it, bytes) }.toString()
            }
            val seconds = durationMs / 1_000L
            return Track(
                id = id,
                title = finalTitle,
                artist = finalArtist,
                album = finalAlbum,
                durationText = "%d:%02d".format(seconds / 60, seconds % 60),
                artworkSeed = (id.hashCode()),
                sourceUri = uri.toString(),
                artworkPath = artworkPath,
                mimeType = if (uri.scheme == "file") "audio/mpeg" else activity.contentResolver.getType(uri).orEmpty().ifBlank { "audio/mpeg" },
            )
        } finally {
            retriever.release()
        }
    }

    private fun decryptKgmaMp3(document: DocumentFile): Track {
        require(!document.name.orEmpty().endsWith(".kgg", true)) { "Android 暂不支持 KGG 密钥库；请在 Windows 转换后导出歌单" }
        currentImport.get()?.check()
        val managed = (activity.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: activity.filesDir)
            .toPath().resolve("Resonance")
        Files.createDirectories(managed)
        val header = ByteArray(KGMA_MINIMUM_HEADER)
        activity.contentResolver.openInputStream(document.uri).use { input ->
            requireNotNull(input) { "无法读取 KGMA" }
            readFully(input, header)
        }
        require(header.copyOfRange(0, KgmaCipher.header.size).contentEquals(KgmaCipher.header)) { "不是有效的 KGMA 文件" }
        val audioOffset = KgmaCipher.littleEndianInt(header, 0x10)
        require(KgmaCipher.littleEndianInt(header, 0x14) == 3) { "仅支持 KGMA v3" }
        require(KgmaCipher.littleEndianInt(header, 0x18) == 1) { "仅支持 KGMA slot 1" }
        require(audioOffset >= KGMA_MINIMUM_HEADER) { "KGMA 音频偏移无效" }
        val boxes = KgmaCipher.createBoxes(header.copyOfRange(0x2c, 0x3c)) { value ->
            MessageDigest.getInstance("MD5").digest(value)
        }
        val temporary = Files.createTempFile(managed, ".kgma-", ".part")
        try {
            activity.contentResolver.openInputStream(document.uri).use { input ->
                requireNotNull(input) { "无法读取 KGMA" }
                skipFully(input, audioOffset.toLong())
                Files.newOutputStream(temporary).buffered().use { output ->
                    val buffer = ByteArray(256 * 1024)
                    var position = 0L
                    while (true) {
                        currentImport.get()?.check()
                        val read = input.read(buffer)
                        if (read < 0) break
                        KgmaCipher.decryptInPlace(buffer, read, position, boxes)
                        output.write(buffer, 0, read)
                        position += read
                        importProgress.value?.let { current ->
                            val totalBytes = (document.length() - audioOffset).coerceAtLeast(1)
                            importProgress.value = current.copy(stage = "解密音频", fraction = (current.completed + (position.toFloat() / totalBytes * 0.7f)) / current.total.coerceAtLeast(1), detail = "${position / 1024} / ${totalBytes / 1024} KB")
                        }
                    }
                }
            }
            val prefix = Files.newInputStream(temporary).use { it.readUpTo(16) }
            val nativeFormat = KgmaCipher.detectAudioFormat(prefix)
            require(nativeFormat != NativeAudioFormat.Unknown) { "KGMA 解密后不是可识别的音频格式" }
            val mp3Staging = if (nativeFormat == NativeAudioFormat.Mp3) {
                temporary
            } else {
                val output = Files.createTempFile(managed, ".kgma-transcode-", ".mp3")
                val latch = java.util.concurrent.CountDownLatch(1)
                val session = FFmpegKit.executeWithArgumentsAsync(
                    arrayOf(
                        "-hide_banner", "-loglevel", "error", "-nostdin", "-y",
                        "-i", temporary.toString(),
                        "-map", "0:a:0", "-map", "0:v?", "-map_metadata", "0",
                        "-c:a", "libmp3lame", "-b:a", "320k",
                        "-c:v", "copy", "-id3v2_version", "3", "-write_id3v1", "1",
                        "-f", "mp3", output.toString(),
                    ), { latch.countDown() },
                )
                conversionSession = session.sessionId
                try {
                    val deadline = System.nanoTime() + java.util.concurrent.TimeUnit.MINUTES.toNanos(10)
                    while (!latch.await(200, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                        currentImport.get()?.check()
                        check(System.nanoTime() < deadline) { "单曲转换超过 10 分钟，已停止" }
                    }
                    currentImport.get()?.check()
                } catch (error: Throwable) {
                    FFmpegKit.cancel(session.sessionId)
                    latch.await(5, java.util.concurrent.TimeUnit.SECONDS)
                    Files.deleteIfExists(output)
                    throw error
                } finally { conversionSession = null }

                if (!ReturnCode.isSuccess(session.returnCode) || !Files.isRegularFile(output)) {
                    Files.deleteIfExists(output)
                    error("FFmpeg 高音质转换失败：${session.failStackTrace.orEmpty().takeLast(300)}")
                }
                output
            }
            val id = sha256File(mp3Staging)
            val target = managed.resolve("$id.mp3")
            Files.move(mp3Staging, target, StandardCopyOption.REPLACE_EXISTING)
            return readAndroidTrack(Uri.fromFile(target.toFile()))
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    private fun readFully(input: java.io.InputStream, target: ByteArray) {
        var offset = 0
        while (offset < target.size) {
            val read = input.read(target, offset, target.size - offset)
            require(read >= 0) { "KGMA 文件头不完整" }
            offset += read
        }
    }

    private fun skipFully(input: java.io.InputStream, count: Long) {
        var remaining = count
        while (remaining > 0) {
            val skipped = input.skip(remaining)
            if (skipped > 0) remaining -= skipped
            else {
                require(input.read() >= 0) { "KGMA 音频数据不完整" }
                remaining--
            }
        }
    }

    private fun sha256File(path: Path): String {
        val digest = MessageDigest.getInstance("SHA-256")
        Files.newInputStream(path).buffered().use { input ->
            val buffer = ByteArray(256 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun saveToDownloads(source: Path, preferredName: String): ExportedPackage {
        if (Build.VERSION.SDK_INT >= 29) {
            val relativePath = "${Environment.DIRECTORY_DOWNLOADS}/Resonance/"
            val name = uniqueSyncPackageFileName(preferredName) { candidate ->
                activity.contentResolver.query(MediaStore.Downloads.EXTERNAL_CONTENT_URI, arrayOf(MediaStore.Downloads._ID),
                    "${MediaStore.Downloads.DISPLAY_NAME} = ? AND ${MediaStore.Downloads.RELATIVE_PATH} = ?",
                    arrayOf(candidate, relativePath), null).use { it?.moveToFirst() == true }
            }
            val values = android.content.ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream")
                put(MediaStore.Downloads.RELATIVE_PATH, relativePath)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = activity.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("无法创建下载文件")
            try {
                activity.contentResolver.openOutputStream(uri, "w").use { output ->
                    requireNotNull(output) { "无法写入下载文件" }
                    Files.newInputStream(source).use { it.copyTo(output) }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                activity.contentResolver.update(uri, values, null, null)
                val actualName = activity.contentResolver.query(uri, arrayOf(MediaStore.Downloads.DISPLAY_NAME), null, null, null).use { cursor ->
                    check(cursor != null && cursor.moveToFirst()) { "无法确认导出文件名" }
                    cursor.getString(0)
                }
                return ExportedPackage(actualName, "内部存储 / Download / Resonance", "打开所在目录", exportDirectoryUri().toString(), shareUri = uri.toString())
            } catch (error: Throwable) {
                activity.contentResolver.delete(uri, null, null)
                throw error
            }
        }

        val directory = (activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: activity.filesDir)
            .toPath().resolve("Resonance")
        Files.createDirectories(directory)
        val name = uniqueSyncPackageFileName(preferredName) { Files.exists(directory.resolve(it)) }
        Files.copy(source, directory.resolve(name))
        return ExportedPackage(name, directory.toAbsolutePath().toString())
    }

    private fun openTrackSource(value: String?): java.io.InputStream? = runCatching {
        value ?: return null
        when {
            value.startsWith("content://") -> activity.contentResolver.openInputStream(android.net.Uri.parse(value))
            value.startsWith("file://") -> {
                val path = runCatching { Paths.get(java.net.URI(value)) }.getOrElse { Paths.get(android.net.Uri.parse(value).path!!) }
                if (Files.isRegularFile(path)) Files.newInputStream(path) else null
            }
            else -> {
                val path = Paths.get(value)
                if (Files.isRegularFile(path)) Files.newInputStream(path) else null
            }
        }
    }.getOrNull()

    private fun openArtworkSource(track: Track): java.io.InputStream? = runCatching {
        val value = track.artworkPath
        if (!value.isNullOrBlank()) {
            if (value.startsWith("https://")) {
                val stream = runCatching {
                    java.net.URL(value).openConnection().apply {
                        connectTimeout = 8_000
                        readTimeout = 12_000
                    }.getInputStream().buffered()
                }.getOrNull()
                if (stream != null) return stream
            }
            if (value.startsWith("content://")) {
                val stream = runCatching {
                    activity.contentResolver.openInputStream(Uri.parse(value))
                }.getOrNull()
                if (stream != null) return stream
            } else {
                val uri = runCatching { Uri.parse(value) }.getOrNull()
                val path = if (uri?.scheme == "file") Paths.get(uri.path!!) else runCatching { Paths.get(value) }.getOrNull()
                if (path != null && Files.isRegularFile(path)) {
                    val stream = runCatching { Files.newInputStream(path) }.getOrNull()
                    if (stream != null) return stream
                }
            }
        }
        extractEmbeddedArtworkStream(track.sourceUri)
    }.getOrNull()

    private fun extractEmbeddedArtworkStream(sourceUri: String?): java.io.InputStream? = runCatching {
        sourceUri ?: return null
        android.media.MediaMetadataRetriever().let { retriever ->
            try {
                if (sourceUri.startsWith("content://")) {
                    retriever.setDataSource(activity, Uri.parse(sourceUri))
                } else {
                    retriever.setDataSource(sourceUri)
                }
                retriever.embeddedPicture?.takeIf { it.isNotEmpty() }?.let { java.io.ByteArrayInputStream(it) }
            } finally {
                retriever.release()
            }
        }
    }.getOrNull()

    private fun loadSyncedTracks(): List<Track> = com.resonance.player.features.AndroidMusicAccess.readManaged(activity)

    private fun contentUriExists(uri: Uri): Boolean = runCatching {
        activity.contentResolver.openFileDescriptor(uri, "r")?.use { true } ?: false
    }.getOrDefault(false)

    private fun saveSyncedTracks(tracks: List<Track>) = com.resonance.player.features.AndroidMusicAccess.writeManaged(activity, tracks)

    @Synchronized
    private fun mergeSyncedTracks(tracks: List<Track>): List<Track> {
        val merged = (loadSyncedTracks() + tracks).associateBy(Track::id).values.toList()
        saveSyncedTracks(merged)
        cachedTracks = (cachedTracks + merged).associateBy(Track::id).values.toList()
        return merged
    }

    @Synchronized
    private fun mergeSyncedPlaylists(playlists: List<Playlist>) {
        savePlaylistsNow((loadPlaylistsNow() + playlists).associateBy(Playlist::id).values.toList())
    }

    private fun scanMediaStore(): List<Track> {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_MODIFIED,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME,
        )
        val selection = buildString {
            append("(")
            append("${MediaStore.Audio.Media.IS_MUSIC} != 0")
            append(" OR ${MediaStore.Audio.Media.MIME_TYPE} LIKE 'audio/%'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.mp3'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.flac'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.wav'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.m4a'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.aac'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.ogg'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.ape'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.wma'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.opus'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.kgma'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.kgm'")
            append(" OR ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE '%.kgg'")
            append(")")
            append(" AND (${MediaStore.Audio.Media.SIZE} >= 50000 OR ${MediaStore.Audio.Media.DURATION} >= 5000)")
        }

        val tracks = mutableListOf<Track>()
        activity.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC",
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val modifiedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
            val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val displayNameColumn = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val durationMs = cursor.getLong(durationColumn).coerceAtLeast(0)
                val size = cursor.getLong(sizeColumn)
                val modified = cursor.getLong(modifiedColumn)
                val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                val stableId = md5Hex("android-media-$id:$size:$modified")
                val albumArtwork = ContentUris.withAppendedId(ALBUM_ART_URI, albumId).toString()
                AndroidArtworkResolver.audioArtwork[albumArtwork] = uri.toString()

                val rawDisplayName = if (displayNameColumn >= 0) cursor.getString(displayNameColumn).orEmpty() else ""
                val rawTitle = cursor.getString(titleColumn)?.takeIf(String::isNotBlank)
                val rawArtist = cursor.getString(artistColumn)?.takeIf { it.isNotBlank() && it != "<unknown>" && it != "未知艺术家" }
                val rawAlbum = cursor.getString(albumColumn)?.takeIf { it.isNotBlank() && it != "<unknown>" && it != "未知唱片" }

                var title = rawTitle
                var artist = rawArtist

                if (title == null || title == rawDisplayName || artist == null) {
                    val cleanBaseName = rawDisplayName.substringBeforeLast('.').trim()
                    if (cleanBaseName.contains(" - ")) {
                        val parsedArtist = cleanBaseName.substringBefore(" - ").trim()
                        val parsedTitle = cleanBaseName.substringAfter(" - ").trim()
                        if (artist == null && parsedArtist.isNotBlank()) artist = parsedArtist
                        if ((title == null || title == rawDisplayName) && parsedTitle.isNotBlank()) title = parsedTitle
                    } else if (title == null && cleanBaseName.isNotBlank()) {
                        title = cleanBaseName
                    }
                }

                val finalTitle = title ?: "未知歌曲"
                val finalArtist = artist ?: "未知歌手"
                val finalAlbum = rawAlbum ?: "本地音乐"
                val seconds = durationMs / 1_000L

                tracks += Track(
                    id = stableId,
                    title = finalTitle,
                    artist = finalArtist,
                    album = finalAlbum,
                    durationText = "%d:%02d".format(seconds / 60, seconds % 60),
                    artworkSeed = id.toInt(),
                    sourceUri = uri.toString(),
                    artworkPath = albumArtwork,
                    mimeType = cursor.getString(mimeColumn)?.takeIf(String::isNotBlank) ?: "audio/mpeg",
                )
            }
        }
        return tracks
    }

    private fun md5(value: ByteArray): ByteArray = MessageDigest.getInstance("MD5").digest(value)
    private fun md5Hex(value: String): String = md5(value.toByteArray(StandardCharsets.UTF_8)).toHex()
    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private companion object {
        const val MAX_DOCUMENTS = 100_000
        const val KGMA_MINIMUM_HEADER = 0x3c
        val ALBUM_ART_URI = android.net.Uri.parse("content://media/external/audio/albumart")
    }
}

internal object AndroidArtworkResolver {
    lateinit var application: android.app.Application
    val audioArtwork = java.util.concurrent.ConcurrentHashMap<String, String>()
}

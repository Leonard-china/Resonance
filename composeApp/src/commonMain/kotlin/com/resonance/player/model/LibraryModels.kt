package com.resonance.player.model

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationText: String,
    val artworkSeed: Int,
    val isFavorite: Boolean = false,
    val sourceUri: String? = null,
    val artworkPath: String? = null,
    val mimeType: String = "audio/mpeg",
) {
    val isMissingCover: Boolean
        get() = artworkPath.isNullOrBlank()

    val isMissingArtist: Boolean
        get() = artist.isBlank() || artist.trim() in setOf("未知歌手", "未知艺术家", "未知", "Unknown", "Unknown Artist")

    val isMissingAlbum: Boolean
        get() = album.isBlank() || album.trim() in setOf("未知专辑", "本地音乐", "未知", "Unknown", "Unknown Album")

    val isMissingAnyMetadata: Boolean
        get() = isMissingCover || isMissingArtist || isMissingAlbum
}

data class ImportReport(
    val tracks: List<Track>,
    val skippedCount: Int = 0,
    val warnings: List<String> = emptyList(),
    val cancelled: Boolean = false,
    /** Playlists restored from archives during this import; not a persisted report. */
    val playlists: List<Playlist> = emptyList(),
    val importedPackageCount: Int = 0,
)

data class DeleteTrackReport(
    val success: Boolean,
    val fileDeleted: Boolean,
    val message: String,
    /** Catalog entries actually removed, including a successful subset of a batch. Not persisted. */
    val removedTrackIds: Set<String> = emptySet(),
)

data class SyncReport(
    val success: Boolean,
    val message: String,
    val trackCount: Int = 0,
    val playlistCount: Int = 0,
    val exportedPackage: ExportedPackage? = null,
    val cancelled: Boolean = false,
)

/** Transient export result; never persisted into the archive or library. */
data class ExportedPackage(
    val fileName: String,
    val directory: String,
    val openLocationLabel: String? = null,
    val locationUri: String? = null,
    val shareUri: String? = null,
)

/** Transient entry describing an already-exported local `.resonance` archive discovered in the export folder. */
data class LocalSyncPackage(
    val fileName: String,
    val sizeBytes: Long,
    val modifiedAtMs: Long,
    val uriOrPath: String,
    val directory: String,
)

data class Playlist(
    val id: String,
    val name: String,
    val subtitle: String,
    val tracks: List<Track>,
    val artworkSeed: Int,
)

enum class LibraryDestination {
    Library,
    Discover,
    Playing,
    Profile,
    Import,
    PlaylistArchive,
    Assistant,
    Tasks,
    Sources,
    Storage,
    Recommendations,
    RecommendationHistory,
    SmartManager,
    TasteRadar,
    AudioHelp,
    About,
    Tutorial,
    Together,
    Settings,
}

enum class RepeatMode {
    Off,
    All,
    One,
}

enum class PlaybackPlayMode(val label: String) {
    ListLoop("列表循环"),
    Shuffle("随机播放"),
    RepeatOne("单曲循环"),
}

data class PlaybackModePreference(
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
)

fun currentPlaybackPlayMode(shuffleEnabled: Boolean, repeatMode: RepeatMode): PlaybackPlayMode = when {
    shuffleEnabled -> PlaybackPlayMode.Shuffle
    repeatMode == RepeatMode.One -> PlaybackPlayMode.RepeatOne
    else -> PlaybackPlayMode.ListLoop
}

fun nextPlaybackMode(shuffleEnabled: Boolean, repeatMode: RepeatMode): PlaybackModePreference = when (currentPlaybackPlayMode(shuffleEnabled, repeatMode)) {
    PlaybackPlayMode.ListLoop -> PlaybackModePreference(shuffleEnabled = true, repeatMode = RepeatMode.All)
    PlaybackPlayMode.Shuffle -> PlaybackModePreference(shuffleEnabled = false, repeatMode = RepeatMode.One)
    PlaybackPlayMode.RepeatOne -> PlaybackModePreference(shuffleEnabled = false, repeatMode = RepeatMode.All)
}

/** Shared next/previous selection: in shuffle mode both next and previous pick a random different track. */
fun resolveSkipTrackIndex(
    size: Int,
    currentIndex: Int,
    direction: Int,
    shuffleEnabled: Boolean,
    random: kotlin.random.Random = kotlin.random.Random.Default,
): Int {
    if (size <= 0) return -1
    val safeCurrent = currentIndex.coerceIn(0, size - 1)
    if (size == 1) return 0
    if (shuffleEnabled) {
        val pick = random.nextInt(size - 1)
        return if (pick >= safeCurrent) pick + 1 else pick
    }
    val step = if (direction >= 0) 1 else -1
    return (safeCurrent + step).mod(size)
}

enum class ThemeMode {
    Dark,
    Light,
    System,
}

enum class TrackSortOption(val label: String) {
    Default("默认排序"),
    Title("歌名 (A-Z)"),
    Artist("歌手 (A-Z)"),
    Album("专辑 (A-Z)"),
    DurationAsc("时长 (短到长)"),
    DurationDesc("时长 (长到短)"),
}

enum class TrackFilterOption(val label: String) {
    All("全部"),
    Lossless("无损 FLAC"),
    HighQuality("高品质 320K"),
    MissingCover("缺少封面"),
    MissingLyrics("缺少歌词"),
    MissingMetadata("缺少歌手/专辑"),
}

enum class SleepTimerOption(val label: String, val minutes: Int?) {
    Off("关闭定时", null),
    Min15("15 分钟", 15),
    Min30("30 分钟", 30),
    Min45("45 分钟", 45),
    Min60("60 分钟", 60),
    EndOfTrack("播完当前歌曲停止", null),
}

data class SleepTimerState(val option: SleepTimerOption = SleepTimerOption.Off, val remainingSeconds: Int? = null)

data class CalibrationStatus(
    val isActive: Boolean = false,
    val trackId: String? = null,
    val baseVolume: Int = 0,
    val currentVolume: Int = 0,
    val maxVolume: Int = 15,
    val deltaDb: Float = 0.0f,
)

data class PlayerState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isPreparing: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val progress: Float = 0f,
    val positionMs: Long? = null,
    val volume: Float = 1.0f,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerOption: SleepTimerOption = SleepTimerOption.Off,
    val sleepTimerRemainingSeconds: Int? = null,
    val trackGainDb: Float = 0.0f,
    val autoLoudnessEnabled: Boolean = true,
    val calibrationStatus: CalibrationStatus = CalibrationStatus(),
    val isCurrentTrackCalibrated: Boolean = false,
    val audioEffectPreset: AudioEffectPreset = AudioEffectPreset.Off,
) {
    val isLoading: Boolean get() = isPreparing || isBuffering
}

data class LyricLine(
    val timestampMs: Long?,
    val text: String,
    val translation: String? = null,
)

data class Lyrics(
    val trackId: String,
    val lines: List<LyricLine>,
    val synchronized: Boolean,
    val instrumental: Boolean,
    val source: String,
    val fromCache: Boolean = false,
    val offsetMs: Long = 0L,
    val translationLanguage: String? = null,
)

sealed interface LyricsFetchResult {
    data class Found(val lyrics: Lyrics) : LyricsFetchResult
    data class Unavailable(val message: String, val retryable: Boolean) : LyricsFetchResult
}

sealed interface LyricsUiState {
    data object Idle : LyricsUiState
    data object Loading : LyricsUiState
    data class Ready(val lyrics: Lyrics) : LyricsUiState
    data class Unavailable(val message: String, val retryable: Boolean) : LyricsUiState
}

fun durationTextToSeconds(text: String): Int {
    val parts = text.trim().split(':').map { it.toIntOrNull() ?: return 0 }
    return when (parts.size) {
        3 -> parts[0] * 3_600 + parts[1] * 60 + parts[2]
        2 -> parts[0] * 60 + parts[1]
        1 -> parts[0]
        else -> 0
    }.coerceAtLeast(0)
}

data class BatchEnrichOptions(
    val enrichCover: Boolean = true,
    val enrichLyrics: Boolean = true,
    val enrichArtistAndAlbum: Boolean = true,
    val useAiFallback: Boolean = true,
    val forceRefresh: Boolean = false,
)

data class BatchEnrichProgress(
    val current: Int,
    val total: Int,
    val currentTrack: Track,
    val statusText: String,
)

data class BatchEnrichReport(
    val totalProcessed: Int,
    val coversEnriched: Int,
    val lyricsEnriched: Int,
    val metadataEnriched: Int,
    val aiCallsCount: Int,
    val updatedTracks: List<Track>,
    val message: String,
)

fun filterAndSortTracks(
    tracks: List<Track>,
    sortOption: TrackSortOption = TrackSortOption.Default,
    filterOption: TrackFilterOption = TrackFilterOption.All,
    filterQuery: String = "",
): List<Track> {
    var result = tracks
    if (filterQuery.isNotBlank()) {
        val q = filterQuery.trim().lowercase()
        result = result.filter {
            it.title.lowercase().contains(q) ||
            it.artist.lowercase().contains(q) ||
            it.album.lowercase().contains(q)
        }
    }
    result = when (filterOption) {
        TrackFilterOption.All -> result
        TrackFilterOption.Lossless -> result.filter { it.mimeType.contains("flac", ignoreCase = true) || it.title.endsWith(".flac", ignoreCase = true) }
        TrackFilterOption.HighQuality -> result.filter { !it.mimeType.contains("flac", ignoreCase = true) && !it.title.endsWith(".flac", ignoreCase = true) }
        TrackFilterOption.MissingCover -> result.filter { it.isMissingCover }
        TrackFilterOption.MissingLyrics -> result
        TrackFilterOption.MissingMetadata -> result.filter { it.isMissingArtist || it.isMissingAlbum }
    }
    return when (sortOption) {
        TrackSortOption.Default -> result
        TrackSortOption.Title -> result.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
        TrackSortOption.Artist -> result.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.artist.ifBlank { "zzz" } })
        TrackSortOption.Album -> result.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.album.ifBlank { "zzz" } })
        TrackSortOption.DurationAsc -> result.sortedBy { durationTextToSeconds(it.durationText) }
        TrackSortOption.DurationDesc -> result.sortedByDescending { durationTextToSeconds(it.durationText) }
    }
}

fun buildPlayNextQueue(currentQueue: List<Track>, currentTrack: Track?, nextTrack: Track): List<Track> {
    if (nextTrack.sourceUri == null) return currentQueue
    if (currentTrack?.id == nextTrack.id) return currentQueue
    val list = currentQueue.filterNot { it.id == nextTrack.id }.toMutableList()
    val currentIndex = currentTrack?.let { curr -> list.indexOfFirst { it.id == curr.id } } ?: -1
    val insertIndex = if (currentIndex >= 0) currentIndex + 1 else 0
    list.add(insertIndex.coerceIn(0, list.size), nextTrack)
    return list
}

fun buildRemoveFromQueue(currentQueue: List<Track>, trackToRemove: Track): List<Track> {
    return currentQueue.filterNot { it.id == trackToRemove.id }
}

fun buildReorderedQueue(currentQueue: List<Track>, fromIndex: Int, toIndex: Int): List<Track> {
    if (fromIndex !in currentQueue.indices || toIndex !in currentQueue.indices) return currentQueue
    val list = currentQueue.toMutableList()
    val item = list.removeAt(fromIndex)
    list.add(toIndex, item)
    return list
}


package com.resonance.player.ui
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode as AnimationRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import com.resonance.player.design.ResonanceMotionTokens
import com.resonance.player.ui.common.SoftMiniPlayButton
import com.resonance.player.ui.common.SoftMiniSkipButton
import com.resonance.player.ui.common.SoftNeumorphicTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.resonance.player.model.DeepSeekConfig
import com.resonance.player.model.DeepSeekTestResult
import com.resonance.player.model.TrackFilterOption
import com.resonance.player.model.TrackSortOption
import com.resonance.player.platform.ResonanceBackHandler
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Slider
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.resonance.player.design.ResonanceColors
import com.resonance.player.design.ResonanceSpacing
import com.resonance.player.design.atelierCard
import com.resonance.player.design.GalleryArtworkMount
import com.resonance.player.design.rememberAlbumAtmosphere
import com.resonance.player.design.GenerativeAlbumSleeve
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material3.VerticalDivider
import com.resonance.player.design.glassControlSurface
import com.resonance.player.design.FrostedBackdrop
import com.resonance.player.design.MusicStageBackdrop
import com.resonance.player.design.musicSleevePerspective
import com.resonance.player.design.LocalReducedMotion
import com.resonance.player.design.LocalAppForeground
import com.resonance.player.design.LocalAppearance
import com.resonance.player.design.LocalGlassState
import com.resonance.player.design.resonanceSpring
import com.resonance.player.design.motionDuration
import dev.chrisbanes.haze.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import com.resonance.player.design.ResonanceShapes
import com.resonance.player.design.resonanceGlass
import com.resonance.player.design.GalleryTokens
import com.resonance.player.design.galleryPlinth
import com.resonance.player.design.galleryShadow
import com.resonance.player.design.resonancePressable
import com.resonance.player.design.liquidButtonPull
import com.resonance.player.design.liquidGlassSurface
import com.resonance.player.design.liquidIndicator
import com.resonance.player.design.liquidIndicatorDrag
import com.resonance.player.design.rememberLiquidIndicatorState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.resonance.player.ui.common.FluidAmbientCanvas
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.sin
import com.resonance.player.model.APP_VERSION
import com.resonance.player.model.LibraryDestination
import com.resonance.player.model.LyricsUiState
import com.resonance.player.model.PlayerState
import com.resonance.player.model.Playlist
import com.resonance.player.model.RepeatMode
import com.resonance.player.model.ThemeMode
import com.resonance.player.model.Track
import com.resonance.player.platform.decodeArtwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import com.resonance.player.tutorial.TutorialTarget
import com.resonance.player.tutorial.TutorialCompletion
import com.resonance.player.util.LibrarySearchIndex

private enum class WindowClass { Compact, Medium, Expanded }
private enum class LibraryTab(val label: String) { Tracks("歌曲"), Playlists("歌单"), Albums("专辑"), Artists("歌手") }

private sealed interface LibraryDetail {
    data object Favorites : LibraryDetail
    data class PlaylistDetail(val playlistId: String) : LibraryDetail
    data class AlbumDetail(val album: String) : LibraryDetail
    data class ArtistDetail(val artist: String) : LibraryDetail
}

private data class DestinationItem(
    val destination: LibraryDestination,
    val label: String,
    val icon: ImageVector,
)

private val destinationItems = listOf(
    DestinationItem(LibraryDestination.Library, "音乐库", Icons.Default.LibraryMusic),
    DestinationItem(LibraryDestination.Assistant, "音乐助手", Icons.Default.AutoAwesome),
    DestinationItem(LibraryDestination.Together, "一起听", Icons.Default.Headphones),
    DestinationItem(LibraryDestination.Profile, "工具", Icons.Default.GridView),
)

private val primaryDestinations = destinationItems.map { it.destination }

private const val MotionQuick = 160
private const val MotionStandard = 280

@Composable
fun LibraryShell(
    destination: LibraryDestination,
    onDestinationChange: (LibraryDestination) -> Unit,
    playlists: List<Playlist>,
    libraryTracks: List<Track>,
    playerState: PlayerState,
    playbackQueue: List<Track>,
    lyricsState: LyricsUiState,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCyclePlaybackMode: (() -> Unit)? = null,
    onSeek: (Float) -> Unit,
    onTrackSelected: (Track, List<Track>?) -> Unit = { _, _ -> },
    onToggleShufflePlay: ((List<Track>) -> Unit)? = null,
    selectedPlaylistId: String?,
    userPlaylists: List<Playlist>,
    onPlaylistSelected: (String) -> Unit,
    onPlaylistMembershipChange: (Track, String, Boolean) -> Unit,
    onRenamePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onDeleteLocalTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onRefreshLyrics: () -> Unit,
    onRequestAiLyrics: () -> Unit = onRefreshLyrics,
    libraryLocation: String,
    onCreatePlaylist: () -> Unit,
    onImport: (Boolean) -> Unit,
    onExportSync: () -> Unit,
    onImportSync: () -> Unit,
    onQuickExportPlaylist: ((String?) -> Unit)? = null,
    onQuickImportSyncPackage: ((String) -> Unit)? = null,
    onExitPreview: () -> Unit,
    previewMode: Boolean,
    themeMode: ThemeMode = ThemeMode.Dark,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    deepSeekConfig: DeepSeekConfig = DeepSeekConfig(),
    onSaveDeepSeekConfig: (DeepSeekConfig) -> Unit = {},
    onTestDeepSeek: suspend (DeepSeekConfig) -> DeepSeekTestResult = { DeepSeekTestResult(false, "") },
    customLyricsFolder: String? = null,
    onSaveCustomLyricsFolder: (String?) -> Unit = {},
    onOpenBatchEnrich: (List<Track>) -> Unit = {},
    onBatchDelete: (List<Track>) -> Unit = {},
    onBatchAddToPlaylist: (List<Track>, String) -> Unit = { _, _ -> },
    onVolumeChange: (Float) -> Unit = {},
    onSpeedChange: (Float) -> Unit = {},
    onTrackGainChange: (Float) -> Unit = {},
    onToggleAutoLoudness: () -> Unit = {},
    onStartCalibration: () -> Unit = {},
    onFinishCalibration: () -> Unit = {},
    onCancelCalibration: () -> Unit = {},
    onResetCalibration: () -> Unit = {},
    onOpenSleepTimer: (() -> Unit)? = null,
    onAdjustLyricsOffset: (Long) -> Unit = {},
    onEmbedLyrics: (Track) -> Unit = {},
    onToggleFloatingLyrics: (() -> Unit)? = null,
    floatingLyricsEnabled: Boolean = false,
    onEditTrack: (track: Track, newTitle: String, newArtist: String, newAlbum: String, embedLyrics: Boolean) -> Unit = { _, _, _, _, _ -> },
    onAudioEffectPresetChange: (com.resonance.player.model.AudioEffectPreset) -> Unit = {},
    onPlayNext: (Track) -> Unit = {},
    onRemoveFromQueue: (Track) -> Unit = {},
    onClearQueue: () -> Unit = {},
    onMoveInQueueOrder: (Int, Int) -> Unit = { _, _ -> },
    message: String?,
    operationInProgress: Boolean,
) {
    var sidebarDetail by remember { mutableStateOf<LibraryDetail?>(null) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(destination) { if (destination != LibraryDestination.Playing) showNowPlaying = false }
    var trackPendingEdit by remember { mutableStateOf<Track?>(null) }
    val tutorial = LocalTutorial.current
    var wasTeaching by remember { mutableStateOf(false) }
    LaunchedEffect(tutorial?.locationRequest, tutorial?.activeChapterId, playerState.currentTrack?.id) {
        if (tutorial?.step != null) {
            wasTeaching = true
            showNowPlaying = tutorial.step?.destination == LibraryDestination.Playing && playerState.currentTrack != null
        } else if (wasTeaching) {
            showNowPlaying = false
            wasTeaching = false
        }
    }
    LaunchedEffect(showNowPlaying) {
        if (showNowPlaying) tutorial?.event(TutorialCompletion.PlayerOpened)
    }

    val handleDestination: (LibraryDestination) -> Unit = { target ->
        if (target == LibraryDestination.Playing && playerState.currentTrack != null) {
            showNowPlaying = true
        } else {
            onDestinationChange(target)
        }
    }

    if (destination == LibraryDestination.Tutorial) {
        ResonanceBackHandler(enabled = true) { onDestinationChange(LibraryDestination.Settings) }
    } else if (destination == LibraryDestination.AudioHelp) {
        ResonanceBackHandler(enabled = true) { onDestinationChange(LibraryDestination.Settings) }
    } else if (destination in listOf(LibraryDestination.Import, LibraryDestination.PlaylistArchive, LibraryDestination.Settings, LibraryDestination.About)) {
        ResonanceBackHandler(enabled = true) { onDestinationChange(LibraryDestination.Profile) }
    } else if (destination != LibraryDestination.Library) {
        ResonanceBackHandler(enabled = true) { onDestinationChange(LibraryDestination.Library) }
    }
    ResonanceBackHandler(enabled = showNowPlaying) { showNowPlaying = false }

    val glassState = LocalGlassState.current ?: rememberHazeState()
    val toolbarBack = remember { com.resonance.player.platform.UiBackDispatcher() }
    CompositionLocalProvider(LocalGlassState provides glassState,
        com.resonance.player.platform.LocalUiBackDispatcher provides toolbarBack) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ResonanceColors.Canvas)) {
        FrostedBackdrop(playerState.currentTrack,
            modifier = Modifier.matchParentSize().hazeSource(glassState))

        val shortWindow = maxHeight < 480.dp && maxWidth >= 480.dp
        val windowClass = when {
            shortWindow -> WindowClass.Medium
            maxWidth < 720.dp -> WindowClass.Compact
            maxWidth < 1100.dp -> WindowClass.Medium
            else -> WindowClass.Expanded
        }

        val sharedContent: @Composable (Boolean) -> Unit = { compact ->
            Column(Modifier.fillMaxSize()) {
                if (!compact) DesktopTopbar(destination, handleDestination)
                Box(Modifier.weight(1f)) {
            DestinationContent(
                destination = destination,
                onDestinationChange = handleDestination,
                playlists = playlists,
                libraryTracks = libraryTracks,
                playerState = playerState,
                onTrackSelected = onTrackSelected,
                onToggleShuffle = onToggleShuffle,
                onToggleShufflePlay = onToggleShufflePlay,
                selectedPlaylistId = selectedPlaylistId,
                requestedDetail = sidebarDetail,
                onDetailRequestConsumed = { sidebarDetail = null },
                userPlaylists = userPlaylists,
                onPlaylistSelected = onPlaylistSelected,
                onPlaylistMembershipChange = onPlaylistMembershipChange,
                onRenamePlaylist = onRenamePlaylist,
                onDeletePlaylist = onDeletePlaylist,
                onDeleteLocalTrack = onDeleteLocalTrack,
                onToggleFavorite = onToggleFavorite,
                libraryLocation = libraryLocation,
                onCreatePlaylist = onCreatePlaylist,
                onImport = onImport,
                onExportSync = onExportSync,
                onImportSync = onImportSync,
                onQuickExportPlaylist = onQuickExportPlaylist,
                onQuickImportSyncPackage = onQuickImportSyncPackage,
                onExitPreview = onExitPreview,
                previewMode = previewMode,
                compact = compact,
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                deepSeekConfig = deepSeekConfig,
                onSaveDeepSeekConfig = onSaveDeepSeekConfig,
                onTestDeepSeek = onTestDeepSeek,
                customLyricsFolder = customLyricsFolder,
                onSaveCustomLyricsFolder = onSaveCustomLyricsFolder,
                onOpenBatchEnrich = onOpenBatchEnrich,
                onBatchDelete = onBatchDelete,
                onBatchAddToPlaylist = onBatchAddToPlaylist,
                message = message,
                operationInProgress = operationInProgress,
                onPlayNext = onPlayNext,
            )
                }
            }
        }

        var activeOverlayTrack by remember { mutableStateOf(playerState.currentTrack) }
        LaunchedEffect(playerState.currentTrack) {
            if (playerState.currentTrack != null) {
                activeOverlayTrack = playerState.currentTrack
            }
        }
        val currentTrackForOverlay = playerState.currentTrack ?: activeOverlayTrack
        val isNowPlayingVisible = showNowPlaying && currentTrackForOverlay != null
        PlayerExpansionLayout(
            expanded = isNowPlayingVisible,
            track = currentTrackForOverlay,
            onExpandedChange = { showNowPlaying = it },
            background = {
            when (windowClass) {
                WindowClass.Compact -> {
                    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
                    val isImeVisible = imeBottom > 0.dp
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f)) { sharedContent(true) }
                        // One stable dock across primary destinations; only IME/tutorial can hide it.
                        if (!isImeVisible && !(destination == LibraryDestination.Tutorial && tutorial?.quickMode == true)) {
                            Column(Modifier.fillMaxWidth().testTag("app-dock")) {
                                if (playerState.currentTrack != null) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .liquidGlassSurface(shape = RoundedCornerShape(20.dp), shadowElevation = 6.dp)
                                    ) {
                                        MiniPlayer(playerState, onTogglePlay, onPrevious, onNext,
                                            { showNowPlaying = true }, compact = true, integrated = true)
                                    }
                                }
                                BottomNavigationBar(destination, handleDestination)
                            }
                        }
                    }
                }
                WindowClass.Medium -> Row(Modifier.fillMaxSize()) {
                    SideNavigationRail(destination, handleDestination, compactHeight = shortWindow)
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        Box(Modifier.weight(1f)) { sharedContent(shortWindow) }
                        AnimatedVisibility(
                            visible = playerState.currentTrack != null && !(destination == LibraryDestination.Tutorial && tutorial?.quickMode == true),
                            enter = fadeIn(tween(com.resonance.player.design.motionDuration(180))),
                            exit = fadeOut(tween(com.resonance.player.design.motionDuration(180))),
                        ) {
                            MiniPlayer(
                                playerState = playerState,
                                onTogglePlay = onTogglePlay,
                                onPrevious = onPrevious,
                                onNext = onNext,
                                onOpenNowPlaying = { showNowPlaying = true },
                                compact = shortWindow,
                                integrated = shortWindow,
                                onToggleShuffle = onToggleShuffle, onCycleRepeat = onCycleRepeat,
                                onCyclePlaybackMode = onCyclePlaybackMode,
                                onVolumeChange = onVolumeChange, onToggleFavorite = onToggleFavorite,
                            )
                        }
                    }
                }
                WindowClass.Expanded -> Row(Modifier.fillMaxSize()) {
                    DesktopSidebar(
                        destination = destination,
                        onDestinationChange = handleDestination,
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        playlists = playlists,
                        onOpenPlaylist = { id -> sidebarDetail = LibraryDetail.PlaylistDetail(id); onPlaylistSelected(id); handleDestination(LibraryDestination.Library) },
                        onOpenFavorites = { sidebarDetail = LibraryDetail.Favorites; handleDestination(LibraryDestination.Library) },
                        onCreatePlaylist = onCreatePlaylist,
                    )
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        Box(Modifier.weight(1f)) { sharedContent(false) }
                        AnimatedVisibility(
                            visible = playerState.currentTrack != null && !(destination == LibraryDestination.Tutorial && tutorial?.quickMode == true),
                            enter = fadeIn(tween(com.resonance.player.design.motionDuration(180))),
                            exit = fadeOut(tween(com.resonance.player.design.motionDuration(180))),
                        ) {
                            MiniPlayer(
                                playerState = playerState,
                                onTogglePlay = onTogglePlay,
                                onPrevious = onPrevious,
                                onNext = onNext,
                                onOpenNowPlaying = { showNowPlaying = true },
                                compact = false,
                                onToggleShuffle = onToggleShuffle, onCycleRepeat = onCycleRepeat,
                                onCyclePlaybackMode = onCyclePlaybackMode,
                                onVolumeChange = onVolumeChange, onToggleFavorite = onToggleFavorite,
                            )
                        }
                    }
                }
            }
        }, player = { playerSettled ->
            if (currentTrackForOverlay != null) {
                NowPlayingOverlay(
                    ambientMotionEnabled = playerSettled,
                    playerState = if (playerState.currentTrack != null) playerState else playerState.copy(currentTrack = currentTrackForOverlay),
                    queue = playbackQueue,
                    lyricsState = lyricsState,
                    onDismiss = { showNowPlaying = false },
                    onTogglePlay = onTogglePlay,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onCyclePlaybackMode = onCyclePlaybackMode,
                    onSeek = onSeek,
                    onVolumeChange = onVolumeChange,
                    onSpeedChange = onSpeedChange,
                    onTrackGainChange = onTrackGainChange,
                    onToggleAutoLoudness = onToggleAutoLoudness,
                    onStartCalibration = onStartCalibration,
                    onFinishCalibration = onFinishCalibration,
                    onCancelCalibration = onCancelCalibration,
                    onResetCalibration = onResetCalibration,
                    onOpenSleepTimer = onOpenSleepTimer,
                    onAdjustLyricsOffset = onAdjustLyricsOffset,
                    onEmbedLyrics = { onEmbedLyrics(playerState.currentTrack ?: currentTrackForOverlay) },
                    onToggleFloatingLyrics = onToggleFloatingLyrics,
                    floatingLyricsEnabled = floatingLyricsEnabled,
                    onTrackSelected = { track -> onTrackSelected(track, playbackQueue) },
                    onToggleFavorite = onToggleFavorite,
                    onRefreshLyrics = onRefreshLyrics,
                    onRequestAiLyrics = onRequestAiLyrics,
                    onDeleteLocalTrack = { track ->
                        showNowPlaying = false
                        onDeleteLocalTrack(track)
                    },
                    onAudioEffectPresetChange = onAudioEffectPresetChange,
                    onPlayNext = onPlayNext,
                    onRemoveFromQueue = onRemoveFromQueue,
                    onClearQueue = onClearQueue,
                    onMoveInQueueOrder = onMoveInQueueOrder,
                )
            }
        })

        if (tutorial?.step != null) TutorialCoach(tutorial)

        trackPendingEdit?.let { track ->
            EditTrackDialog(
                track = track,
                hasLyrics = lyricsState is LyricsUiState.Ready,
                onDismiss = { trackPendingEdit = null },
                onConfirm = { newTitle, newArtist, newAlbum, embedLyrics ->
                    onEditTrack(track, newTitle, newArtist, newAlbum, embedLyrics)
                    trackPendingEdit = null
                },
            )
        }
    }
}
}

private fun tabDestinationOf(destination: LibraryDestination): LibraryDestination = when (destination) {
    LibraryDestination.Sources, LibraryDestination.Storage, LibraryDestination.SmartManager, LibraryDestination.TasteRadar -> LibraryDestination.Profile
    LibraryDestination.Import, LibraryDestination.PlaylistArchive, LibraryDestination.Settings, LibraryDestination.Tasks, LibraryDestination.AudioHelp, LibraryDestination.About, LibraryDestination.Tutorial -> LibraryDestination.Profile
    LibraryDestination.Recommendations, LibraryDestination.RecommendationHistory, LibraryDestination.Discover -> LibraryDestination.Library
    LibraryDestination.Playing -> LibraryDestination.Library
    else -> destination
}

private val profileSubPages = setOf(
    LibraryDestination.Sources,
    LibraryDestination.Storage,
    LibraryDestination.SmartManager,
    LibraryDestination.TasteRadar,
    LibraryDestination.Import,
    LibraryDestination.PlaylistArchive,
    LibraryDestination.Settings,
    LibraryDestination.Tasks,
    LibraryDestination.AudioHelp,
    LibraryDestination.About,
    LibraryDestination.Tutorial,
)

private fun mainTabIndexOf(destination: LibraryDestination): Int = when (tabDestinationOf(destination)) {
    LibraryDestination.Library -> 0
    LibraryDestination.Assistant -> 1
    LibraryDestination.Together -> 2
    LibraryDestination.Profile -> 3
    else -> 0
}

private fun subPageIndexOf(destination: LibraryDestination): Int = when (destination) {
    LibraryDestination.Import -> 0
    LibraryDestination.PlaylistArchive -> 1
    LibraryDestination.Settings -> 2
    LibraryDestination.About -> 3
    else -> 0
}

@Composable
private fun BottomNavigationBar(destination: LibraryDestination, onDestinationChange: (LibraryDestination) -> Unit) {
    val activeTab = tabDestinationOf(destination)
    val reduced = LocalReducedMotion.current
    val isDark = ResonanceColors.isDark
    val lensRim = if (isDark) {
        listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.14f))
    } else {
        listOf(Color.White.copy(alpha = 0.88f), ResonanceColors.Primary.copy(alpha = 0.14f), Color.White.copy(alpha = 0.55f))
    }
    Column(
        Modifier
            .fillMaxWidth()
            .playerExpansionDockFollowThrough()
            .background(ResonanceColors.CanvasElevated.copy(alpha = 0.96f))
    ) {
        HorizontalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            val itemWidth = maxWidth / destinationItems.size
            val index = destinationItems.indexOfFirst { it.destination == activeTab }.coerceAtLeast(0)
            val density = LocalDensity.current
            val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
            val instant = reduced || keyboard
            // Liquid droplet lens: leading edge springs ahead, trailing edge catches up (see LiquidMotion).
            val lens = rememberLiquidIndicatorState(
                selectedIndex = index,
                count = destinationItems.size,
                cellWidthPx = with(density) { itemWidth.toPx() },
                insetPx = with(density) { 4.dp.toPx() },
                instant = instant,
            )
            val currentIndex by rememberUpdatedState(index)
            Box(
                Modifier
                    .matchParentSize()
                    .padding(vertical = 2.dp)
                    .liquidIndicator(lens)
                    .clip(ResonanceShapes.Capsule)
                    .background(ResonanceColors.PrimarySoft)
                    .drawWithContent {
                        drawContent()
                        val sheen = (lens.liftFraction + lens.stretchFraction * 0.5f).coerceIn(0f, 1f)
                        val topAlpha = (if (isDark) 0.12f else 0.42f) + sheen * (if (isDark) 0.16f else 0.28f)
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = topAlpha), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.55f,
                            )
                        )
                    }
                    .border(0.75.dp, Brush.linearGradient(lensRim), ResonanceShapes.Capsule)
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .liquidIndicatorDrag(
                        state = lens,
                        rtl = LocalLayoutDirection.current == LayoutDirection.Rtl,
                        selectedIndex = { currentIndex },
                        onSelect = { onDestinationChange(destinationItems[it].destination) },
                    )
                    .selectableGroup()
            ) {
                destinationItems.forEachIndexed { itemIndex, item ->
                    val selected = activeTab == item.destination
                    Column(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .clip(ResonanceShapes.Button)
                            .selectable(selected, role = Role.Tab, onClick = { onDestinationChange(item.destination) })
                            .padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            item.icon,
                            null,
                            Modifier
                                .size(21.dp)
                                .graphicsLayer {
                                    if (!instant) {
                                        val prox = lens.proximityTo(itemIndex)
                                        val scale = 1f + 0.08f * prox + 0.08f * prox * lens.liftFraction
                                        scaleX = scale
                                        scaleY = scale
                                        translationY = -1.5.dp.toPx() * prox
                                    }
                                },
                            tint = if (selected) ResonanceColors.Primary else ResonanceColors.Muted,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) ResonanceColors.Primary else ResonanceColors.Muted,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SideNavigationRail(destination: LibraryDestination, onDestinationChange: (LibraryDestination) -> Unit,
    compactHeight: Boolean = false) {
    val activeTab = tabDestinationOf(destination)
    if (compactHeight) {
        Row(Modifier.fillMaxHeight()) {
            Column(
                Modifier
                    .width(72.dp)
                    .fillMaxHeight()
                    .background(ResonanceColors.CanvasElevated)
                    .padding(8.dp)
                    .selectableGroup()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                destinationItems.forEach { item ->
                    val selected = activeTab == item.destination
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(ResonanceShapes.Panel)
                            .background(if (selected) ResonanceColors.PrimarySoft else Color.Transparent)
                            .selectable(selected, role = Role.Tab, onClick = { onDestinationChange(item.destination) })
                            .semantics { contentDescription = item.label },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(item.icon, null, tint = if (selected) ResonanceColors.Primary else ResonanceColors.Muted)
                    }
                }
            }
            VerticalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
        }
        return
    }
    Row(Modifier.fillMaxHeight()) {
        NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = ResonanceColors.CanvasElevated,
            header = { BrandMark(modifier = Modifier.padding(top = 18.dp, bottom = 14.dp)) },
        ) {
            destinationItems.forEach { item ->
                NavigationRailItem(
                    selected = activeTab == item.destination,
                    onClick = { onDestinationChange(item.destination) },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = ResonanceColors.Primary,
                        selectedTextColor = ResonanceColors.Primary,
                        unselectedIconColor = ResonanceColors.Muted,
                        unselectedTextColor = ResonanceColors.Muted,
                        indicatorColor = ResonanceColors.PrimarySoft,
                    ),
                    icon = { Icon(item.icon, null, Modifier.size(22.dp)) },
                    label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                )
            }
        }
        VerticalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
    }
}

@Composable
private fun DesktopTopbar(destination: LibraryDestination, onNavigate: (LibraryDestination) -> Unit) {
    val backDispatcher = com.resonance.player.platform.LocalUiBackDispatcher.current
    val supportsShortcuts = LocalMusicFeatures.current?.services?.supportsKeyboardShortcuts == true
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 32.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AccessibleIconButton("返回上级", {
            if (backDispatcher?.handle() != true) onNavigate(when (destination) {
                LibraryDestination.Tutorial, LibraryDestination.AudioHelp -> LibraryDestination.Settings
                LibraryDestination.RecommendationHistory -> LibraryDestination.Recommendations
                in profileSubPages -> LibraryDestination.Profile
                else -> LibraryDestination.Library
            })
        }, Modifier.glassControlSurface()) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(19.dp), tint = ResonanceColors.TextPrimary)
        }
        Text(
            destinationItems.firstOrNull { it.destination == tabDestinationOf(destination) }?.label ?: "音乐库",
            style = MaterialTheme.typography.labelLarge,
            color = ResonanceColors.Muted,
        )
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .widthIn(min = 210.dp, max = 280.dp)
                .heightIn(min = 42.dp)
                .atelierCard(shape = ResonanceShapes.Button)
                .clickable(role = Role.Button) { onNavigate(LibraryDestination.Discover) }
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Default.Search, null, Modifier.size(18.dp), tint = ResonanceColors.Muted)
            Text(
                "搜索你的音乐",
                style = MaterialTheme.typography.bodySmall,
                color = ResonanceColors.Muted,
                modifier = Modifier.weight(1f),
            )
            if (supportsShortcuts) {
                Text(
                    "Ctrl+F",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = ResonanceColors.Dim,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(ResonanceColors.Soft)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
        AccessibleIconButton("任务列表", { onNavigate(LibraryDestination.Tasks) }, Modifier.tutorialTarget(TutorialTarget.Tasks).glassControlSurface()) {
            Icon(Icons.Default.Checklist, null, Modifier.size(19.dp), tint = ResonanceColors.TextPrimary)
        }
    }
}

@Composable
private fun DesktopSidebar(
    destination: LibraryDestination,
    onDestinationChange: (LibraryDestination) -> Unit,
    themeMode: ThemeMode = ThemeMode.Dark,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    playlists: List<Playlist>,
    onOpenPlaylist: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onCreatePlaylist: () -> Unit,
) {
    val isDark = ResonanceColors.isDark
    val activeTab = tabDestinationOf(destination)
    Row(Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(244.dp)
                .fillMaxHeight()
                .background(ResonanceColors.CanvasElevated)
                .padding(horizontal = 16.dp, vertical = 22.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp),
            ) {
                BrandMark()
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Resonance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ResonanceColors.TextPrimary,
                    )
                    Text(
                        "本地音乐空间",
                        style = MaterialTheme.typography.labelSmall,
                        color = ResonanceColors.Dim,
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            destinationItems.forEach { item ->
                SidebarDestination(
                    item = item,
                    selected = activeTab == item.destination,
                    onClick = { onDestinationChange(item.destination) },
                )
                Spacer(Modifier.height(2.dp))
            }
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Spacer(Modifier.height(14.dp))
                Text(
                    "你的音乐",
                    style = MaterialTheme.typography.labelSmall,
                    color = ResonanceColors.Dim,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
                SidebarDestination(DestinationItem(LibraryDestination.Library, "我喜欢的音乐", Icons.Default.FavoriteBorder), false, onOpenFavorites)
                SidebarDestination(
                    DestinationItem(LibraryDestination.Recommendations, "每日推荐", Icons.Default.AutoAwesome),
                    destination == LibraryDestination.Recommendations,
                    { onDestinationChange(LibraryDestination.Recommendations) },
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "我的歌单",
                        style = MaterialTheme.typography.labelSmall,
                        color = ResonanceColors.Dim,
                        modifier = Modifier.weight(1f),
                    )
                    AccessibleIconButton("新建歌单", onClick = onCreatePlaylist) {
                        Icon(Icons.Default.Add, null, Modifier.size(18.dp), tint = ResonanceColors.Muted)
                    }
                }
                if (playlists.isNotEmpty()) {
                    playlists.filterNot { it.id == com.resonance.player.model.DAILY_PLAYLIST_ID }.take(6).forEach { playlist ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(ResonanceShapes.Button)
                                .clickable(role = Role.Button) { onOpenPlaylist(playlist.id) }
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PlaylistMosaicArtwork(
                                tracks = playlist.tracks,
                                fallbackSeed = playlist.artworkSeed,
                                modifier = Modifier.size(30.dp),
                                cornerRadius = 7.dp,
                                gap = 1.dp,
                            )
                            Text(
                                playlist.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ResonanceColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { onThemeModeChange(if (isDark) ThemeMode.Light else ThemeMode.Dark) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Icon(if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode, null, Modifier.size(16.dp), tint = ResonanceColors.Muted)
                    Spacer(Modifier.width(6.dp))
                    Text("切换主题模式", style = MaterialTheme.typography.labelMedium, color = ResonanceColors.Muted)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "v$APP_VERSION",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = ResonanceColors.Dimmer,
                )
            }
        }
        VerticalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
    }
}

@Composable
private fun SidebarDestination(item: DestinationItem, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        if (selected) ResonanceColors.PrimarySoft else Color.Transparent,
        tween(motionDuration(ResonanceMotionTokens.StateDuration)),
        label = "sidebarItemBg",
    )
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .clip(ResonanceShapes.Button)
            .background(bg)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(18.dp)
                .clip(ResonanceShapes.Capsule)
                .background(if (selected) ResonanceColors.Primary else Color.Transparent)
        )
        Spacer(Modifier.width(9.dp))
        Icon(
            item.icon,
            null,
            Modifier.size(20.dp),
            tint = if (selected) ResonanceColors.Primary else ResonanceColors.Muted,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            item.label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) ResonanceColors.Primary else ResonanceColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DestinationContent(
    destination: LibraryDestination,
    onDestinationChange: (LibraryDestination) -> Unit,
    playlists: List<Playlist>,
    libraryTracks: List<Track>,
    playerState: PlayerState,
    onTrackSelected: (Track, List<Track>?) -> Unit,
    onToggleShuffle: () -> Unit = {},
    onToggleShufflePlay: ((List<Track>) -> Unit)? = null,
    selectedPlaylistId: String?,
    requestedDetail: LibraryDetail?,
    onDetailRequestConsumed: () -> Unit,
    userPlaylists: List<Playlist>,
    onPlaylistSelected: (String) -> Unit,
    onPlaylistMembershipChange: (Track, String, Boolean) -> Unit,
    onRenamePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onDeleteLocalTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    libraryLocation: String,
    onCreatePlaylist: () -> Unit,
    onImport: (Boolean) -> Unit,
    onExportSync: () -> Unit,
    onImportSync: () -> Unit,
    onQuickExportPlaylist: ((String?) -> Unit)? = null,
    onQuickImportSyncPackage: ((String) -> Unit)? = null,
    onExitPreview: () -> Unit,
    previewMode: Boolean,
    compact: Boolean,
    themeMode: ThemeMode = ThemeMode.Dark,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    deepSeekConfig: DeepSeekConfig = DeepSeekConfig(),
    onSaveDeepSeekConfig: (DeepSeekConfig) -> Unit = {},
    onTestDeepSeek: suspend (DeepSeekConfig) -> DeepSeekTestResult = { DeepSeekTestResult(false, "") },
    customLyricsFolder: String? = null,
    onSaveCustomLyricsFolder: (String?) -> Unit = {},
    onOpenBatchEnrich: (List<Track>) -> Unit = {},
    onBatchDelete: (List<Track>) -> Unit = {},
    onBatchAddToPlaylist: (List<Track>, String) -> Unit = { _, _ -> },
    message: String?,
    operationInProgress: Boolean,
    onPlayNext: (Track) -> Unit = {},
) {
    val destinationStates = rememberSaveableStateHolder()
    val immediateNavigation = LocalMusicFeatures.current?.instantNavigation == true ||
        androidx.compose.ui.platform.LocalInputModeManager.current.inputMode == androidx.compose.ui.input.InputMode.Keyboard
    val coroutineScope = rememberCoroutineScope()
    val features = LocalMusicFeatures.current
    var activeShareCard by remember { mutableStateOf<ShareCardContent?>(null) }
    var duplicateDeletion by remember { mutableStateOf<List<Track>>(emptyList()) }
    Box(Modifier.fillMaxSize()) {
    ContinuousPageTransition(
        target = destination,
        modifier = Modifier.fillMaxSize().testTag("main-page-swipe"),
        swipePages = if (LocalTutorial.current?.step == null) primaryDestinations else emptyList(),
        onSwipe = onDestinationChange,
        isParent = { from, to ->
            (from == LibraryDestination.Profile && to in profileSubPages) ||
                (from == LibraryDestination.Recommendations && to == LibraryDestination.RecommendationHistory)
        },
        immediate = immediateNavigation,
        direction = { from, to ->
            if (from in profileSubPages && to == LibraryDestination.Profile) -1
            else if (from == LibraryDestination.Profile && to in profileSubPages) 1
            else if (mainTabIndexOf(from) == mainTabIndexOf(to)) {
                if (subPageIndexOf(to) >= subPageIndexOf(from)) 1 else -1
            } else if (mainTabIndexOf(to) >= mainTabIndexOf(from)) 1 else -1
        },
    ) { activeDestination ->
        Box(Modifier.fillMaxSize()) {
        destinationStates.SaveableStateProvider(activeDestination.name) {
        when (activeDestination) {
            LibraryDestination.Assistant -> AssistantScreen(compact) { onDestinationChange(LibraryDestination.Library) }
            LibraryDestination.Tasks -> MusicTasksScreen(compact) { onDestinationChange(LibraryDestination.Library) }
            LibraryDestination.Recommendations -> RecommendationsScreen(compact) { onDestinationChange(LibraryDestination.Library) }
            LibraryDestination.RecommendationHistory -> RecommendationHistoryScreen(compact) { onDestinationChange(LibraryDestination.Recommendations) }
            LibraryDestination.Sources -> MusicSourcesScreen(compact) { onDestinationChange(LibraryDestination.Profile) }
            LibraryDestination.Storage -> MusicStorageScreen(compact) { onDestinationChange(LibraryDestination.Profile) }
            LibraryDestination.SmartManager -> SmartManagerScreen(
                tracks = libraryTracks,
                onBack = { onDestinationChange(LibraryDestination.Profile) },
                onApplyTagClean = { drafts ->
                    val updated = drafts.mapNotNull { d ->
                        libraryTracks.find { it.id == d.trackId }?.copy(
                            title = d.suggestedTitle,
                            artist = d.suggestedArtist,
                            album = d.suggestedAlbum,
                        )
                    }
                    if (updated.isNotEmpty()) {
                        coroutineScope.launch {
                            features?.services?.updateTracks(updated)
                            features?.onReload?.invoke()
                        }
                    }
                },
                onCleanDuplicates = { tracksToClean ->
                    duplicateDeletion = tracksToClean.distinctBy(Track::id)
                },
                compact = compact,
            )
            LibraryDestination.TasteRadar -> TasteRadarScreen(
                tracks = libraryTracks,
                onBack = { onDestinationChange(LibraryDestination.Profile) },
                onOpenShareCard = { persona ->
                    activeShareCard = ShareCardContent.PersonaCard(persona)
                },
                compact = compact,
            )
            LibraryDestination.AudioHelp -> AudioBalanceHelpScreen(compact) { onDestinationChange(LibraryDestination.Settings) }
            LibraryDestination.Tutorial -> TutorialScreen(compact) { onDestinationChange(LibraryDestination.Settings) }

            LibraryDestination.Library -> LibraryScreen(
                playlists = playlists,
                libraryTracks = libraryTracks,
                playerState = playerState,
                onTrackSelected = onTrackSelected,
                onToggleShuffle = onToggleShuffle,
                onToggleShufflePlay = onToggleShufflePlay,
                selectedPlaylistId = selectedPlaylistId,
                requestedDetail = requestedDetail.takeIf { activeDestination == destination },
                onDetailRequestConsumed = onDetailRequestConsumed,
                userPlaylists = userPlaylists,
                onPlaylistSelected = onPlaylistSelected,
                onPlaylistMembershipChange = onPlaylistMembershipChange,
                onRenamePlaylist = onRenamePlaylist,
                onDeletePlaylist = onDeletePlaylist,
                onQuickExportPlaylist = onQuickExportPlaylist,
                onDeleteLocalTrack = onDeleteLocalTrack,
                onToggleFavorite = onToggleFavorite,
                onCreatePlaylist = onCreatePlaylist,
                onImport = onImport,
                onOpenSearch = { onDestinationChange(LibraryDestination.Discover) },
                onExitPreview = onExitPreview,
                previewMode = previewMode,
                compact = compact,
                onOpenBatchEnrich = onOpenBatchEnrich,
                onBatchDelete = onBatchDelete,
                onBatchAddToPlaylist = onBatchAddToPlaylist,
                message = message,
                operationInProgress = operationInProgress,
                onPlayNext = onPlayNext,
            )
            LibraryDestination.Discover -> DiscoverScreen(
                libraryTracks = libraryTracks,
                playlists = playlists,
                playerState = playerState,
                onTrackSelected = onTrackSelected,
                userPlaylists = userPlaylists,
                onPlaylistMembershipChange = onPlaylistMembershipChange,
                onDeleteLocalTrack = onDeleteLocalTrack,
                onToggleFavorite = onToggleFavorite,
                compact = compact,
                onOpenBatchEnrich = onOpenBatchEnrich,
                onBatchDelete = onBatchDelete,
                onBatchAddToPlaylist = onBatchAddToPlaylist,
                onCreatePlaylist = onCreatePlaylist,
                onPlayNext = onPlayNext,
            )
            LibraryDestination.Playing -> PlayingPlaceholderScreen(
                onOpenLibrary = { onDestinationChange(LibraryDestination.Library) },
            )
            LibraryDestination.Profile -> ProfileScreen(
                compact = compact,
                onOpenImport = { onDestinationChange(LibraryDestination.Import) },
                onOpenSync = { onDestinationChange(LibraryDestination.PlaylistArchive) },
                onOpenSettings = { onDestinationChange(LibraryDestination.Settings) },
                onOpenAbout = { onDestinationChange(LibraryDestination.About) },
            )
            LibraryDestination.Together -> TogetherScreen(compact) { onDestinationChange(LibraryDestination.Library) }
            LibraryDestination.About -> AboutScreen(
                compact = compact,
                onBack = { onDestinationChange(LibraryDestination.Profile) },
            )
            LibraryDestination.Import -> ImportScreen(
                compact = compact,
                onBack = { onDestinationChange(LibraryDestination.Profile) },
                onImport = { onImport(false) },
                onConvert = { onImport(true) },
                message = message,
                operationInProgress = operationInProgress,
            )
            LibraryDestination.PlaylistArchive -> SyncScreen(
                compact = compact,
                onBack = { onDestinationChange(LibraryDestination.Profile) },
                onExportSync = onExportSync,
                onImportSync = onImportSync,
                message = message,
                operationInProgress = operationInProgress,
                playlists = playlists,
                onQuickExportPlaylist = onQuickExportPlaylist,
                onQuickImportSyncPackage = onQuickImportSyncPackage,
            )
            LibraryDestination.Settings -> SettingsScreen(
                compact = compact,
                onBack = { onDestinationChange(LibraryDestination.Profile) },
                libraryLocation = libraryLocation,
                onOpenImport = { onDestinationChange(LibraryDestination.Import) },
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                deepSeekConfig = deepSeekConfig,
                onSaveDeepSeekConfig = onSaveDeepSeekConfig,
                onTestDeepSeek = onTestDeepSeek,
                customLyricsFolder = customLyricsFolder,
                onSaveCustomLyricsFolder = onSaveCustomLyricsFolder,
            )
        }
    }
    }
    }
    if (duplicateDeletion.isNotEmpty()) BatchDeleteTracksDialog(duplicateDeletion.size, tracks = duplicateDeletion,
        onDismiss = { duplicateDeletion = emptyList() },
        onConfirm = {
            val confirmed = duplicateDeletion
            duplicateDeletion = emptyList()
            onBatchDelete(confirmed)
        })

        activeShareCard?.let { content ->
            ShareCardDialog(content = content, onDismiss = { activeShareCard = null })
        }
    }
}

// ---------------------------------------------------------------------------
// 批量操作栏（多选模式）
// ---------------------------------------------------------------------------

@Composable
private fun MultiSelectToolbar(
    selectedCount: Int,
    currentViewTracks: List<Track>,
    selectedTrackIds: Set<String>,
    onSelectAll: () -> Unit,
    onDeselectAll: () -> Unit,
    onSelectMissingOnly: () -> Unit,
    onEnrichSelected: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDeleteSelected: () -> Unit,
    onExitMultiSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val missingInView = remember(currentViewTracks) { currentViewTracks.count { it.isMissingAnyMetadata } }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .resonanceGlass(shape = RoundedCornerShape(18.dp), shadowElevation = 10.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "已选 $selectedCount / ${currentViewTracks.size} 首",
                    style = MaterialTheme.typography.titleSmall,
                    color = ResonanceColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                androidx.compose.foundation.layout.FlowRow(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onSelectAll, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                        Text("全选", color = ResonanceColors.Primary, style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = onDeselectAll, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                        Text("清空", color = ResonanceColors.Muted, style = MaterialTheme.typography.labelMedium)
                    }
                    if (missingInView > 0) {
                        TextButton(onClick = onSelectMissingOnly, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                            Text("仅选缺失 ($missingInView)", color = ResonanceColors.Primary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    IconButton(onClick = onExitMultiSelect, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "退出多选", tint = ResonanceColors.Muted, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onEnrichSelected,
                    enabled = selectedCount > 0,
                    shape = ResonanceShapes.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ResonanceColors.Primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = ResonanceColors.Soft,
                        disabledContentColor = ResonanceColors.Dim,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1.3f),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("AI 智能补全", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = onAddToPlaylist,
                    enabled = selectedCount > 0,
                    shape = ResonanceShapes.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ResonanceColors.Soft,
                        contentColor = ResonanceColors.TextPrimary,
                        disabledContainerColor = ResonanceColors.Soft,
                        disabledContentColor = ResonanceColors.Dim,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("加入歌单", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = onDeleteSelected,
                    enabled = selectedCount > 0,
                    shape = ResonanceShapes.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ResonanceColors.DangerSoft,
                        contentColor = ResonanceColors.Danger,
                        disabledContainerColor = ResonanceColors.Soft,
                        disabledContentColor = ResonanceColors.Dim,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(0.9f),
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("删除", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 音乐库（首页）
// ---------------------------------------------------------------------------

@Composable
private fun LibraryScreen(
    playlists: List<Playlist>,
    libraryTracks: List<Track>,
    playerState: PlayerState,
    onTrackSelected: (Track, List<Track>?) -> Unit,
    onToggleShuffle: () -> Unit = {},
    onToggleShufflePlay: ((List<Track>) -> Unit)? = null,
    selectedPlaylistId: String?,
    requestedDetail: LibraryDetail?,
    onDetailRequestConsumed: () -> Unit,
    userPlaylists: List<Playlist>,
    onPlaylistSelected: (String) -> Unit,
    onPlaylistMembershipChange: (Track, String, Boolean) -> Unit,
    onRenamePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onQuickExportPlaylist: ((String?) -> Unit)? = null,
    onDeleteLocalTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onCreatePlaylist: () -> Unit,
    onImport: (Boolean) -> Unit,
    onOpenSearch: () -> Unit,
    onExitPreview: () -> Unit,
    previewMode: Boolean,
    compact: Boolean,
    onOpenBatchEnrich: (List<Track>) -> Unit = {},
    onBatchDelete: (List<Track>) -> Unit = {},
    onBatchAddToPlaylist: (List<Track>, String) -> Unit = { _, _ -> },
    message: String?,
    operationInProgress: Boolean,
    onPlayNext: (Track) -> Unit = {},
) {

    var tab by rememberSaveable { mutableStateOf(LibraryTab.Playlists.name) }
    val activeTab = LibraryTab.entries.firstOrNull { it.name == tab } ?: LibraryTab.Playlists
    val tracksScroll = rememberLazyListState()
    val albumsScroll = rememberLazyGridState()
    val artistsScroll = rememberLazyGridState()
    val playlistsScroll = rememberLazyGridState()
    var detail by remember { mutableStateOf<LibraryDetail?>(null) }
    LaunchedEffect(requestedDetail) {
        requestedDetail?.let { requested ->
            detail = requested
            onDetailRequestConsumed()
        }
    }
    val tutorial = LocalTutorial.current
    LaunchedEffect(tutorial?.locationRequest) {
        tutorial?.step?.let { step ->
            if (step.destination == LibraryDestination.Library || (step.needsTrack && !tutorial.hasTrack)) {
                detail = null
                tab = if (step.needsTrack && !tutorial.hasTrack) LibraryTab.Tracks.name else step.libraryTab ?: LibraryTab.Playlists.name
                if (tab == LibraryTab.Tracks.name) {
                    val currentIndex = libraryTracks.indexOfFirst { it.id == playerState.currentTrack?.id }
                    tracksScroll.scrollToItem(if (step.target == TutorialTarget.TrackMenu && currentIndex >= 0) currentIndex + 1 else 0)
                }
                else if (tab == LibraryTab.Playlists.name) playlistsScroll.scrollToItem(0)
            }
        }
    }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var isMultiSelectMode by rememberSaveable { mutableStateOf(false) }
    var selectedTrackIds by remember { mutableStateOf(setOf<String>()) }
    var showBatchDeleteDialog by remember { mutableStateOf(false) }
    var showBatchAddToPlaylistDialog by remember { mutableStateOf(false) }

    val allKnownTracks = remember(libraryTracks, playlists) {
        (libraryTracks + playlists.flatMap(Playlist::tracks)).distinctBy(Track::id)
    }
    val favoriteTracks = remember(allKnownTracks) { allKnownTracks.filter(Track::isFavorite) }

    val pagePadding = if (compact) 20.dp else 40.dp

    val detailPlaylist = (detail as? LibraryDetail.PlaylistDetail)?.let { d ->
        playlists.firstOrNull { it.id == d.playlistId }
    }

    val currentViewTracks = remember(tab, activeTab, detail, allKnownTracks, libraryTracks, favoriteTracks, playlists) {
        if (detail != null) {
            when (val d = detail) {
                LibraryDetail.Favorites -> favoriteTracks
                is LibraryDetail.PlaylistDetail -> playlists.firstOrNull { it.id == d.playlistId }?.tracks.orEmpty()
                is LibraryDetail.AlbumDetail -> allKnownTracks.filter { it.album.ifBlank { "未知专辑" } == d.album }
                is LibraryDetail.ArtistDetail -> allKnownTracks.filter { it.artist.ifBlank { "未知艺术家" } == d.artist }
                null -> emptyList()
            }
        } else {
            when (activeTab) {
                LibraryTab.Tracks -> libraryTracks
                LibraryTab.Albums -> allKnownTracks
                LibraryTab.Artists -> allKnownTracks
                LibraryTab.Playlists -> emptyList()
            }
        }
    }

    val selectedTracks = remember(selectedTrackIds, allKnownTracks) {
        allKnownTracks.filter { it.id in selectedTrackIds }
    }

    fun toggleTrackSelect(trackId: String) {
        selectedTrackIds = if (trackId in selectedTrackIds) {
            selectedTrackIds - trackId
        } else {
            selectedTrackIds + trackId
        }
    }

    fun selectAllInView() {
        selectedTrackIds = selectedTrackIds + currentViewTracks.map(Track::id)
    }

    fun deselectAll() {
        selectedTrackIds = emptySet()
    }

    fun selectMissingInView() {
        selectedTrackIds = currentViewTracks.filter { it.isMissingAnyMetadata }.map(Track::id).toSet()
    }

    if (isMultiSelectMode) {
        ResonanceBackHandler(enabled = true) {
            isMultiSelectMode = false
            selectedTrackIds = emptySet()
        }
    } else if (detail != null) {
        ResonanceBackHandler(enabled = true) {
            detail = null
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
    val compactHeight = maxHeight < 360.dp
    val mistPrimary = ResonanceColors.Primary
    val mistSky = ResonanceColors.Info
    val mistDark = ResonanceColors.isDark
        LibraryDetailTransition(
            detail = detail,
            modifier = Modifier.fillMaxSize(),
            swipeBackEnabled = !isMultiSelectMode && tutorial?.step == null,
            onBack = { detail = null },
        ) { activeDetail ->
    if (activeDetail == null) {
        Canvas(Modifier.fillMaxWidth().height(220.dp)) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        mistPrimary.copy(alpha = if (mistDark) 0.11f else 0.08f),
                        mistSky.copy(alpha = if (mistDark) 0.05f else 0.04f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.20f, 0f),
                    radius = size.width * 0.85f,
                )
            )
        }
    }
    Column(Modifier.fillMaxSize()) {
        // 顶部栏（在非多选的集合详情页内交由 LibraryDetailView 独立掌控，避免双层顶栏）
        val userPlaylistCount = remember(playlists) { playlists.count { it.id != com.resonance.player.model.DAILY_PLAYLIST_ID } }
        if (activeDetail == null || isMultiSelectMode) Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = pagePadding, vertical = if (compactHeight) 0.dp else 6.dp).heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(top = if (compactHeight) 0.dp else 6.dp, bottom = if (compactHeight) 0.dp else 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (isMultiSelectMode) "批量选择" else "音乐库",
                    style = if (compactHeight) MaterialTheme.typography.titleLarge else if (compact) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayLarge,
                    color = ResonanceColors.TextPrimary)
                if (!compactHeight && !isMultiSelectMode && activeDetail == null) Text(
                    "${libraryTracks.size} 首歌曲 · $userPlaylistCount 个歌单 · ${favoriteTracks.size} 首收藏",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = ResonanceColors.Muted,
                )
            }
            if (previewMode && !compact) {
                TextButton(onClick = onExitPreview) { Text("清空预览", color = ResonanceColors.Muted) }
            }
            if (!isMultiSelectMode && compact) {
                var expanded by remember { mutableStateOf(false) }
                val feature = LocalMusicFeatures.current
                AccessibleIconButton("搜索本地音乐", onOpenSearch, Modifier.glassControlSurface()) {
                    Icon(Icons.Default.Search, null, tint = ResonanceColors.Muted)
                }
                if (feature != null && tutorial?.step?.target == TutorialTarget.Tasks) AccessibleIconButton("任务列表",
                    { feature.onNavigate(LibraryDestination.Tasks) }, Modifier.tutorialTarget(TutorialTarget.Tasks).glassControlSurface()) {
                    Icon(Icons.Default.Checklist, null, tint = ResonanceColors.Muted)
                }
                if (tutorial?.step?.target == TutorialTarget.CreatePlaylist) {
                    AccessibleIconButton("新建歌单", onCreatePlaylist, Modifier.tutorialTarget(TutorialTarget.CreatePlaylist)) {
                        Icon(Icons.Default.Add, null, tint = ResonanceColors.Muted)
                    }
                } else Box {
                    AccessibleIconButton("更多曲库操作", { expanded = true }, Modifier.glassControlSurface()) {
                        Icon(Icons.Default.MoreVert, null, tint = ResonanceColors.Muted)
                    }
                    DropdownMenu(expanded, { expanded = false }) {
                        DropdownMenuItem(text = { Text("新建歌单") }, onClick = { expanded = false; onCreatePlaylist() })
                        if (feature != null) DropdownMenuItem(text = { Text("音乐任务") }, onClick = {
                            expanded = false; feature.onNavigate(LibraryDestination.Tasks)
                        })
                        DropdownMenuItem(text = { Text("批量选择") }, onClick = {
                            expanded = false; isMultiSelectMode = true; selectedTrackIds = emptySet()
                        })
                        if (previewMode) DropdownMenuItem(text = { Text("清空预览") }, onClick = { expanded = false; onExitPreview() })
                    }
                }
            } else if (!isMultiSelectMode) {
                IconButton(onClick = {
                    isMultiSelectMode = true
                    selectedTrackIds = emptySet()
                }) {
                    Icon(Icons.Default.Checklist, contentDescription = "多选", tint = ResonanceColors.Muted)
                }
                AccessibleIconButton("新建歌单", onClick = onCreatePlaylist, modifier = Modifier.tutorialTarget(TutorialTarget.CreatePlaylist)) {
                    Icon(Icons.Default.Add, contentDescription = "新建歌单", tint = ResonanceColors.Muted)
                }
            } else {
                TextButton(onClick = {
                    isMultiSelectMode = false
                    selectedTrackIds = emptySet()
                }) {
                    Text("退出多选", color = ResonanceColors.Primary, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (isMultiSelectMode) {
            MultiSelectToolbar(
                selectedCount = selectedTrackIds.size,
                currentViewTracks = currentViewTracks,
                selectedTrackIds = selectedTrackIds,
                onSelectAll = { selectAllInView() },
                onDeselectAll = { deselectAll() },
                onSelectMissingOnly = { selectMissingInView() },
                onEnrichSelected = {
                    if (selectedTracks.isNotEmpty()) {
                        onOpenBatchEnrich(selectedTracks)
                    }
                },
                onAddToPlaylist = {
                    if (selectedTracks.isNotEmpty()) {
                        showBatchAddToPlaylistDialog = true
                    }
                },
                onDeleteSelected = {
                    if (selectedTracks.isNotEmpty()) {
                        showBatchDeleteDialog = true
                    }
                },
                onExitMultiSelect = {
                    isMultiSelectMode = false
                    selectedTrackIds = emptySet()
                },
                modifier = Modifier.padding(horizontal = pagePadding),
            )
        }

        if (message != null) {
            Surface(
                color = ResonanceColors.PrimarySoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = pagePadding, vertical = 6.dp),
            ) {
                Text(
                    message,
                    color = ResonanceColors.Primary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                )
            }
        }

            if (activeDetail != null) {
                // 详情视图（歌单 / 专辑 / 艺术家 / 收藏）
                val currentDetailPlaylist = (activeDetail as? LibraryDetail.PlaylistDetail)?.let { d ->
                    playlists.firstOrNull { it.id == d.playlistId }
                }
                LibraryDetailView(
                    detail = activeDetail,
                    playlists = playlists,
                    libraryTracks = libraryTracks,
                    favoriteTracks = favoriteTracks,
                    playerState = playerState,
                    onBack = { detail = null },
                    onTrackSelected = onTrackSelected,
                    userPlaylists = userPlaylists,
                    onPlaylistMembershipChange = onPlaylistMembershipChange,
                    onDeleteLocalTrack = onDeleteLocalTrack,
                    onToggleFavorite = onToggleFavorite,
                    onToggleShufflePlay = onToggleShufflePlay ?: { tracks ->
                        val playable = tracks.filter { it.sourceUri != null }
                        val pick = playable.takeIf { it.isNotEmpty() }?.random()
                        if (pick != null) {
                            if (!playerState.shuffleEnabled) {
                                onToggleShuffle()
                            }
                            onTrackSelected(pick, playable)
                        }
                    },
                    onRenamePlaylist = if (currentDetailPlaylist != null && !previewMode) { { showRenameDialog = true } } else null,
                    onDeletePlaylist = if (currentDetailPlaylist != null && !previewMode) { { showDeleteDialog = true } } else null,
                    onExportPlaylist = if (currentDetailPlaylist != null && !previewMode && onQuickExportPlaylist != null) {
                        { onQuickExportPlaylist(currentDetailPlaylist.id) }
                    } else null,
                    isMultiSelectMode = isMultiSelectMode,
                    selectedTrackIds = selectedTrackIds,
                    onToggleTrackSelect = ::toggleTrackSelect,
                    pagePadding = pagePadding,
                    onPlayNext = onPlayNext,
                )
            } else if (libraryTracks.isEmpty() && !previewMode) {
                EmptyLibrary(onCreatePlaylist = onCreatePlaylist, onImport = { onImport(false) }, message = null,
                    onSearch = onOpenSearch)
            } else {
                Column(Modifier.fillMaxWidth().weight(1f)) {
                    LibraryTabRow(
                        activeTab = activeTab,
                        onSelect = { tab = it.name },
                        compactHeight = compactHeight,
                        modifier = Modifier.padding(horizontal = pagePadding),
                    )
                    LibraryTabTransition(
                        index = activeTab.ordinal,
                        modifier = Modifier.fillMaxWidth().weight(1f).testTag("library-page-swipe"),
                        tabs = if (!isMultiSelectMode && tutorial?.step == null) LibraryTab.entries.indices.toList() else emptyList(),
                        onSelect = { tab = LibraryTab.entries[it].name },
                    ) { pageIndex ->
                        val currentTab = LibraryTab.entries[pageIndex]
                        when (currentTab) {
                            LibraryTab.Tracks -> TrackListTab(
                                trackListState = tracksScroll,
                                tracks = libraryTracks,
                                favoriteCount = favoriteTracks.size,
                                playerState = playerState,
                                onTrackSelected = onTrackSelected,
                                onOpenFavorites = { detail = LibraryDetail.Favorites },
                                userPlaylists = userPlaylists,
                                onPlaylistMembershipChange = onPlaylistMembershipChange,
                                onDeleteLocalTrack = onDeleteLocalTrack,
                                onToggleFavorite = onToggleFavorite,
                                isMultiSelectMode = isMultiSelectMode,
                                selectedTrackIds = selectedTrackIds,
                                onToggleTrackSelect = ::toggleTrackSelect,
                                contentPadding = PaddingValues(start = pagePadding, end = pagePadding, bottom = 24.dp),
                                onPlayNext = onPlayNext,
                            )
                            LibraryTab.Playlists -> PlaylistListTab(
                                state = playlistsScroll,
                                playlists = playlists,
                                onOpenPlaylist = { playlist ->
                                    onPlaylistSelected(playlist.id)
                                    detail = LibraryDetail.PlaylistDetail(playlist.id)
                                },
                                onCreatePlaylist = onCreatePlaylist,
                                favoriteCount = favoriteTracks.size,
                                onOpenFavorites = { detail = LibraryDetail.Favorites },
                                contentPadding = PaddingValues(start = pagePadding, end = pagePadding, bottom = 24.dp),
                            )
                            LibraryTab.Albums -> AlbumListTab(
                                state = albumsScroll,
                                tracks = allKnownTracks,
                                onOpenAlbum = { detail = LibraryDetail.AlbumDetail(it) },
                                contentPadding = PaddingValues(start = pagePadding, end = pagePadding, bottom = 24.dp),
                            )
                            LibraryTab.Artists -> ArtistListTab(
                                state = artistsScroll,
                                tracks = allKnownTracks,
                                onOpenArtist = { detail = LibraryDetail.ArtistDetail(it) },
                                contentPadding = PaddingValues(start = pagePadding, end = pagePadding, bottom = 24.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    }
    if (showRenameDialog && detailPlaylist != null) {
        RenamePlaylistDialog(
            currentName = detailPlaylist.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = { name ->
                onRenamePlaylist(detailPlaylist.id, name)
                showRenameDialog = false
            },
        )
    }
    if (showDeleteDialog && detailPlaylist != null) {
        DeletePlaylistDialog(
            playlistName = detailPlaylist.name,
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDeletePlaylist(detailPlaylist.id)
                showDeleteDialog = false
                detail = null
            },
        )
    }
    if (showBatchDeleteDialog && selectedTracks.isNotEmpty()) {
        BatchDeleteTracksDialog(
            count = selectedTracks.size,
            onDismiss = { showBatchDeleteDialog = false },
            onConfirm = {
                val toDelete = selectedTracks
                showBatchDeleteDialog = false
                isMultiSelectMode = false
                selectedTrackIds = emptySet()
                onBatchDelete(toDelete)
            },
        )
    }
    if (showBatchAddToPlaylistDialog && selectedTracks.isNotEmpty()) {
        BatchAddToPlaylistDialog(
            playlists = userPlaylists,
            trackCount = selectedTracks.size,
            onDismiss = { showBatchAddToPlaylistDialog = false },
            onSelectPlaylist = { playlistId ->
                val toAdd = selectedTracks
                showBatchAddToPlaylistDialog = false
                isMultiSelectMode = false
                selectedTrackIds = emptySet()
                onBatchAddToPlaylist(toAdd, playlistId)
            },
            onCreateNewPlaylist = {
                showBatchAddToPlaylistDialog = false
                onCreatePlaylist()
            },
        )
    }
}

@Composable
private fun LibraryTabRow(activeTab: LibraryTab, onSelect: (LibraryTab) -> Unit, modifier: Modifier = Modifier,
    compactHeight: Boolean = false) {
    com.resonance.player.design.GlassSegmentedControl(
        LibraryTab.entries.map { it.label }, activeTab.ordinal, { onSelect(LibraryTab.entries[it]) },
        modifier.widthIn(max = 400.dp).padding(top = if (compactHeight) 0.dp else 8.dp, bottom = if (compactHeight) 8.dp else 20.dp))
}

@Composable
private fun TrackListTab(
    trackListState: LazyListState,
    tracks: List<Track>,
    favoriteCount: Int,
    playerState: PlayerState,
    onTrackSelected: (Track, List<Track>?) -> Unit,
    onOpenFavorites: () -> Unit,
    userPlaylists: List<Playlist>,
    onPlaylistMembershipChange: (Track, String, Boolean) -> Unit,
    onDeleteLocalTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    isMultiSelectMode: Boolean = false,
    selectedTrackIds: Set<String> = emptySet(),
    onToggleTrackSelect: (String) -> Unit = {},
    contentPadding: PaddingValues,
    onPlayNext: ((Track) -> Unit)? = null,
) {
    var sortOption by rememberSaveable { mutableStateOf(TrackSortOption.Default) }
    var filterOption by rememberSaveable { mutableStateOf(TrackFilterOption.All) }
    var filterQuery by rememberSaveable { mutableStateOf("") }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val filteredTracks = remember(tracks, sortOption, filterOption, filterQuery) {
        com.resonance.player.model.filterAndSortTracks(tracks, sortOption, filterOption, filterQuery)
    }

    val firstPlayableId = remember(filteredTracks) { filteredTracks.firstOrNull { it.sourceUri != null }?.id }
    LazyColumn(state = trackListState, contentPadding = contentPadding, modifier = Modifier.fillMaxSize()) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenFavorites)
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(ResonanceShapes.ArtworkSmall)
                        .background(ResonanceColors.PrimarySoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = ResonanceColors.Primary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("我的收藏", style = MaterialTheme.typography.titleSmall, color = ResonanceColors.TextPrimary)
                    Text("$favoriteCount 首", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Dim)
                }
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ResonanceColors.Dimmer,
                    modifier = Modifier.size(20.dp),
                )
            }
            HorizontalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ResonanceColors.CanvasElevated)
                        .border(1.dp, ResonanceColors.Divider, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = ResonanceColors.Dim,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    BasicTextField(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
                        modifier = Modifier.weight(1f),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = ResonanceColors.TextPrimary),
                        singleLine = true,
                        cursorBrush = SolidColor(ResonanceColors.Primary),
                        decorationBox = { innerTextField ->
                            if (filterQuery.isEmpty()) {
                                Text(
                                    "在曲库中快速筛选…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ResonanceColors.Dimmer,
                                )
                            }
                            innerTextField()
                        },
                    )
                    if (filterQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { filterQuery = "" },
                            modifier = Modifier.size(24.dp),
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "清空",
                                tint = ResonanceColors.Dim,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sortOption != TrackSortOption.Default) ResonanceColors.PrimarySoft else ResonanceColors.Soft)
                                .clickable { sortMenuExpanded = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.Sort,
                                contentDescription = null,
                                tint = if (sortOption != TrackSortOption.Default) ResonanceColors.Primary else ResonanceColors.Dim,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                sortOption.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sortOption != TrackSortOption.Default) ResonanceColors.Primary else ResonanceColors.TextPrimary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false },
                        ) {
                            TrackSortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    leadingIcon = if (option == sortOption) {
                                        { Icon(Icons.Default.Check, null, tint = ResonanceColors.Primary) }
                                    } else null,
                                    onClick = {
                                        sortOption = option
                                        sortMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf(
                            TrackFilterOption.All,
                            TrackFilterOption.Lossless,
                            TrackFilterOption.MissingCover,
                            TrackFilterOption.MissingMetadata,
                        ).forEach { opt ->
                            val isSelected = filterOption == opt
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ResonanceColors.PrimarySoft else ResonanceColors.Soft)
                                    .clickable { filterOption = opt }
                                    .padding(horizontal = 9.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    opt.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) ResonanceColors.Primary else ResonanceColors.Dim,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
        }

        if (filteredTracks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (filterQuery.isNotEmpty()) "没有找到匹配的歌曲" else "当前筛选条件下没有歌曲",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ResonanceColors.Dim,
                    )
                }
            }
        }

        itemsIndexed(filteredTracks, key = { index, track -> "tracks-${track.id}-$index" }) { _, track ->
            TrackRow(
                track = track,
                selected = playerState.currentTrack?.id == track.id,
                isPlaying = playerState.currentTrack?.id == track.id && playerState.isPlaying,
                onClick = { onTrackSelected(track, filteredTracks) },
                userPlaylists = userPlaylists,
                onPlaylistMembershipChange = onPlaylistMembershipChange,
                onDeleteLocalTrack = onDeleteLocalTrack,
                onToggleFavorite = onToggleFavorite,
                isMultiSelectMode = isMultiSelectMode,
                isMultiSelected = selectedTrackIds.contains(track.id),
                onToggleMultiSelect = { onToggleTrackSelect(track.id) },
                onPlayNext = onPlayNext,
                modifier = (if (LocalReducedMotion.current) Modifier else Modifier.animateItem())
                    .then(if (track.id == firstPlayableId) Modifier.tutorialTarget(TutorialTarget.TrackList) else Modifier),
            )
        }
    }
}

@Composable
private fun AlbumListTab(state: LazyGridState, tracks: List<Track>, onOpenAlbum: (String) -> Unit, contentPadding: PaddingValues) {
    val albums = remember(tracks) { tracks.groupBy { it.album.ifBlank { "未知专辑" } }.toList().sortedBy { it.first } }
    CollectionGrid(albums, state, contentPadding, artist = false, onOpen = onOpenAlbum)
}

@Composable
private fun ArtistListTab(state: LazyGridState, tracks: List<Track>, onOpenArtist: (String) -> Unit, contentPadding: PaddingValues) {
    val artists = remember(tracks) { tracks.groupBy { it.artist.ifBlank { "未知艺术家" } }.toList().sortedBy { it.first } }
    CollectionGrid(artists, state, contentPadding, artist = true, onOpen = onOpenArtist)
}

@Composable
private fun CollectionGrid(
    collections: List<Pair<String, List<Track>>>, state: LazyGridState,
    contentPadding: PaddingValues, artist: Boolean, onOpen: (String) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = if (maxWidth < 600.dp) 2 else if (maxWidth < 900.dp) 3 else 4
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = state,
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(if (maxWidth < 600.dp) 16.dp else 22.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(collections, key = { it.first }, contentType = { if (artist) "artist" else "album" }) { (name, songs) ->
                val first = songs.first()
                val cardInteraction = remember { MutableInteractionSource() }
                Column(
                    Modifier
                        .resonancePressable(cardInteraction, pressedScale = 0.965f)
                        .clip(ResonanceShapes.Card)
                        .clickable(interactionSource = cardInteraction, indication = ripple(), role = Role.Button) { onOpen(name) }
                        .semantics(mergeDescendants = true) {
                            contentDescription = "打开${if (artist) "歌手" else "专辑"} $name，${songs.size} 首歌曲"
                        },
                    horizontalAlignment = if (artist) Alignment.CenterHorizontally else Alignment.Start,
                ) {
                    if (artist) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .galleryShadow(CircleShape, depth = 6.dp)
                                .clip(CircleShape)
                                .background(ResonanceColors.Soft)
                                .border(1.dp, ResonanceColors.Divider, CircleShape)
                        ) {
                            AlbumArtwork(
                                first.artworkSeed,
                                Modifier.fillMaxSize().clip(CircleShape),
                                cornerRadius = 0.dp,
                                artworkPath = songs.firstNotNullOfOrNull(Track::artworkPath),
                                audioSource = first.sourceUri,
                            )
                        }
                    } else {
                        GalleryArtworkMount(Modifier.fillMaxWidth()) {
                            AlbumArtwork(
                                first.artworkSeed,
                                Modifier.fillMaxSize(),
                                cornerRadius = GalleryTokens.ArtworkCorner,
                                artworkPath = songs.firstNotNullOfOrNull(Track::artworkPath),
                                audioSource = first.sourceUri,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ResonanceColors.TextPrimary,
                        textAlign = if (artist) TextAlign.Center else TextAlign.Start,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (artist) "${songs.size} 首歌曲" else "${first.artist.ifBlank { "未知艺术家" }} · ${songs.size} 首",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = ResonanceColors.Muted,
                        textAlign = if (artist) TextAlign.Center else TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryDetailView(
    detail: LibraryDetail,
    playlists: List<Playlist>,
    libraryTracks: List<Track>,
    favoriteTracks: List<Track>,
    playerState: PlayerState,
    onBack: () -> Unit,
    onTrackSelected: (Track, List<Track>?) -> Unit,
    userPlaylists: List<Playlist>,
    onPlaylistMembershipChange: (Track, String, Boolean) -> Unit,
    onDeleteLocalTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onToggleShufflePlay: (List<Track>) -> Unit,
    onRenamePlaylist: (() -> Unit)?,
    onDeletePlaylist: (() -> Unit)?,
    onExportPlaylist: (() -> Unit)? = null,
    isMultiSelectMode: Boolean = false,
    selectedTrackIds: Set<String> = emptySet(),
    onToggleTrackSelect: (String) -> Unit = {},
    pagePadding: Dp,
    onPlayNext: ((Track) -> Unit)? = null,
) {
    val title: String
    val subtitle: String
    val tracks: List<Track>
    val artworkSeed: Int
    val artworkPath: String?
    when (detail) {
        LibraryDetail.Favorites -> {
            title = "我的收藏"
            subtitle = "${favoriteTracks.size} 首歌曲"
            tracks = favoriteTracks
            artworkSeed = favoriteTracks.firstOrNull()?.artworkSeed ?: 9
            artworkPath = favoriteTracks.firstNotNullOfOrNull(Track::artworkPath)
        }
        is LibraryDetail.PlaylistDetail -> {
            val playlist = playlists.firstOrNull { it.id == detail.playlistId }
            title = playlist?.name.orEmpty()
            subtitle = playlist?.subtitle ?: "0 首歌曲"
            tracks = playlist?.tracks.orEmpty()
            artworkSeed = playlist?.artworkSeed ?: 0
            artworkPath = tracks.firstNotNullOfOrNull(Track::artworkPath)
        }
        is LibraryDetail.AlbumDetail -> {
            val albumTracks = (libraryTracks + playlists.flatMap(Playlist::tracks))
                .distinctBy(Track::id)
                .filter { it.album.ifBlank { "未知专辑" } == detail.album }
            title = detail.album
            subtitle = "${albumTracks.firstOrNull()?.artist?.ifBlank { "未知艺术家" }.orEmpty()} · ${albumTracks.size} 首歌曲"
            tracks = albumTracks
            artworkSeed = albumTracks.firstOrNull()?.artworkSeed ?: 0
            artworkPath = albumTracks.firstNotNullOfOrNull(Track::artworkPath)
        }
        is LibraryDetail.ArtistDetail -> {
            val artistTracks = (libraryTracks + playlists.flatMap(Playlist::tracks))
                .distinctBy(Track::id)
                .filter { it.artist.ifBlank { "未知艺术家" } == detail.artist }
            title = detail.artist
            subtitle = "${artistTracks.size} 首歌曲"
            tracks = artistTracks
            artworkSeed = artistTracks.firstOrNull()?.artworkSeed ?: 0
            artworkPath = artistTracks.firstNotNullOfOrNull(Track::artworkPath)
        }
    }
    val playable = tracks.filter { it.sourceUri != null }
    val playlistListState = rememberLazyListState()
    val detailAtmosphere = rememberAlbumAtmosphere(artworkSeed, artworkPath, tracks.firstOrNull()?.sourceUri)
    val isPlaylistDetail = detail is LibraryDetail.PlaylistDetail
    val detailWash = Brush.verticalGradient(
        listOf(
            detailAtmosphere.glow.copy(alpha = if (ResonanceColors.isDark) 0.16f else 0.10f),
            Color.Transparent,
        )
    )

    LazyColumn(
        state = playlistListState,
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(detailWash)
                    .padding(horizontal = pagePadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = ResonanceColors.TextPrimary)
                    }
                    Spacer(Modifier.weight(1f))
                    if (onExportPlaylist != null) {
                        TextButton(onClick = onExportPlaylist) {
                            Icon(Icons.Outlined.Sync, null, Modifier.size(16.dp), tint = ResonanceColors.Primary)
                            Spacer(Modifier.width(4.dp))
                            Text("导出", color = ResonanceColors.Primary)
                        }
                    }
                    if (onRenamePlaylist != null) {
                        TextButton(onClick = onRenamePlaylist) { Text("重命名", color = ResonanceColors.Muted) }
                    }
                    if (onDeletePlaylist != null) {
                        TextButton(onClick = onDeletePlaylist) { Text("删除歌单", color = ResonanceColors.Danger) }
                    }
                }
                BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 24.dp)) {
                    val wide = maxWidth >= 620.dp && androidx.compose.ui.platform.LocalDensity.current.fontScale < 1.5f
                    val coverContent: @Composable (Dp, Dp) -> Unit = { size, corner ->
                        Box(
                            Modifier
                                .galleryShadow(RoundedCornerShape(corner), depth = if (wide) 12.dp else 8.dp)
                                .clip(RoundedCornerShape(corner))
                                .border(1.dp, ResonanceColors.Divider, RoundedCornerShape(corner))
                        ) {
                            if (isPlaylistDetail) {
                                PlaylistMosaicArtwork(tracks, artworkSeed, Modifier.size(size), corner)
                            } else {
                                AlbumArtwork(artworkSeed, Modifier.size(size), corner, artworkPath, tracks.firstOrNull()?.sourceUri)
                            }
                        }
                    }
                    val copy: @Composable () -> Unit = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                title,
                                style = if (wide) MaterialTheme.typography.displayLarge else MaterialTheme.typography.headlineMedium,
                                color = ResonanceColors.TextPrimary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = ResonanceColors.Muted,
                            )
                            Spacer(Modifier.height(2.dp))
                            androidx.compose.foundation.layout.FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { playable.firstOrNull()?.let { onTrackSelected(it, playable) } },
                                    enabled = playable.isNotEmpty(),
                                    shape = ResonanceShapes.Capsule,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Default.PlayArrow, null, Modifier.size(20.dp)); Spacer(Modifier.width(6.dp)); Text("播放全部")
                                }
                                FilledTonalButton(
                                    onClick = { onToggleShufflePlay(playable) },
                                    enabled = playable.isNotEmpty(),
                                    shape = ResonanceShapes.Capsule,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Default.Shuffle, null, Modifier.size(20.dp)); Spacer(Modifier.width(6.dp)); Text("随机播放")
                                }
                            }
                        }
                    }
                    if (wide) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                        coverContent(212.dp, 18.dp)
                        Box(Modifier.weight(1f)) { copy() }
                    } else Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            coverContent(108.dp, 14.dp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(title, style = MaterialTheme.typography.headlineMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"), color = ResonanceColors.Muted)
                            }
                        }
                        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { playable.firstOrNull()?.let { onTrackSelected(it, playable) } },
                                enabled = playable.isNotEmpty(),
                                shape = ResonanceShapes.Capsule,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("播放全部")
                            }
                            FilledTonalButton(
                                onClick = { onToggleShufflePlay(playable) },
                                enabled = playable.isNotEmpty(),
                                shape = ResonanceShapes.Capsule,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Default.Shuffle, null); Spacer(Modifier.width(6.dp)); Text("随机播放")
                            }
                        }
                    }
                }
                HorizontalDivider(color = ResonanceColors.Divider, thickness = Dp.Hairline)
            }
        }
        if (tracks.isEmpty()) {
            item {
                Text(
                    "这里还没有歌曲",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ResonanceColors.Dim,
                    modifier = Modifier.padding(horizontal = pagePadding, vertical = 28.dp),
                )
            }
        }
        itemsIndexed(tracks, key = { index, track -> "detail-${track.id}-$index" }) { index, track ->
            TrackRow(
                track = track,
                selected = playerState.currentTrack?.id == track.id,
                isPlaying = playerState.currentTrack?.id == track.id && playerState.isPlaying,
                onClick = { onTrackSelected(track, playable) },
                userPlaylists = userPlaylists,
                onPlaylistMembershipChange = onPlaylistMembershipChange,
                onDeleteLocalTrack = onDeleteLocalTrack,
                onToggleFavorite = onToggleFavorite,
                index = index + 1,
                isMultiSelectMode = isMultiSelectMode,
                isMultiSelected = selectedTrackIds.contains(track.id),
                onToggleMultiSelect = { onToggleTrackSelect(track.id) },
                onPlayNext = onPlayNext,
                modifier = Modifier.padding(horizontal = pagePadding).then(if (LocalReducedMotion.current) Modifier else Modifier.animateItem()),
            )
        }
    }
}

@Composable
private fun SearchResultList(
    query: String,
    tracks: List<Track>,
    playerState: PlayerState,
    onTrackSelected: (Track, List<Track>?) -> Unit,
    userPlaylists: List<Playlist>,
    onPlaylistMembershipChange: (Track, String, Boolean) -> Unit,
    onDeleteLocalTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    isMultiSelectMode: Boolean = false,
    selectedTrackIds: Set<String> = emptySet(),
    onToggleTrackSelect: (String) -> Unit = {},
    contentPadding: PaddingValues,
    onPlayNext: ((Track) -> Unit)? = null,
) {
    val trimmed = query.trim()
    val results = localSearchResults(query, tracks)
    LazyColumn(contentPadding = contentPadding, modifier = Modifier.fillMaxSize()) {
        if (trimmed.isNotEmpty() && results.isEmpty()) {
            item {
                Column(Modifier.fillMaxWidth().padding(vertical = 36.dp)) {
                    Text("没有找到「$trimmed」", style = MaterialTheme.typography.titleMedium, color = ResonanceColors.TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "换个关键词试试，支持歌名、歌手、专辑及拼音首字母缩写。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ResonanceColors.Dim,
                    )
                }
            }
        }
        itemsIndexed(results, key = { index, track -> "search-${track.id}-$index" }) { _, track ->
            TrackRow(
                track = track,
                selected = playerState.currentTrack?.id == track.id,
                isPlaying = playerState.currentTrack?.id == track.id && playerState.isPlaying,
                onClick = { onTrackSelected(track, results) },
                userPlaylists = userPlaylists,
                onPlaylistMembershipChange = onPlaylistMembershipChange,
                onDeleteLocalTrack = onDeleteLocalTrack,
                onToggleFavorite = onToggleFavorite,
                isMultiSelectMode = isMultiSelectMode,
                isMultiSelected = selectedTrackIds.contains(track.id),
                onToggleMultiSelect = { onToggleTrackSelect(track.id) },
                onPlayNext = onPlayNext,
                modifier = if (LocalReducedMotion.current) Modifier else Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun LibraryLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = ResonanceColors.Primary, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(14.dp))
            Text("正在整理音乐库…", style = MaterialTheme.typography.titleSmall, color = ResonanceColors.Muted)
        }
    }
}

@Composable
internal fun EmptyLibrary(onCreatePlaylist: () -> Unit, onImport: () -> Unit, message: String?, onSearch: () -> Unit) {
    val feature = LocalMusicFeatures.current
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        MusicStageBackdrop(7, false, Modifier.matchParentSize())
        val largeText = LocalDensity.current.fontScale > 1.2f
        val showSleeves = maxHeight >= 440.dp
        val sleeveSize = if (largeText || maxHeight < 600.dp) 120.dp else 208.dp
        Column(Modifier.widthIn(max = 520.dp).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (message != null) {
                Surface(color = ResonanceColors.PrimarySoft, shape = RoundedCornerShape(12.dp)) {
                    Text(message, color = ResonanceColors.Primary, style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp))
                }
                Spacer(Modifier.height(16.dp))
            }
            if (showSleeves) {
                Box(Modifier.size(sleeveSize).padding(12.dp), contentAlignment = Alignment.Center) {
                    AlbumArtwork(2, Modifier.fillMaxSize().graphicsLayer { rotationZ = -12f; translationX = -16.dp.toPx() }, 10.dp)
                    AlbumArtwork(1, Modifier.fillMaxSize().graphicsLayer { rotationZ = 10f; translationX = 14.dp.toPx() }, 10.dp)
                    AlbumArtwork(7, Modifier.fillMaxSize().galleryShadow(RoundedCornerShape(10.dp), 16.dp).musicSleevePerspective(), 10.dp)
                }
                Spacer(Modifier.height(28.dp))
            }
            Text("你的音乐，从这里开始", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold, color = ResonanceColors.TextPrimary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text("搜一首想听的歌，或导入本机收藏。", style = MaterialTheme.typography.bodyMedium,
                color = ResonanceColors.Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { feature?.searchOnline = true; onSearch() }, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(16.dp)) {
                    if (!largeText) { Icon(Icons.Default.Search, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
                    Text("搜索歌曲", maxLines = 1)
                }
                OutlinedButton(onClick = onImport, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(16.dp)) {
                    if (!largeText) { Icon(Icons.Default.FolderOpen, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
                    Text("导入音乐", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onCreatePlaylist, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("新建歌单")
            }
        }
    }
}
// ---------------------------------------------------------------------------
// 发现（全局搜索）
// ---------------------------------------------------------------------------

@Composable
private fun DiscoverScreen(
    libraryTracks: List<Track>,
    playlists: List<Playlist>,
    playerState: PlayerState,
    onTrackSelected: (Track, List<Track>?) -> Unit,
    userPlaylists: List<Playlist>,
    onPlaylistMembershipChange: (Track, String, Boolean) -> Unit,
    onDeleteLocalTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    compact: Boolean,
    onOpenBatchEnrich: (List<Track>) -> Unit,
    onBatchDelete: (List<Track>) -> Unit,
    onBatchAddToPlaylist: (List<Track>, String) -> Unit,
    onCreatePlaylist: () -> Unit,
    onPlayNext: (Track) -> Unit = {},
) {
    val feature = LocalMusicFeatures.current
    var localQuery by rememberSaveable { mutableStateOf("") }
    val query = feature?.searchQuery ?: localQuery
    fun updateQuery(value: String) { if (feature != null) feature.searchQuery = value else localQuery = value }
    val focusRequester = remember { FocusRequester() }
    val online = feature?.searchOnline == true
    LaunchedEffect(feature?.searchFocusRequest) { focusRequester.requestFocus() }
    var selecting by rememberSaveable { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<String>()) }
    var showDelete by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var isSemanticSearch by rememberSaveable { mutableStateOf(false) }
    val pagePadding = if (compact) 20.dp else 40.dp
    val allKnownTracks = remember(libraryTracks, playlists) {
        (libraryTracks + playlists.flatMap(Playlist::tracks)).distinctBy(Track::id)
    }

    val results = localSearchResults(query, allKnownTracks)
    val selectedTracks = remember(allKnownTracks, selectedIds) { allKnownTracks.filter { it.id in selectedIds } }
    fun toggle(id: String) { selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id }
    ResonanceBackHandler(enabled = selecting) { selecting = false; selectedIds = emptySet() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(end = pagePadding), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "搜索",
            style = MaterialTheme.typography.headlineLarge,
            color = ResonanceColors.TextPrimary,
            modifier = Modifier.weight(1f).padding(start = pagePadding, top = 14.dp, bottom = 10.dp),
        )
        if (!online) IconButton(onClick = { selecting = !selecting; selectedIds = emptySet() }) {
            Icon(if (selecting) Icons.Default.Close else Icons.Default.Checklist,
                contentDescription = if (selecting) "退出搜索多选" else "多选搜索结果", tint = ResonanceColors.Muted)
        }
        }
        OutlinedTextField(
            value = query,
            onValueChange = ::updateQuery,
            modifier = Modifier.fillMaxWidth().padding(horizontal = pagePadding).focusRequester(focusRequester),
            placeholder = { Text(if (isSemanticSearch) "输入一句话意图找歌（如：雨天听的慢歌、140 BPM 燃歌）" else "搜索歌名、歌手或专辑", color = ResonanceColors.Dim) },
            leadingIcon = { Icon(if (isSemanticSearch) Icons.Default.AutoAwesome else Icons.Default.Search, contentDescription = null, tint = if (isSemanticSearch) ResonanceColors.Primary else ResonanceColors.Dim) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { updateQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "清空", tint = ResonanceColors.Muted)
                    }
                }
            } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { if (online && query.isNotBlank()) feature?.searchSources(query) }),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ResonanceColors.Primary,
                unfocusedBorderColor = ResonanceColors.Divider,
                focusedContainerColor = ResonanceColors.Raised,
                unfocusedContainerColor = ResonanceColors.Raised,
                cursorColor = ResonanceColors.Primary,
            ),
        )
        if (feature != null) Row(Modifier.padding(horizontal = pagePadding), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!online && !isSemanticSearch, { isSemanticSearch = false; feature.searchOnline = false; selecting = false }, label = { Text("本地") })
            FilterChip(online && !isSemanticSearch, { isSemanticSearch = false; feature.searchOnline = true; selecting = false }, label = { Text("在线") })
            FilterChip(isSemanticSearch, { isSemanticSearch = true; feature.searchOnline = false; selecting = false }, label = { Text("AI 语义") })
        }
        if (isSemanticSearch) {
            SemanticSongSearch(
                query = query,
                libraryTracks = allKnownTracks,
                onTrackSelected = { onTrackSelected(it, null) },
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = pagePadding),
            )
        } else if (online) {
            OnlineSongSearch(query, Modifier.fillMaxWidth().weight(1f).padding(horizontal = pagePadding))
        } else {
        if (selecting) MultiSelectToolbar(
            selectedCount = selectedTracks.size, currentViewTracks = results, selectedTrackIds = selectedIds,
            onSelectAll = { selectedIds = selectedIds + results.map(Track::id) },
            onDeselectAll = { selectedIds = emptySet() },
            onSelectMissingOnly = { selectedIds = results.filter { it.isMissingAnyMetadata }.map(Track::id).toSet() },
            onEnrichSelected = { onOpenBatchEnrich(selectedTracks) },
            onAddToPlaylist = { showAdd = true }, onDeleteSelected = { showDelete = true },
            onExitMultiSelect = { selecting = false; selectedIds = emptySet() },
            modifier = Modifier.padding(horizontal = pagePadding),
        )
        Spacer(Modifier.height(6.dp))
        if (query.trim().isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = ResonanceColors.Dimmer, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("搜索本地音乐", style = MaterialTheme.typography.titleSmall, color = ResonanceColors.Muted)
                    Text("按歌名、歌手或专辑查找", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
                }
            }
        } else {
            SearchResultList(
                query = query,
                tracks = allKnownTracks,
                playerState = playerState,
                onTrackSelected = onTrackSelected,
                userPlaylists = userPlaylists,
                onPlaylistMembershipChange = onPlaylistMembershipChange,
                onDeleteLocalTrack = onDeleteLocalTrack,
                onToggleFavorite = onToggleFavorite,
                isMultiSelectMode = selecting,
                selectedTrackIds = selectedIds,
                onToggleTrackSelect = ::toggle,
                contentPadding = PaddingValues(horizontal = pagePadding, vertical = 10.dp),
                onPlayNext = onPlayNext,
            )
        }
        }
    }
    if (showDelete && selectedTracks.isNotEmpty()) BatchDeleteTracksDialog(selectedTracks.size,
        onDismiss = { showDelete = false }, onConfirm = {
            onBatchDelete(selectedTracks); showDelete = false; selecting = false; selectedIds = emptySet()
        })
    if (showAdd && selectedTracks.isNotEmpty()) BatchAddToPlaylistDialog(userPlaylists, selectedTracks.size,
        onDismiss = { showAdd = false }, onSelectPlaylist = { id ->
            onBatchAddToPlaylist(selectedTracks, id); showAdd = false; selecting = false; selectedIds = emptySet()
        }, onCreateNewPlaylist = { showAdd = false; onCreatePlaylist() })

}

@Composable
private fun PlayingPlaceholderScreen(onOpenLibrary: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Default.PlayCircle, contentDescription = null, tint = ResonanceColors.Dimmer, modifier = Modifier.size(52.dp))
        Spacer(Modifier.height(14.dp))
        Text("还没有在播放的音乐", style = MaterialTheme.typography.titleMedium, color = ResonanceColors.TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text("去音乐库挑一首开始播放", style = MaterialTheme.typography.bodyMedium, color = ResonanceColors.Dim)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onOpenLibrary,
            shape = ResonanceShapes.Button,
            colors = ButtonDefaults.buttonColors(containerColor = ResonanceColors.Primary, contentColor = MaterialTheme.colorScheme.onPrimary),
        ) {
            Text("打开音乐库", style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ---------------------------------------------------------------------------
// 我的 / 工具页（导入、同步、设置）
// ---------------------------------------------------------------------------

// ---------------------------------------------------------------------------
// 歌曲列表项（核心组件，扁平化）
// ---------------------------------------------------------------------------

@Composable
private fun TrackRow(
    track: Track,
    selected: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    userPlaylists: List<Playlist>,
    onPlaylistMembershipChange: (Track, String, Boolean) -> Unit,
    onDeleteLocalTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    modifier: Modifier = Modifier,
    index: Int? = null,
    isMultiSelectMode: Boolean = false,
    isMultiSelected: Boolean = false,
    onToggleMultiSelect: () -> Unit = {},
    onEditTrack: ((Track) -> Unit)? = null,
    onPlayNext: ((Track) -> Unit)? = null,
) {
    val feature = LocalMusicFeatures.current
    val featureState = feature?.assistant?.state?.collectAsState()?.value
    val foreground = feature?.services?.foreground?.collectAsState()?.value
    val readable by produceState(track.sourceUri != null, track.sourceUri, foreground) {
        value = feature?.services?.audioFileAvailable(track) ?: (track.sourceUri != null)
    }
    val available = track.sourceUri != null && readable
    val unavailableLabel = when {
        feature?.unavailableOrigins?.contains(track.id) == true -> "来源不可用"
        featureState?.releasedDownloadIds?.contains(track.id) == true -> "已释放下载"
        track.sourceUri != null -> "文件不可用"
        else -> "尚未匹配"
    }
    var menuExpanded by remember(track.id) { mutableStateOf(false) }
    val dividerIndent = if (isMultiSelectMode) 44.dp else if (index != null) 34.dp else 58.dp
    val rowInteraction = remember { MutableInteractionSource() }
    val rowHighlight = when {
        isMultiSelected -> ResonanceColors.PrimarySoft.copy(alpha = if (ResonanceColors.isDark) 0.24f else 0.14f)
        selected -> ResonanceColors.PrimarySoft
        else -> Color.Transparent
    }
    val animatedBg by animateColorAsState(
        targetValue = rowHighlight,
        animationSpec = tween(motionDuration(ResonanceMotionTokens.StateDuration)),
        label = "trackRowBg",
    )
    val animatedTitleColor by animateColorAsState(
        targetValue = if (isMultiSelected || selected) ResonanceColors.Primary else ResonanceColors.TextPrimary,
        animationSpec = tween(motionDuration(ResonanceMotionTokens.StateDuration)),
        label = "trackRowTitleColor",
    )

    val reduced = LocalReducedMotion.current
    val activeBarHeight by animateDpAsState(
        targetValue = if (selected && !isMultiSelectMode) 26.dp else 0.dp,
        animationSpec = if (reduced) tween(0) else spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "trackActiveBar",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .resonancePressable(rowInteraction, pressedScale = 0.988f)
                .clip(RoundedCornerShape(12.dp))
                .background(animatedBg)
                .clickable(
                    interactionSource = rowInteraction,
                    indication = ripple(),
                    role = Role.Button,
                    onClick = {
                        if (isMultiSelectMode) {
                            onToggleMultiSelect()
                        } else {
                            onClick()
                        }
                    },
                )
                .heightIn(min = 64.dp)
                .semantics { this.selected = selected; stateDescription = if (!available) unavailableLabel else if (selected) "当前曲目" else "可播放" }
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.padding(end = 6.dp).width(3.dp).height(activeBarHeight)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected && !isMultiSelectMode) ResonanceColors.Primary else Color.Transparent))
            if (isMultiSelectMode) {
                Checkbox(
                    checked = isMultiSelected,
                    onCheckedChange = { onToggleMultiSelect() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = ResonanceColors.Primary,
                        uncheckedColor = ResonanceColors.Dim,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
            if (index != null && !isMultiSelectMode) {
                Box(Modifier.width(34.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "%02d".format(index),
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = if (selected) ResonanceColors.Primary else ResonanceColors.Dim,
                    )
                }
            } else {
                AlbumArtwork(
                    track.artworkSeed,
                    Modifier.size(46.dp),
                    9.dp,
                    track.artworkPath,
                    audioSource = track.sourceUri,
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selected && !isMultiSelectMode) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NowPlayingIndicator(isPlaying = isPlaying)
                            Spacer(Modifier.width(7.dp))
                        }
                    }
                    Text(
                        track.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = animatedTitleColor,
                        fontWeight = if (isMultiSelected || selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (!available) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            unavailableLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = ResonanceColors.Dim,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ResonanceColors.Soft)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    track.artist.ifBlank { "未知艺术家" },
                    style = MaterialTheme.typography.bodySmall,
                    color = ResonanceColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                track.durationText,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = ResonanceColors.Dim,
            )
            if (!isMultiSelectMode) {
                Box {
                    AccessibleIconButton("更多操作", onClick = { menuExpanded = true },
                        modifier = if (selected) Modifier.tutorialTarget(TutorialTarget.TrackMenu) else Modifier) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "更多操作",
                            tint = ResonanceColors.Dim,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (track.isFavorite) "取消收藏" else "收藏") },
                            leadingIcon = {
                                Icon(
                                    if (track.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (track.isFavorite) ResonanceColors.Primary else ResonanceColors.Muted,
                                )
                            },
                            onClick = {
                                onToggleFavorite(track)
                                menuExpanded = false
                            },
                        )
                        if (onPlayNext != null && available && !track.sourceUri.isNullOrBlank()) {
                            DropdownMenuItem(
                                text = { Text("下一首播放") },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.QueueMusic,
                                        contentDescription = null,
                                        tint = ResonanceColors.TextPrimary,
                                    )
                                },
                                onClick = {
                                    onPlayNext(track)
                                    menuExpanded = false
                                },
                            )
                        }
                        if (onEditTrack != null) {
                            DropdownMenuItem(
                                text = { Text("编辑歌曲信息") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = ResonanceColors.TextPrimary,
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onEditTrack(track)
                                },
                            )
                        }
                        if (userPlaylists.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("先新建一个歌单") },
                                onClick = { menuExpanded = false },
                                enabled = false,
                            )
                        } else {
                            userPlaylists.forEach { playlist ->
                                val included = playlist.tracks.any { it.id == track.id }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (included) "从「${playlist.name}」移出" else "加入「${playlist.name}」",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    leadingIcon = if (included) {
                                        { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ResonanceColors.Primary) }
                                    } else null,
                                    onClick = {
                                        onPlaylistMembershipChange(track, playlist.id, !included)
                                        menuExpanded = false
                                    },
                                )
                            }
                        }
                        if (available && !track.sourceUri.isNullOrBlank()) {
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("删除本地音频文件", color = ResonanceColors.Danger) },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = ResonanceColors.Danger) },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteLocalTrack(track)
                                },
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            color = ResonanceColors.Divider,
            thickness = Dp.Hairline,
            modifier = Modifier.padding(start = dividerIndent),
        )
    }
}

@Composable
internal fun NowPlayingIndicator(isPlaying: Boolean) {
    if (!isPlaying || LocalReducedMotion.current || !LocalAppForeground.current) {
        Icon(Icons.Default.GraphicEq, contentDescription = "当前曲目", tint = ResonanceColors.Primary, modifier = Modifier.size(18.dp))
        return
    }
    val transition = rememberInfiniteTransition(label = "playingBars")
    val phase = transition.animateFloat(0f, (2 * kotlin.math.PI).toFloat(),
        infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "playingPhase")
    val color = ResonanceColors.Primary
    Canvas(Modifier.width(18.dp).height(16.dp).semantics { contentDescription = "正在播放" }) {
        val barWidth = 3.dp.toPx()
        for (i in 0..3) {
            val fraction = ((sin(phase.value + i * 1.2f) + 1f) * 0.38f + 0.24f).coerceIn(0.2f, 1f)
            val height = size.height * fraction
            drawRoundRect(color, androidx.compose.ui.geometry.Offset(i * 5.dp.toPx(), size.height - height),
                androidx.compose.ui.geometry.Size(barWidth, height), androidx.compose.ui.geometry.CornerRadius(barWidth / 2))
        }
    }
}

// ---------------------------------------------------------------------------
// Mini Player（水润悬浮磨砂胶囊）
// ---------------------------------------------------------------------------

@Composable
private fun MiniPlayer(
    playerState: PlayerState,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    compact: Boolean,
    integrated: Boolean = false,
    onToggleShuffle: () -> Unit = {},
    onCycleRepeat: () -> Unit = {},
    onCyclePlaybackMode: (() -> Unit)? = null,
    onVolumeChange: (Float) -> Unit = {},
    onToggleFavorite: (Track) -> Unit = {},
) {
    val track = playerState.currentTrack ?: return
    val isPlaying = playerState.isPlaying
    val reduced = LocalReducedMotion.current
    val progress = playerState.progress.coerceIn(0f, 1f)
    val smoothProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = if (reduced) tween(0) else tween(180),
        label = "miniPlayerProgress",
    )

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .tutorialTarget(TutorialTarget.MiniPlayer)
            .then(
                if (integrated) Modifier
                else Modifier.background(ResonanceColors.CanvasElevated)
            )
            .playerExpansionSource()
    ) {
        val wide = maxWidth >= 850.dp
        if (!integrated) {
            // Top-edge full-width hairline progress beam anchored to the desktop listening dock
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(ResonanceColors.Divider)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(smoothProgress)
                        .fillMaxHeight()
                        .background(ResonanceColors.Primary)
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = if (integrated) 58.dp else 76.dp)
                .padding(horizontal = if (integrated) 10.dp else 24.dp, vertical = if (integrated) 5.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .clip(ResonanceShapes.Button)
                    .clickable(role = Role.Button, onClick = onOpenNowPlaying)
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "打开正在播放详情与歌词" },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AlbumArtwork(
                    track.artworkSeed,
                    Modifier.size(if (integrated) 42.dp else 48.dp).playerExpansionSource(artwork = true),
                    9.dp,
                    track.artworkPath,
                    track.sourceUri,
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        track.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ResonanceColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        if (playerState.isBuffering) "正在缓冲…" else if (playerState.isPreparing) "正在准备…" else track.artist.ifBlank { "未知艺术家" },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (playerState.isBuffering || playerState.isPreparing) ResonanceColors.Primary else ResonanceColors.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (wide) {
                IconButton({ onToggleFavorite(track) }) {
                    Icon(
                        if (track.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        "收藏当前歌曲",
                        Modifier.size(20.dp),
                        tint = if (track.isFavorite) ResonanceColors.Primary else ResonanceColors.Muted,
                    )
                }
            }
            Row(
                if (wide) Modifier.weight(1.05f) else Modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (wide) {
                    val mode = com.resonance.player.model.currentPlaybackPlayMode(playerState.shuffleEnabled, playerState.repeatMode)
                    IconButton(onCyclePlaybackMode ?: { if (playerState.shuffleEnabled) onToggleShuffle() else onCycleRepeat() }) {
                        Icon(
                            when (mode) {
                                com.resonance.player.model.PlaybackPlayMode.ListLoop -> Icons.Default.Repeat
                                com.resonance.player.model.PlaybackPlayMode.Shuffle -> Icons.Default.Shuffle
                                com.resonance.player.model.PlaybackPlayMode.RepeatOne -> Icons.Default.RepeatOne
                            },
                            "播放模式：${mode.label}",
                            Modifier.size(19.dp),
                            tint = if (mode != com.resonance.player.model.PlaybackPlayMode.ListLoop) ResonanceColors.Primary else ResonanceColors.Muted,
                        )
                    }
                }
                if (!compact) TactileMiniSkipButton(Icons.Default.SkipPrevious, "上一首", onPrevious)
                if (integrated) {
                    val playInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onTogglePlay,
                        interactionSource = playInteraction,
                        modifier = Modifier.liquidButtonPull(maxPull = 6.dp).resonancePressable(playInteraction, pressedScale = 0.86f),
                    ) {
                        if (playerState.isLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = ResonanceColors.Primary)
                        else AnimatedContent(
                            targetState = isPlaying,
                            transitionSpec = {
                                if (reduced) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                else (scaleIn(initialScale = 0.72f, animationSpec = spring(dampingRatio = 0.62f, stiffness = 480f)) +
                                    fadeIn(tween(120))) togetherWith
                                    (scaleOut(targetScale = 0.72f, animationSpec = tween(100)) + fadeOut(tween(90)))
                            },
                            label = "miniPlayPauseMorph",
                        ) { playing ->
                            Icon(
                                if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                if (playing) "暂停" else "播放",
                                Modifier.size(26.dp),
                                tint = ResonanceColors.TextPrimary,
                            )
                        }
                    }
                } else {
                    TactileMiniPlayButton(isPlaying, onTogglePlay, playerState.isLoading)
                }
                TactileMiniSkipButton(Icons.Default.SkipNext, "下一首", onNext)
            }
            if (wide) {
                Row(
                    Modifier.weight(0.95f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        "${formatPlaybackPosition(track.durationText, progress)} / ${track.durationText}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = ResonanceColors.Dim,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    IconButton(onOpenNowPlaying) {
                        Icon(Icons.AutoMirrored.Filled.QueueMusic, "打开播放详情与队列", Modifier.size(20.dp), tint = ResonanceColors.Muted)
                    }
                    Icon(Icons.Default.VolumeUp, null, Modifier.size(18.dp), tint = ResonanceColors.Muted)
                    Spacer(Modifier.width(6.dp))
                    com.resonance.player.ui.common.SoftRefinedVolumeSlider(
                        volume = playerState.volume,
                        onVolumeChange = onVolumeChange,
                        modifier = Modifier.width(104.dp),
                    )
                }
            }
        }
        if (integrated) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 1.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(ResonanceColors.Divider.copy(alpha = 0.55f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(smoothProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(ResonanceColors.Primary)
                )
            }
        }
    }
}

@Composable
private fun TactileMiniPlayButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    isLoading: Boolean = false,
) {
    SoftMiniPlayButton(
        isPlaying = isPlaying,
        onClick = onClick,
        isLoading = isLoading,
    )
}

@Composable
private fun TactileMiniSkipButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    SoftMiniSkipButton(
        isNext = icon == Icons.Default.SkipNext,
        onClick = onClick,
    )
}

internal fun formatPlaybackPosition(durationText: String, progress: Float): String {
    val total = com.resonance.player.model.durationTextToSeconds(durationText)
    if (total <= 0) return "0:00"
    val elapsed = (total * progress.coerceIn(0f, 1f)).toInt()
    return "%d:%02d".format(elapsed / 60, elapsed % 60)
}

// ---------------------------------------------------------------------------
// 通用组件
// ---------------------------------------------------------------------------

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    ResonanceBrandMark(modifier = modifier, size = 34.dp)
}

@Composable
fun AlbumArtwork(seed: Int, modifier: Modifier = Modifier, cornerRadius: Dp = 12.dp, artworkPath: String? = null, audioSource: String? = null) {
    val artworkRevision by com.resonance.player.platform.ArtworkMemoryCache.revision.collectAsState()
    val decoded by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, artworkPath, audioSource, artworkRevision) {
        value = withContext(Dispatchers.IO) {
            artworkPath?.takeIf(String::isNotBlank)?.let { com.resonance.player.platform.ArtworkMemoryCache.load(it) }
                ?: audioSource?.takeIf(String::isNotBlank)?.let { com.resonance.player.platform.ArtworkMemoryCache.load("embedded:" + it) }
        }
    }
    val artwork = decoded
    if (artwork != null) {
        Image(
            bitmap = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(cornerRadius)),
        )
        return
    }
    GenerativeAlbumSleeve(seed, modifier, cornerRadius)
}

@Composable
private fun localSearchResults(query: String, tracks: List<Track>): List<Track> {
    val indexed by produceState<Pair<List<Track>, LibrarySearchIndex>?>(null, tracks) {
        value = tracks to withContext(Dispatchers.Default) { LibrarySearchIndex.build(tracks) }
    }
    val trimmed = query.trim()
    val result by produceState<Pair<String, List<Track>>>("" to emptyList(), trimmed, indexed) {
        value = trimmed to emptyList()
        val current = indexed
        if (trimmed.isNotEmpty() && current != null && current.first == tracks) {
            delay(120)
            value = trimmed to withContext(Dispatchers.Default) { current.second.search(trimmed) }
        }
    }
    return if (result.first == trimmed && indexed?.first == tracks) result.second else emptyList()
}

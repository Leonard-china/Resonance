package com.resonance.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.resonance.player.data.PreviewLibrary
import com.resonance.player.design.*
import com.resonance.player.model.LyricsUiState
import com.resonance.player.model.PlayerState
import com.resonance.player.model.ThemeMode
import javax.swing.SwingUtilities
import kotlin.math.abs
import kotlin.test.*

@OptIn(ExperimentalComposeUiApi::class)
class LiquidMotionTest {
    private class MutableInputMode(initial: InputMode = InputMode.Touch) : InputModeManager {
        override var inputMode by mutableStateOf(initial)
        override fun requestInputMode(inputMode: InputMode): Boolean {
            this.inputMode = inputMode
            return true
        }
    }

    private inline fun ImageComposeScene.rendering(block: (ImageComposeScene) -> Unit) {
        try {
            block(this)
        } finally {
            close()
        }
    }

    private fun ImageComposeScene.allNodes(): List<SemanticsNode> {
        fun walk(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::walk)
        return semanticsOwners.flatMap { walk(it.unmergedRootSemanticsNode) }
    }

    private fun ImageComposeScene.tagNode(tag: String): SemanticsNode =
        allNodes().firstOrNull { it.config.getOrNull(SemanticsProperties.TestTag) == tag }
            ?: error("Missing testTag $tag")

    @Test
    fun motionMathCurvesAreBoundedAndMonotonic() {
        assertTrue(LiquidMotion.stiffnessFor(0.20f) in 970f..1000f)
        assertTrue(LiquidMotion.stiffnessFor(0.50f) in 155f..162f)

        val d = 100f
        val r1 = LiquidMotion.rubberBand(20f, d)
        val r2 = LiquidMotion.rubberBand(200f, d)
        val r3 = LiquidMotion.rubberBand(10_000f, d)
        assertTrue(r1 > 0f && r2 > r1 && r3 > r2 && r3 < d, "rubberBand must increase monotonically below $d")
        assertEquals(-r2, LiquidMotion.rubberBand(-200f, d), 0.001f)
        assertEquals(0f, LiquidMotion.rubberBand(0f, d))

        assertEquals(1f, LiquidMotion.volumePreservingHeight(80f, 80f))
        assertEquals(1f, LiquidMotion.volumePreservingHeight(80f, 60f))
        val midH = LiquidMotion.volumePreservingHeight(80f, 110f)
        assertTrue(midH in LiquidMotion.IndicatorMinHeightFraction..0.95f, "Stretched height: $midH")
        assertEquals(LiquidMotion.IndicatorMinHeightFraction, LiquidMotion.volumePreservingHeight(80f, 500f))

        assertEquals(1f, LiquidMotion.velocityStretch(0f))
        assertEquals(1.08f, LiquidMotion.velocityStretch(100_000f, maxStretch = 0.08f), 0.001f)
    }

    @Test
    fun liquidDropletIndicatorStretchesInFlightAndSurvivesRapidRedirection() {
        SwingUtilities.invokeAndWait {
            val selected = mutableIntStateOf(0)
            val reduced = mutableStateOf(false)
            val inputMode = MutableInputMode(InputMode.Touch)
            var captured: LiquidIndicatorState? = null
            ImageComposeScene(400, 80, density = Density(1f)) {
                CompositionLocalProvider(LocalInputModeManager provides inputMode) {
                    ResonanceTheme(ThemeMode.Light, reducedMotion = reduced.value) {
                        val state = rememberLiquidIndicatorState(
                            selectedIndex = selected.intValue,
                            count = 4,
                            cellWidthPx = 100f,
                            insetPx = 4f,
                            instant = LocalReducedMotion.current || LocalInputModeManager.current.inputMode == InputMode.Keyboard,
                        )
                        SideEffect { captured = state }
                        Box(Modifier.fillMaxSize()) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .liquidIndicator(state)
                                    .background(ResonanceColors.PrimarySoft)
                            )
                        }
                    }
                }
            }.rendering { scene ->
                var time = 0L
                fun frames(n: Int) { repeat(n) { time += 16_666_667L; scene.render(time).close() } }
                frames(3)
                val s = assertNotNull(captured)
                assertEquals(92f, s.endPx - s.startPx, 0.5f)

                // Jump 0 -> 3: leading edge must spring ahead, stretching width and squashing height.
                selected.intValue = 3
                var maxWidth = 0f
                var minHeight = 1f
                repeat(12) {
                    frames(1)
                    val w = s.endPx - s.startPx
                    if (w > maxWidth) maxWidth = w
                    if (s.heightFraction < minHeight) minHeight = s.heightFraction
                }
                assertTrue(maxWidth > 110f, "Droplet must stretch past rest width 92px in flight, saw $maxWidth")
                assertTrue(minHeight < 0.96f, "Droplet height must squash to preserve area, saw $minHeight")

                // Rapid redirection mid-flight: 3 -> 1 -> 2 must remain continuous without jumping.
                val centerBefore = s.centerPx
                selected.intValue = 1
                frames(2)
                assertTrue(abs(s.centerPx - centerBefore) < 80f, "Redirection must stay continuous")
                selected.intValue = 2
                frames(60)
                assertEquals(204f, s.startPx, 1.5f)
                assertEquals(296f, s.endPx, 1.5f)
                assertEquals(1f, s.heightFraction, 0.01f)

                // Reduced motion jumps immediately without stretch.
                reduced.value = true
                frames(2)
                selected.intValue = 0
                frames(2)
                assertEquals(4f, s.startPx, 0.5f)
                assertEquals(96f, s.endPx, 0.5f)
            }
        }
    }

    @Test
    fun liquidIndicatorDragLiftsTracksRubberBandAndProjectsVelocity() {
        SwingUtilities.invokeAndWait {
            val selected = mutableIntStateOf(0)
            val inputMode = MutableInputMode(InputMode.Touch)
            var captured: LiquidIndicatorState? = null
            ImageComposeScene(400, 64, density = Density(1f)) {
                CompositionLocalProvider(LocalInputModeManager provides inputMode) {
                    ResonanceTheme(ThemeMode.Dark) {
                        val state = rememberLiquidIndicatorState(
                            selectedIndex = selected.intValue,
                            count = 4,
                            cellWidthPx = 100f,
                            insetPx = 4f,
                        )
                        SideEffect { captured = state }
                        Box(
                            Modifier
                                .fillMaxSize()
                                .liquidIndicatorDrag(
                                    state = state,
                                    selectedIndex = { selected.intValue },
                                    onSelect = { selected.intValue = it },
                                )
                        ) {
                            Box(Modifier.matchParentSize().liquidIndicator(state).background(ResonanceColors.PrimarySoft))
                        }
                    }
                }
            }.rendering { scene ->
                var time = 0L
                fun frames(n: Int) { repeat(n) { time += 16_666_667L; scene.render(time).close() } }
                fun send(type: PointerEventType, x: Float, stepFrames: Int = 1) {
                    scene.sendPointerEvent(type, Offset(x, 32f), timeMillis = time / 1_000_000L)
                    frames(stepFrames)
                }
                frames(3)
                val s = assertNotNull(captured)

                // Fast flick rightward from tab 0: lifts droplet and projects velocity past tab 1 into tab 2 or 3.
                send(PointerEventType.Press, 50f)
                send(PointerEventType.Move, 85f)
                send(PointerEventType.Move, 130f)
                send(PointerEventType.Move, 180f)
                frames(2)
                assertTrue(s.liftFraction > 0.2f, "Dragging must lift the droplet, saw ${s.liftFraction}")
                send(PointerEventType.Release, 215f)
                frames(50)
                assertTrue(selected.intValue >= 2, "Velocity projection should land on tab 2 or 3, got ${selected.intValue}")
                assertEquals(0f, s.liftFraction, 0.02f)

                // Over-drag past right edge must rubber-band rather than fly off the track.
                send(PointerEventType.Press, 350f)
                send(PointerEventType.Move, 380f)
                send(PointerEventType.Move, 520f)
                frames(6)
                assertTrue(s.centerPx > 350f && s.centerPx < 410f, "Over-drag must rubber-band, center=${s.centerPx}")
                send(PointerEventType.Release, 520f)
                frames(50)
                assertEquals(3, selected.intValue)
                assertEquals(350f, s.centerPx, 1.5f)
            }
        }
    }

    @Test
    fun miniPlayerUpwardDragExpandsAndOverDragAppliesRubberBand() {
        SwingUtilities.invokeAndWait {
            val track = PreviewLibrary.tracks.first()
            val expanded = mutableStateOf(false)
            val inputMode = MutableInputMode(InputMode.Touch)
            ImageComposeScene(390, 844, density = Density(1f)) {
                CompositionLocalProvider(LocalInputModeManager provides inputMode) {
                    ResonanceTheme(ThemeMode.Light) {
                        PlayerExpansionLayout(
                            expanded = expanded.value,
                            track = track,
                            onExpandedChange = { expanded.value = it },
                            background = {
                                Box(Modifier.fillMaxSize().background(ResonanceColors.Canvas)) {
                                    Row(
                                        Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(12.dp)
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .playerExpansionSource()
                                            .testTag("liquid-mini-player")
                                            .background(ResonanceColors.CanvasElevated)
                                            .clickable { expanded.value = true },
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        AlbumArtwork(
                                            track.artworkSeed,
                                            Modifier.padding(8.dp).size(42.dp).playerExpansionSource(artwork = true),
                                            9.dp,
                                        )
                                        Text("迷你播放器")
                                    }
                                }
                            },
                            player = {
                                NowPlayingOverlay(
                                    playerState = PlayerState(currentTrack = track),
                                    queue = PreviewLibrary.tracks,
                                    lyricsState = LyricsUiState.Idle,
                                    onDismiss = { expanded.value = false },
                                    onTogglePlay = {},
                                    onPrevious = {},
                                    onNext = {},
                                    onToggleShuffle = {},
                                    onCycleRepeat = {},
                                    onSeek = {},
                                    onTrackSelected = {},
                                    onToggleFavorite = {},
                                    onRefreshLyrics = {},
                                )
                            },
                        )
                    }
                }
            }.rendering { scene ->
                var time = 0L
                fun frames(n: Int) { repeat(n) { time += 16_666_667L; scene.render(time).close() } }
                fun send(type: PointerEventType, pos: Offset, stepFrames: Int = 2) {
                    scene.sendPointerEvent(type, pos, timeMillis = time / 1_000_000L)
                    frames(stepFrames)
                }
                frames(12)
                val miniCenter = scene.tagNode("liquid-mini-player").boundsInRoot.center

                // Drag UP directly from the mini player to expand.
                send(PointerEventType.Press, miniCenter)
                for (step in 1..6) send(PointerEventType.Move, miniCenter - Offset(0f, step * 55f))
                assertTrue(scene.allNodes().any { it.config.getOrNull(SemanticsProperties.TestTag) == "player-expansion" },
                    "Upward drag on mini player must mount and reveal player-expansion")
                send(PointerEventType.Release, miniCenter - Offset(0f, 330f))
                frames(90)
                assertTrue(expanded.value, "Substantial upward drag must expand the player")
                assertTrue(abs(scene.tagNode("player-expansion").boundsInRoot.top) < 1.5f)

                // Pulling UP while already expanded must apply bounded rubber-band lift and spring back.
                val handle = scene.tagNode("player-drag-handle").boundsInRoot.center
                send(PointerEventType.Press, handle)
                for (step in 1..4) send(PointerEventType.Move, handle - Offset(0f, step * 35f))
                val liftedTop = scene.tagNode("player-expansion").boundsInRoot.top
                assertTrue(liftedTop < -2f && liftedTop > -40f, "Over-drag up must rubber-band gently, top=$liftedTop")
                send(PointerEventType.Release, handle - Offset(0f, 140f))
                frames(60)
                assertTrue(expanded.value)
                assertTrue(abs(scene.tagNode("player-expansion").boundsInRoot.top) < 1.5f)
            }
        }
    }

    @Test
    fun glassSegmentedControlAndPlatformTierRenderCleanly() {
        val tier = platformLiquidGlassTier()
        assertTrue(tier in LiquidGlassTier.entries)
        SwingUtilities.invokeAndWait {
            val selected = mutableIntStateOf(0)
            val inputMode = MutableInputMode(InputMode.Touch)
            ImageComposeScene(360, 80, density = Density(1f)) {
                CompositionLocalProvider(LocalInputModeManager provides inputMode) {
                    ResonanceTheme(ThemeMode.Light) {
                        GlassSegmentedControl(
                            labels = listOf("歌曲", "歌单", "专辑", "歌手"),
                            selectedIndex = selected.intValue,
                            onSelect = { selected.intValue = it },
                        )
                    }
                }
            }.rendering { scene ->
                var time = 0L
                fun frames(n: Int) { repeat(n) { time += 16_666_667L; scene.render(time).close() } }
                frames(3)
                selected.intValue = 3
                frames(40)
                assertTrue(scene.allNodes().isNotEmpty())
            }
        }
    }
}

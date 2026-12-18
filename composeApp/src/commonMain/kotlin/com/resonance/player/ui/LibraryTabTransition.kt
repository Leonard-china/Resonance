package com.resonance.player.ui

import androidx.compose.animation.core.animate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.withSave
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.resonance.player.design.LiquidMotion
import com.resonance.player.design.LocalReducedMotion
import com.resonance.player.platform.LocalBackHandlerActive
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sqrt

private data class PagePose<T>(val page: T, val offset: Float = 0f, val foreground: Boolean = false)

private data class PageLayer<T>(val start: PagePose<T>, val end: Float = start.offset) {
    fun offsetAt(progress: Float): Float = start.offset + (end - start.offset) * progress
    fun leftAt(progress: Float, width: Int): Int = (offsetAt(progress) * width).roundToInt()
}

// The outgoing layout can still draw while Compose applies a new plan. Its progress must stay
// at the last displayed position even when the next plan starts at zero.
private class PageMotion<T>(val layers: List<PageLayer<T>>, initialProgress: Float = 0f) {
    var progress by mutableFloatStateOf(initialProgress)

    fun poses() = layers.map { it.start.copy(offset = it.offsetAt(progress)) }
}

private class PageTransitionState<T>(
    initial: T,
    private val scope: CoroutineScope,
    private val direction: (T, T) -> Int,
    private val isParent: (T, T) -> Boolean,
) {
    var motion by mutableStateOf(PageMotion(listOf(PageLayer(PagePose(initial)))))
        private set

    var viewportWidthPx: Float = 0f

    private var selected = initial
    private var immediate = false
    private var settling: Job? = null
    private var dragStart: List<PagePose<T>>? = null
    private var dragPlan: List<PageLayer<T>> = emptyList()
    private var pendingReleaseVelocityPx: Float? = null
    private var carriedVelocity: Float = 0f
    private var carriedDeltaSign: Float = 0f

    fun recordReleaseVelocity(velocityPx: Float) {
        pendingReleaseVelocityPx = velocityPx
    }

    fun select(page: T, still: Boolean) {
        if (selected == page && immediate == still) return
        val previous = selected
        val changed = previous != page
        selected = page
        immediate = still
        if (still) snap()
        else if (changed) settle(previous)
    }

    fun drag(page: T, distance: Float) {
        if (immediate) return
        val origin = dragStart ?: motion.poses().also {
            settling?.cancel()
            dragStart = it
        }
        val rebuild = dragPlan.none { it.start.page == page && it.end == 0f }
        if (rebuild) dragPlan = plan(origin, selected, page)
        val travel = dragPlan.maxOf { abs(it.end - it.start.offset) }
        val progress = if (travel == 0f) 1f else (distance / travel).coerceIn(0f, 1f)
        if (rebuild) motion = PageMotion(dragPlan, progress)
        else motion.progress = progress
    }

    fun clearPreview() {
        if (dragStart != null) motion.progress = 0f
    }

    fun cancelDrag() {
        if (dragStart != null) settle(selected)
    }

    private fun endDrag() {
        dragStart = null
        dragPlan = emptyList()
    }

    private fun snap() {
        settling?.cancel()
        endDrag()
        motion = PageMotion(listOf(PageLayer(PagePose(selected))))
    }

    private fun settle(previous: T) {
        val next = plan(motion.poses(), previous, selected)
        val releaseVelocityPx = pendingReleaseVelocityPx
        pendingReleaseVelocityPx = null
        settling?.cancel()
        endDrag()
        val travel = next.maxOf { abs(it.end - it.start.offset) }
        if (travel == 0f) {
            carriedVelocity = 0f
            carriedDeltaSign = 0f
            snap()
            return
        }
        val animation = PageMotion(next)
        motion = animation
        val spec = if (next.any { it.start.foreground }) {
            LiquidMotion.DetailPageSpring
        } else LiquidMotion.PageSpring
        val primary = next.firstOrNull { it.start.page == selected } ?: next.first()
        val deltaOffset = primary.end - primary.start.offset
        val deltaSign = sign(deltaOffset)
        val deltaPx = deltaOffset * viewportWidthPx.coerceAtLeast(1f)
        val maxVelocity = sqrt(spec.stiffness) * 0.92f
        val initialVelocity = when {
            releaseVelocityPx != null && abs(deltaPx) > 1f ->
                (releaseVelocityPx / deltaPx).coerceIn(0f, maxVelocity)
            deltaSign != 0f && deltaSign == carriedDeltaSign ->
                carriedVelocity.coerceIn(0f, maxVelocity)
            else -> 0f
        }
        carriedDeltaSign = deltaSign
        settling = scope.launch {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                initialVelocity = initialVelocity,
                animationSpec = spec,
            ) { value, velocity ->
                animation.progress = value.coerceIn(0f, 1f)
                carriedVelocity = velocity
            }
            carriedVelocity = 0f
            carriedDeltaSign = 0f
            motion = PageMotion(listOf(PageLayer(PagePose(selected))))
        }
    }

    private fun plan(poses: List<PagePose<T>>, from: T, to: T): List<PageLayer<T>> {
        val visible = poses.filter { abs(it.offset) < 1f }
        // When reversing a drag, the second page may already be part of the current frame.
        val other = if (from != to) PagePose(from) else poses.firstOrNull {
            it.page != to && (isParent(to, it.page) || isParent(it.page, to))
        }
        if (other != null && visible.all { it.page == to || it.page == other.page }) {
            val opening = isParent(other.page, to)
            if (opening || isParent(to, other.page)) {
                val parent = if (opening) other.page else to
                val child = if (opening) to else other.page
                val parentPose = poses.firstOrNull { it.page == parent } ?: PagePose(parent, -DetailParallax)
                val childPose = poses.firstOrNull { it.page == child } ?: PagePose(child, 1f)
                if (parentPose.offset in -DetailParallax..0f && childPose.offset in 0f..1f) {
                    return listOf(
                        PageLayer(parentPose, if (opening) -DetailParallax else 0f),
                        PageLayer(childPose.copy(foreground = true), if (opening) 0f else 1f),
                    )
                }
            }
        }

        // Attach a new page at the edge of the visible strip. Keep the current stacking order
        // when interrupting, including when a previously pushed page still overlaps another.
        val existing = poses.firstOrNull { it.page == to }
        val targetPose = existing ?: PagePose(
            to,
            if (direction(from, to) > 0) (visible.maxOfOrNull { it.offset } ?: 0f) + 1f
            else (visible.minOfOrNull { it.offset } ?: 0f) - 1f,
        )
        val participants = if (targetPose in visible) visible else visible + targetPose
        return participants.map { pose ->
            val relativeOffset = pose.offset - targetPose.offset
            val end = when {
                pose.page == to -> 0f
                relativeOffset < 0f -> relativeOffset.coerceAtMost(-1f)
                else -> relativeOffset.coerceAtLeast(1f)
            }
            PageLayer(pose, end)
        }
    }

    private companion object {
        const val DetailParallax = 0.22f
    }
}

/** Draws real, keyed pages at the same viewport size. Only the selected page receives input. */
@Composable
internal fun <T> ContinuousPageTransition(
    target: T,
    modifier: Modifier = Modifier,
    immediate: Boolean = false,
    direction: (T, T) -> Int,
    isParent: (T, T) -> Boolean = { _, _ -> false },
    swipePages: List<T> = emptyList(),
    onSwipe: (T) -> Unit = {},
    content: @Composable (T) -> Unit,
) {
    val still = immediate || LocalReducedMotion.current || LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val parentActive = LocalBackHandlerActive.current
    val scope = rememberCoroutineScope()
    val currentDirection by rememberUpdatedState(direction)
    val currentParent by rememberUpdatedState(isParent)
    val state = remember(scope) {
        PageTransitionState(target, scope, { from, to -> currentDirection(from, to) }, { from, to -> currentParent(from, to) })
    }
    SideEffect { state.select(target, still) }
    val index = swipePages.indexOf(target)
    val motion = state.motion
    Layout(modifier = modifier.clipToBounds().horizontalPageSwipe(
        index = index,
        count = swipePages.size,
        enabled = parentActive && index >= 0 && swipePages.size > 1,
        onDrag = { candidate, distance ->
            if (candidate == null) state.clearPreview() else state.drag(swipePages[candidate], distance)
        },
        onCancel = state::cancelDrag,
        onReleaseVelocity = state::recordReleaseVelocity,
        onSelect = { onSwipe(swipePages[it]) },
    ), content = {
        val layers = motion.layers
        for ((layerIndex, layer) in layers.withIndex()) key(layer.start.page) {
            val page = layer.start.page
            val active = parentActive && page == target
            val foregrounds = layers.drop(layerIndex + 1).filter { it.start.foreground }
            // Cut away the covered content so the shared backdrop stays visible through the detail.
            val occlusion = if (foregrounds.isEmpty()) Modifier else Modifier.drawWithContent {
                val progress = motion.progress
                val width = size.width.toInt()
                val left = layer.leftAt(progress, width)
                val canvas = drawContext.canvas
                canvas.withSave {
                    for (foreground in foregrounds) {
                        val edge = (foreground.leftAt(progress, width) - left).toFloat()
                        canvas.clipRect(edge, 0f, edge + size.width, size.height, ClipOp.Difference)
                    }
                    drawContent()
                }
            }
            Box(Modifier.fillMaxSize()
                .clipToBounds()
                .then(occlusion)
                .focusProperties { canFocus = active }
                .then(if (active) Modifier else Modifier.clearAndSetSemantics { })
                .pointerInput(active) {
                    if (!active) awaitPointerEventScope {
                        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                    }
                }) {
                CompositionLocalProvider(LocalBackHandlerActive provides active) { content(page) }
            }
        }
    }) { measurables, constraints ->
        val pages = measurables.map { it.measure(constraints) }
        val width = pages.maxOfOrNull { it.width } ?: constraints.minWidth
        val height = pages.maxOfOrNull { it.height } ?: constraints.minHeight
        state.viewportWidthPx = width.toFloat()
        layout(width, height) {
            val progress = motion.progress
            pages.forEachIndexed { pageIndex, page ->
                page.place(motion.layers[pageIndex].leftAt(progress, width), 0)
            }
        }
    }
}

@Composable
internal fun LibraryTabTransition(
    index: Int,
    modifier: Modifier = Modifier,
    tabs: List<Int>,
    onSelect: (Int) -> Unit,
    content: @Composable (Int) -> Unit,
) {
    val states = rememberSaveableStateHolder()
    ContinuousPageTransition(index, modifier, direction = { from, to -> if (to > from) 1 else -1 },
        swipePages = tabs, onSwipe = onSelect) { page ->
        states.SaveableStateProvider(page) { content(page) }
    }
}

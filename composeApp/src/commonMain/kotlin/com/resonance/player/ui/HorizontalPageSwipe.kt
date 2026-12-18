package com.resonance.player.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.abs

internal fun swipePageTarget(
    index: Int,
    count: Int,
    distance: Float,
    threshold: Float,
    velocity: Float = 0f,
    velocityThreshold: Float = Float.MAX_VALUE,
): Int? {
    if (threshold <= 0f) return null
    val distanceSatisfied = abs(distance) >= threshold
    val velocitySatisfied = velocityThreshold > 0f && abs(velocity) >= velocityThreshold && (velocity * distance > 0)
    if (!distanceSatisfied && !velocitySatisfied) return null
    return (index + if (distance < 0) 1 else -1).takeIf { it in 0 until count }
}

/** Claims a horizontal gesture after child controls and reports displacement in viewport widths. */
internal fun Modifier.horizontalPageSwipe(
    index: Int,
    count: Int,
    enabled: Boolean = true,
    onDrag: (candidate: Int?, distance: Float) -> Unit = { _, _ -> },
    onCancel: () -> Unit = {},
    onReleaseVelocity: (Float) -> Unit = {},
    onSelect: (Int) -> Unit,
): Modifier = composed {
    val currentIndex by rememberUpdatedState(index)
    val drag by rememberUpdatedState(onDrag)
    val cancel by rememberUpdatedState(onCancel)
    val releaseVelocity by rememberUpdatedState(onReleaseVelocity)
    val select by rememberUpdatedState(onSelect)
    val edge = with(LocalDensity.current) { 20.dp.toPx() }
    val minimum = with(LocalDensity.current) { 28.dp.toPx() }
    val flingVelocity = with(LocalDensity.current) { 450.dp.toPx() }

    if (!enabled) this else pointerInput(count, edge, minimum, flingVelocity) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (down.position.x < edge || down.position.x > size.width - edge) return@awaitEachGesture
            val startIndex = currentIndex
            val threshold = maxOf(minimum, minOf(size.width * 0.12f, minimum * 2f))
            val velocity = VelocityTracker()
            velocity.addPosition(down.uptimeMillis, down.position)
            var distance = Offset.Zero
            var claimed = false
            try {
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id }
                    if (change == null || change.isConsumed || currentIndex != startIndex ||
                        event.changes.count { it.pressed } > 1
                    ) break
                    velocity.addPosition(change.uptimeMillis, change.position)
                    distance += change.positionChange()
                    if (!change.pressed) {
                        if (claimed) {
                            change.consume()
                            val vx = velocity.calculateVelocity().x
                            val target = swipePageTarget(
                                startIndex, count, distance.x, threshold, vx, flingVelocity,
                            )
                            releaseVelocity(vx)
                            if (target != null) {
                                select(target)
                                claimed = false
                            }
                        }
                        break
                    }
                    val candidate = swipePageTarget(startIndex, count, distance.x, Float.MIN_VALUE)
                    if (!claimed) {
                        if (abs(distance.y) > viewConfiguration.touchSlop && abs(distance.y) >= abs(distance.x)) break
                        if (abs(distance.x) <= viewConfiguration.touchSlop || abs(distance.x) <= abs(distance.y) * 1.25f) continue
                        if (candidate == null) break // The parent handles swipes past a nested page boundary.
                        claimed = true
                    }
                    change.consume()
                    drag(candidate, abs(distance.x) / size.width)
                }
            } finally {
                if (claimed) cancel()
            }
        }
    }
}

package com.resonance.player.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sqrt

/**
 * 液态动效规范（2026-12-05）。
 *
 * Apple 以 response（周期）/ dampingFraction 描述弹簧，Compose 以 stiffness / dampingRatio 描述；
 * 质量为 1 时 stiffness = (2π / response)²。空间运动一律使用这些弹簧，保证任何时刻可被新目标或手势
 * 接管并保留当前速度；只有透明度、颜色等非空间属性继续使用短 tween。
 */
object LiquidMotion {
    /** Apple `response`（秒）换算为 Compose 弹簧刚度。 */
    fun stiffnessFor(responseSeconds: Float): Float {
        val omega = 2f * PI.toFloat() / responseSeconds
        return omega * omega
    }

    /** 按下收缩：快速、几乎无回弹（response 0.20s）。 */
    val PressDown: SpringSpec<Float> = spring(dampingRatio = 0.90f, stiffness = 990f)
    /** 松开回弹：带轻微过冲的果冻感（response 0.35s）。 */
    val PressRelease: SpringSpec<Float> = spring(dampingRatio = 0.60f, stiffness = 320f)
    /** 小控件位移、被拿起的透镜（response 0.30s）。 */
    val Snappy: SpringSpec<Float> = spring(dampingRatio = 0.82f, stiffness = 440f)
    /** 液滴类移动与封面呼吸，带轻微回弹（response 0.40s）。 */
    val Liquid: SpringSpec<Float> = spring(dampingRatio = 0.70f, stiffness = 250f)
    /** 面板、sheet（response 0.42s）。 */
    val Smooth: SpringSpec<Float> = spring(dampingRatio = 0.88f, stiffness = 220f)
    /** 共享元素变形（response 0.50s）。 */
    val Morph: SpringSpec<Float> = spring(dampingRatio = 0.82f, stiffness = 160f)
    /** 迷你播放器 ↔ 全屏播放页变形：柔和贴合边缘，几乎无过冲且支持随时打断续速。 */
    val PlayerMorph: SpringSpec<Float> = spring(
        dampingRatio = 0.88f,
        stiffness = 240f,
        visibilityThreshold = 0.001f,
    )
    /** 附属层跟随滞后（如底栏随播放页展开缓缓退场），比主体更软一档。 */
    val FollowThrough: SpringSpec<Float> = spring(
        dampingRatio = 0.88f,
        stiffness = 135f,
        visibilityThreshold = 0.002f,
    )
    /** 同级页面横滑弹簧：临界阻尼零越界缝隙，完整承接手指甩动初速度。 */
    val PageSpring: SpringSpec<Float> = spring(
        dampingRatio = 1.0f,
        stiffness = 480f,
        visibilityThreshold = 0.004f,
    )
    /** 详情推入/返回弹簧：略沉稳的临界阻尼，支持松手续速与中途打断。 */
    val DetailPageSpring: SpringSpec<Float> = spring(
        dampingRatio = 1.0f,
        stiffness = 420f,
        visibilityThreshold = 0.004f,
    )

    /** 液滴指示器前缘：先行抵达。 */
    val IndicatorLead: SpringSpec<Float> = spring(dampingRatio = 0.80f, stiffness = 720f)
    /** 液滴指示器后缘：滞后追赶，形成运动中拉长、到位后收缩回弹。 */
    val IndicatorTrail: SpringSpec<Float> = spring(dampingRatio = 0.72f, stiffness = 230f)
    /** 拖动跟手时两缘更紧，保证 1:1 跟手且仍保留轻微拉伸。 */
    val IndicatorDragLead: SpringSpec<Float> = spring(dampingRatio = 0.85f, stiffness = 1000f)
    val IndicatorDragTrail: SpringSpec<Float> = spring(dampingRatio = 0.80f, stiffness = 380f)

    /** 指示器被拿起时的放大量。 */
    const val IndicatorLiftScale = 0.10f
    /** 运动拉伸时最小高度比例（体积守恒的下限）。 */
    const val IndicatorMinHeightFraction = 0.80f

    /**
     * Apple 橡皮筋公式：越界量 [overshoot] 在容器尺度 [dimension] 内渐进衰减，永不超过 [dimension]。
     */
    fun rubberBand(overshoot: Float, dimension: Float, coefficient: Float = 0.55f): Float {
        if (dimension <= 0f || overshoot == 0f) return 0f
        val magnitude = (1f - 1f / (abs(overshoot) * coefficient / dimension + 1f)) * dimension
        return sign(overshoot) * magnitude
    }

    /**
     * 按速度（px/s）预测惯性滑行距离（px）。[decelerationRate] 越接近 1 滑得越远；
     * 0.99 对应约 0.1s 的投射，适合标签吸附；0.998 为 Apple 滚动视图的常规减速。
     */
    fun projectedDistance(velocity: Float, decelerationRate: Float = 0.99f): Float =
        velocity / 1000f * decelerationRate / (1f - decelerationRate)

    /** 运动中宽度变为 [width] 时，保持近似面积不变的高度比例。 */
    fun volumePreservingHeight(restWidth: Float, width: Float): Float {
        if (restWidth <= 0f || width <= restWidth) return 1f
        return sqrt(restWidth / width).coerceIn(IndicatorMinHeightFraction, 1f)
    }

    /** 速度驱动的轻微沿运动方向拉伸比例；垂直方向取倒数以近似保持体积守恒。 */
    fun velocityStretch(
        velocityPxPerSec: Float,
        sensitivity: Float = 0.000045f,
        maxStretch: Float = 0.08f,
    ): Float = 1f + (abs(velocityPxPerSec) * sensitivity).coerceIn(0f, maxStretch)
}

/**
 * 液滴选择指示器的状态：左右两缘各由一个 [Animatable] 驱动。
 * 移动时前缘使用较硬弹簧、后缘使用较软弹簧，因此指示器先拉长、到位后收缩并轻微回弹；
 * 连续点击或拖动时两缘持续重定向，速度不会归零，也不会瞬移。
 *
 * 所有坐标为指示器容器内、按布局方向的起始侧计算的像素值。
 */
@Stable
class LiquidIndicatorState internal constructor(
    private val scope: CoroutineScope,
    initialStart: Float,
    initialEnd: Float,
) {
    private val start = Animatable(initialStart)
    private val end = Animatable(initialEnd)
    private val lift = Animatable(0f)

    internal var count: Int = 1
    internal var stepPx: Float = 0f
    internal var itemWidthPx: Float = 0f
    internal var leadingOffsetPx: Float = 0f
    internal var instant: Boolean = false
    internal var lastLayoutStep: Float = Float.NaN
    internal var lastLayoutItemWidth: Float = Float.NaN
    internal var dragCommittedIndex: Int? = null

    private var carriedStartVelocity = 0f
    private var carriedEndVelocity = 0f

    /** 当前目标宽度，用于运动拉伸时的体积守恒。 */
    var restWidth by mutableFloatStateOf(initialEnd - initialStart)
        private set

    /** 是否正在被手指拖动；拖动期间不响应外部选中变化以免互相争夺。 */
    var dragging: Boolean = false
        private set
    private var dragCenter = (initialStart + initialEnd) * 0.5f

    val startPx: Float get() = start.value
    val endPx: Float get() = end.value
    val centerPx: Float get() = (start.value + end.value) * 0.5f
    val liftFraction: Float get() = lift.value
    val heightFraction: Float
        get() = LiquidMotion.volumePreservingHeight(restWidth, end.value - start.value)
    val stretchFraction: Float
        get() = if (restWidth <= 0f) 0f else ((end.value - start.value - restWidth) / restWidth).coerceIn(0f, 1f)

    internal fun boundsOf(index: Int): Pair<Float, Float> {
        val i = index.coerceIn(0, (count - 1).coerceAtLeast(0))
        val s = stepPx * i + leadingOffsetPx
        return s to (s + itemWidthPx)
    }

    internal fun itemCenterPx(index: Int): Float {
        val (s, e) = boundsOf(index)
        return (s + e) * 0.5f
    }

    /** 当前液滴中心与第 [index] 项的接近程度（0..1），在绘制层驱动图标缩放而不触发重组。 */
    fun proximityTo(index: Int): Float {
        if (stepPx <= 0f) return 0f
        return (1f - abs(centerPx - itemCenterPx(index)) / stepPx).coerceIn(0f, 1f)
    }

    internal fun moveTo(
        targetStart: Float,
        targetEnd: Float,
        dragging: Boolean = false,
        velocity: Float? = null,
        snap: Boolean = instant,
    ) {
        restWidth = (targetEnd - targetStart).coerceAtLeast(0f)
        if (snap) {
            carriedStartVelocity = 0f
            carriedEndVelocity = 0f
            scope.launch { start.snapTo(targetStart) }
            scope.launch { end.snapTo(targetEnd) }
            return
        }
        val forward = (targetStart + targetEnd) >= (start.value + end.value)
        val lead = if (dragging) LiquidMotion.IndicatorDragLead else LiquidMotion.IndicatorLead
        val trail = if (dragging) LiquidMotion.IndicatorDragTrail else LiquidMotion.IndicatorTrail
        val startSpec = if (forward) trail else lead
        val endSpec = if (forward) lead else trail
        val initialStartVelocity = velocity ?: carriedStartVelocity
        val initialEndVelocity = velocity ?: carriedEndVelocity
        scope.launch {
            start.animateTo(targetStart, startSpec, initialStartVelocity) {
                carriedStartVelocity = this.velocity
            }
            carriedStartVelocity = 0f
        }
        scope.launch {
            end.animateTo(targetEnd, endSpec, initialEndVelocity) {
                carriedEndVelocity = this.velocity
            }
            carriedEndVelocity = 0f
        }
    }

    internal fun moveToIndex(index: Int, velocity: Float? = null, snap: Boolean = instant) {
        val (s, e) = boundsOf(index)
        moveTo(s, e, velocity = velocity, snap = snap)
    }

    private fun clampedCenter(x: Float): Float {
        val min = itemCenterPx(0)
        val max = itemCenterPx(count - 1)
        val limit = stepPx * 0.6f
        return when {
            x < min -> min + LiquidMotion.rubberBand(x - min, limit)
            x > max -> max + LiquidMotion.rubberBand(x - max, limit)
            else -> x
        }
    }

    private fun nearestIndex(center: Float): Int {
        if (stepPx <= 0f) return 0
        val firstCenter = leadingOffsetPx + itemWidthPx * 0.5f
        return ((center - firstCenter) / stepPx).roundToInt().coerceIn(0, (count - 1).coerceAtLeast(0))
    }

    internal fun beginDrag(x: Float) {
        dragging = true
        dragCommittedIndex = null
        if (!instant) scope.launch { lift.animateTo(1f, LiquidMotion.Snappy) }
        dragTo(x)
    }

    internal fun dragTo(x: Float) {
        dragCenter = clampedCenter(x)
        val half = itemWidthPx * 0.5f
        moveTo(dragCenter - half, dragCenter + half, dragging = true)
    }

    /** 结束拖动：按速度预测落点，吸附到最近一项，并把手指速度交给弹簧。返回选中的索引。 */
    internal fun endDrag(velocity: Float): Int {
        dragging = false
        scope.launch { lift.animateTo(0f, LiquidMotion.PressRelease) }
        val projected = if (instant) dragCenter else dragCenter + LiquidMotion.projectedDistance(velocity)
        val index = nearestIndex(projected)
        dragCommittedIndex = index
        moveToIndex(index, velocity = if (instant) null else velocity)
        return index
    }

    internal fun cancelDrag(selectedIndex: Int) {
        dragging = false
        dragCommittedIndex = null
        scope.launch { lift.animateTo(0f, LiquidMotion.PressRelease) }
        moveToIndex(selectedIndex)
    }
}

/**
 * 记住一个等分格子的液滴指示器，并在 [selectedIndex] 变化时流动过去。
 * [instant] 为键盘导航或减少动态效果时直接跳到位；格子宽度变化（窗口缩放）同样直接跳到位。
 */
@Composable
fun rememberLiquidIndicatorState(
    selectedIndex: Int,
    count: Int,
    cellWidthPx: Float,
    insetPx: Float = 0f,
    instant: Boolean = false,
): LiquidIndicatorState = rememberGappedLiquidIndicatorState(
    selectedIndex = selectedIndex,
    count = count,
    stepPx = cellWidthPx,
    itemWidthPx = (cellWidthPx - insetPx * 2f).coerceAtLeast(0f),
    leadingOffsetPx = insetPx,
    instant = instant,
)

/**
 * 记住一个带固定间距的胶囊液滴指示器（如播放器三栏切换器），每项步距为 [stepPx]，
 * 静态胶囊宽度为 [itemWidthPx]，首项距轨道起点为 [leadingOffsetPx]。
 */
@Composable
fun rememberGappedLiquidIndicatorState(
    selectedIndex: Int,
    count: Int,
    stepPx: Float,
    itemWidthPx: Float,
    leadingOffsetPx: Float = 0f,
    instant: Boolean = false,
): LiquidIndicatorState {
    val scope = rememberCoroutineScope()
    val state = remember {
        val i = selectedIndex.coerceIn(0, (count - 1).coerceAtLeast(0))
        val s = stepPx * i + leadingOffsetPx
        LiquidIndicatorState(scope, s, s + itemWidthPx).also {
            it.count = count
            it.stepPx = stepPx
            it.itemWidthPx = itemWidthPx
            it.leadingOffsetPx = leadingOffsetPx
            it.lastLayoutStep = stepPx
            it.lastLayoutItemWidth = itemWidthPx
        }
    }
    SideEffect {
        state.count = count
        state.stepPx = stepPx
        state.itemWidthPx = itemWidthPx
        state.leadingOffsetPx = leadingOffsetPx
        state.instant = instant
    }
    LaunchedEffect(selectedIndex, stepPx, itemWidthPx, leadingOffsetPx, count) {
        val resized = state.lastLayoutStep != stepPx || state.lastLayoutItemWidth != itemWidthPx
        state.lastLayoutStep = stepPx
        state.lastLayoutItemWidth = itemWidthPx
        if (state.dragging) return@LaunchedEffect
        val committed = state.dragCommittedIndex
        state.dragCommittedIndex = null
        if (!resized && committed == selectedIndex) return@LaunchedEffect
        state.moveToIndex(selectedIndex, snap = instant || resized)
    }
    return state
}

/**
 * 把被修饰元素放到指示器当前的位置与尺寸：宽度取两缘之差，高度按体积守恒收窄，
 * 被拿起时围绕自身中心放大。位置只在布局/绘制阶段读取，不触发重组。
 * 需要放在填满指示器轨道的元素上（例如 `Modifier.matchParentSize()` 之后），其后再接背景、描边等外观修饰。
 */
fun Modifier.liquidIndicator(state: LiquidIndicatorState): Modifier = this
    .layout { measurable, constraints ->
        val trackWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else 0
        val trackHeight = if (constraints.hasBoundedHeight) constraints.maxHeight else constraints.minHeight
        val left = state.startPx
        val width = (state.endPx - left).coerceAtLeast(0f).roundToInt()
        val height = (trackHeight * state.heightFraction).roundToInt().coerceAtLeast(0)
        val placeable = measurable.measure(Constraints.fixed(width, height))
        layout(trackWidth, trackHeight) {
            placeable.placeRelative(left.roundToInt(), (trackHeight - height) / 2)
        }
    }
    .graphicsLayer {
        val scale = 1f + LiquidMotion.IndicatorLiftScale * state.liftFraction
        scaleX = scale
        scaleY = scale
    }

/**
 * 在整条轨道上横向拖动以"拿起"指示器：跟手移动、越界橡皮筋，松手按速度吸附并回调 [onSelect]。
 * 轻点仍交给各项自身的 selectable 处理。[rtl] 为从右到左布局时镜像触点坐标。
 */
fun Modifier.liquidIndicatorDrag(
    state: LiquidIndicatorState,
    enabled: Boolean = true,
    rtl: Boolean = false,
    selectedIndex: () -> Int,
    onSelect: (Int) -> Unit,
): Modifier = if (!enabled) this else this.pointerInput(state, rtl) {
    val tracker = VelocityTracker()
    fun local(x: Float): Float = if (rtl) size.width - x else x
    detectHorizontalDragGestures(
        onDragStart = { offset ->
            tracker.resetTracking()
            state.beginDrag(local(offset.x))
        },
        onDragEnd = {
            val raw = tracker.calculateVelocity().x
            val index = state.endDrag(if (rtl) -raw else raw)
            if (index != selectedIndex()) onSelect(index)
        },
        onDragCancel = { state.cancelDrag(selectedIndex()) },
        onHorizontalDrag = { change, _ ->
            tracker.addPosition(change.uptimeMillis, change.position)
            state.dragTo(local(change.position.x))
            change.consume()
        },
    )
}

/**
 * 按住控件后轻微拖偏手指时，按钮向手指方向产生橡皮筋拉伸，松手或手势被父级接管时弹性回弹。
 * 仅被动观察指针而不消费事件，绝不影响 clickable、ripple、滚动或语义点击；位移动画全部落在绘制层。
 */
fun Modifier.liquidButtonPull(
    maxPull: Dp = 8.dp,
    pullFactor: Float = 0.35f,
    enabled: Boolean = true,
): Modifier = composed {
    val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val active = enabled && !LocalReducedMotion.current && !keyboard
    if (!active) return@composed this
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val maxPullPx = with(LocalDensity.current) { maxPull.toPx() }
    this
        .pointerInput(maxPullPx, pullFactor) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var carriedX = 0f
                var carriedY = 0f
                try {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed || change.isConsumed) break
                        val dx = change.position.x - down.position.x
                        val dy = change.position.y - down.position.y
                        val tx = LiquidMotion.rubberBand(dx * pullFactor, maxPullPx)
                        val ty = LiquidMotion.rubberBand(dy * pullFactor, maxPullPx)
                        scope.launch {
                            offsetX.animateTo(tx, LiquidMotion.Snappy, carriedX) { carriedX = this.velocity }
                        }
                        scope.launch {
                            offsetY.animateTo(ty, LiquidMotion.Snappy, carriedY) { carriedY = this.velocity }
                        }
                    }
                } finally {
                    scope.launch { offsetX.animateTo(0f, LiquidMotion.PressRelease, carriedX) }
                    scope.launch { offsetY.animateTo(0f, LiquidMotion.PressRelease, carriedY) }
                }
            }
        }
        .graphicsLayer {
            translationX = offsetX.value
            translationY = offsetY.value
        }
}

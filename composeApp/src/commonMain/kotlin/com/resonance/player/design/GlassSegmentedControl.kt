package com.resonance.player.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Liquid droplet segmented control: dual-edge springs stretch the pill in flight and squash its
 * height to preserve area; horizontal drag lifts the lens and projects release velocity.
 * All frame-by-frame motion stays in layout/draw phases with zero recomposition.
 */
@Composable
fun GlassSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tabModifier: @Composable (Int) -> Modifier = { Modifier },
) {
    if (labels.isEmpty()) return
    val outerShape = RoundedCornerShape(14.dp)
    val innerShape = RoundedCornerShape(10.dp)
    val isDark = ResonanceColors.isDark
    val shadowTint = ResonanceColors.Shadow.copy(alpha = if (isDark) 0.34f else 0.09f)
    val rimColors = if (isDark) {
        listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.14f))
    } else {
        listOf(Color.White.copy(alpha = 0.96f), ResonanceColors.Divider.copy(alpha = 0.55f), Color.White.copy(alpha = 0.72f))
    }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(outerShape)
            .background(ResonanceColors.Soft)
            .border(1.dp, ResonanceColors.Divider.copy(alpha = if (isDark) 0.65f else 0.85f), outerShape)
            .padding(4.dp)
            .selectableGroup()
    ) {
        val cell = maxWidth / labels.size
        val density = LocalDensity.current
        val instant = LocalInputModeManager.current.inputMode == InputMode.Keyboard || LocalReducedMotion.current
        val clampedIndex = selectedIndex.coerceIn(labels.indices)
        val currentIndex by rememberUpdatedState(clampedIndex)
        val lens = rememberLiquidIndicatorState(
            selectedIndex = clampedIndex,
            count = labels.size,
            cellWidthPx = with(density) { cell.toPx() },
            insetPx = 0f,
            instant = instant,
        )

        Box(
            Modifier
                .matchParentSize()
                .liquidIndicator(lens)
                .shadow(if (isDark) 2.5.dp else 2.dp, innerShape, spotColor = shadowTint, ambientColor = shadowTint)
                .clip(innerShape)
                .background(ResonanceColors.Raised)
                .drawWithContent {
                    drawContent()
                    val sheen = (lens.liftFraction + lens.stretchFraction * 0.5f).coerceIn(0f, 1f)
                    val topAlpha = (if (isDark) 0.10f else 0.45f) + sheen * (if (isDark) 0.14f else 0.25f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = topAlpha), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.55f,
                        )
                    )
                }
                .border(1.dp, Brush.linearGradient(rimColors), innerShape)
        )
        Row(
            Modifier
                .fillMaxSize()
                .liquidIndicatorDrag(
                    state = lens,
                    enabled = labels.size > 1,
                    rtl = LocalLayoutDirection.current == LayoutDirection.Rtl,
                    selectedIndex = { currentIndex },
                    onSelect = onSelect,
                )
        ) {
            labels.forEachIndexed { index, label ->
                val selected = index == clampedIndex
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(tabModifier(index))
                        .selectable(selected, role = Role.Tab, onClick = { onSelect(index) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) ResonanceColors.Primary else ResonanceColors.Muted,
                        modifier = Modifier.graphicsLayer {
                            if (!instant) {
                                val prox = lens.proximityTo(index)
                                val scale = 1f + 0.03f * prox + 0.04f * prox * lens.liftFraction
                                scaleX = scale
                                scaleY = scale
                            }
                        },
                    )
                }
            }
        }
    }
}

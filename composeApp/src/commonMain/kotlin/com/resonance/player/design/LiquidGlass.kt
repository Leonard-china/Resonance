package com.resonance.player.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.*
import dev.chrisbanes.haze.blur.*

/**
 * 平台液态玻璃能力档位：
 * - [Full]：Android 13+（AGSL/RenderEffect）或支持硬件加速的桌面后端；
 * - [Blur]：Android 12（仅 RenderEffect 模糊）或常规硬件模糊桌面后端；
 * - [Flat]：Android < 12、Linux 软件渲染或关闭透明采样时，使用轻量化半透明底色与镜面描边。
 */
enum class LiquidGlassTier {
    Full,
    Blur,
    Flat,
}

expect fun platformLiquidGlassTier(): LiquidGlassTier

/**
 * 轻透液态玻璃浮层材质：
 * 相比旧式重度磨砂，采用更轻的模糊半径（默认 14dp）让下层色彩透出，并叠加顶部斜向镜面高光边与
 * 柔和内反光；通过 [highlight] lambda 在绘制层响应按压或液滴提起，不触发重组。
 *
 * 严格遵循跨窗隔离：独立 Dialog 内 `LocalGlassState` 为 `null` 时自动降级为静态表面。
 */
@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape = ResonanceShapes.Capsule,
    darkStage: Boolean = false,
    tint: Color? = null,
    blurRadius: Dp = 14.dp,
    borderWidth: Dp = 1.dp,
    shadowElevation: Dp = 4.dp,
    sampleBackdrop: Boolean = true,
    highlight: () -> Float = { 0f },
): Modifier {
    val isDark = darkStage || ResonanceColors.isDark
    val glassState = LocalGlassState.current
    val tier = platformLiquidGlassTier()
    val useBackdropBlur = sampleBackdrop && glassState != null && tier != LiquidGlassTier.Flat

    val baseTint = tint ?: when {
        darkStage -> Color.White.copy(alpha = if (useBackdropBlur) 0.12f else 0.14f)
        isDark -> ResonanceColors.CanvasElevated.copy(alpha = if (useBackdropBlur) 0.66f else 0.88f)
        else -> Color.White.copy(alpha = if (useBackdropBlur) 0.72f else 0.92f)
    }
    val gradient = listOf(
        baseTint.copy(alpha = (baseTint.alpha + 0.05f).coerceAtMost(0.95f)),
        baseTint.copy(alpha = (baseTint.alpha - 0.04f).coerceAtLeast(0.06f)),
    )
    val rimColors = when {
        darkStage -> listOf(
            Color.White.copy(alpha = 0.42f),
            Color.White.copy(alpha = 0.10f),
            Color.White.copy(alpha = 0.24f),
        )
        isDark -> listOf(
            Color.White.copy(alpha = 0.28f),
            Color.White.copy(alpha = 0.07f),
            Color.White.copy(alpha = 0.16f),
        )
        else -> listOf(
            Color.White.copy(alpha = 0.95f),
            ResonanceColors.Divider.copy(alpha = 0.55f),
            Color.White.copy(alpha = 0.72f),
        )
    }
    val shadowColor = ResonanceColors.Shadow.copy(alpha = if (isDark) 0.34f else 0.09f)
    val fallbackCanvas = if (darkStage) ImmersivePlayerColors.Canvas else ResonanceColors.Canvas

    return this
        .then(
            if (shadowElevation > 0.dp) {
                Modifier.shadow(
                    elevation = shadowElevation,
                    shape = shape,
                    spotColor = shadowColor,
                    ambientColor = shadowColor,
                )
            } else Modifier
        )
        .clip(shape)
        .then(
            if (useBackdropBlur && glassState != null) {
                val style = HazeBlurStyle(
                    backgroundColor = fallbackCanvas,
                    colorEffects = listOf(HazeColorEffect.tint(Brush.verticalGradient(gradient))),
                    blurRadius = blurRadius,
                    noiseFactor = 0.01f,
                    fallbackColorEffect = HazeColorEffect.tint(baseTint.copy(alpha = (baseTint.alpha + 0.18f).coerceAtMost(0.96f))),
                )
                Modifier.hazeEffect(glassState) { blurEffect { this.style = style } }
            } else {
                Modifier.background(Brush.verticalGradient(gradient))
            }
        )
        .drawWithContent {
            drawContent()
            val sheen = highlight().coerceIn(0f, 1f)
            val topAlpha = (if (isDark) 0.11f else 0.32f) + sheen * (if (isDark) 0.14f else 0.22f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = topAlpha), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.52f,
                )
            )
            if (sheen > 0.01f) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f * sheen),
                            Color.Transparent,
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    )
                )
            }
        }
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(rimColors),
            shape = shape,
        )
}

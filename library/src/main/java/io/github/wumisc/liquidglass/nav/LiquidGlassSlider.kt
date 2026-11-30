package io.github.wumisc.liquidglass.nav

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.lens
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedCornerStyle
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * 玻璃滑块 —— 对应文档的 [Glass Slider](https://kyant.gitbook.io/backdrop/tutorials/glass-slider)。
 *
 * 拇指采样的是 **背景 + 轨道** 的合并 backdrop（`rememberCombinedBackdrop`），
 * 所以滑到蓝色轨道上时，轨道线也会被透镜弯折，而不是只折射页面背景。
 *
 * 拖动是 1:1 的：手指位移直接换算成 0..1 的 value；按压时拇指在 `layerBlock`
 * 里放大，背景不跟着放大。
 *
 * ```kotlin
 * LiquidGlassSlider(
 *     value = volume,
 *     onValueChange = { volume = it },
 *     backdrop = pageBackdrop,
 * )
 * ```
 */
@Composable
fun LiquidGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    style: LiquidNavStyle = LiquidNavStyle.Default,
    thumbWidth: Dp = 56.dp,
    thumbHeight: Dp = 32.dp,
    trackHeight: Dp = 6.dp,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val press = remember { Animatable(0f) }
    val shape = if (style.continuousCorners) Capsule(RoundedCornerStyle.Continuous) else Capsule()

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(thumbHeight + 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val trackBackdrop = rememberLayerBackdrop()
        val thumbBackdrop = rememberCombinedBackdrop(backdrop, trackBackdrop)
        val travelPx = with(density) { (maxWidth - thumbWidth).toPx() }.coerceAtLeast(1f)

        // 轨道：画进自己的 backdrop 层，拇指才能折射到它
        Box(
            Modifier
                .layerBackdrop(trackBackdrop)
                .fillMaxWidth()
                .height(trackHeight)
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(style.accent, style.accent.copy(alpha = 0.55f)),
                    ),
                    shape = Capsule(),
                ),
        )

        // 拇指：背景 + 轨道的合并采样
        Box(
            Modifier
                .offset(x = (maxWidth - thumbWidth) * value.coerceIn(0f, 1f))
                .size(thumbWidth, thumbHeight)
                .drawBackdrop(
                    backdrop = thumbBackdrop,
                    shape = { shape },
                    effects = {
                        lens(
                            refractionHeight = with(density) { style.refractionHeight.toPx() },
                            refractionAmount = with(density) { style.refractionAmount.toPx() },
                            depthEffect = true,
                            chromaticAberration = style.aurora != null,
                        )
                    },
                    highlight = { style.highlight },
                    shadow = { style.shadow },
                    layerBlock = {
                        val s = lerp(1f, 1f + (8.dp.toPx() / size.width), press.value)
                        scaleX = s
                        scaleY = s
                    },
                    onDrawSurface = {
                        val aurora = style.aurora
                        if (aurora == null) {
                            drawRect(Color.White.copy(alpha = 0.5f))
                        } else {
                            drawRect(
                                Brush.horizontalGradient(
                                    listOf(
                                        aurora.palette.neon.copy(alpha = 0.45f),
                                        aurora.palette.neonAlt.copy(alpha = 0.40f),
                                    ),
                                ),
                            )
                        }
                    },
                )
                .pointerInput(travelPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startValue = value
                        val downX = down.position.x
                        scope.launch { press.animateTo(1f, spring(0.7f, 300f, 0.001f)) }
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            val dx = change.position.x - downX
                            if (abs(dx) > 2f) {
                                change.consume()
                                onValueChange((startValue + dx / travelPx).coerceIn(0f, 1f))
                            }
                            if (change.pressed.not()) break
                        }
                        scope.launch { press.animateTo(0f, spring(0.7f, 300f, 0.001f)) }
                    }
                },
        )
    }
}

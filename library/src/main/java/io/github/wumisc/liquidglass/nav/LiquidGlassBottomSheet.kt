package io.github.wumisc.liquidglass.nav

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.RoundedRectangle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 玻璃底部抽屉 —— 对应文档的 Glass Bottom Sheet 思路：整块面板是一个 backdrop，
 * 内容用 `drawBackdrop` 折射页面，顶部留一条拖动把手（胶囊形状）。
 *
 * 手势：向下拖超过 120dp 松手则触发 [onDismissRequest]，否则弹回。
 * 宿主用 `AnimatedVisibility` 或直接控制是否调用本组件即可，面板内部只处理位移。
 *
 * ```kotlin
 * LiquidGlassBottomSheet(
 *     backdrop = pageBackdrop,
 *     onDismissRequest = { showSheet = false },
 *     style = LiquidNavStyle.neon(),
 * ) { Text("内容") }
 * ```
 */
@Composable
fun LiquidGlassBottomSheet(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    style: LiquidNavStyle = LiquidNavStyle.Default,
    onDismissRequest: (() -> Unit)? = null,
    sheetHeight: Dp = 320.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }
    val shape = if (style.continuousCorners) {
        RoundedRectangle(style.cornerRadius, RoundedCornerStyle.Continuous)
    } else {
        RoundedCornerShape(style.cornerRadius)
    }
    val dismissPx = with(density) { 120.dp.toPx() }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        // 半透明遮罩：让玻璃后面有对比，但不挡背景采样
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.18f)),
        )

        Column(
            modifier
                .fillMaxWidth()
                .height(sheetHeight)
                .offset { IntOffset(0, offsetY.value.roundToInt()) }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { shape },
                    effects = {
                        vibrancy()
                        blur(with(density) { style.blurRadius.toPx() })
                        lens(
                            refractionHeight = with(density) { style.refractionHeight.toPx() },
                            refractionAmount = with(density) { style.refractionAmount.toPx() },
                            depthEffect = true,
                            chromaticAberration = style.aurora != null,
                        )
                    },
                    highlight = { style.highlight ?: Highlight.Default },
                    onDrawSurface = {
                        val aurora = style.aurora
                        drawRect(
                            if (aurora == null) {
                                style.tint.copy(alpha = 0.65f)
                            } else {
                                style.tint
                            },
                        )
                    },
                )
                .pointerInput(dismissPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var dy = 0f
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            dy = (change.position.y - down.position.y).coerceAtLeast(0f)
                            change.consume()
                            scope.launch { offsetY.snapTo(dy) }
                            if (change.pressed.not()) break
                        }
                        if (dy > dismissPx && onDismissRequest != null) {
                            scope.launch { offsetY.animateTo(sheetHeight.toPx() * 2f, spring(0.9f, 200f)) }
                            onDismissRequest()
                        } else {
                            scope.launch { offsetY.animateTo(0f, spring(0.85f, 400f, 0.001f)) }
                        }
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .width(48.dp)
                    .height(4.dp)
                    .background(
                        Color.White.copy(alpha = 0.55f),
                        RoundedCornerShape(2.dp),
                    ),
            )
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                content = content,
            )
        }
    }
}

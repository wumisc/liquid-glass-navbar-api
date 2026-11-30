package io.github.wumisc.liquidglass.nav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.runtimeShaderEffect
import androidx.compose.ui.graphics.Color

/**
 * 渐进模糊（Progressive blur）—— 对应文档 Catalog 里的 `ProgressiveBlurContent`。
 *
 * 做法：先 `blur()` 整块，再用一段 AGSL 着色器按纵向距离把「已模糊的内容」和
 * 「tint」混合，越靠近边缘越像一块纯色玻璃，越往里越清晰。这也是 iOS 上
 * 状态栏 / 底部工具条后面那种「不是一刀切模糊」的观感。
 *
 * ```kotlin
 * Box(Modifier.fillMaxSize()) {
 *     Content(Modifier.layerBackdrop(backdrop))
 *     LiquidGlassProgressiveBlur(
 *         backdrop = backdrop,
 *         modifier = Modifier.align(Alignment.TopCenter),
 *     )
 * }
 * ```
 *
 * @param fadeAtBottom true = 从上往下逐渐清晰（顶部最糊），false = 反过来
 * @param tint 边缘那层染色；一般取和背景同色的白 / 灰
 * @param tintIntensity 0..1，越大边缘越实
 */
@Composable
fun LiquidGlassProgressiveBlur(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    height: Dp = 128.dp,
    blurRadius: Dp = 4.dp,
    tint: Color = Color.White,
    tintIntensity: Float = 0.8f,
    fadeAtBottom: Boolean = true,
) {
    val density = LocalDensity.current
    val blurPx = with(density) { blurRadius.toPx() }
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .drawPlainBackdrop(
                backdrop = backdrop,
                shape = { RectangleShape },
                effects = {
                    blur(blurPx)
                    runtimeShaderEffect(
                        "AuroraProgressiveBlur",
                        """
uniform shader content;
uniform float2 size;
layout(color) uniform half4 tint;
uniform float tintIntensity;
uniform float flip;

half4 main(float2 coord) {
    float d = flip > 0.5 ? (size.y - coord.y) : coord.y;
    float t = smoothstep(0.0, size.y * 0.55, d);
    half4 c = content.eval(coord);
    return mix(c, tint, (1.0 - t) * tintIntensity);
}""",
                        "content",
                    ) {
                        setFloatUniform("size", size.width, size.height)
                        setColorUniform("tint", tint)
                        setFloatUniform("tintIntensity", tintIntensity)
                        setFloatUniform("flip", if (fadeAtBottom) 1f else 0f)
                    }
                },
            ),
    )
}

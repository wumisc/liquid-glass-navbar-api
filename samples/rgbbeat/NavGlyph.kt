package io.github.wumisc.rgbbeat.ui.glass

import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.util.lerp
import androidx.compose.runtime.Composable

// 从 RGBBeat 3.1.15 的 Glass.kt 原样摘出：手绘图标与导航项类型。
enum class NavIcon { HOME, WAVE, SPARK }

data class NavItem(val label: String, val icon: NavIcon)

@Composable
fun NavGlyph(icon: NavIcon, color: Color, progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = lerp(1.4f, 2.3f, progress)
        when (icon) {
            NavIcon.HOME -> {
                drawPath(
                    Path().apply {
                        moveTo(w * 0.08f, h * 0.46f)
                        lineTo(w * 0.5f, h * 0.10f)
                        lineTo(w * 0.92f, h * 0.46f)
                    },
                    color, style = Stroke(sw, cap = StrokeCap.Round),
                )
                drawPath(
                    Path().apply {
                        moveTo(w * 0.18f, h * 0.44f)
                        lineTo(w * 0.18f, h * 0.90f)
                        lineTo(w * 0.82f, h * 0.90f)
                        lineTo(w * 0.82f, h * 0.44f)
                    },
                    color, style = Stroke(sw, cap = StrokeCap.Round),
                )
            }
            NavIcon.WAVE -> {
                listOf(0.28f, 0.52f, 0.78f, 0.46f, 0.66f).forEachIndexed { i, v ->
                    val x = w * (0.10f + i * 0.19f)
                    val half = h * v * (0.28f + 0.10f * progress)
                    drawLine(color, Offset(x, h * 0.5f - half), Offset(x, h * 0.5f + half), sw, StrokeCap.Round)
                }
            }
            NavIcon.SPARK -> {
                val cx = w * 0.5f
                val cy = h * 0.5f
                val r = w * 0.33f
                drawCircle(color, radius = r, center = Offset(cx, cy), style = Stroke(sw))
                drawLine(
                    color.copy(alpha = 0.45f + 0.55f * progress),
                    Offset(cx, cy - r * 0.6f),
                    Offset(cx, cy + r * 0.6f),
                    sw, StrokeCap.Round,
                )
                drawCircle(color, radius = sw * 0.75f, center = Offset(cx, cy - r * 0.62f))
            }
        }
    }
}

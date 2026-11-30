package io.github.wumisc.rgbbeat.ui.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.wumisc.liquidglass.GlassStyle
import io.github.wumisc.liquidglass.LiquidGlassSurface
import io.github.wumisc.liquidglass.rememberBurnInOffset
import io.github.wumisc.rgbbeat.ui.art.hueColor
import io.github.wumisc.rgbbeat.ui.live.LiveBeat
import io.github.wumisc.rgbbeat.ui.theme.LocalPalette
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 夜店风液态玻璃导航。
 *
 * 在 liquid-glass-navbar 的玻璃底（真实背景模糊 + 圆角折射 + 色散）之上，
 * 再叠四层现场感：
 *  1. 节拍驱动的霓虹光晕：跟随当前 hue / pulse 在栏后扩散；
 *  2. 棱镜边框：旋转的 sweep 渐变，边缘永远在流动；
 *  3. 液态胶囊：横向渐变 + 内高光 + 能量核心，随低音鼓点轻微呼吸；
 *  4. 扫光与选中火花：整条玻璃每几秒扫过一道高光，选中图标周围有粒子绕行。
 *
 * 低端机如果 AGSL 不可用，玻璃底会自动退化为半透明实底，光晕/边框/图标仍然工作。
 */
data class AuroraNavItem(val label: String, val icon: NavIcon)

private val BarShape = RoundedCornerShape(33.dp)
private val CapsuleShape = RoundedCornerShape(24.dp)

@Composable
fun AuroraGlassNav(
    pagerState: PagerState,
    items: List<AuroraNavItem>,
    live: LiveBeat,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit = {},
) {
    if (items.isEmpty()) return
    val palette = LocalPalette.current
    val density = LocalDensity.current

    // 连续页进度：拖动、惯性、点击动画都走同一条线，胶囊 1:1 跟手。
    val rawProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
        .coerceIn(0f, (items.size - 1).toFloat())
    val smoothProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 900f),
        label = "auroraProgress",
    )
    val progress = if (pagerState.isScrollInProgress) rawProgress else smoothProgress
    val focus = rawProgress.roundToInt().coerceIn(0, items.lastIndex)

    val hue = live.hue
    val pulse = live.pulse
    val neon = remember(hue) { hueColor(hue, 0.92f, 1f) }
    val neonAlt = remember(hue) { hueColor(hue + 62f, 0.88f, 1f) }
    val gold = remember(hue) { hueColor(hue + 188f, 0.78f, 1f) }
    val hot = remember(hue) { hueColor(hue - 40f, 0.95f, 1f) }

    val infinite = rememberInfiniteTransition(label = "auroraClock")
    val shimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3_800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "shimmer",
    )
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9_000, easing = LinearEasing), RepeatMode.Restart),
        label = "prismSpin",
    )
    val breathe by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2_400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "auraBreath",
    )

    val burnOffset = rememberBurnInOffset(enabled = true, intervalMs = 45_000L)

    val style = GlassStyle.Heavy.copy(
        tint = Color(0x5C0B0714),
        contentColor = Color.White,
        indicatorColor = Color.Transparent,
        cornerRadius = 33.dp,
        height = 66.dp,
        horizontalPadding = 0.dp,
        blurRadius = 30.dp,
        refractionHeight = 26.dp,
        refractionAmount = 24.dp,
        chromaticAberration = 0.62f,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(108.dp)
            .offset { IntOffset(0, burnOffset.roundToPx()) }
            .padding(horizontal = 18.dp),
    ) {
        // ---- 栏后霓虹光晕：三层错位径向光，随节拍呼吸 ----
        Canvas(Modifier.fillMaxSize()) {
            val barH = 66.dp.toPx()
            val cy = size.height - barH / 2f
            val cx = size.width * ((progress + 0.5f) / items.size)
            val boost = 0.55f + 0.45f * pulse + 0.15f * breathe
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(neon.copy(alpha = 0.34f * boost), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = size.width * 0.42f,
                ),
                radius = size.width * 0.42f,
                center = Offset(cx, cy),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(neonAlt.copy(alpha = 0.22f * boost), Color.Transparent),
                    center = Offset(size.width * 0.76f, cy + 8.dp.toPx()),
                    radius = size.width * 0.36f,
                ),
                radius = size.width * 0.36f,
                center = Offset(size.width * 0.76f, cy + 8.dp.toPx()),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(gold.copy(alpha = 0.14f * boost), Color.Transparent),
                    center = Offset(size.width * 0.2f, cy - 4.dp.toPx()),
                    radius = size.width * 0.30f,
                ),
                radius = size.width * 0.30f,
                center = Offset(size.width * 0.2f, cy - 4.dp.toPx()),
            )
            // 贴底的反射光，让玻璃像悬在霓虹灯带上
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, neon.copy(alpha = 0.10f * boost), Color.Transparent),
                    startY = size.height - barH - 18.dp.toPx(),
                    endY = size.height,
                ),
                topLeft = Offset(0f, size.height - barH - 18.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(size.width, barH + 18.dp.toPx()),
                blendMode = BlendMode.Screen,
            )
        }

        LiquidGlassSurface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(66.dp)
                .graphicsLayer {
                    // 低音鼓点：整条玻璃极轻微呼吸，不抢内容
                    val s = 1f + 0.012f * pulse
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(0.5f, 1f)
                },
            style = style,
            shape = BarShape,
            contentPadding = PaddingValues(0.dp),
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val itemWidth = maxWidth / items.size
                val itemWidthPx = with(density) { itemWidth.toPx() }
                val inset = 10.dp
                val insetPx = with(density) { inset.toPx() }
                val baseWidthPx = (itemWidthPx - insetPx * 2f).coerceAtLeast(0f)
                val targetPx = progress * itemWidthPx + insetPx
                // 拖动时按“离整页多远”给一点拉伸，落页收拢；静止时没有多余形变。
                val journey = abs(rawProgress - rawProgress.roundToInt()) * 2f
                val stretch = if (pagerState.isScrollInProgress) {
                    baseWidthPx * 0.22f * journey
                } else {
                    0f
                }
                val capsuleWidthPx = baseWidthPx + stretch
                val capsuleX = targetPx - stretch / 2f

                // ---- 液态胶囊 ----
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(capsuleX.roundToInt(), 0) }
                        .width(with(density) { capsuleWidthPx.toDp() })
                        .height(50.dp)
                        .graphicsLayer {
                            scaleY = 1f + 0.055f * pulse
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                        .shadow(
                            elevation = 16.dp,
                            shape = CapsuleShape,
                            ambientColor = neon,
                            spotColor = neonAlt,
                        )
                        .clip(CapsuleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    hot.copy(alpha = 0.68f),
                                    neon.copy(alpha = 0.58f),
                                    neonAlt.copy(alpha = 0.62f),
                                    gold.copy(alpha = 0.42f),
                                ),
                            )
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.12f)),
                            ),
                            CapsuleShape,
                        ),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        // 顶部镜面高光
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                                endY = size.height * 0.55f,
                            ),
                            cornerRadius = CornerRadius(size.height / 2f),
                            size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.55f),
                            blendMode = BlendMode.Screen,
                        )
                        // 能量核心：跟着鼓点亮点
                        val r = size.height * (0.14f + 0.10f * pulse)
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color.White.copy(alpha = 0.85f), neon.copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = r,
                            ),
                            radius = r,
                            center = Offset(size.width / 2f, size.height / 2f),
                            blendMode = BlendMode.Screen,
                        )
                    }
                }

                // ---- 扫光：一道很淡的高光从左侧扫到右侧 ----
                Canvas(Modifier.fillMaxSize()) {
                    val x = (shimmer * 1.8f - 0.4f) * size.width
                    val half = 90.dp.toPx()
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent),
                            start = Offset(x - half, 0f),
                            end = Offset(x + half, size.height),
                        ),
                        blendMode = BlendMode.Screen,
                    )
                }

                // ---- 图标 + 文字 ----
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                ) {
                    items.forEachIndexed { index, item ->
                        val selected = index == focus
                        val scale by animateFloatAsState(
                            targetValue = if (selected) 1.10f else 1f,
                            animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                            label = "tabScale$index",
                        )
                        val lift by animateFloatAsState(
                            targetValue = if (selected) -2f else 0f,
                            animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
                            label = "tabLift$index",
                        )
                        val labelColor by animateColorAsState(
                            targetValue = if (selected) Color.White else palette.ink.copy(alpha = 0.55f),
                            label = "label$index",
                        )

                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable { onSelect(index) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationY = lift
                                },
                            ) {
                                Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                                    if (selected) {
                                        // 图标背后的霓虹光斑
                                        Canvas(Modifier.fillMaxSize()) {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    listOf(
                                                        neon.copy(alpha = 0.42f + 0.30f * pulse),
                                                        Color.Transparent,
                                                    ),
                                                    center = center,
                                                    radius = size.minDimension / 2f,
                                                ),
                                                radius = size.minDimension / 2f,
                                            )
                                            // 绕行火花
                                            val t = live.clock + index * 1.7f
                                            repeat(3) { k ->
                                                val a = t * 1.6f + k * 2.094f
                                                val r = size.minDimension * (0.34f + 0.07f * sin(t * 3f + k))
                                                val px = center.x + cos(a) * size.minDimension * 0.36f
                                                val py = center.y + sin(a) * size.minDimension * 0.36f
                                                drawCircle(
                                                    color = if (k % 2 == 0) Color.White.copy(alpha = 0.55f + 0.35f * pulse)
                                                    else neonAlt.copy(alpha = 0.55f + 0.35f * pulse),
                                                    radius = 1.6.dp.toPx() * (0.7f + 0.5f * pulse),
                                                    center = Offset(px, py),
                                                )
                                            }
                                        }
                                    }
                                    NavGlyph(
                                        icon = item.icon,
                                        color = if (selected) Color.White else palette.ink.copy(alpha = 0.62f),
                                        progress = if (selected) 1f else 0f,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                val textStyle = if (selected) {
                                    TextStyle(
                                        brush = Brush.horizontalGradient(listOf(Color.White, neon, Color.White)),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                    )
                                } else {
                                    TextStyle(
                                        color = labelColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        letterSpacing = 0.8.sp,
                                    )
                                }
                                Text(text = item.label, style = textStyle, maxLines = 1)
                            }
                        }
                    }
                }

                // ---- 棱镜边框（画在最上层，但不可点击） ----
                Canvas(Modifier.fillMaxSize()) {
                    rotate(spin) {
                        drawRoundRect(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    neon.copy(alpha = 0.85f),
                                    Color.Transparent,
                                    neonAlt.copy(alpha = 0.85f),
                                    Color.Transparent,
                                    gold.copy(alpha = 0.70f),
                                    Color.Transparent,
                                    neon.copy(alpha = 0.85f),
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                            ),
                            cornerRadius = CornerRadius(33.dp.toPx()),
                            style = Stroke(width = 1.2.dp.toPx()),
                        )
                    }
                    // 外侧一圈很淡的辉光
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(neon.copy(alpha = 0.18f), Color.Transparent, neonAlt.copy(alpha = 0.16f)),
                        ),
                        cornerRadius = CornerRadius(33.dp.toPx()),
                        style = Stroke(width = 5.dp.toPx()),
                        blendMode = BlendMode.Screen,
                    )
                }
            }
        }
    }
}

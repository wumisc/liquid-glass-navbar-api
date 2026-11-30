# RGBBeat 3.1.15 原始落地源码（对照用）

这里放的是 RGBBeat 3.1.15 里真正跑在手机上的导航源码，**不是 `library` 模块的一部分**，Gradle 不会编译这个目录。

- `AuroraNav.kt`：夜店皮肤本体，包名 `io.github.wumisc.rgbbeat.ui.glass`，直接依赖 App 内部的 `LiveBeat` / `LocalPalette` / `hueColor`。
- `NavGlyph.kt`：同一版 `Glass.kt` 里摘出的 `NavIcon` / `NavItem` / `NavGlyph`，手绘房屋 / 波形 / 火花图标。

`library` 里的 `AuroraGlassNavBar` 是同一套视觉的宿主无关移植，差异只有接线：

| RGBBeat 原版 | library 版 |
|---|---|
| `live.hue` / `live.pulse` / `live.clock` | `palette = AuroraPalette.fromHue(hue)` / `pulse` / 内部 9s 时钟 |
| `NavGlyph(icon = NavIcon.HOME, ...)` | `NavItem(icon = ImageVector, ...)` 或 `tabContent` |
| `LocalPalette.current.ink` | `AuroraPalette.ink`，默认白色 |
| `pagerState` 直接传入 | `scrollProgress = { ... }` 或 `AuroraGlassPagerNavBar` |

## App 侧接线（3.1.15 原文）

```kotlin
if (Build.VERSION.SDK_INT >= 33) {
    AuroraGlassNav(
        pagerState = pager,
        items = listOf(
            AuroraNavItem("首页", NavIcon.HOME),
            AuroraNavItem("特效", NavIcon.WAVE),
            AuroraNavItem("关于", NavIcon.SPARK),
        ),
        live = live,
        onSelect = { idx ->
            scope.launch {
                try {
                    pager.animateScrollToPage(idx)
                } catch (_: Throwable) {
                    // 极端竞态下忽略，避免“点导航栏闪退”
                }
            }
        },
    )
} else {
    // Android 12 及以下没有 AGSL，继续走旧版手绘玻璃栏。
    LiquidGlassNav(pagerState = pager, items = oldItems, live = live)
}
```

原版尺寸：外层 108dp = 66dp 玻璃条 + 42dp 光晕空间，左右 18dp，胶囊高 50dp、内缩 10dp；玻璃 blur 30dp / refraction 26·24dp / chromatic 0.62。

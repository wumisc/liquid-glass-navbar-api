# Aurora 液态玻璃皮肤

从液态玻璃导航栏里单独留下的那一套「夜店」外观：玻璃底不动，指示器、光晕、边框、扫光全部自绘。

- `AuroraGlassNavBar` — 皮肤本体，浮在页面底部，自带 `scrollProgress` 跟手
- `AuroraGlassPagerNavBar` — 皮肤 + `HorizontalPager` 的整体件
- `AuroraPalette` / `AuroraDefaults` — 一个 hue 推出一整套邻近色；玻璃物理参数独立可调

```
minSdk 33 · Compose
依赖：top.yukonga.miuix.kmp:miuix-blur:0.9.4
      io.github.kyant0:backdrop-android:2.0.1
      io.github.kyant0:shapes:1.2.1
```

## 用法

```kotlin
AuroraGlassPagerNavBar(
    items = listOf(NavItem(Icons.Home, "首页"), NavItem(Icons.Build, "功能"), NavItem(Icons.Info, "关于")),
    state = pagerState,
    palette = AuroraPalette.fromHue(300f),
    pulse = 0.55f,
    modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
    page = { index -> PageContent(index) },
)
```

只想要栏、自己管页面时用 `AuroraGlassNavBar`，多传一个 `scrollProgress = { pager.currentPage + pager.currentPageOffsetFraction }` 就能 1:1 跟手。

## 调色

```kotlin
AuroraPalette.fromHue(300f)              // 紫粉
AuroraPalette.fromHue(190f)              // 冰蓝
AuroraDefaults.Glass.copy(blurRadius = 24.dp)   // 中低端 GPU 降一档
```

玻璃配方集中在 `AuroraDefaults.Glass`：blur 30dp / refraction 26·24dp / chromatic 0.62，属于重玻璃。

## 致敬 🫡

- [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) — `io.github.kyant0:backdrop-android:2.0.1` 与 `io.github.kyant0:shapes:1.2.1`，玻璃折射、透镜、高光、形状全部来自这里（Apache-2.0）
- [YuKongA/Miuix](https://github.com/YuKongA/Miuix) — `top.yukonga.miuix.kmp:miuix-blur:0.9.4`，背景采集与模糊运行时
- [wumisc/RGBBeat](https://github.com/wumisc/rgbbeat) — `samples/rgbbeat/` 保留原始落地源码作对照

只保留皮肤相关代码；导航栏、V2 tabs、组件包装、demo 已删除。

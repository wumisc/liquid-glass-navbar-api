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


## 导航栏接口（v1.0.0）

底子是 [Backdrop 官方文档](https://kyant.gitbook.io/backdrop) 的 Glass Bottom Bar / Interactive Glass Bottom Bar：
`drawBackdrop` 里 `vibrancy() + blur() + lens()`，按压放大放在 `layerBlock`，**内容缩放、背景不缩放**。

```kotlin
LiquidGlassNavScaffold(
    items = listOf(
        LiquidNavItem("首页", Icons.Home),
        LiquidNavItem("功能", Icons.Build),
        LiquidNavItem("关于", Icons.Info),
    ),
    selectedIndex = page,
    onSelected = { page = it },
    style = LiquidNavStyle.neon(),      // 换成夜店皮肤；默认 LiquidNavStyle.Default 是白玻璃
) { PageContent(page) }
```

| API | 作用 |
|---|---|
| `LiquidGlassNavScaffold` | 内容 + 悬浮栏整体件，`rememberLayerBackdrop { drawRect(bg); drawContent() }` 把背景与内容录进同一层 |
| `LiquidGlassNavBar` | 只要栏，自己传 `backdrop` |
| `LiquidNavItem` | 图标 + 文字 |
| `LiquidNavStyle` | 玻璃物理（blur / refraction / 圆角 / 底色 / 内容色）；`LiquidNavStyle.neon(AuroraPalette.fromHue(300f))` 是夜店皮肤 |
| `LiquidGlassSlider` | 玻璃滑块，拇指同时折射背景与轨道（`rememberCombinedBackdrop`） |
| `LiquidGlassBottomSheet` | 玻璃底部抽屉，向下拖 120dp 触发 dismiss，否则弹回 |
| `AuroraTint` | 皮肤参数（调色板、扫光周期） |

交互：栏上左右拖按栏宽归一化，每帧给弹簧一个新目标（阻尼跟手），跨格时指示器被拉长；抬手吸附最近一格并回调。点击 tab 直接驱动同一颗胶囊。

### 玻璃参数（`LiquidNavStyle`）

| 字段 | 说明 |
|---|---|
| `continuousCorners` | 默认 `true`，用 Shapes 的 `Capsule(RoundedCornerStyle.Continuous)`，G2 连续圆角 |
| `blurRadius` / `refractionHeight` / `refractionAmount` | 模糊与透镜；顺序固定 `colorFilter ⇒ blur ⇒ lens` |
| `brightness` / `contrast` / `saturation` | 背景调色，默认 `0 / 1 / 1.5`（等同 `vibrancy()`） |
| `highlight` / `shadow` / `innerShadow` | 边缘高光、外阴影、内阴影，可传 `null` 关闭 |
| `aurora` | 夜店皮肤；`null` 时是白玻璃 |

## 致敬 🫡

- [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) — `io.github.kyant0:backdrop-android:2.0.1` 与 `io.github.kyant0:shapes:1.2.1`，玻璃折射、透镜、高光、形状全部来自这里（Apache-2.0）
- [YuKongA/Miuix](https://github.com/YuKongA/Miuix) — `top.yukonga.miuix.kmp:miuix-blur:0.9.4`，背景采集与模糊运行时
- [wumisc/RGBBeat](https://github.com/wumisc/rgbbeat) — `samples/rgbbeat/` 保留原始落地源码作对照

只保留皮肤相关代码；导航栏、V2 tabs、组件包装、demo 已删除。


## 覆盖范围（对照文档）

| 文档条目 | 状态 |
|---|---|
| Glass Bottom Bar | ✅ |
| Interactive Glass Bottom Bar（按压缩放 + layerBlock） | ✅ |
| Glass Slider（Combined backdrop） | ✅ |
| Glass Bottom Sheet | ✅ |
| Smoother rounded corners（G2 Continuous） | ✅ |
| Backdrop effects（color controls / vibrancy / blur / lens / highlight / shadow / inner shadow） | ✅ |
| Progressive blur | ✅ `LiquidGlassProgressiveBlur`（blur + AGSL 纵向渐变着色器） |
| Canvas backdrop / empty backdrop | ✅ `rememberGlassCanvasBackdrop` / `emptyGlassBackdrop` |
| exportedBackdrop / runtimeShaderEffect 自定义 | ⚠️ 底层库可直接用（`drawBackdrop(exportedBackdrop = …)`） |

## 渐进模糊用法

```kotlin
val backdrop = rememberLayerBackdrop { drawRect(bg); drawContent() }

Box(Modifier.fillMaxSize()) {
    Content(Modifier.layerBackdrop(backdrop))
    LiquidGlassProgressiveBlur(
        backdrop = backdrop,
        modifier = Modifier.align(Alignment.TopCenter),
        height = 128.dp,
        blurRadius = 4.dp,
        tint = Color(0xFF0B0714),
        tintIntensity = 0.8f,
        fadeAtBottom = true,
    )
}
```

# 更新日志

## 1.2.0 — 2026-12-01

补齐 Progressive blur 与 backdrop 快捷方式，文档覆盖表除 exported 自定义外全绿。

- `LiquidGlassProgressiveBlur`：`blur()` + AGSL 纵向渐变着色器，离边缘越近越像实色玻璃、越往里越清晰；可设高度、模糊半径、tint 与强度、渐变方向。
- `rememberGlassBackdrop(background)`：一层 Layer backdrop（底色 + 内容）。
- `rememberGlassCanvasBackdrop { }` / `emptyGlassBackdrop()`：Canvas 与 Empty backdrop 高层封装。
- README 覆盖表更新：Progressive blur、Canvas/Empty 改 ✅。

## 1.1.0 — 2026-12-01

按 kyant.gitbook.io/backdrop 文档补全组件与玻璃参数。

- `LiquidGlassSlider`：轨道单独进 backdrop 层，拇指用 `rememberCombinedBackdrop` 同时折射背景与轨道；拖动 1:1，按压在 `layerBlock` 缩放。
- `LiquidGlassBottomSheet`：玻璃抽屉，向下拖 120dp 触发 dismiss，未过阈值弹回。
- `LiquidNavStyle` 扩展：`continuousCorners`（G2 `Capsule`）、`highlight`/`shadow`/`innerShadow`、`brightness/contrast/saturation`；效果顺序 `colorFilter ⇒ blur ⇒ lens`。
- 导航栏形状默认改 Continuous 胶囊。

## Aurora 皮肤（2026-11-30）

- `AuroraGlassNavBar`：栏后三层错位霓虹光、四段渐变液态胶囊、旋转棱镜边框、3.8s 周期扫光、选中火花与文字渐变。
- `AuroraGlassPagerNavBar`：Pager 整体件，`scrollProgress` 1:1 跟手，点 tab 由 pager 动画滚过去。
- `AuroraPalette` / `AuroraDefaults`：一个 hue 推出整套邻近色；玻璃物理参数独立可调。
- 动画只用一个 9 秒主时钟派生扫光 / 棱镜 / 呼吸 / 火花，避免多条 `InfiniteTransition` 各自驱动重组。

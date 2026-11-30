# 更新日志

## Aurora 皮肤（2026-11-30）

- `AuroraGlassNavBar`：栏后三层错位霓虹光、四段渐变液态胶囊、旋转棱镜边框、3.8s 周期扫光、选中火花与文字渐变。
- `AuroraGlassPagerNavBar`：Pager 整体件，`scrollProgress` 1:1 跟手，点 tab 由 pager 动画滚过去。
- `AuroraPalette` / `AuroraDefaults`：一个 hue 推出整套邻近色；玻璃物理参数独立可调。
- 动画只用一个 9 秒主时钟派生扫光 / 棱镜 / 呼吸 / 火花，避免多条 `InfiniteTransition` 各自驱动重组。

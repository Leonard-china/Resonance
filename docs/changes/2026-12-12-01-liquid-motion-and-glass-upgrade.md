# 2026-12-12 — 液态弹簧动效体系、双缘液滴指示器、手势续速与平台分级液态玻璃材质

- 修改日期：2026-12-12（Asia/Shanghai）
- 类型：功能 / UI 动效与材质重构
- 适用版本：`0.7.0 / 70`（`version.properties`，未改变版本号）
- 影响平台：共享 / Android / Windows / Linux
- 关联记录或需求：[清岚视觉与弹簧动效](2026-11-21-05-clearwater-fresh-ui-apple-motion-and-apk.md)、[原生横向滑动与详情推入](2026-11-29-01-continuous-page-slides.md)、[修复横滑切页闪烁](2026-11-29-03-fix-page-transition-flicker.md)

## 需求或问题

用户反馈当前界面虽已有磨砂与部分弹簧参数，但整体仍缺少 Apple Liquid Glass 般的"流动感"：

1. 选择指示器（底栏、曲库分段控件、播放页三栏切换器）仅为固定宽度方块平推，移动中没有拉伸、体积守恒收窄与回弹，也不支持按住拖起指示器。
2. 主播放键、切歌键与通用按压反馈使用对称单弹簧或固定时长 `tween`，按压回弹缺少果冻般的快压慢弹节奏与手指偏拉跟随；且原 `resonancePressable` 使用 `animateFloatAsState` 会触发逐帧重组。
3. 横滑切页（`ContinuousPageTransition`）仍用固定时长 `tween` 且丢弃了 `horizontalPageSwipe` 计算出的松手速度；迷你播放器仅能点击展开，无法直接上拉展开，展开/收起越界时直接硬截断且底栏无滞后跟随层次。
4. 现有玻璃浮层采用重度 28dp 模糊，且缺少按设备能力（Android API 级别 / Linux 软件渲染）自动分级的液态玻璃高光材质封装。

## 原因与依据

1. `GlassSegmentedControl`、`BottomNavigationBar` 与 `PaneSwitcher` 均用单一 `animateDpAsState` 驱动位置，无法表现前缘先行、后缘追赶的液滴形变。
2. `LibraryTabTransition.kt` 中 `PageTransitionState.settle` 使用 `tween(..., PageEasing)`，`HorizontalPageSwipe.kt` 算出的 `velocity.calculateVelocity().x` 仅用于判定是否翻页，随后被丢弃。
3. `PlayerExpansion.kt` 的 `dragBy` 直接 `coerceIn(0f, 1f)` 导致越界无阻尼，且 `playerExpansionSource` 未绑定上拉手势；底栏未连接播放页展开进度。
4. 在验证 `PlayerExpansionTest`（1440×900 连续 90 帧渲染）期间，定位到 Linux 离屏软件 Skiko 下若对已有 72dp 模糊的 `FrostedBackdrop` 叠加全屏 `hazeEffect`，会反复执行大尺寸 CPU 高斯模糊导致严重卡顿；由此落实 `LiquidGlassTier` 平台分级降级与 `sampleBackdrop = false` 避重采样优化。

## 具体修改

| 文件 | 关键类/函数/配置 | 具体修改与目的 |
| --- | --- | --- |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/design/LiquidMotion.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/design/LiquidMotion.kt) | `LiquidMotion`、`LiquidIndicatorState`、`rememberLiquidIndicatorState`、`rememberGappedLiquidIndicatorState`、`Modifier.liquidIndicator`、`Modifier.liquidIndicatorDrag`、`Modifier.liquidButtonPull` | 建立统一液态弹簧令牌（`PressDown`、`PressRelease`、`Snappy`、`Liquid`、`Smooth`、`Morph`、`PlayerMorph`、`FollowThrough`、`PageSpring`、`DetailPageSpring`、`IndicatorLead/Trail`、`IndicatorDragLead/Trail`）及 Apple 橡皮筋 `rubberBand`、速度投射 `projectedDistance`、体积守恒 `volumePreservingHeight`、`velocityStretch`。实现双缘独立 `Animatable` 液滴指示器（保留中断速度、避免拖动松手后被 `LaunchedEffect` 覆盖初速度、支持等分格子与固定间距胶囊两种轨道、支持横向拖起放大与速度吸附、提供 `proximityTo` 绘制层邻近缩放），以及被动观测指针、不截断点击的 `liquidButtonPull` 按钮偏拉弹性跟随。 |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/design/LiquidGlass.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/design/LiquidGlass.kt)、[`androidMain/.../LiquidGlassPlatform.kt`](../../composeApp/src/androidMain/kotlin/com/resonance/player/design/LiquidGlassPlatform.kt)、[`desktopMain/.../LiquidGlassPlatform.kt`](../../composeApp/src/desktopMain/kotlin/com/resonance/player/design/LiquidGlassPlatform.kt) | `LiquidGlassTier`、`platformLiquidGlassTier`、`Modifier.liquidGlassSurface` | 新增三档平台液态玻璃能力检测：Android 13+ 为 `Full`、Android 12 为 `Blur`、Android < 12 为 `Flat`；桌面端在无头/软件渲染或未显式声明 OpenGL/Vulkan 的 Linux 环境自动降级 `Flat`，避免 CPU 模糊拖慢帧率。提供轻模糊（默认 14dp）+ 斜向镜面高光边 + 顶部内反光 + 绘制层 `highlight` 响应的浮层玻璃材质，并严格遵守 `LocalGlassState == null` 跨窗弹窗隔离，不新增第三方依赖。 |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/design/ResonanceTheme.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/design/ResonanceTheme.kt) | `ResonanceMotionTokens`、`Modifier.resonancePressable` | 将 `PlayerSpec`、`AppleFluidSpring`、`AppleBouncySpring` 对齐至 `LiquidMotion`；将 `resonancePressable` 升级为按压 `PressDown`（990/0.90）、松开 `PressRelease`（320/0.60）的非对称 `Animatable`，在 `graphicsLayer` 读取缩放值并保留中断速度，消除逐帧重组。 |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/design/GlassSegmentedControl.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/design/GlassSegmentedControl.kt) | `GlassSegmentedControl` | 替换为双缘液滴指示器与横向拖起手势，滑块加入顶部镜面光泽与拉伸高光，标签文字随液滴邻近度在绘制层轻微缩放。 |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/ui/common/SoftNeumorphicButtons.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/common/SoftNeumorphicButtons.kt) | `SoftHeroPlayButton`、`SoftUtilityButton`、`RefinedSlider` | 去除 `SoftUtilityButton` 与 `RefinedSlider` 拇指的固定 `tween`，接入非对称 `resonancePressable`、`liquidButtonPull` 与弹簧过渡。 |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/ui/PlayerExpansion.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/PlayerExpansion.kt) | `PlayerExpansionState`、`shouldExpandPlayer`、`Modifier.playerExpansionSource`、`Modifier.playerExpansionDockFollowThrough`、`PlayerExpansionLayout` | 为迷你播放器容器接入竖向上拉展开手势与松手速度投影（`shouldExpandPlayer`）；拖动越界时应用 Apple 橡皮筋阻力并在松手后以 `PressRelease` 回弹；新增 `dockFollow` 滞后弹簧驱动底栏随播放页展开缓缓滑落；调整正文淡入窗口与封面圆角插值。 |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/ui/HorizontalPageSwipe.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/HorizontalPageSwipe.kt)、[`LibraryTabTransition.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/LibraryTabTransition.kt) | `Modifier.horizontalPageSwipe`、`PageTransitionState`、`ContinuousPageTransition` | 保持既有签名兼容的前提下新增 `onReleaseVelocity` 回调传递松手像素速度；将页面切换与详情推入从固定 `tween` 切换为临界阻尼弹簧 `PageSpring` / `DetailPageSpring`，按视口宽度与位移量换算并限幅初速度，实现松手无缝续速且零越界露底。 |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/ui/LibraryShell.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/LibraryShell.kt) | `BottomNavigationBar`、`LibraryShell`、`MiniPlayer` | 手机底栏接入双缘液滴透镜、镜面光泽边、绘制层邻近图标缩放与 `playerExpansionDockFollowThrough` 滞后退场；手机紧凑迷你播放器浮层切换为 `liquidGlassSurface(20.dp)` 并保留上拉展开源，内嵌播放键补齐 `resonancePressable` + `liquidButtonPull`。 |
| [`composeApp/src/commonMain/kotlin/com/resonance/player/ui/NowPlayingOverlay.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/NowPlayingOverlay.kt) | `PaneSwitcher`、`TactileTopBarButton`、`TactilePlayPauseButton`、`TactileSkipButton`、`TactileSecondaryButton`、`PlayerQuickPill`、`ArtworkPane` | 播放器三栏胶囊升级为双缘液滴透镜 + `liquidGlassSurface(darkStage = true, sampleBackdrop = false)`（复用已 72dp 模糊的 `FrostedBackdrop` 避免重复全屏捕获）与绘制层图标邻近缩放；播放/切歌/顶栏/快捷胶囊接入 `liquidButtonPull` 与斜向镜面边框；封面呼吸改用 `LiquidMotion.Liquid`。 |
| [`composeApp/src/desktopTest/kotlin/com/resonance/player/ui/LiquidMotionTest.kt`](../../composeApp/src/desktopTest/kotlin/com/resonance/player/ui/LiquidMotionTest.kt) | `LiquidMotionTest` | 新增 5 项桌面原生单元测试与逐帧渲染/指针回归：动效曲线边界、液滴飞行拉伸与快速连点重定向、横向拖起与速度投影及越界橡皮筋、迷你播放器上拉展开与顶部过拉橡皮筋、分段控件与平台玻璃档位渲染。 |

## 修改前后行为

| 场景 | 修改前 | 修改后 |
| --- | --- | --- |
| 底栏、曲库分段与播放器三栏切换 | 固定宽度滑块单弹簧平移，不可拖拽 | 前缘快、后缘慢拉长成液滴，高度按面积守恒收窄并到位回弹；快速连点连续重定向；支持横向按住拖起、越界橡皮筋与松手按速度吸附 |
| 播放/切歌/顶栏与通用按钮按压 | 对称单弹簧或 `tween(120ms)`，`resonancePressable` 逐帧重组 | 快压（990/0.90）慢弹（320/0.60）零重组；按住主控按钮偏拉时按钮向手指产生橡皮筋跟随并弹性回弹 |
| 迷你播放器 ↔ 全屏播放页 | 仅点击展开，越界硬截断，底栏静止不动 | 支持直接从迷你播放器上拉展开并承接手指速度；展开后继续上拉有橡皮筋阻尼回弹；底栏以 `FollowThrough` 软弹簧滞后滑落 |
| 横滑切页与详情推入 | 固定 260/300ms `tween`，松手速度被丢弃 | 临界阻尼弹簧承接松手速度无缝续滑，同向连切保持动量且绝不越界露底 |
| 玻璃浮层与 Linux 软件渲染 | 固定 28dp 重模糊，无平台档位区分 | 14dp 轻透玻璃 + 斜向镜面高光与顶部反光；Linux 离屏/软件后端自动降级 `Flat`，`PaneSwitcher` 跳过对 `FrostedBackdrop` 的冗余二次全屏采样 |
| 减少动态效果与键盘导航 | 即时切换 | 所有新增液滴变形、按钮偏拉、橡皮筋与滞后跟随在减少动态或键盘模式下均自动即时/静止 |

## 平台与数据影响

- **共享代码与双端**：核心动效、手势与材质位于 `commonMain`，Android、Windows、Linux 共享；平台玻璃档位分别落在 `androidMain` 与 `desktopMain`。未新增任何第三方依赖（继续沿用已有 `dev.chrisbanes.haze:haze` / `haze-blur` 2.0.0-alpha02）。
- **无影响边界**：不涉及播放控制核心、音频文件转换/删除、元数据写回、持久化偏好键、同步包格式、网络请求、权限、`version.properties` 或 `website/`；所有独立原生弹窗维持 `LocalGlassState provides null` 跨窗隔离。

## 验证

日志目录：`build/liquid-motion-2026-12-12/`。所有 Gradle 命令均经共享锁 `build/resonance-heavy-validation.lock`、宿主机可用内存门槛（启动前 ≥ 3584 MiB，实测约 9.7 GiB）及独立 systemd 用户服务进程树限额（`MemoryMax=2G`、`MemoryHigh=1536M`、`MemorySwapMax=0`）顺序执行，并拆分为先编译后测试以避免进程内编译器与测试子进程叠加触发限流。

| 命令或操作 | 环境 | 结果 |
| --- | --- | --- |
| `RESONANCE_HEAP=512m build/liquid-motion-2026-12-12/build.sh desktop-tests-run :composeApp:desktopTest --tests ...LiquidMotionTest --tests ...PlayerExpansionTest --tests ...LyricsMotionTest --tests ...HorizontalPageSwipeUnitTest` | Linux + JDK 17 + Skiko，cgroup `2G / 1536M / swap 0` | **通过**：19 / 19（`LiquidMotionTest` 5、`PlayerExpansionTest` 5、`LyricsMotionTest` 4、`HorizontalPageSwipeUnitTest` 5），0 失败、0 跳过；耗时 `2m 27s`，内存峰值 `1G`（swap `0B`） |
| `RESONANCE_HEAP=512m build/liquid-motion-2026-12-12/build.sh ui-contract :composeApp:desktopTest`（9 项 `UiVisualContractTest`：连续切页反转、跟手松手续缝、曲库横滑与详情返回、详情裁剪、快速连切零露底、全主题 WCAG 对比度、原生滑块与触控目标、播放页三栏渲染、短横屏视口） | Linux + JDK 17 + Skiko，cgroup `2G / 1536M / swap 0` | **通过**：9 / 9，0 失败、0 跳过；耗时 `1m 20s`，内存峰值 `843.4M`（swap `0B`） |
| 人工检查本次生成的原生离屏截图（`Player-0-Light-390.png`、`390-844-real-shell-opening.png`） | `composeApp/build/{light-ui-native,apple-player-2026-11-05}/screenshots/` | **通过**：播放页胶囊镜面边与液滴透镜、曲库分段液滴与展开期间底栏跟随视觉正常 |
| `build/liquid-motion-2026-12-12/build.sh android-compile :composeApp:compileDebugKotlinAndroid` | Linux + JDK 17 + Android SDK 36，cgroup `2G / 1536M / swap 0` | **通过**：Android 主源码及 `androidMain/design/LiquidGlassPlatform.kt` 零错误编译；耗时 `2m 28s`，内存峰值 `1.5G`（swap `0B`） |
| Android Release APK 打包、真机 120Hz 手感实测与 Windows 真机 GPU 渲染验证 | Android 实机 / Windows 桌面 | **未执行**：本轮聚焦共享动效与材质改造，未重新打包正式 APK，亦未在真机/Windows 上实测帧率与触感 |

## 限制与后续

1. **边缘光学折射（P6 进阶）与玻璃融合（P7）尚未引入第三方折射库或自定义 AGSL/SkSL 着色器**：按方案约定，新增第三方依赖（如 `Kyant0/AndroidLiquidGlass` `backdrop` 或 `dev.chrisbanes.haze:haze-glass`）或自写 AGSL/SkSL 折射需先由用户拍板选型后再接入；当前 `LiquidGlassTier` 已预留 `Full / Blur / Flat` 三档入口。
2. **真机手感微调**：桌面离屏帧测试已验证拉伸、体积守恒、橡皮筋、速度投影与零露底，但最终的弹簧阻尼与回弹幅度仍需在 Android 120Hz 真机慢放试用后按体感微调 `LiquidMotion` 中的常量。
3. **工作区提交状态**：工作区保留此前其他未提交改动，本次改动尚未执行 `git commit`、APK 打包或发布。

## 同步更新的文档

- [文档入口](../README.md)（顶部摘要与变更索引）
- [详细开发说明](../DEVELOPMENT.md)（顶部核对说明与第 11 节 UI/动效基线）
- [DESIGN.md](../../DESIGN.md)（动效与液态玻璃材质规范）

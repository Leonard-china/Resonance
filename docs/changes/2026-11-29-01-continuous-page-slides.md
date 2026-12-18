# 2026-11-29 — 原生页面跟手横滑与详情推入

- 修改日期 2026-11-29（Asia/Shanghai）
- 类型 功能
- 适用版本 `0.7.0 / 70`
- 影响平台 共享 Compose UI，覆盖 Android、Windows 和 Linux
- 设计参考 [LottieFiles Motion Design Skill](https://github.com/LottieFiles/motion-design-skill/blob/main/skills/motion-design/SKILL.md)

## 需求或问题

用户希望点击导航和滑动换页时看到前后页连续移动。原转场在 280ms 内横移 12dp，并叠加整页透明度变化。拖动只平移正在看的页面，松手确认后将拖动位移归零，再触发点击所用的转场，因此邻页要到松手后才出现。

## 原因与依据

`ContinuousPageTransition` 以前由 `AnimatedContent` 独立驱动入场和退场，`horizontalPageSwipe` 用另一套状态驱动拖动。曲库标题也由已选详情直接控制显隐，使详情打开时列表视口高度立即变化。新实现让拖动和后续补间使用同一个切页状态，并将列表标题放在随列表移动的页面内。

## 具体修改

| 文件 | 关键符号 | 修改 |
| --- | --- | --- |
| [LibraryTabTransition.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/LibraryTabTransition.kt) | `PageTransitionState`、`ContinuousPageTransition` | 使用实际页面与固定裁剪视口渲染相邻内容。点击、拖动、撤回和反向切换都从当前位移继续。详情遮住的底层区域按前景边界裁剪，过渡中与落位后共用同一背景。每个内容树按页面标识复用，只有当前目标层接收交互、焦点、语义和返回。 |
| [HorizontalPageSwipe.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/HorizontalPageSwipe.kt) | `horizontalPageSwipe`、`swipePageTarget` | 将手势位移和候选页交给转场；继续按距离或速度换一页。纵滚、子控件、多指、系统边缘和嵌套栏目边界按原入口分配。 |
| [LibraryShell.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/LibraryShell.kt)、[LibraryDetailTransition.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/LibraryDetailTransition.kt) | `DestinationContent`、`LibraryScreen`、`LibraryDetailTransition` | 四项主导航和四个曲库栏目沿其现有顺序横滑。曲库完整列表页与详情共用视口，详情可右滑返回；曲库滚动状态在转场外，列表及栏目可保存的状态用状态容器恢复。 |
| [ToolsScreens.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/ToolsScreens.kt)、[NowPlayingOverlay.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/NowPlayingOverlay.kt) | `SettingsScreen`、`PaneContent` | 设置分组接入详情推入和右滑返回，恢复设置索引滚动位置。播放页的封面、歌词、队列接入同级滑动，宽屏在右栏执行。 |
| [ResonanceTheme.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/design/ResonanceTheme.kt) | `ResonanceMotionTokens` | 同级点击采用 260ms 基准，详情采用 300ms 基准，较短的松手行程相应缩短。 |

## 修改前后行为

| 场景 | 修改前 | 修改后 |
| --- | --- | --- |
| 点击同级标签 | 短移并淡化 | 两页并排横移。跨多个标签时直接滑向目标。 |
| 拖动后松手 | 先移动当前页，确认后位移归零 | 邻页随拖动进入；确认后继续滑入，短拖或取消后从当前位移滑回。 |
| 进入歌单详情或设置分组 | 整页透明度过渡 | 前景从右侧推入，底层向左约 22% 视口宽。返回时沿相反路径揭开上一级。 |
| 快速反向 | 退场页面在原透明度转场内反向 | 从两页当时的屏幕位置反向，优先复用仍在过渡的内容实例。 |

## 平台与数据影响

共享源集处理导航位置，Android 和桌面调用现有返回入口。手机导航栏、桌面侧栏与工具栏、迷你播放条提供固定参照。减少动效和键盘导航即时切换，沿用既有偏好和快捷键。影响范围限定于界面导航，版本仍为 `0.7.0 / 70`。

## 验证

构建日志和进程树限额记录保存在 `build/navigation-2026-11-29/`。本轮以 systemd 用户服务限制整棵 JVM 进程树为 2 GiB，软阈值 1536 MiB，禁用该服务的 swap，并使用共享构建锁、单 worker 和进程内 Kotlin 编译。

| 命令或操作 | 环境 | 结果 |
| --- | --- | --- |
| `git -c core.whitespace=cr-at-eol diff --check`，核对变更索引及文档链接 | Git 工作区 | 通过。 |
| `:composeApp:desktopTest` 初次回归 | Linux 原生 Compose 渲染 | 9 通过、1 失败。16px 的短拖动未超过桌面场景触摸阈值，未实际进入拖动态。测试改为超过触摸阈值且低于换页阈值的 32px 拖动。 |
| `:composeApp:desktopTest` 定向复跑 | Linux 原生 Compose 渲染和桌面 JVM | 11 通过、0 失败、0 跳过。像素检查覆盖拖动接缝、反向、松手连续位移、短拖回弹和详情共用背景。原生界面检查覆盖歌曲与歌单互滑、详情右滑并恢复列表和播放条位置、设置返回与播放页分栏。最终测试日志为 `desktop-result.log`。 |
| `:composeApp:compileDebugAndroidTestKotlinAndroid` | Android Debug 与设备测试源码 | 编译通过，包括生产源码和更新后的 `LibraryDetailTransitionTest`。日志为 `android.log`，systemd 报告峰值约 1.5 GiB。 |
| `adb devices` | 本机 ADB | 设备列表为空。Android 设备测试未执行。 |

## 限制与后续

Android 真机触控、硬件帧率与 Windows 图形会话待实机验收。

## 同步更新的文档

- [文档索引](../README.md)
- [开发说明第 11 节](../DEVELOPMENT.md#11-ui封面与悬浮歌词)及[第 17.4 节](../DEVELOPMENT.md#174-页面左右滑动2026-11-29-核对)
- [清岚设计规范](../../DESIGN.md)

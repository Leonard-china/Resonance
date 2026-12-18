# 2026-11-29 — 修复横滑切页时旧画面回跳

- 修改日期 2026-11-29（Asia/Shanghai）
- 类型 Bug 修复
- 适用版本 `0.7.0 / 70`
- 影响平台 Android、Windows、Linux 共享 Compose UI
- 关联记录 [连续横滑](2026-11-29-01-continuous-page-slides.md)与[前一版试用包](2026-11-29-02-android-signed-page-slides-apk.md)

## 需求或问题

用户试用新 Android Release 后反馈切页会闪烁。需要让页面交接在运动中、快速反向和最终收尾时连续。

## 原因与依据

旧实现的页面层捕获了各自的位移起止值，却读取同一个可变进度。开始新动画或清理旧动画时，进度立即设回零，仍在布局里的旧层可能先读到这个零。各页面的位移也由各自的绘制层分别更新，页面交接依赖这些图层同时拿到同一份位置。

## 具体修改

| 文件 | 关键符号 | 修改 |
| --- | --- | --- |
| [LibraryTabTransition.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/LibraryTabTransition.kt) | `PageMotion`、`PageTransitionState`、`ContinuousPageTransition` | 每段运动持有各自的进度。开始下一段或清理时，前一段保留最后位置。一个 Compose 布局在同一放置阶段读取进度并定位所有相邻页面，详情遮盖也从对应运动取位置。 |
| [UiVisualContractTest.kt](../../composeApp/src/desktopTest/kotlin/com/resonance/player/ui/UiVisualContractTest.kt) | `rapidNavigationKeepsTheViewportCoveredThroughTheLastFrame` | 用 317 像素视口逐帧核对快速中断、反向和动画落位后的画面。检测意外露出的背景与已退场页重新出现。 |

## 修改前后行为

| 场景 | 修改前 | 修改后 |
| --- | --- | --- |
| 松手或点击触发新一段转场 | 重置共享进度可能让仍挂载的上一段内容回到起点 | 已挂载页面继续读取上一段最后的位置，新一段从捕获的位置接手。 |
| 快速反向或切到第三页 | 页面放置与裁剪分别观察共享进度 | 同一布局统一更新页面位置，裁剪使用该段的位置。 |
| 滑动结束 | 清理旧页时进度归零 | 旧段保留落位值，布局接续到单页状态。 |

## 平台与数据影响

改动使用共享 Compose 布局，作用范围是页面在视口中的过渡。Android Release 继续使用正式签名和 `0.7.0 / 70`，可覆盖前一份同签名试用包。

## 验证

日志目录为 `build/android-page-flicker-2026-11-29/`。编译和测试按本机进程树内存限额顺序执行。

| 命令或操作 | 结果 |
| --- | --- |
| `:composeApp:desktopTest` 定向回归 | Linux Compose 原生渲染与手势共 12 项通过，0 失败、0 跳过。包括逐帧快速切换、收尾画面、跟手松开、短拖取消、详情裁剪、设置和播放器分栏。日志为 `desktop-result.log`。 |
| `:composeApp:compileReleaseKotlinAndroid` 与 `:composeApp:assembleRelease -x lintVitalAnalyzeRelease -x lintVitalReportRelease` | Release 编译和签名打包通过。本轮跳过两项 Lint 子任务。 |
| `verify-android-release.py`、SDK `apksigner`、DEX 核对 | 通过。修复包与前一份试用包、公开 0.7.0 包的正式签名证书一致。修复包包含新 `PageMotion` 类，通过非调试标记、包名版本和 16 KiB 对齐检查。 |
| Android 16 隔离模拟器 | 环境受阻。按本机限额启动两次，首次 ADB 离线，降低虚拟设备内存后 ADB 上线，但系统活动服务未就绪。覆盖安装和切页检查未执行。两次启动日志位于 `emulator/`。 |

修复包为 `build/android-page-flicker-2026-11-29/Resonance-0.7.0-page-flicker-fix-release.apk`，大小 167,579,864 字节，SHA-256 为 `483dde59c0efb14fac210f20c9ab880406c89fb64d655e9088fc4fe3e31e89c6`。

## 限制与后续

用户手机上的具体闪烁场景、刷新率和触控体验以真机复测为准。

## 同步更新的文档

- [文档索引](../README.md)
- [开发说明第 11 节](../DEVELOPMENT.md#11-ui封面与悬浮歌词)

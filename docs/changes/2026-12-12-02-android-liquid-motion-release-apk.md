# 2026-12-12 — 构建液态动效 Android Release 试用包并核对上一版正式签名

- 修改日期为 2026-12-12（Asia/Shanghai），类型为本地构建与验包。
- 仅交付 Android，沿用 [version.properties](../../version.properties) 中的 `0.7.0 / 70`。
- 关联[液态动效与玻璃材质](2026-12-12-01-liquid-motion-and-glass-upgrade.md)、[上一版横滑闪烁修复包](2026-11-29-03-fix-page-transition-flicker.md)和[正式签名规则](2026-11-22-02-enforce-android-release-signing.md)。

## 需求或问题

用户希望在 Android 上试用当前工作区的 UI 更新，要求沿用上一版签名并为桌面保留可用内存。

## 原因与依据

11 月 29 日交付的试用包、公开版和本轮 UI 试用包使用相同版本号。为确认交付内容和覆盖条件，先记录每个旧文件的 SHA-256，再对实际 APK 分别核对签名证书、包名、版本与 DEX 类定义。11 月 29 日试用包的 SHA-256 与上次记录一致。今天早些时候的同名构建也有独立副本，已保留用于对照。

## 具体修改

| 文件或环节 | 关键任务或符号 | 本次操作 |
| --- | --- | --- |
| [Android 构建配置](../../composeApp/build.gradle.kts) | `packageRelease`、`assembleRelease` | 使用工作区现有正式签名配置，强制重跑 APK 打包任务。独立保存新 APK 和校验文件。 |
| [验包脚本](../../scripts/verify-android-release.py) | `OFFICIAL_CERT_SHA256` | 对交付 APK 执行项目验包，用 SDK 工具比对正式证书和版本代码。 |
| [动效](../../composeApp/src/commonMain/kotlin/com/resonance/player/design/LiquidMotion.kt)与 [Android 玻璃档位](../../composeApp/src/androidMain/kotlin/com/resonance/player/design/LiquidGlassPlatform.kt) | `LiquidMotion`、`LiquidIndicatorState`、`LiquidGlassPlatformKt` | 从 DEX 的类定义表检查本轮 UI 代码是否进入安装包。 |

## 修改前后行为

| 场景 | 修改前 | 修改后 |
| --- | --- | --- |
| Android 试用 | 11 月 29 日的修复包已有连续横滑，未包含本轮液态效果 | 当前包包含可拖动的液滴指示器、迷你播放器上拉展开、松手续速及分级玻璃材质 |
| 同包名安装 | 上一版使用正式证书，版本为 `0.7.0 / 70` | 沿用相同包名、证书和版本号，未执行设备安装 |

## 平台与数据影响

本轮只构建 Android 和更新文档。保留工作区已有改动，未修改播放器源码、构建配置、版本或签名配置，未操作设备、用户音频、设置和同步数据。未打包桌面端或上传发布。

## 验证

交付目录为 `build/android-liquid-release-2026-12-12/`，内含 `release.log`、`check.log`、资源记录和 `SHA256SUMS.txt`。构建与验包串行持有 `build/resonance-heavy-validation.lock`，使用独立 systemd 用户服务，检查实际 cgroup 的限额。启动前要求可用内存至少 3584 MiB，运行中每秒采样，低于 1536 MiB 时停止本服务。

| 命令或操作 | 环境 | 结果 |
| --- | --- | --- |
| Gradle Wrapper `:composeApp:packageRelease --rerun :composeApp:assembleRelease`，使用 `--offline --no-daemon --max-workers=1 --no-configuration-cache -Pkotlin.compiler.execution.strategy=in-process` | Linux、JDK 17、SDK 36，Gradle 堆上限 832 MiB | 通过，耗时 43 秒。Kotlin 编译和 DEX 任务为 `UP-TO-DATE`，执行了 `lintVitalAnalyzeRelease`、`packageRelease` 和 `assembleRelease`，未排除 Lint 任务。 |
| 进程树资源监测 | `MemoryMax=2G`、`MemoryHigh=1536M`、`MemorySwapMax=0` | 构建服务峰值 1.5 GiB，验包服务峰值 713.7 MiB，二者使用的交换空间均为 0。构建前宿主可用内存 7246 MiB，构建期间采样最低 6261 MiB。 |
| `python3 scripts/verify-android-release.py <APK> --version 0.7.0`、`apksigner verify --verbose --print-certs`、`aapt2 dump badging` | SDK Build Tools 36.0.0 | 新包、11 月 29 日试用包、本机留存的公开 0.7.0 包与今天稍早的构建均通过。四份均为 `com.resonance.player`、`0.7.0 / 70`，仅一位签名者，正式证书一致，v2 签名、非调试标记与 16 KiB 对齐通过。 |
| DEX 类定义与交付文件比对 | 本次目录内 `verify.py` | 新包包含 `LiquidMotion`、`LiquidIndicatorState`、`LiquidGlassTier`、`LiquidGlassKt`、`LiquidGlassPlatformKt`，11 月 29 日包无这些类。交付文件与本次 Gradle 输出逐字节一致，SHA-256 也与今天稍早的构建一致。 |

- 交付文件为 `Resonance-0.7.0-liquid-motion-release.apk`，共 167,612,630 字节。
- APK SHA-256 为 `fd19556bb6f84acfb8e881cc41254fc0ec105b627a444e0a525bc11b422cfa67`。
- 签名证书 SHA-256 为 `b2b4ad35b8c7136569d219103448eaee75d4bbd30f3872c601373df43b303fe5`。

## 限制与后续

本轮未核对指定手机上的安装包、执行覆盖安装、实测触控效果或重跑 UI 回归。若手机仍安装早期测试签名包，不能用正式证书直接覆盖。

## 同步更新的文档

已更新[文档入口及变更索引](../README.md)与[开发说明](../DEVELOPMENT.md)顶部的 Android 出包状态。

# 2026-11-29 — 构建横滑切页的 Android 同签名试用包

- 修改日期 2026-11-29（Asia/Shanghai）
- 类型 Android Release 本地构建与验包
- 适用版本 `0.7.0 / 70`
- 影响平台 Android
- 关联记录 [原生横向滑动与详情推入](2026-11-29-01-continuous-page-slides.md)及[正式签名规则](2026-11-22-02-enforce-android-release-signing.md)

## 需求或问题

用户需要先试用包含连续横滑的 Android Release APK，要求与上一代包使用相同的签名证书。

## 原因与依据

Android 的覆盖安装依赖包名、签名和版本兼容。比对样本取自 2026-11-28 刚交付的本地正式 APK 以及已下载的公开 0.7.0 APK。开工前将两份样本复制到本次构建目录，避免 Gradle 重新生成同名产物时覆盖比对依据。

## 具体修改

| 文件或环节 | 关键符号 | 实际操作 |
| --- | --- | --- |
| [Android 构建配置](../../composeApp/build.gradle.kts) | `release` 构建类型 | 使用项目既有的正式签名配置，从包含横滑切页的当前工作区构建。 |
| [APK 验证脚本](../../scripts/verify-android-release.py) | `OFFICIAL_CERT_SHA256` | 校验正式签名、包名、非调试状态、版本及 16 KiB 对齐，再用 SDK 工具直接核对三份 APK 的签名者证书。 |

## 修改前后行为

| 场景 | 修改前 | 修改后 |
| --- | --- | --- |
| 使用本次切页功能 | 上一代 APK 使用短位移与整页淡化 | 本次 Release 包含已实施的横滑切页与详情推入。 |
| 向上一代正式版覆盖安装 | 正式包名和正式证书 | 本次按同包名、同证书、同版本号交付试用。 |

## 平台与数据影响

本次从当前工作区出 Android 试用包，采用现有安装数据与配置兼容约定。版本来源为 [version.properties](../../version.properties)，版本号和版本代码均沿用现值。APK 在本机交付。

## 验证

构建和验包日志存放于 `build/android-page-slides-2026-11-29/`。构建分 Release 编译和签名打包两步，在独立 systemd 用户服务中顺序执行。进程树限额为 2 GiB，软阈值 1536 MiB，构建服务禁用 swap。

| 命令或操作 | 结果 |
| --- | --- |
| `:composeApp:compileReleaseKotlinAndroid` | 通过，2 分 15 秒。 |
| `:composeApp:assembleRelease -x lintVitalAnalyzeRelease -x lintVitalReportRelease` | 通过，1 分 8 秒。两个独立 Lint 子任务本轮跳过。 |
| `python3 scripts/verify-android-release.py <APK> --version 0.7.0` | 新 APK、2026-11-28 本地试用 APK 和公开 0.7.0 APK 均通过。 |
| SDK `apksigner verify --verbose --print-certs` 和 `aapt2 dump badging` | 三份 APK 的签名者证书 SHA-256 完全一致。新包为 v2 签名，签名者 1 名，包名 `com.resonance.player`，版本 `0.7.0 / 70`。 |
| 检查 DEX 类描述符 | 新包包含本轮新增的 `PageTransitionState`，11 月 28 日本地包缺少此类。 |

- 交付文件 `build/android-page-slides-2026-11-29/Resonance-0.7.0-page-slides-release.apk`
- 文件大小 167,579,856 字节
- APK SHA-256 `ab3a5bc3b5fdeb95f840165e26dd549a810fc57b959baceb88b15426156463a1`
- 正式签名证书 SHA-256 `b2b4ad35b8c7136569d219103448eaee75d4bbd30f3872c601373df43b303fe5`

## 限制与后续

ADB 当前无已连接设备，手机实际安装证书、覆盖安装和触控体验待真机核对。

## 同步更新的文档

- [文档索引](../README.md)

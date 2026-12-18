# 2026-12-18 — Resonance 详细开发说明：应用会话、原生播放与平台边界

2026-12-18 0.7.1 / 71 三端构建与 GitHub 发布核对：显式升版至 `0.7.1 / 71`，将 `main` 快进对齐 `codex/release-0.7.0` 后提交 11-28 至 12-12 改动（`c4883f4`），完成本地 `desktopTest`（456 项 0 失败）、正式签名 Android APK 打包验签、Linux 便携包/DEB 打包与 `Xvfb` 启动检查，以及 GitHub Actions Windows 正式版（`50233635493`）与双端 CI（`50233609630`），并已发布 [GitHub v0.7.1](https://github.com/Leonard-china/Resonance/releases/tag/v0.7.1)；官网容器停机未推官网。详见第 12 节与[发布记录](changes/2026-12-18-01-publish-0.7.1-github-release.md)。

2026-12-12 液态弹簧动效与平台分级液态玻璃核对（版本保持 `0.7.0 / 70`）：新增 `design/LiquidMotion.kt`、`design/LiquidGlass.kt` 与双端 `LiquidGlassPlatform.kt`，将底栏/分段/播放页三栏升级为双缘可拖起液滴指示器，按压反馈升级为非对称零重组弹簧 + 按钮偏拉跟随，迷你播放器接入竖向上拉展开、越界橡皮筋与底栏滞后退场，页面横滑与详情推入切换为承接松手速度的临界阻尼弹簧，浮层玻璃接入轻模糊镜面高光与 `Full / Blur / Flat` 三档降级（Linux 软件/无头自动 `Flat`），详见第 11 节与 [01 号记录](changes/2026-12-12-01-liquid-motion-and-glass-upgrade.md)。桌面 28 项定向原生回归与 Android Debug 编译通过。同日已重新构建 Android Release 试用包，核对了新增动效类及与上一版一致的正式证书，详见[02 号验包记录](changes/2026-12-12-02-android-liquid-motion-release-apk.md)。真机覆盖安装与触控手感尚未实测。

2026-11-21 清岚（Clearwater）界面升级、歌单导入/多选补全修复与 0.7.0 APK 核对：在 `0.7.0 / 70` 基线上，已去除红色主调并升级为 **Clearwater（清岚）** 清新色板、苹果式弹簧动效与歌词光学聚焦舞台及 Bento 排版（详见第 11 节、[DESIGN.md](../DESIGN.md) 与 [05 号记录](changes/2026-11-21-05-clearwater-fresh-ui-apple-motion-and-apk.md)）；同步修复 Android 歌单导入 `Files.getFileStore` 异常与多选批量补全未持久化/假封面占位/缺少 QQ 目录问题并优化快捷导出分享（详见第 8、9 节与 [04 号记录](changes/2026-11-21-04-fix-sync-import-and-batch-enrich.md)）。双端全量编译、36 项同步/补全回归、53 项 UI 回归与新版 `Resonance-0.7.0-release.apk`（debug 签名，16 KiB 对齐）均已通过；真机实测与正式证书签名边界见对应记录。

2026-11-21 前轮原生 UI 重构核对：此前按 **Atelier Acoustics（声学画廊）** 体系完成共享组件重构（见 [01 号记录](changes/2026-11-21-01-atelier-acoustics-ui-redesign.md)），现已演进为上方清岚视觉与动效基线。以下历史验收与安装段落保留原日期边界。

2026-11-05 全功能测试核对：[191项功能清单与总报告](audit/2026-11-05/FEATURE-TEST-REPORT.md)基于当前未提交源码；手机重连后，Android 30类79项实测为62通过、10失败、7条件跳过，首轮异常组单独复测3项通过但原始异常保留。合并前轮本机结果为541通过、10失败、14跳过，另1个桌面批量截图方法超时；前轮12项问题（5 P1、7 P2）仍未修复。未改产品代码或断言，正式包未覆盖，独立包已移除。实际失败包含旧界面/转场契约与定位不符、尺寸和帧采样验收缺口，见[Android续测](audit/2026-11-05/ANDROID-DEVICE-REPORT.md)及[17号记录](changes/2026-11-05-17-android-device-functional-regression.md)；前轮编译/本机过程保留在[16号记录](changes/2026-11-05-16-comprehensive-feature-testing.md)。Windows、真实系统入口、付费/公网和长时验收仍未补齐。

2026-11-05 最新手机安装：已在内存余量满足门槛后，从与当前 191 份 Android Release 源码一致的完整 class 打包，包含播放页动效与助手/下载修复；同签名 `install -r` 保留数据覆盖正式应用。设备实际 APK 与本轮新包均为 SHA-256 `dedb73d083d5fd111e121257ea44e341a82dcca73b7adfef308553a0b892a457`，更新时间 15:06:31；同一进程 15 秒、主 Activity、从真实播放条展开、短拉回弹、长拉收起和再次开合实机检查通过。版本仍为 0.6.6 / 40，未做长时播放/付费模型或本轮电脑安装。实际命令、资源完整性与限制见[手机动效安装记录](changes/2026-11-05-15-player-animation-phone-install.md)。下方同日较早的安装状态保留为历史，当前手机安装以本段为准。

2026-11-05 手机最终安装核对：用户重连后已用同包名/同签名保留数据覆盖正式应用，设备实际 APK 与歌词修复最终包 SHA-256 `6923cb29e1b7495558b2e236eca0dd3532c7945c82dd393a35af7b429ab7af70` 一致；同一进程连续运行 15 秒，主 Activity 恢复，当前进程未见启动致命异常。电脑继续使用已更新的 `0.6.6-20261105-lyrics-fix/`。本次范围与限制见[手机完成记录](changes/2026-11-05-10-complete-phone-lyrics-fix-installation.md)，不将短时启动检查当作长时播放验收。

2026-11-05 歌词修复安装核对：当前 Linux 正式入口已切换至 `0.6.6-20261105-lyrics-fix/`，完整 392 文件、1459 个应用编译条目与本次构建一致；旧进程已正常退出，新进程和原生窗口通过核对。Android 正式包构建、Linux 安装及手机当时断连状态见[前轮记录](changes/2026-11-05-09-install-lyrics-fix-on-phone-and-linux.md)；手机重连后的最终安装以上方 10 号记录为准。版本保持 0.6.6 / 40；以下较早的包与安装说明保留历史含义，当前安装以本记录为准。

2026-11-05 核心架构核对：应用任务与退出事务、五类平台能力、导入/队列/歌词用例、顺序偏好写入/统计快照、桌面扫描/存储/输出边界已完成重构，继续 Kotlin / Compose 原生。完整桌面回归 388 通过/8 条件跳过，最终退出保护追加 55 项通过；Android 独立包三轮重建/关闭设备测试通过，Linux 完整 image 构建并已安装到 `0.6.6-20261105-stability-refactor/`，原入口正常退出旧实例后运行新版，392 文件校验一致。该轮包、手机与安装结果见[当轮记录](changes/2026-11-05-07-application-core-and-desktop-audio-refactor.md)，当前安装以上方歌词修复安装记录为准。版本保持 0.6.6 / 40，不沿用下方历史安装状态作为当前结论。

2026-11-05 较早桌面安装：完整程序已安装为 `0.6.6-20261105-am-ui/`，本次包内392文件与原生事件验收 app image 一致，桌面/菜单 `current` 已切换；本次已通过应用托盘正常退出两个旧实例，启动最新版并确认进程目录、WM_CLASS 与可见窗口，见[桌面切换记录](changes/2026-11-05-03-desktop-latest-running-instance.md)。新导入和界面/本次验证见[导入记录](changes/2026-11-05-01-desktop-files-and-drop-import.md)、[UI/安装记录](changes/2026-11-05-02-am-reference-native-ui.md)。最终桌面364项：354通过/10跳过，Android与Linux构建通过，Android/Windows设备和真实文件管理器手动拖放边界分别保留。

2026-11-04 定向审计核对：[Bug 与优化报告](audit/2026-11-04/BUG-AND-OPTIMIZATION-REPORT.md)记录当前未修复的导入提交、离线曲库、备份恢复、删除授权/版本去重与 UI 接线等 13 项问题及 9 项优化入口。本次只增加报告/隔离证据并勘误下方能力表；不代表已经修复，也不以历史测试代替本次结果。原生音频分析器/缓存目前没有生产调用点，本地意图搜索仅按元数据文本规则评分，BPM 只显示标签。

2026-11-04 本机最终安装：当前用户 `current` 指向 `0.6.6-20261104-export-fix/`，原桌面／菜单入口和旧程序、音乐数据保留；本次新包及原生可见窗口通过检查，见[安装记录](changes/2026-11-04-21-install-final-export-fix-on-linux-desktop.md)。

2026-11-03 Linux 平台核对：新增原生桌面 Linux x86_64、XDG／凭据适配与 DEB／免安装包构建；命令与平台差异见 [Linux 说明](LINUX.md) 和 [独立变更记录](changes/2026-11-03-04-linux-desktop-support.md)，不以历史 Windows 结果代替本次 Linux 验证。

2026-11-02 当前质量进度：第一批双主题/统计保护/默认 WSS、第二批原生统计/偏好顺序/错误归属、第三批全链路加载与缓冲状态已实现，并完成 MuMu 帧率实测与 Windows 真实桌面可见窗口验收；当前证据见 [OPTIMIZATION_REPORT.md](OPTIMIZATION_REPORT.md) 和变更 01–07。公网中继已上线并通过双端原生复测；跨蜂窝网络真机、多人平权控制及 2 小时长时压力验收仍待后续环境具备。PRODUCT_AUDIT 保留修改前基线，下文历史发布结果不能替代当前验收。

源码核对日期：2026-12-18（Asia/Shanghai，0.7.1 / 71 三端构建与 GitHub 发布核对）；当前工作区版本号为 `version.properties` 设定的 **`0.7.1 / 71`**。最新核心业务重构与设备发布状态以上方对应日期记录为准，不以历史验证代替本次结果。

不同 AI 接手时先读本页相关章节与变更记录，再读必要源码。每个独立功能/修复必须新增带日期和具体内容的文档，见 [协作流程](AI-WORKFLOW.md)。

维护者已选择根目录 [MIT 许可证](../LICENSE) 用于原创代码，并确认长时间双人房间、各自本机聊天记录与常听伙伴方案，见[实施边界](changes/2026-10-30-07-companion-room-chat-and-partner-scope.md)。聊天/伙伴和可选寻址基础功能已实现并通过核心回归，长时原生及交付验收仍在进行；当前默认中继与公网验收边界以第 7.1 节为准，早期可选寻址方案属于历史阶段。

2026-10-30 MuMu 输入配置变化会重建正式 MainActivity；`App.destination` 已改为 `rememberSaveable`，新包待复测。只保存枚举，邀请/Key 不进 SavedState；其他临时草稿未全部审计，见[独立记录](changes/2026-10-30-04-preserve-navigation-across-input-configuration.md)。

2026-10-28 工作区含尚未发布的 Mineradio 方向原生音乐舞台 UI，版本号未递增。界面起始改动见 [舞台 UI 记录](changes/2026-10-28-03-mineradio-inspired-native-music-stage.md)，手机封面/助手布局修正见 [Android 16 真机调试记录](changes/2026-10-28-04-android16-device-ui-validation.md)。[封面氛围与回弹记录](changes/2026-10-28-05-album-atmosphere-and-spring-motion-refinement.md) 对应新 Debug APK、14 项桌面测试及原生动效预览；[重连后的最新真机记录](changes/2026-10-28-06-device-motion-diagnostics-and-regression.md) 已完成该包安装、37 次回归及六段配对诊断。Debug 数据未证明性能提升，不能作为正式版满帧验收；后续改包需另行验证。

0.5.0 已发布基线完成过全量单元、Lint 及双端构建，详见 [发布记录](changes/2026-10-17-33-release-0.5.0.md)。当前版本由 version.properties 决定。

## 目录

- [范围](#scope)、[工程](#architecture)、[模块入口](#modules)
- [状态与并发](#startup)、[模型与兼容](#models)
- [扫描/转换/歌单](#library)、[播放与音量](#playback)、[歌词/翻译/补全](#lyrics)
- [歌单文件](#sync)、[存储/凭据](#storage)、[UI/封面/悬浮歌词](#ui)
- [构建与发布](#build)、[AI/截图/推荐](#assistant)、[任务定位与限制](#gaps)、[维护](#maintenance)
- [独立官网与匿名论坛](#website)
- [歌源、推荐、存储与助手增量](#music-source-update)
- [本轮用户体验与黑边处理](#user-experience-update)

<a id="scope"></a>

## 1. 范围与当前能力

播放器为 Kotlin / Compose Multiplatform 原生工程，目标 Android、Windows、Linux；播放器本身没有 Web 前端、云端音乐库或账号系统。仓库另有独立的 `website/` 官网和匿名论坛，见[第 16 节](#website)，不连接用户本机曲库。音频保存在本机；歌词、补全、天气、AI、B 站会联网。扫描/转换保留输入；主动删除、不喜欢、临时推荐清理会删除相关音频。

| 功能 | Android | Windows | 边界 |
| --- | --- | --- | --- |
| 本地库、搜索、收藏、歌单、专辑/歌手、多选 | 已接入 | 已接入 | 主导航第二项为助手；Discover 从曲库右上角进入，支持本地／在线切换；本地支持拼音首字母；工具页独立提供关于 Resonance 页面 |
| 首次启动与使用教程 | 已接入 | 已接入 | 首次选择快速图文/跟着操作/跳过；设置固定教程目录，七章说明/真实控件教学，支持暂停、跳过、继续与重新练习 |
| KGMA v3 / slot 1 转 MP3 | 已接入 | 已接入 | 进度、取消、保留源文件；支持载荷转 320k MP3 |
| KGG v5 转 MP3 | 不支持，明确提示 | 已接入 | 需要本机酷狗数据库中的匹配密钥 |
| 播放/队列/随机/循环/变速/恢复 | Media3 服务 | FFmpeg/Java Sound | 原生后台播放与快照恢复 |
| 双人一起听 | JVM TLS + MediaSessionService 托管 | JVM TLS + 原生同步作用域 | 邀请确认/过期、有限恢复、准备确认、显式队列与点歌审批、预取、歌词与 AI 候选；最终设备验收进行中，异地仍需可达；见第 7.1 节 |
| 自动音量平衡 | 单开关 | 单开关 | 全局音量、整曲分析/缓存，独立帮助页 |
| 歌词与双向翻译 | 已接入 | 已接入 | 本地 LRC/KRC、LRCLIB、显式 AI、任意目标语言和双语模式 |
| 后台悬浮歌词 | 系统 overlay（带权限引导） | 透明置顶窗口 | 灵动岛展开全屏播放器常驻触觉切换按钮；拖动、字号、锁定/点击穿透，Android 悬浮窗未授权时自动弹出引导对话框并直达系统设置 |
| 歌单文件导出/导入 | 已接入 | 已接入 | .resonance 明文 ZIP，含音频、封面、元数据和关系 |
| B 站音频导入 | 已接入 | 已接入 | 链接/BV/分 P，编辑歌名歌手专辑与封面，转码入库、专辑封面匹配/视频兜底 |
| 多模型音乐助手 | 已接入 | 已接入 | 千问、DeepSeek、豆包、自定义 HTTPS 接口，支持多会话独立隔离、消息回复模型溯源与推荐 Chip 预选 |
| 长截图歌单识别 | 本地 OCR / 云端 API | 本地 OCR / 云端 API | 内置 PP-OCRv5；先生成勾选／编辑预览，用户确认后导入；不自动切换收费 API |
| 每日推荐 | 前台/后台可选 | 前台/托盘后台可选 | 自定义间隔/数量；临时曲目清理；收藏/入自建歌单保留 |
| 元数据/封面/歌词补全 | 已接入 | 已接入 | 公共来源优先，显式 AI 兜底；歌曲页无常驻缺失计数 |
| 歌曲信息编辑 | 曲库覆盖值 | 原有入口可写标签 | B 站新 MP3 两端都真实写入标签与封面 |
| 设备/LAN/二维码同步、酷狗歌单链接 | 已删除 | 已删除 | 不删除历史歌单；酷狗补全和 KGG 密钥读取仍在 |
| 睡眠定时 | 原生播放服务 | 桌面运行作用域 | 15／30／45／60 分钟或曲终停止；后台继续，完全退出不恢复 |
| 歌词整体偏移/原文件写回 | 偏移已接入，写回有限 | 偏移已接入，写回有限 | 单曲偏移独立持久化，不宣称完整原文件写回 UI |
| 自然语言意图找歌（2026-11-04 核对） | 文本规则已接入 | 文本规则已接入 | 场景、情绪、曲风与关键词按标题/歌手/专辑评分，不调用模型；BPM 仅展示意图标签，尚未参与结果匹配，见审计 B08 |
| 本地曲库智能管家 | 已接入 | 已接入 | 一键体检、垃圾字符清理、标题歌手分离、未知专辑规范与多版本音质去重 |
| 实时伴奏消除与音效预设 | 已接入 | 已接入 | 统一 PCM DSP（原声/人声/低音/流行/摇滚/3D环绕/伴奏消音），全屏与歌曲详情一键切换 |
| 听歌时长与播放频次统计 | 已接入 | 已接入 | 单曲与全库累计听歌时长、完播次数、最后收听记录，原子持久化并在详情与画像展示 |
| 本地音频特征提取（2026-11-04 核对） | 未接生产链路 | 未接生产链路 | JVM 分析算法与缓存类存在，但没有平台解码/后台提取/搜索接入调用点；不能据类和单测存在宣称整曲分析已可用 |
| 音乐品味画像与分享海报 | 已接入 | 已接入 | 六维雷达动态渲染、听歌性格评语、时长统计胶囊、精美分享卡片与文案复制 |

<a id="architecture"></a>

## 2. 技术栈与工程

精确依赖以 [版本目录](../gradle/libs.versions.toml)、[Gradle 配置](../composeApp/build.gradle.kts) 为准：Kotlin 2.3.20、Compose 1.11.0、AGP 8.9.2、Gradle Wrapper 8.11.1、Lint 9.4.1；Android minSdk 26 / compile/target 36，Build Tools 36.0.0。

Media3 1.10.1、WorkManager 2.10.1、FFmpegKit audio 8.1.7、Smart Exception 0.2.1、jaudiotagger 3.0.1、sqlite-jdbc 3.47.1.0、org.json 20250517、JNA 5.17.0、Haze 2.0.0-alpha02。2026-11-01 核对：当前仍依赖 ZXing 3.5.3，用于 B 站登录与一起听邀请二维码；不能沿用早期 LAN 移除时“ZXing 已移除”的描述。sqlite-jdbc 只读取酷狗密钥，不是曲库数据库。

| 源集（下文简写） | 作用 |
| --- | --- |
| commonMain（C） | UI、状态、模型、平台契约、KGMA 原语 |
| jvmMain（J） | 两端共用的 AI、B 站、歌词、补全、JSON/包/PCM |
| androidMain（A） | MediaStore/SAF、Media3、FFmpegKit、WorkManager、系统悬浮窗 |
| desktopMain（D） | Windows／Linux 文件、FFmpeg/JavaSound、托盘、歌词窗口；Windows 专用 JNA 能力有系统判断 |
| D/platform/DesktopPaths、D/features/DesktopCredentialVault | Linux XDG/旧目录兼容、按资料目录隔离的 Linux AES-GCM/Windows DPAPI 凭据 |
| commonTest / desktopTest / androidInstrumentedTest | 共享、桌面 JVM、Android 设备回归 |

Gradle 只有 `:composeApp` 一个应用模块。源码简写 C/J/A/D 均指 `composeApp/src/<源集>/kotlin/com/resonance/player/`。`scripts` 管理构建/显式升版/产物，`docs` 管理当前基线与逐次记录。`website/` 为独立的 Flask / SQLite / HTML / CSS / JS 网站，不加入 Gradle 构建。

<a id="modules"></a>

## 3. 模块入口与职责

| 入口 | 关键符号/职责 |
| --- | --- |
| [C/App.kt](../composeApp/src/commonMain/kotlin/com/resonance/player/App.kt) | UI 状态与启动装配、导航/弹窗、前台推荐/翻译接线；导入/队列/歌词编排委托 application 用例 |
| C/application/ApplicationTasks、ApplicationLifetime | 应用任务所有权、异常反馈、停止生产者/等待清理/排空写入/释放平台的退出事务 |
| C/application/PlaybackSession、LyricsSession、LibraryImportUseCase、ApplicationPreferences | 播放命令与最新队列、带代次查词、导入屏障与重载、捕获值有序保存 |
| [C/platform/PlatformServices.kt](../composeApp/src/commonMain/kotlin/com/resonance/player/platform/PlatformServices.kt) | 兼容聚合接口，继承 PlaybackServices、LibraryServices、PreferenceServices、AppearanceServices、LyricsServices；保留助手/一起听/生命周期等平台装配入口 |
| [C/platform/MusicAssistantServices.kt](../composeApp/src/commonMain/kotlin/com/resonance/player/platform/MusicAssistantServices.kt) | 配置/连接测试、聊天、视频、翻译缓存、推荐/拒绝/原因、取消、后台快照 |
| C/model/LibraryModels.kt、MusicFeatureModels.kt | Track/Playlist/Lyrics、报告、模型连接、设置、进度、Token、推荐 |
| [C/playback/PlaybackStateStore.kt](../composeApp/src/commonMain/kotlin/com/resonance/player/playback/PlaybackStateStore.kt) | 激活代次、准备任务取消、用户设置版本、全局音量/自动增益 |
| [C/data/PersistenceQueue.kt](../composeApp/src/commonMain/kotlin/com/resonance/player/data/PersistenceQueue.kt) | submit 顺序屏障、submitLatest 合并、run 等待落盘；退出排空 |
| C/ui/LibraryShell.kt、LibraryDetailTransition.kt | 响应式曲库/搜索/详情、多选、封面和迷你播放器；标签单树轻量图层动画/独立滚动位置，详情独立过渡 |
| C/ui/NowPlayingOverlay.kt | 完整播放器、歌词/队列、单个平衡开关、翻译/显示、悬浮开关与编辑信息 |
| C/ui/PlayerExpansion.kt | 播放条/封面实测端点、固定尺寸播放页图层过渡、竖向跟手与释放回弹；不处理歌词滚动或 seek |
| C/ui/MusicFeatureController.kt、MusicFeatureScreens.kt、BilibiliLoginDialogs.kt | 共享设置、助手、B 站扫码/Web登录与表单、音量帮助、任务进度、拒绝原因 |
| C/ui/ToolsScreens.kt、SyncPackageDialog.kt、BatchEnrichDialog.kt | 导入、歌单文件、设置、导出范围、补全选项/报告 |
| C/tutorial/TutorialCatalog.kt、ui/TutorialController.kt、ui/TutorialScreens.kt | 离线教程内容、首次选择、逐章进度、实际控件锚点/高亮、滚动定位与事件推进；J/features/TutorialProgressCodec.kt 编解码本地偏好 |
| C/platform/ArtworkMemoryCache.kt、SyncArtwork.kt | 位图 LRU/并发限制/同路径合并，曲库与歌单封面回退 |
| C/design/*、ui/AppearanceSettings.kt | 主题、天气配色、减少动态效果、外观设置 |
| [J/features/JvmMusicAssistant.kt](../composeApp/src/jvmMain/kotlin/com/resonance/player/features/JvmMusicAssistant.kt) | 音乐工具 Agent、OCR、视频入库、翻译、推荐生命周期、预算/稳定上下文 |
| J/ai/MusicAiClient.kt | MusicAiTransport 可注入接口，HTTPS Chat Completions、tools、图片、用量、取消/超时 |
| J/features/MusicJsonStore.kt、MusicFeatureCodec.kt | 原子 JSON/备份恢复、设置/快照编解码、OCR/译文磁盘缓存 |
| J/features/MusicLibraryAccess.kt | AI/Worker 所需的原生曲库读写/删除/收藏/转码桥接 |
| [J/media/BilibiliClient.kt](../composeApp/src/jvmMain/kotlin/com/resonance/player/media/BilibiliClient.kt) | 公共 metadata、WBI、候选打分、音轨/CDN、封面；MusicVideoSource 可注入 |
| J/features/MusicTaskJournal.kt、J/enrich/AlbumCoverRepository.kt | 持久步骤/中断恢复/重试、QQ音乐/iTunes/酷狗专辑封面及缓存 |
| [J/playback/ListeningStatsStore.kt](../composeApp/src/jvmMain/kotlin/com/resonance/player/playback/ListeningStatsStore.kt) | 听歌时长与播放次数原子持久化、单曲/全库/每日聚合快照 |
| [C/ui/AudioEffectDialog.kt](../composeApp/src/commonMain/kotlin/com/resonance/player/ui/AudioEffectDialog.kt)、C/model/AudioEffectPreset.kt | 跨平台音效预设枚举、双端原生 PCM 滤波算法与选择交互面板 |
| J/lyrics/ParaformerLyricsClient.kt、AudioLyricAlignment.kt、GeneratedLyricsStore.kt | 百炼WSS识别、音频词时间戳对齐、原文备份及持久缓存 |
| J/media/Mp3Import.kt | FFmpeg 参数数组、兼容音轨复制或MP3转换、标签/封面、流式 hash |
| J/lyrics/LrclibLyricsRepository.kt、KrcDecoder.kt | 本地/缓存/LRCLIB，LRC/KRC、来源/偏移 |
| J/ai/DeepSeekClient.kt、enrich/MetadataEnricher.kt | 兼容旧配置/文本解析及补全；实际 AI 转交统一选中模型 |
| J/sync/PlainSyncPackage.kt | 唯一保留的歌单 ZIP 格式，hash/路径/大小、staging |
| J/io/AtomicPropertiesFile.kt、ImportControl.kt、StreamCompat.kt | 原子 Properties、备份恢复、取消信号、有界读 |
| J/audio/*、playback/PlaybackSnapshotCodec.kt | 整曲响度、PCM 平滑/限幅、播放快照 JSON |
| A/MainActivity.kt、platform/AndroidPlatformServices.kt | ActivityResult 提前注册、权限、MediaController、MediaStore/SAF、托管索引与原生交互 |
| A/PlaybackService.kt、AudioSessionCommands.kt、audio/* | 后台原生队列/切歌、数字增益、主音量、响度分析与悬浮窗所有权 |
| A/features/AndroidMusicAccess.kt | 无 Activity 曲库桥接、AndroidCredentialVault；前台删除可转交系统确认 |
| A/features/RecommendationWorker.kt、AndroidLyricsOverlay.kt、AndroidAssistantImages.kt | 周期/前台下载通知、WindowManager 歌词、长截图区域解码 |
| D/platform/DesktopPlatformServices.kt | 平台适配；同文件内 DesktopLibraryStore、DesktopMusicScanner、DesktopAudioPlayer |
| D/features/DesktopMusicAccess.kt、DesktopAssistantImages.kt | AI 曲库/文件桥、FFmpeg、DPAPI、截图区域解码 |
| D/audio/*、conversion/* | FFmpeg/Java Sound、响度；KGMA/KGG、密钥库、托管转换 |
| D/Main.kt、ui/DesktopFloatingLyrics.kt | 主窗口/托盘、后台存活、透明置顶/点击穿透 |

内部 SyncReport、exportSyncPackage、DeepSeekConfig 等名称为兼容保留，不代表 LAN/酷狗链接仍存在。

<a id="startup"></a>

## 4. 启动、状态与并发

2026-11-05 应用生命周期：`ApplicationTasks` 为 App 和天气效果统一持有可取消的 SupervisorJob，失败进入界面消息；`ApplicationLifetime` 幂等退出依次取消原生导入/播放请求与应用任务、等待应用任务取消清理、排空 App/功能设置/天气写入器，最后释放平台资源。桌面托盘等待 close().join() 后 exitApplication；Android 组合销毁启动相同清理事务，平台 MediaController/观察者释放切回主线程。任务取消清理允许在写入器关闭前提交最后保存；不得交换这几个阶段。

2026-11-05 窗口边界核对：桌面在 `application` 层组合 `App(services, mainWindow)`；应用状态、任务、设置写入与 `FloatingLyricsHost` 位于主窗宿主外，主界面及相关弹窗由宿主创建主窗口。隐藏主窗不应挂起歌词小窗或应用会话。Android 使用默认内联宿主，系统悬浮歌词仍归 PlaybackService。Linux 歌词小窗改用不透明深色表面，避开本次黑框的透明显示路径；Windows 保留透明与锁定穿透。两项 opt-in `DesktopWindowLifecycleTest` 通过 `RESONANCE_DESKTOP_WINDOW_TEST=1` 在实际图形会话执行；离屏歌词算法测试不能替代。当前结果和限制见[窗口重构记录](changes/2026-11-05-06-desktop-lyrics-window-and-stability-boundaries.md)，后续语言/架构决策见[稳定性重构说明](ARCHITECTURE-STABILITY.md)。

Android MainActivity 在 setContent 前创建平台服务，ActivityResult launcher 需早于 STARTED 注册；不要改成可能在 RESUMED 才执行的 Composable 懒创建。旧 resonance://sync filter/链接总线已移除。Windows 有托盘时关闭主窗隐藏，退出菜单才终止；无托盘环境关闭即退出。

App 持有 UI 库/歌单/导航/队列/播放及弹窗，application 包负责业务编排；PlaybackStateStore 管理音频设置任务。启动加载全局音量、响度开关、模式、库/歌单、上次选单、歌词目录，恢复快照。原生后台仍播放则 attached，不重复暂停/重播。

MusicFeatureController 装配共享新功能。设置通过独立 PersistenceQueue 合并保存；用户启动 AI 任务前等待设置及库写入屏障，避免尚未落盘的配置或旧 UI 写覆盖。任务结束重载原生库/歌单；不要只修改 UI 数组。App 将库快照交给后台桥接。

同一数据根的前台/Worker 共享任务 Mutex、状态、当前 Job 和请求锁；一个修改音乐的任务运行时，其他任务需等候/取消。每次付费请求串行预算核算。取消停止剩余步骤，已入库歌曲保留。

PersistenceQueue.submit 是顺序屏障，submitLatest 按键合并待写值，run 可等待；UI 退出排空已接收写。原生 Store 读改写仍需自己的同步锁，不能认为 AI Mutex 保护了所有 UI 操作。

<a id="models"></a>

## 5. 模型、ID 与兼容

| 模型 | 数据与语义 |
| --- | --- |
| Track | id/title/artist/album/durationText/artworkSeed/isFavorite/sourceUri/artworkPath/mimeType |
| Playlist | id/name/subtitle/tracks/artworkSeed；成员快照可恢复旧目录条目 |
| Lyrics / LyricLine | trackId、lines、synchronized、instrumental、source、fromCache；timestampMs 可空；新增 translation/translationLanguage |
| ImportReport | tracks、skippedCount、warnings、cancelled；取消允许部分完成 |
| MusicFeatureSettings | 连接列表/文本视觉角色、推荐开关/后台/间隔/数量、月预算、悬浮开关/锁/字号、翻译语言/显示、B 站 Cookie；screenshotRecognition（默认 LocalOcr，可选 CloudApi） |
| MusicAssistantState | 最近40条消息、任务状态/进度、最近100条持久步骤、用量、推荐批；pendingAudioDeletion仅内存中的待确认提案 |
| VideoImportRequest | link/title/artist/album/cover/playlistId；自定义字段写入新 MP3 |
| RecommendationBatch | createdAt/trackIds/reasons；固定歌单 ID resonance-daily-recommendations |

桌面扫描、Android MediaStore/SAF、下载托管曲的 ID 规则不同，不能假定为跨设备内容 hash。下载输出用 hash 命名，B 站来源用 bvid:cid 记录去重。rematchCatalogTracks 仍可将旧目录匹配本地；不要删除历史歌单以“迁移”已移除的链接功能。

改字段要一起检查两端库/歌单快照、PlainSyncPackage、MusicFeatureCodec、播放快照和缓存键。翻译独立缓存，不改原歌词时间轴或文件。

<a id="library"></a>

## 6. 扫描、转换与歌单

2026-11-05 质量修复核对：读取桌面/Android受管索引保留暂时不可用记录，编辑其他曲目不会借读取过滤丢失离线歌曲/收藏/关系。真实删除先确认物理操作结果；文件IO或提供者拒绝时保留可重试记录，批次通过 `DeleteTrackReport.removedTrackIds` 仅移除实际成功项。删除音频不再顺带删除共享/用户封面，可能留下未回收封面。见[离线记录](changes/2026-11-05-19-retain-unavailable-library-tracks.md)、[删除结果与封面](changes/2026-11-05-24-delete-failures-and-shared-artwork.md)。

2026-11-05 歌单包补修核对：普通桌面选择器及 `DesktopMusicScanner.scan` 同时识别音频和 `.resonance`（忽略扩展名大小写），目录、单文件及窗口拖放复用真实路径去重。归档交给现有 `PlainSyncPackage.import` 校验和恢复，不参与 MP3 转换；坏包按文件隔离。`ImportReport.playlists/importedPackageCount` 仅是内存结果；`DesktopLibraryStore.mergeImported` 保存轨道和按 ID 合并歌单，`LibraryImportUseCase` 对包结果重载已合并歌单，防止旧 UI 列表覆盖，空歌单也刷新。详见[歌单包导入记录](changes/2026-11-05-04-linux-resonance-package-import.md)。

Android loadLibrary 不主动弹权限：有音频权限合并 MediaStore 与托管索引，无权限只读托管。主动系统扫描按 API 33 分界申请音频/外部存储读取。选择目录经 SAF 授权，递归读普通音频、收集 KGMA 后逐个转换；KGG 立即给 Windows 转换提示。

2026-11-05 桌面导入核对：Linux/Windows 使用绑定主窗的多选 JFileChooser（文件与目录）或 `Main → DesktopMusicDropHost → externalMusicImports → App.runMusicImport → importMusicPaths` 整窗拖放。Java 文件列表及本机 URI 列表均支持；拒绝网络 URL，强制 Copy 语义保留源文件，进行中不接收第二批。启动/其他操作完成后处理，先等待已接收的持久化任务，再由 `LibraryImportUseCase` 重载曲库并匹配歌单。`DesktopMusicScanner` 递归目录、合并多根、按真实路径去重，目录/文件错误分别报告，空候选有说明；不追随子目录符号链接循环。原生验证范围见[桌面导入记录](changes/2026-11-05-01-desktop-files-and-drop-import.md)。

桌面 DesktopMusicScanner：先枚举候选，再逐文件解析/转换；勾选转换或遇加密扩展名调用 DesktopManagedMp3Converter。支持 MP3/FLAC/M4A/AAC/Ogg/Opus/WAV/WMA/APE 及实现的加密格式。

ImportProgress 经 StateFlow 提供阶段、文件、已完成/总量、比例/字节；未知总量用活动进度条。ImportControl 在遍历/文件/解密块检查取消；FFmpeg 进程/会话独立取消，单文件转码限 10 分钟。返回已完成曲目，清当前 staging/part，输入保持。

- KGMA 仅 v3/slot 1，256 KiB 流式处理。MP3 载荷直接复制，FLAC/Ogg 等经 FFmpeg 转 320k MP3。
- KGG 仅 Windows v5，依赖本机酷狗 KGMusicV3.db 的对应密钥；缺密钥明确失败，Android 不提供此实现。
- 错误按文件隔离，stderr 有界读取避免 FFmpeg 管道塞满；不要把慢转码当无进度死循环。
- fingerprint 复用转换输出，转换不覆盖输入；主动删除是另一条路径。

歌单删除只删关系。主动删除曲目会尝试删除真实 sourceUri，包括应用外音频；Android content:// 可要求系统确认。后台 Worker 无法替代外部文件的系统授权，自动推荐自有音频通常不需确认。收藏在 Android 以专用偏好 ID 集合为准。

AndroidMusicAccess 共用 filesDir 锁，读取托管索引+App 曲库快照，让任务不依赖 Activity；Windows Store 的 merge/update/favorite 为同步事务。酷狗歌单链接入口/解析已删除，历史数据保留；酷狗元数据补全与 KGG 密钥仍在。

<a id="playback"></a>

## 7. 播放、音量平衡与恢复

2026-11-28 耳机切歌与播放模式核对：播放器合并为单个三态模式按钮（列表循环 / 随机播放 / 单曲循环，`PlaybackPlayMode`、`nextPlaybackMode`），底层沿用 `shuffleEnabled` + `repeatMode` 持久化。共享 `resolveSkipTrackIndex` 规定随机模式下上一首与下一首均随机选择非当前曲目。Android `PlaybackService` 通过 `ResonanceSessionPlayer`（`ForwardingPlayer`）使蓝牙/线控耳机与通知栏遵循同一切歌规则并保持播放；`AndroidPlatformServices.syncQueue` 在不打断当前音频的情况下同步队列编辑；`App.kt` 收到 `activeTrackChanges` 时调用 `PlaybackStateStore.followNativeTrack`（绝不因缓冲瞬态调用 `setPlaying(false)`）；manifest 注册 `MediaButtonReceiver` 并实现 `onPlaybackResumption`。详见[耳机与助手修复记录](changes/2026-11-28-01-headset-playback-mode-and-ai-fixes.md)。

2026-11-05 播放用例：`PlaybackSession` 拥有待执行文件检查及请求代次；UI state bridge 每次读取最新有效队列。删除当前曲目直接把缩减后的队列交给下一请求，清空时取消文件检查并清 PlaybackStateStore，避免迟到请求复活已删除条目。一起听控制门禁仍由该用例遵守原房间角色规则。

桌面 `DesktopPcmPlayer` 以请求会话持有解码器/输出，`DesktopAudioBackend` 分离 FFmpeg 与 JavaSound。play/pause/seek/close 不在调用线程访问 native 输出；worker 每轮检查暂停，写入最多 2048 字节并按 4 字节帧对齐，零写入退让 10ms，5 秒无进展报错；结束通过有界消费检查代替无期限 drain。首次真正 PCM/写入决定准备/缓冲状态，位置由 worker 缓存；旧会话不发布当前事件。最多两个 daemon worker、一个待执行任务和两个设备槽位，核心线程空闲回收；native 驱动永久阻塞仍需平台验收，不能承诺 JVM 强制中断。FFmpeg 错误提示仅读取日志的有界尾部，完成/清理有等待期限。

PlaybackStateStore.activate 只加载 vol.global 和 gain.auto_enabled 下的缓存/分析增益；关闭平衡时自动增益为零。旧逐曲/歌单音量、手动增益、校准值留在存储以兼容，但正常激活不叠加。播放器/设置只露一个平衡开关，详细说明单独页面。

整曲响度按真实峰值余量限制补偿，算法版本化缓存；先播放后完成分析，增益平滑更新；静音/失败不缓存成功。保留 generation、准备任务取消、用户修改版本和旧原生事件保护，不能缩减为仅按 trackId 触发的无版本协程。

2026-11-05 发布回归核对：响度分析的loudnorm目标LRA使用20，以兼容Ubuntu 22.04的FFmpeg 4.4；增益仍仅取input_i/input_tp，不改变缓存及峰值限制。配对重连测试有界等待连接后的配对和历史刷新，见[FFmpeg兼容修复](changes/2026-11-05-31-ffmpeg44-loudness-and-pairing-regression.md)与[配对回归等待](changes/2026-11-05-32-await-companion-restoration-in-regression.md)。

Android PlaybackService 无 Activity 也能随原生队列切歌加载全局/自动值；自定义命令和 PreampAudioProcessor 完成增益/限幅。Windows FFmpeg 输出 48k PCM、Java Sound 输出，变速 atempo；停止/删除当前音频前关闭解码进程释放文件。

2026-11-03 播放并发核对：`PlaybackStateStore` 的显式切歌准备请求在 `onReady` 交给原生播放器前，不接受旧媒体的 `isPlaying` 回调改变播放意图；用户主动暂停继续经 `setUserPlayIntent` 生效，刷新音量保留待启动请求属性。`PlaybackSession` 调用 `resolveTrackPlaybackQueue` 在启动前替换目标同 ID 的旧 Track，补入缺失目标、过滤空音频并去重；实际播放与快照使用同一队列。文件不可读后的恢复请求保留队列及随机模式。相关回归与设备边界见 [推荐播放修复](changes/2026-11-03-08-daily-recommendation-playback-selection.md)。

PlaybackSnapshot 保存曲目、队列、进度、歌单。冷启动暂停恢复，后台会话存活则附着。Android activeMusicId 来自真实服务状态，不能拿上次快照判断“正在播放”，否则旧推荐永远被保留。

### 7.1 一起听与多人房间的当前边界（协议历史核对 2026-10-31；UI 核对 2026-11-03）

2026-11-03 UI：`TogetherScreen` 使用独立 `TogetherRoomPage`，复制／分享邀请与结束／退出在滚动容器之外的固定磨砂页头，创建／加入新房间时回到内容顶部。复制反馈直接显示在按钮上，过期时同一位置提供刷新；二维码、刷新及地址／端口编辑由邀请菜单进入。`TogetherRoomHero` 使用房主实际曲目或访客远端曲目的封面与真实状态；成员和 AI 选歌默认收起。`TogetherQueueSummary` 最多组合当前及后续两首（没有当前项时为前三首）；“查看全部”打开有固定关闭入口、85% 可用高度和稳定歌曲 ID 的 `LazyColumn` 原生对话框，保留点歌、上移／下移／移除及原权限限制。共享队列不会因展示收起而缩短。聊天、网络协议、加入确认与音频传输沿用原实现。本次按用户要求未运行测试或设备验收，构建与产物见[房间重排记录](changes/2026-11-03-03-together-room-and-pinned-invitation.md)。

2026-11-01 状态校正：下列“尚未构建/测试”的描述保留各次实施当时的边界；后续构建记录见 [11月1日交付](changes/2026-11-01-09-together-chat-routing-and-full-validation.md)，本次重新执行的结果见 [审计台账](PRODUCT_AUDIT.md#6-本次验证台账)。桌面回归不等于三端设备、跨网、长时或中继生产验收，这些限制仍然有效。

工作区已编写多人协调、共享队列、群聊、平等控制及可选中继代码；这些代码均未构建或测试。当前不能将多人功能、群消息可靠送达、协调节点迁移或真实跨网可达视为已完成。房间由创建者设备协调；成员操作免逐次审批，但加入需要用户选择的确认流程。详见[多人记录](changes/2026-10-31-23-multiplayer-room-coordinator-and-equal-control.md)及[后续审查和修正](changes/2026-10-31-28-group-chat-routing-and-admission-safety.md)。

同一成员连接的完整媒体传输在源码中已串行化，并在启动协程前固定媒体 ID；实际弱网与多端传输尚未验证。见[音频传输记录](changes/2026-10-31-29-serialize-room-audio-transfers.md)。

创建者与访客接收音频时按服务自有临时文件的进程内账目预留空间，多个并发传输共用 512 MiB 上限；已有未登记的历史文件不计入该账目。实现未构建或测试，见[并发缓存限额](changes/2026-11-01-01-bound-concurrent-room-audio-cache.md)。

2026-11-01：共享队列通过带会话/修订的本机 `hostQueue` 投影连接原生驱动和界面；`TogetherHostPlaybackDriver` 在 Android 服务及 Windows 原生作用域处理控制，Compose 不再重复执行。增删移动、混合贡献队列、贡献校验完成和 Windows 自动换曲已接入源码；Android 增量修改 Media3 时间线，尽量保留当前位置。投影确认防旧界面覆盖，明确空队列不回退曲库。均未构建测试，见[原生控制与队列](changes/2026-11-01-05-native-host-controls-and-playable-queue.md)。早期接线历史见[控制记录](changes/2026-10-31-31-route-room-playback-controls-and-queue.md)及[贡献曲记录](changes/2026-10-31-32-play-contributed-room-audio.md)。

房间广播按连接世代检查，播放器动作附带房间 ID，界面拒绝执行来自旧房间的非空 ID 动作；其余跨房间竞争仍需处理，尚未构建或测试，见[会话隔离修正](changes/2026-10-31-35-bind-room-actions-to-session.md)。

聊天室附着和收发也检查对应连接是否仍有效，异步成员更新携带会话 ID 防止迟到覆盖；实现未构建或测试，见[聊天室生命周期修正](changes/2026-11-01-03-reject-stale-companion-room-attachments.md)。

群聊新增 `chatReceipts=1` 能力：本人待发和协调设备转发记录保存原接收名单，按发送者及序号补发、逐成员落盘回执，只在原名单全部确认时显示均已接收；后来加入者不收历史。原房间关闭、记录清空或进程重启后的投递仍不保证，旧实验群协议也不兼容；逐成员 TLS 仍不防协调设备读取/伪造内容。代码尚未构建或测试，见[逐成员回执记录](changes/2026-11-01-04-persist-group-chat-recipient-receipts.md)。

共享契约为 `C/platform/ListenTogetherService.kt`，实现为 `J/together/JvmListenTogetherService.kt` 与 `TogetherTransport.kt`。Android 的 `AndroidTogetherRuntime` 和 Windows 驱动负责原生播放同步；音频临时文件不加入曲库。新房间使用随机聊天会话 ID，群消息按发送者序号去重，清空仅操作本机；逐成员回执/原房间内重试已写入源码，未构建测试，不能承诺不丢消息。发送者签名、协调设备移交、进程重启后投递及全部旧版兼容仍未完成。协调设备参与并可读取消息，TLS 及可选中继外层 TLS 不等于协调设备不可见的群组加密。

实验多人协议为 `groupVersion=2`，群聊另协商 `chatReceipts=1`，双方需更新；没有聊天存储的音频客户端不声明聊天能力。群快照检查房间、递增修订、人数/曲目上限、唯一合法身份、文本与当前曲一致性；切歌重置就绪并过滤旧媒体 ready，失败上传清理待传输条目，旧单对端单独发送队列列表；旧私聊不直接混为群聊。实现未验证，见[快照与恢复](changes/2026-11-01-06-validate-room-snapshots-and-media-recovery.md)。

维护者将最终构建与测试指定交给 Antigravity，本轮没有运行这些命令；可复制的[验收提示词](HANDOFF-2026-11-01-ANTIGRAVITY-VALIDATION.md)列出当前变动、验证矩阵与双端 Release 任务。

当前会话新增最多 999 条进程内未读计数，只在新消息落盘后增加；聊天末条可见时本机归零，不发送已读回执。播放器标题和聊天旧消息浏览时显示新消息；协调设备附着成员退出后尝试选择剩余验证成员。系统杀进程后不保证接收；实现未构建测试，见[消息提醒及通道恢复](changes/2026-11-01-07-unread-chat-and-surviving-member-channel.md)。

2026-10-31 静态修复：同时只允许一个等待审批的请求；成员插入及清理核验世代和身份；上传必须属于发送者队列；旧私聊数据保留，新房间不自动迁移早期实验群记录。配对身份、成员状态、恢复令牌和群消息的完整多端交互仍需验证。[聊天与准入记录](changes/2026-10-31-28-group-chat-routing-and-admission-safety.md)

播放策略在播放中对较大漂移执行限频 seek；Android 代码保留速率微调，Windows 因修改速度会重新启动解码而禁用该微调。[播放修正记录](changes/2026-10-31-27-avoid-desktop-tempo-restarts.md)；听感与卡顿根因尚未验证。Android 添加唤醒锁/Wi-Fi 锁代码，但不保证系统后台或网络条件下永不掉线；电池影响尚未测量。

Android 运行锁在活动连接期间有界续期，空房间不持有，只有活动网络为 Wi-Fi 时持有 Wi-Fi 锁；行为尚未构建或设备验证，见[运行锁修正](changes/2026-10-31-30-bound-and-renew-android-room-locks.md)。

2026-11-03 传输更新：带服务器地址的邀请仅通过该服务器连接，不拨设备候选地址，服务失败后也不退回直连；创建房间时本地 Socket 仅监听回环，邀请不发布设备网络地址。无服务器旧邀请仍兼容，已有自定义或关闭配置保留。房间创建者仍负责协调，内层 TLS、邀请授权和音频缓存边界保留；不是服务器托管曲库。Android 与桌面共用该 JVM 链路，相关回归见 [阿里云迁移准备记录](changes/2026-11-03-06-aliyun-hosting-and-server-routed-together.md)。当前客户端源码尚未发布，新主机迁移副本与回环服务已通过验证，公开证书／DNS 和正式最终数据同步尚未完成。

2026-11-03 性能核对：新机隔离 Nginx＋WSS 回环字节回传在 1／3／6 对突发负载下零错误；六对各 8 MiB 同时传输时探测 p95 最高 3023 ms，存在排队风险。这些连接对不是原生多人房间，发生器也在同机，不能据此确认跨网音频流畅。本轮本机真实 FFmpeg／Java Sound 与一起听协议定向共 18 项，17 通过、1 项生产地址验收跳过；稳态补测因浏览器控制失联未提交，详见 [部署性能记录](changes/2026-11-03-07-aliyun-deployment-performance-validation.md)。

历史 2026-11-01：优先直连；无已保存配置的新用户默认 WSS `wss://leonard.asia/resonance-relay/v1`，旧自定义及关闭状态保留，直连失败后尝试中继。公共服务于 2026-11-02 已部署，公网 WSS 与共享 Kotlin 内层 TLS 往返通过；发布前仍需独立网络双设备播放验收，见 [部署方案](../services/relay/DEPLOYMENT-leonard.md)。当前代码不会自动向公共 STUN 服务查询，也不能用 UDP 映射推断 TCP 监听可达；见[网络修正记录](changes/2026-10-31-26-do-not-publish-udp-stun-as-tcp-candidate.md)。自托管签名寻址仅交换地址，不能转发房间内容，且默认关闭。以上均未证明手机移动数据与家庭宽带能连通。[中继记录](changes/2026-10-31-20-opt-in-encrypted-relay-transport.md)和[寻址记录](changes/2026-10-31-04-opt-in-signed-partner-rendezvous.md)记录服务边界。

自选中继等待队列的并发清理、数量上限和邀请刷新后的按成员限期恢复路由已按源码修正，但均尚未运行、未审计。见[中继队列修正](changes/2026-10-31-33-relay-waiting-queue-cleanup.md)和[成员恢复路由](changes/2026-10-31-34-relay-routes-for-member-reconnect.md)。

Android 通知和 Windows 托盘提醒仅为已接线且未构建验证的代码；应用进程不运行时不提供离线推送。老版 R5 的设备验收只覆盖当时的代码，不能证明本轮多人、中继和通知修改可用。待用户允许时，需进行两端编译、迁移与并发回归、至少三端实际联调、聊天投递/清空及对抗审查、真实跨网和长时间播放验收。

<a id="lyrics"></a>

## 8. 歌词、翻译和补全

2026-11-21（0.7.0 / 70）校准交互核对。同步歌词页顶栏的「校准」切换为单行调节栏，并回到当前播放句。「延后」与「提前」每次调整 0.5 秒，中间显示本曲偏移并可重置。勾号结束校准，歌词列表和播放控制在调节期间仍可操作。已有歌词时，「歌词工具」在独立可滚动弹窗中提供生成、识别、翻译与设置，同步歌词也可从弹窗进入校准。[变更记录](changes/2026-11-21-06-lyrics-calibration-toolbar.md)

2026-11-05 歌词回归核对：本地/缓存/LRCLIB 的纯文本只作为兜底，继续寻找有效同步时间轴；LRCLIB 与最多八个歌源内均先校验歌名/歌手/版本/时长，再优先同步结果。同一歌源最多尝试两条匹配候选，后续失败或超时保留已取得的文本；没有同步结果仍显示纯文本，不猜测时间戳。同步本地/缓存与已生成同步歌词继续直接复用，偏移仍独立合并。旧纯文本缓存可自动升级，失败保留原文和偏移；仍只有纯文本的歌曲再次加载可能新增免费查询。窄屏封面恢复紧凑歌词预览，沉浸完整歌词恢复白字+淡底+细边，手动浏览清晰但仍保留焦点；字号/字重/行高固定。实际播放器离屏及手机回归入口为 `LyricsPlayerRegressionTest` / `LyricsPlayerRegressionDeviceTest`；本次结果与限制见[独立记录](changes/2026-11-05-08-restore-player-lyrics-and-synchronized-priority.md)。

2026-11-05 查词用例：`LyricsSession` 管理自动查词、强制刷新和已接受偏移的代次，查词返回后校验协程取消及代次；A→B→A 也拒绝第一次 A 的迟到结果，偏移不会被旧结果重置。翻译控制器和一起听原歌词来源规则继续保留。

2026-11-04 核对：自动加载与“查找歌词”按本地／缓存、LRCLIB、启用歌源依次查询；旧 LRCLIB 未命中缓存不会阻断新增歌源。`JvmMusicAssistant.findSourceLyrics` 等待内置源初始化后调用 `MusicSourceRegistry.findLyrics`，最多 8 源并发、单源 8 秒，严格匹配歌名／歌手／版本及合理时长，只取歌词，不下载或上传音频、不调用模型。异常结束加载态；刷新取消旧 AI 文本结果。空态只有一个查找按钮，歌词工具默认收起、展开后可滚动。模型拒绝明确解释“当前模型未能提供原曲歌词”，提示查找或音频识别；不能承诺重复生成成功。公网服务与本次验证限制见[独立记录](changes/2026-11-04-09-lyrics-source-recovery-and-compact-tools.md)。

2026-11-05 桌面窗口核对：Linux 歌词未锁定时显式跟随全局指针位移并同步绝对窗口位置；锁定后仍保留“解锁位置”和关闭入口。Windows 沿用原生拖动及锁定穿透。隔离 X11 默认／两倍缩放输入回归通过，实际 Wayland 人工操作和 Windows 实机未验收，当前安装尚未替换。

LrclibLyricsRepository 处理本地/同名 LRC/KRC、缓存和 LRCLIB；成功约 30 天、未找到约 24 小时缓存，强刷可绕过。source 实际来源保存，不再把 AI 缓存误标 LRCLIB。

自动歌词不悄悄付费；点击“AI 生成歌词文本”或批处理选择 AI 才调用当前模型。`DeepSeekClient` 是兼容类名，completion 转 `JvmMusicAssistant.completeText`，该请求不传搜索工具、不调用免费歌词搜索、不上传音频。AI 文本生成通过“歌词工具”展开后主动选择，与“音频识别同步歌词”分开；来源标为 AI 生成、未经核验，模型时间戳一律去掉，批量补全也遵循同样规则。控制器防重复和切歌迟到覆盖，失败保留原歌词；该早期实现当时未构建或测试；现行链路见上方 2026-11-04 核对，历史见[直接生成记录](changes/2026-11-01-02-direct-ai-lyrics-text.md)。

翻译（2026-11-01 核对）：设置目标语言（中文、English、日语等）→ 歌词页「歌词工具」展开后点击翻译 → 每批 50 行请求等长 JSON → 核对行数 → 与原 timestampMs 一一合并。目标语言在请求、缓存和界面匹配时统一去除首尾空格并限制为 40 字符。主动翻译成功时，原文模式切到双语；已有译文/双语模式保持。失败在翻译按钮附近显示原因，保留原文和已有译文，可直接重试。原文本 hash+语言仍是持久缓存键，重启/切换模式复用，重译才强制调用；缓存读取与主动翻译共享请求代次，迟到缓存不能清空新译文，切歌、换原词或语言时取消旧翻译并拒绝旧结果。时间轴和最新单曲偏移沿用原词，不伪造同步；悬浮歌词同样使用。相关控制器/服务回归与 Android 设备用例见[翻译修复记录](changes/2026-11-01-10-lyrics-translation-feedback-and-result-lifecycle.md)。

歌词滚动（2026-11-03 核对）：本次发现 10 月 29 日记录中的 helper 在当前源码未接入，已重新接入并补上预览的连续滚动。`NowPlayingOverlay.LyricsContent` 与 `ui/LyricScroll.kt` 按实际 viewport 起止坐标和测量行高居中；首次／减少动效直接定位，可见行复用 `ResonanceMotionTokens.PlayerSpec` 的 280ms 过渡，离屏行先动画进入测量范围再修正。只有换句、视口／行高／显示模式变化和显式返回触发定位，播放毫秒更新不重启动画；高亮只改变文字／淡底与细边的绘制，字号和字重稳定；焦点恢复见[歌词焦点记录](changes/2026-11-03-10-restore-lyric-focus.md)。手动拖动或滚轮输入暂停跟随，拖动及惯性结束 5 秒后恢复；「回到当前播放」和点歌词立即请求定位，暂停时也有效。翻译到达保持列表身份，换曲或原歌词时间轴变化重建；首尾留白可居中，超高行优先露出开头，纯文本从顶部浏览。歌词工具默认收起。`SyncedLyricsPreview` 用单份带稳定行标识的 LazyColumn 连续滚动，替代整组三行淡入淡出；只在绘制层做轻微焦点缩放、颜色过渡，不因高亮改变排版。针对性原生逐帧回归及本次验证限制见[连续歌词动效记录](changes/2026-11-03-01-continuous-lyrics-motion.md)，不可引用历史设备通过结果替代本次验收。

2026-11-21 多选批量补全核对：`MetadataEnricher` 新增 `hasReadableCover: (Track) -> Boolean` 注入探针（Android 实流探测 MediaStore `content://media/external/audio/albumart/...` 占位 URI 是否真实可读 ≥ 12 字节，桌面端检查文件可读性），并将 QQ 音乐公共目录检索（`searchQq` / `parseQqSearch`）作为第一公共目录源置于 iTunes 与酷狗之前；仅在字段发生真实新增/变更时累加 `coversEnriched` / `metadataEnriched` / `lyricsEnriched`，0 项变更时诚实提示「未匹配到新内容」。`AndroidPlatformServices.updateTracks` 改为向 `synced-library.properties` 执行 upsert 并同步 `cachedTracks`，避免 MediaStore 曲目在批补后重载丢失。详见 [04 号记录](changes/2026-11-21-04-fix-sync-import-and-batch-enrich.md)。

MetadataEnricher 公共 QQ 音乐/iTunes/酷狗、封面、本地/LRCLIB 优先；选项允许才 AI 兜底。只缺专辑也可触发 AI；公共结果匹配标题/已知歌手，不任取首项，未知歌手可按标题检索。每首变化立即 checkpoint 落盘，批次边界取消；封面最多 10 MB 并检图像签名。结束重载/清位图缓存，报告在本次流程显示，歌曲页不再挂缺失计数。公共源与 AI 不保证全量命中/事实准确。

### 音频同步歌词（2026-10-16）

PlayerState.positionMs 从两端原生播放器读取，歌词不再只用 durationText×progress；PlatformServices.playbackPositionMs 为可空兼容属性。纯文本明确标识并允许手动滚动，不能把第一句当作同步状态。

LRCLIB 精确纯文本后继续搜索同步版本；时长偏差过大、仅0时间戳或超曲长时间轴不当作同步歌词。用户可显式生成：MusicFeatureController → JvmMusicAssistant.generateLyricsInternal → MusicLibraryAccess.prepareSpeechAudio → ParaformerLyricsClient(WSS) → AudioLyricAlignment → GeneratedLyricsStore。FFmpeg 在应用私有speech-staging目录准备16kHz单声道16bit PCM（最多30分钟），finally清理临时音频；ASR最终词/句时间戳是唯一时间来源。已有文本用字符序列对齐且校验覆盖率，失败则用识别文本；不猜测或均分时间。

设置新增 speechApiKey（加密，可留空复用千问Key）、speechUrl（默认百炼北京域名）、monthlySpeechSeconds（默认3600）。主动生成/收费重试前提示上传与计费；按PCM整曲时长预留月秒数，失败/取消保守计入，与聊天Token分离。自动下载/推荐不会调用付费音频识别。结果及原文备份在 music-assistant/generated-lyrics/ 按曲目信息指纹保存；后续播放器/后台悬浮歌词优先复用。

协议参考：[百炼WSS](https://help.aliyun.com/zh/model-studio/websocket-for-paraformer-real-time-service)、[客户端事件](https://help.aliyun.com/zh/model-studio/paraformer-client-events)、[最终结果字段](https://help.aliyun.com/zh/model-studio/paraformer-server-events)。未提供用户Key时只能验证本地协议解析、模拟返回、缓存和预算，不能声称收费服务已验通。

<a id="sync"></a>

## 9. 歌单文件导出/导入

2026-11-21 Android 导入修复与快捷传输核对：新增 `J/io/StorageSpace.kt`（`usableSpaceBytes` 优先走 `File.usableSpace` / libc `statvfs`，仅结果 ≤ 0 时回退 `Files.getFileStore`），替换 `PlainSyncPackage`、`ManagedMusicStorage` 与 `AndroidPlatformServices.importSyncPackage` 中的 `Files.getFileStore(...).usableSpace`，修复 Android 11–16 FUSE/SELinux 下 `/proc/mounts` 异常导致的导入失败。同步规范化 ZIP 条目路径、隔离损坏封面流、统一导入曲目与歌单成员的 `file://` URI、使用唯一暂存文件及真实 `DISPLAY_NAME`，并在导出后校验实际打包曲目数。平台接口 `LibraryServices` 新增默认兼容的 `shareExportedPackage`（Android `Intent.ACTION_SEND` 系统分享）、`listLocalSyncPackages` 与 `importSyncPackageFrom`；UI 侧在歌单详情顶栏新增一键「导出」，在导出结果弹窗新增「分享文件」，在 `SyncScreen` 增设「一键快速导出」歌单胶囊及「本机已导出的歌单文件」一键导入/分享列表（保持 6 参调用向后兼容）。详见 [04 号记录](changes/2026-11-21-04-fix-sync-import-and-batch-enrich.md)。

2026-11-05 桌面入口核对：`.resonance` 除专用「导入歌单」外，也能通过「导入音乐」多选文件、扫描所在目录或直接拖入窗口恢复。专用包选择器绑定 `fileDialogOwner`，从 EDT 调用时直接执行。App 对普通导入和归档任务等待互斥，专用包导入前等待已接收的持久化写入；包导入完成后重载已合并歌单。包格式、安全校验和原子属性文件/备份规则不变，未新增多文件事务；现有单包解压需完成后才能响应下一次取消检查。验证边界见[补修记录](changes/2026-11-05-04-linux-resonance-package-import.md)。

2026-11-04 导出反馈与命名核对：归档任务在 App 级记录运行及结果状态，开始后显示处理中提示，可关闭提示继续使用应用；任务完成后无论当前页面，都显示结果弹窗。单歌单默认 `歌单名.resonance`，全库为 `整个音乐库.resonance`，清理非法字符及重名追加序号。成功后展示 `SyncReport.exportedPackage` 的实际文件名／保存位置，可复制；Android 29+ 的「打开所在目录」以固定 content 文档 URI 和目录 VIEW 显式启动系统浏览器，使用新文档任务防止旧位置复用，直接定位 `Download/Resonance`，仅增加该 Intent 的包可见性查询；26–28 保留实际应用下载目录及复制位置。Windows／Linux 使用原生保存对话框和系统文件夹打开。显示位置与 `locationUri` 分离，无文件管理器时保留路径回退。处理中禁用重复归档，系统选择器取消通过 `SyncReport.cancelled` 区分；新字段仅属内存结果，不改变曲库或包格式。最终包已在原手机完成真实小歌单命名、旧文件保留及三轮目录实测；前轮反馈见[记录 18](changes/2026-11-04-18-export-location-feedback.md)，当前命名、目录行为和验证见[记录 19](changes/2026-11-04-19-playlist-names-and-direct-export-directory.md)。

2026-11-04 导出弹窗核对：`SyncScreen → App.syncAction → SyncPackageDialog` 打开时只修改 UI 状态，确认后才调用平台导出；Android `exportSyncPackage` 的加载／打包／下载目录写入在 `Dispatchers.IO`。选项正文改为最大 360dp 的 `LazyColumn`，说明和歌单一起滚动，按歌单 ID 复用，仅创建可见行；标题和导出／取消由 Material Dialog 保留。整行提供单选语义，默认全库，重新打开重置选择。共享 `FrostedAlertDialog` 保持窗口内 `LocalGlassState=null` 隔离。原手机较早 0.6.5 包已复现 Haze 主线程 ANR，隔离包在同机恢复响应；最终 0.6.6 / 40 已保留数据覆盖安装，13 项 JVM／3 项原生弹窗回归及正式包五轮真实曲库打开／选择／取消通过，未在手机实际打包用户音频。详见[导出弹窗记录](changes/2026-11-04-17-export-dialog-anr-and-lazy-scopes.md)。

唯一实现 PlainSyncPackage，UI“歌单导入/导出”。LAN/QR/deeplink/加密包实现删除。内部 exportSyncPackage/importSyncPackage 和 resonance-sync-1 格式名保留兼容；RESONPKG 旧加密包明确拒绝，需重新导出。

.resonance 是标准 ZIP，含 manifest.properties、audio/、art/，可按歌单/全库导出可打开音频与元数据/关系；缺本地音频的目录条目不当可播放曲导出。不含 Key/Cookie、歌词/OCR 缓存、外观/天气/音量/快照。

保留扩展名/MIME，FLAC 不再误标 MP3。2026-11-05核对：导入在 staging 完整验证清单、音频 SHA-256、ID/目标唯一性、歌单和引用后才落盘；`onCommit` 包含平台库/歌单提交，`FileRollback` 在运行期异常/取消时恢复受保护文件及原有 `.bak`，恢复失败保留副本与路径清单。这不是断电/崩溃多文件事务。上限：单项4GiB、总量512GiB、200001条目、曲目/歌单各100000、清单16MiB、每歌单100000/总1000000引用；解压和覆盖备份分别检查可用空间并保留16MiB，复制/校验/引用/提交分段检查取消。Android暂存复制也检查空间和取消。`safeResolve` 限制根内与允许目录，目标用安全ID+扩展并拒绝符号链接；已有同名目标仍允许替换。超限包分批导出；明文文件按普通含音乐文件保管。见[导入回退与预算](changes/2026-11-05-18-sync-import-rollback-and-budgets.md)。

<a id="storage"></a>

## 10. 持久化、配置与网络

2026-11-05核对：桌面主题、模式、上次歌单、旧模型配置和歌词目录的专用读写也统一经 `AtomicPropertiesFile.read` 恢复有效备份，再保存且保留无关键。Android所有同步偏好写入核对commit结果；新增 `commitChecked` 对false抛错，保持原同步写入顺序，导入异常按类型尝试回退多个偏好存储，回退失败附带原错误。见[桌面专用偏好](changes/2026-11-05-20-recover-specialized-desktop-preferences.md)、[Android写入失败](changes/2026-11-05-25-android-preference-commit-errors.md)。

2026-11-05 写入/快照边界：`ApplicationPreferences` 捕获主题/上次选单/歌词目录的操作值交给顺序队列；天气偏好也使用自己的 PersistenceQueue 并注册退出排空。`closeAndJoin` 等待已接收写入，单个动作的取消不会终止仍有效的独立 worker。原生 Store 锁/原子备份不变。

`ListeningStatsRepository.snapshots` 在 IO 加载及计数接受后发布 `ListeningStatsSnapshot`（含 loaded/error），缓存 getter 不持 Store 磁盘锁。两平台暴露 StateFlow；播放器/画像/推荐状态使用 `rememberListeningStats` 观察，兼容适配器的同步 getter 在 IO 调用。快照不新增持久文件，统计文件/备份和 session 计数规则保持。

Windows 数据根：系统属性 RESONANCE_DATA → 同名环境变量 → LOCALAPPDATA/Resonance（否则用户目录）；音乐根：RESONANCE_LIBRARY → 有 D 盘则 D:/Music/Resonance → 用户 Music/Resonance。测试需同时隔离两个目录。

| Windows 数据 | 内容 |
| --- | --- |
| library.properties / playlists.properties | 库/成员/目录快照 |
| ui-state.properties | 偏好、快照、主音量/自动响度、外观/天气、歌词目录、旧 AI 配置 |
| artwork/、lyrics-cache/ | 解析/补全封面、歌词 |
| music-assistant/music-assistant.json + .bak | 新连接、消息、月用量/语音秒数、任务步骤、批次/pending、拒绝原因、来源/手选封面映射 |
| music-assistant/cache/、artwork/ | hash 命名 OCR/译文、AI 封面；album-artwork/ 为真实专辑图片，generated-lyrics/ 为音频对齐歌词与原文备份 |
| 托管音乐根 | 下载/转换/导入文件及封面；临时 .video-import-*、.staging-* |

| Android 数据 | 内容 |
| --- | --- |
| resonance_ui_state | 偏好、快照、音量/响度、外观天气/歌词目录 |
| resonance_playlists / resonance_playlists_backup | 歌单/快照及上一版 |
| resonance_favorites | ids 收藏集合 |
| filesDir/synced-library.properties | 托管/SAF/下载索引，旧名称保留 |
| filesDir/music-assistant/ | 同结构 JSON/缓存、后台 librarySnapshot/removedIds |
| filesDir/artwork、lyrics-cache、selected-lyrics | 封面、歌词、SAF 镜像 |
| externalFilesDir(Music)/Resonance | 托管音频；不可用回 filesDir/Resonance |
| resonance_overlay | 悬浮 x/y |
| resonance_deepseek | 旧配置兼容；可迁入新配置，旧明文不主动删除 |
| cacheDir、下载 Resonance 目录 | 临时/用户导出包 |

新 Key/Cookie：Windows DPAPI、AndroidKeyStore AES-GCM；跟账户/设备密钥关联，不保证拷到另一账户解密。旧 DeepSeek 配置可能仍有明文，不能宣称所有历史 Key 都已安全迁移。Android 关闭备份。

AtomicPropertiesFile、MusicJsonStore 用临时文件/原子替换/上一版 .bak。主 JSON 坏时先恢复有效备份再写；两份都坏明确报错，不静默重置。缓存坏可重算，不能套用于配置主文件。

| 网络功能 | 发送内容 |
| --- | --- |
| LRCLIB / 歌源歌词 / 补全 | 歌名歌手专辑/时长/检索词，返回公开歌词或封面 |
| 歌源 Fake-IP 兼容 | 仅系统 DNS 全为 198.18/15 时向固定 Cloudflare HTTPS DNS 发送待解析域名；不发送 URL 路径、搜索词或凭据 |
| AI 聊天/推荐 | 稳定库摘要、歌单名、部分曲目、最近消息和拒绝原因；不上传整库音频 |
| 截图 OCR / 翻译 | 本地 OCR 不上传图片；CloudApi 发送图片分片，翻译发送歌词文本及目标语言 |
| 截断歌曲信息核对 | 可见歌名/歌手前缀发给 QQ音乐、iTunes/B站；不发送截图或音频 |
| B 站 | 搜索词、视频 ID、WBI、可选自有 Cookie |
| 主动生成同步歌词 | 将准备后的整首音频发送到配置的WSS语音接口，独立时长计费 |
| 天气 | 城市、粗坐标，现有天气/IP 定位接口 |

AI 仅 HTTPS，无携 Key 重定向；15 秒连接、90 秒读取、有界响应和取消断开。B 站限制页面/CDN 主机、音频 1 GiB/封面 10 MB、下载超时/取消；官方登录/验证/412 要报真实原因，不无限重试或绕过限制。

Android 权限：音频/SAF、网络、粗定位、通知、媒体前台服务；新增 SYSTEM_ALERT_WINDOW 和 WorkManager dataSync 前台服务，无管理所有文件权限。悬浮权限由系统页面授予；拒绝不会阻断播放。

<a id="ui"></a>

## 11. UI、封面与悬浮歌词

2026-12-12 液态动效与玻璃材质核对（0.7.0 / 70）：新增 `design/LiquidMotion.kt` 统一弹簧令牌（`PressDown` 990/0.90、`PressRelease` 320/0.60、`Snappy` 440/0.82、`Liquid` 250/0.70、`PlayerMorph` 240/0.88、`FollowThrough` 135/0.88、`PageSpring` 480/1.0、`DetailPageSpring` 420/1.0、`IndicatorLead/Trail`）及 `rubberBand` / `projectedDistance` / `volumePreservingHeight`。底栏 `BottomNavigationBar`、曲库 `GlassSegmentedControl` 与播放器 `PaneSwitcher` 全部改用双缘独立 `Animatable` 液滴透镜（移动拉长并按面积守恒收窄高度、支持横向拖起与速度吸附、绘制层图标邻近缩放）；`resonancePressable` 升级为非对称零重组按压，播放/切歌/顶栏/快捷胶囊附加 `liquidButtonPull` 被动指针偏拉；`PlayerExpansionLayout` 新增迷你播放器竖向上拉展开、过拉橡皮筋与底栏 `playerExpansionDockFollowThrough` 滞后滑落；`ContinuousPageTransition` 改用临界阻尼弹簧承接 `horizontalPageSwipe` 松手速度且零越界露底；`design/LiquidGlass.kt` 提供 `Full / Blur / Flat` 三档能力降级与 14dp 轻透镜面高光浮层（Linux 软件/无头自动 `Flat`，`PaneSwitcher` 跳过对已 72dp 模糊背景的二次全屏采样，弹窗继续维持 `LocalGlassState provides null` 隔离）。见[液态动效与玻璃记录](changes/2026-12-12-01-liquid-motion-and-glass-upgrade.md)。

2026-11-29 切页闪烁修复核对。每段转场由各自的 `PageMotion` 持有进度，上一段在布局移除前保留最后位置。同一 Compose 布局一次放置相邻页面，详情裁剪读取该段位置。逐帧回归覆盖快速连切、反向以及结束后旧页重新出现的情况。[切页闪烁修复记录](changes/2026-11-29-03-fix-page-transition-flicker.md)

2026-11-29 原生切页核对（0.7.0 / 70）。主导航、曲库栏目与播放页分栏共用 `ContinuousPageTransition`。同级页面按现有导航顺序并排移动，点击切页基准 260ms，跨栏目直接去目标。曲库列表到详情、工具到子页与设置索引到分组用 300ms 基准，详情从右推入，底层列表随行约 22% 视口宽，返回沿相同路径。曲库标题与栏目随列表一起移动，主壳导航与播放条固定，宽屏播放页只移动右侧分栏。滑动中的页面均使用实际内容，拖动、取消和松手补间延续相同几何位置。键盘导航及减少动态设置即时切换。见[切页记录](changes/2026-11-29-01-continuous-page-slides.md)。

2026-11-21 Clearwater（清岚）清新视觉与苹果式弹簧动效核对：依据用户真机体验反馈去除全部红色主强调色，在前轮 Atelier Acoustics 结构上升级为 **Clearwater（清岚）** 视觉与流体动效体系（现行规范见 [DESIGN.md](../DESIGN.md)，完整变更与 0.7.0 APK 校验见 [05 号记录](changes/2026-11-21-05-clearwater-fresh-ui-apple-motion-and-apk.md)）：
- **清新色板与品牌**：浅色薄雾浅瓷 `#F3F7F6` + 纯白卡片 + 海沫青碧 `#0B7D67`，深色深海暮蓝 `#0B1214`（同步 Android `windowBackground`）+ 薄荷青 `#35D4B2`，冰蓝偏好 `#1A65C2` / `#6EB6FF`；危险红 `#B92B2B` / `#FF8585` 严格限定于删除操作；沉浸舞台转为深海青墨 `#0C1317` + 冰晶白 `#F5FAFA`；`ResonanceBrandMark` 转为 `#0D947B → #1F7AC8` 斜向青蓝渐变，8 套确定性生成封套全面转为清新自然色系。曲库顶部叠加柔和青蓝晨雾径向微光。
- **苹果式流体弹簧动效与歌词舞台**：新增 `AppleFluidSpring`、`AppleBouncySpring` 与 `LyricScrollSpec` 弹簧常数；分段滑块、底部导航栏与全屏 `PaneSwitcher` 三栏胶囊均具备弹簧滑行透镜；主播放键与迷你播放条具备 `AnimatedContent` Play↔Pause 弹性缩放形变；收藏红心激活触发弹性跃动；全屏封面具备 `1.0f ↔ 0.92f` 弹性呼吸与专辑柔光晕轮；播放进度条按压/拖动时轨高由 `4dp` 弹性扩张至 `7dp` 并亮起圆点晕轮；沉浸背景在播放且前台时呈现 14 秒慢速漂移的双极流体光团（暂停/后台/拖动/减少动效时即时静止）。沉浸歌词改用阻尼弹簧滚动，并在绘制层（`graphicsLayer`，左中锚点）应用 `1.03f / 0.96f` Apple Music 风格光学聚焦缩放，零行高重排。
- **Bento 排版与高频入口**：工具页顶部重构为 2×2 柔和渐变 Bento 矩阵（导入音乐、歌单导入与导出、曲库智能管家、音乐品味画像）；歌单页顶部在每日推荐可见时并排展示双列 Bento 快捷卡（收藏仍严格仅显示 `"X 首"`）。全部独立原生弹窗继续保持 `LocalGlassState provides null` 跨窗隔离。

2026-11-21 前轮 Atelier Acoustics（声学画廊）原生 UI 重构核对：按用户授予的完整设计自主权，摆脱此前 Mineradio / macOS 重玻璃 / AM++ 参考约束，以全新原生设计体系重做共享 UI 与设计系统（历史记录见 [01 号记录](changes/2026-11-21-01-atelier-acoustics-ui-redesign.md)，现行配色、弹簧动效与 Bento 排版以上方清岚段落与 [DESIGN.md](../DESIGN.md) 为准）。
- **色板与材质**：浅色转为暖雪花石纸 `#F6F4F0` + 纯白浮层 + 暖朱红 `#B83227`，深色转为声学室黑曜石 `#0E0E10` + 珊瑚红 `#F26A55`（Android `windowBackground` 同步 `#0E0E10`），冰蓝天气模式转为钴蓝 `#1F54B5` / `#8EB8FF`；新增独立 `Danger` / `DangerSoft` 语义色用于全部删除操作与确认按钮，所有前景组合通过 WCAG AA 对比度校验。新增 `Modifier.atelierCard`（`CanvasElevated` + `1dp Divider`）统一主壳与二级页面卡片；保留 `ImmersivePlayerColors` + `ImmersivePlayerColorScheme` 成对单一真源，并覆写沉浸态 `GlassBorderGlow` 为白色以消除队列项红边污染。
- **品牌标识与封套艺术**：新增 `ui/PlaylistArtwork.kt` 提供同心声波矢量徽标 `ResonanceBrandMark` 与 2×2 拼贴封面 `PlaylistMosaicArtwork`；`GenerativeAlbumSleeve` 升级为 8 套编辑配色 × 4 种确定性声学几何封套（同心声波环、地平线波形、包豪斯拱弧、极简黑胶唱片）。
- **主壳与导航**：手机端采用浮空 16dp 迷你播放卡片（内嵌圆角底边进度细线）+ 贴底 54dp 锚定导航栏；桌面端升级 244dp 固定侧栏（带品牌徽标、3dp 左侧竖向选中条、歌单 2×2 缩略拼贴与内联 `+` 新建）、64dp 建筑风顶栏与 76dp 全宽底部播放坞（顶边 2.5dp 进度细线 + `SoftRefinedVolumeSlider` 细轨音量条）。曲库新增实时曲库统计副标题，专辑采用 1:1 方形封面，歌手采用细边圆像，进入非多选集合详情页时隐藏上层重复「音乐库」顶栏；歌曲选中行改为无外框柔色底 + 3dp 左侧竖条，时长/曲号采用 `tnum` 等宽数字。二级页（品味画像、智能管家、任务列表、每日推荐、歌源、下载与空间、推荐历史、在线/语义搜索）统一居中 `1100dp` 视口与 `.atelierCard()`。
- **沉浸播放器与歌词舞台**：`FrostedBackdrop` 实图柔光升级为 `saturation=0.88f / blur=72dp / scale=1.18f` 配合 4 段对比度暗幕；顶栏在可用宽度充足时采用对称留白实现数学绝对居中；封面支持播放/暂停呼吸缩放（`1.0f / 0.95f`）与顶部高光细边，曲目副标题附真实格式徽标（`FLAC`/`WAV`/`AAC`/`MP3` 等）；播放核心升级为 60dp 暖象牙白圆盘配碳黑图标（`PlayArrow` 右偏 `1.5dp` 光学居中）与真实 `SkipPrevious`/`SkipNext`；快捷区采用半透明微边胶囊（`音量`/`音效`/`定时`）与底部 `PaneSwitcher` 胶囊；沉浸歌词升级无框横向柔光 + 3dp 左侧竖条（保持行高稳定与像素回归契约）和 `DstIn` 边缘渐隐，`歌词工具` 在沉浸舞台呈现一致半透明胶囊；封面歌词预览同步加严边缘渐隐避免邻行切字。
- **跨窗弹窗隔离与语义保护**：`SleepTimerDialog`、`EditTrackDialog`、`BatchEnrichDialog`、`ShareCardDialog`、`ScreenshotImportDialog` 与 `TogetherQueueDialog` 均补齐 `LocalGlassState provides null` 及静态 `CanvasElevated + Divider` 表面，消除 Android 独立弹窗跨窗采样隐患；全部既有语义文案、测试标签、48dp 触控区、手势展开、键盘导航与存储/播放回调完整保留。以下 2026-11-05 及更早段落保留历史参考，冲突以本段及当前源码为准。

2026-11-05质量修复核对：封面页按真实可用高度限制同步歌词预览，正常高竖屏保留180dp封面验收；小窗/大字优先保证控制可达，完整歌词页与连续跟随保留。智能管家按完整版本歌名+歌手+时长找“疑似重复”，未知歌手不成组、默认不选删除；容器格式不等于音质。清理把整批明细送入一次批量确认，确认层在页面之后绘制，取消不删除。语义搜索解析BPM时明确“尚不支持BPM筛选”，现有结果仍是文字匹配，不宣称接通真实节拍分析。见[封面与预览](changes/2026-11-05-28-player-cover-preview-height-budget.md)、[清理](changes/2026-11-05-22-smart-cleanup-safe-batch.md)、[BPM边界](changes/2026-11-05-23-semantic-search-bpm-capability-copy.md)。

2026-11-05 播放页过渡核对：`LibraryShell` 通过 `PlayerExpansionLayout` 连接三种窗口布局的迷你播放条和 `NowPlayingOverlay`。展开/收起使用实际端点、独立封面图层、表面裁剪与同一个无回弹弹簧；正文尺寸固定，不在每帧重排。主壳最多缩小到 96%。顶栏和封面接入统一竖向手势：拖动期间实时更新位置，释放根据距离和速度投影决定回弹/收起，可中途反向；歌词列表和进度控件不接入该关闭手势。减少动态使用 90ms 静止淡变，键盘路径即时切换；两者不进行封面飞行/背景缩放。前置歌词可见性、同步优先、淡底焦点、播放和存储行为保留。参考 commit、实际验证与未打包/未安装范围见[本轮记录](changes/2026-11-05-11-apple-music-player-expansion.md)。本段只更新播放页过渡，不改变下方 AM++ 主题与自适应布局基线。

2026-11-05 最新 AM++ 参考重构：用户明确指定 AM++ 源码/截图并确认 Android/Linux/Windows 三端一起改。`ResonanceTheme` 使用参考灰白/黑灰/玫红角色，保留冰蓝/天气选择；主壳为平整画布。`NowPlayingOverlay` 始终采用白色前景的封面透色背景（64dp 模糊）；宽屏左46%为封面/曲名/平直进度/播放/音量，右54%为歌词或队列，首次直接选择歌词；窄屏上下排列。手机迷你播放器和四项导航分成两个胶囊，导航选中面连续移动；桌面保留响应式 rail/侧栏。歌词稳定版式，当前句清晰白字与淡底细边，周边按距离轻微模糊；手动浏览或减少动态时清晰，焦点仍保留。窄屏封面保留紧凑歌词预览（2026-11-05 回归修正）。`SoftRefinedPlaybackScrubber(flat=true)` 复用松手提交的 seek，原波形默认仍兼容。设置白色分组行/玫红图标，原配置回调、返回、安全区和键盘保留。实现与验证见[本轮记录](changes/2026-11-05-02-am-reference-native-ui.md)；以下历史段落保留当时状态，颜色、结构冲突以本段和当前 Kotlin 为准。AM++ 未提供 Apple Music 全部宿主页面源码；本次独立实现视觉/结构，不复制 GPL 模块/专有资源，现有 Haze 不宣称等同其完整光学折射。

2026-11-04 音量弹窗核对：`NowPlayingOverlay` 的“音量”与“播放设置 · 音量与速度”使用 `FrostedAlertDialog`。该通用封装现在在 `LocalGlassState provides null` 内构建表面及所有内容槽，通过 `resonanceGlass` 静态主题渐变回退隔离主窗口 Haze；宿主页面保留原采样状态。此规则同样覆盖歌曲信息、歌词工具等共用封装的原生窗口。打开不调用音量／倍速／平衡设置回调。回归、Android 包及原手机未连接的验证限制见[独立记录](changes/2026-11-04-15-volume-dialog-window-isolation.md)，跨窗口泄漏已确认，原手机卡死仍需实机复测。

2026-11-04 补修：“我喜欢的音乐”固定入口副标题仅显示 `X 首`，见[数量文案记录](changes/2026-11-04-11-favorites-count-only.md)。音效原生 Dialog 使用独立静态主题底色，不继承宿主播放器的 Haze 采样；最大高度 560dp，预设列表使用剩余高度滚动并保留稳定 key，打开弹窗不调用预设回调。桌面原生语义／渲染回归覆盖打开、选择和关闭；原手机当前断开，跨窗口采样仍是已排除风险而非已证实唯一根因，不能宣称该手机卡死已验收解决，见[音效记录](changes/2026-11-04-10-audio-effect-dialog-window-isolation.md)。

2026-11-04 原生浅色重构核对：已按用户确认的双端方案更新 `ResonanceTheme`、`LibraryShell`、`ToolPage` 与播放器。浅色画布 `#F3F5F8`、文字 `#25303C`、次文字 `#5C6572`、默认强调色 `#A53649`；深色/系统/天气偏好仍生效。浅色主壳使用静态柔和背景，真实封面柔焦用于沉浸播放器。桌面 232dp 侧栏、公共工具栏与三段式播放条固定；手机仍保留合并底座；网格按内容宽度切换 2/3/4 列。 短横屏（高度 <480dp、宽度 ≥480dp）改用 72dp 图标 rail 与 60dp 紧凑播放器，曲库短高标题减少留白；顶部返回经窗口局部 UiBackDispatcher 复用 Android/桌面当前活动返回回调，先退出详情或设置分组。`SettingsSection` 将设置整理为索引及八个分组，原保存/测试/登录回调不变，组内返回先到设置索引，教程按目标进入分组。主导航、曲库标签/详情、设置分组及播放器分栏统一 `ContinuousPageTransition`：280ms、12dp、固定尺寸、新旧真实页面同时在场，反向复用未退场实例；旧页禁止交互/隐藏语义，键盘与减少动态即时。普通教程保留播放条，快速引导仍隐藏底座。详见[本次记录](changes/2026-11-04-06-native-light-ui-and-continuous-navigation.md)、[原生覆盖映射](../design-system/resonance/proposals/2026-11-04-light-glass/NATIVE-IMPLEMENTATION.md)与[现行设计规范](../DESIGN.md)。当前切页动效见上方 2026-11-29 核对。

2026-11-04 原型动效核对：候选HTML原型的主导航、曲库标签和详情采用新旧内容同时在场的280ms / 12px转场，CSS transition接续当前值；固定导航与播放条节点保持，图标标记按名称缓存。返回尚在退场的页面时保留输入与滚动，旧层退场后回收；键盘和减少动态即时。仅原型变化，不改变下述原生动效。见[连续转场记录](changes/2026-11-04-05-continuous-prototype-navigation.md)，[初版入场实现](changes/2026-11-04-04-prototype-page-transitions.md)保留作历史。


2026-11-04 预览运行补充：Linux 可运行 `bash design-system/resonance/proposals/2026-11-04-light-glass/start-preview.sh`，通过独立 systemd 用户服务提供 127.0.0.1:8765 预览，避免依赖工具命令会话。非开机自启动，停止命令及限制见[记录](changes/2026-11-04-03-persistent-ui-preview-service.md)。


2026-11-04 设计提案核对：新增[双端浅色 UI 方案](../design-system/resonance/proposals/2026-11-04-light-glass/PLAN.md)、[78个页面/关键状态覆盖表](../design-system/resonance/proposals/2026-11-04-light-glass/COVERAGE.md)与[HTML原型](../design-system/resonance/proposals/2026-11-04-light-glass/index.html)。包含156张桌面/手机浏览器截图、播放器与歌词动效演示。该阶段尚未改变 Kotlin；用户随后确认，现已落地原生设置分组及共享主题，见本节顶部当前基线。LibraryDestination 不新增八个业务路由，分组由 SettingsScreen 内部管理。原型使用虚构数据，验证结果及限制见[独立记录](changes/2026-11-04-02-light-ui-proposal-and-html-prototype.md)。


### 使用教程（入口核对2026-11-05，进度格式沿用2026-10-16）

`App` 加载 `PlatformServices.loadTutorialProgress` 后，在曲库初始加载完成时首次提示快速了解、跟着操作或跳过。选择后持久记住，不按普通版本更新重弹；旧安装没有教程键时在首次升级启动显示一次。设置索引下方“帮助”组提供“使用教程”，窄屏需滚动到该入口；`LibraryDestination.Tutorial` 属于工具子页，支持四页快速介绍、七章图文/操作教学和常见问题。

`TutorialController` 导航到实际页面；`tutorialTarget` 记录控件窗口坐标并通过 BringIntoView 定位，图层入场完成后刷新实际坐标；`TutorialCoach` 绘制透空高亮及可收起/滚动说明，暂停按钮固定在顶部，实际控件仍接收点击。普通教程目录保留迷你播放器；快速浏览隐藏迷你播放器与手机底栏。导入、当前歌曲、收藏、歌单和配置按实际状态判断；播放器展开、歌词/队列等按实际事件推进。缺少歌曲先回曲库，错误事件不推进；完成、跳过分别保存，暂停后继续原步。系统选择器、登录弹窗仍由原平台处理。

内容与示意内置，无新增联网/权限。教程不会主动登录、扫描、下载、删除或发送付费请求；推荐清理、真实删除、AI/语音收费和上传在相关章节说明，危险操作只阅读。进度键 `tutorial.progress.v1` 存 Android `resonance_ui_state` / Windows 原子 `ui-state.properties`，不含音乐/凭据，不进入歌单文件；Windows 沿用同步锁、原子写和备份，Android 检查 commit，UI 经 PersistenceQueue 顺序保存。回归入口为 `TutorialProgressTest` 与 Android `TutorialNavigationTest`。

LibraryShell（2026-11-03）：<720 dp 底栏、720–1099 rail、>=1100 侧栏。主导航为音乐库、音乐助手、一起听、工具；一起听返回音乐库，不再归为工具子页；本地搜索在曲库右上角。新增 Tasks / Recommendations；紧凑窗口导航与迷你播放器共用一个底座，助手页也保留播放器；聊天只在回复含真实歌曲链接时展示对应附件，不混放每日推荐。MainActivity 显式配置 adjustResize，紧凑底栏与 MiniPlayer 在软键盘（IME）弹起时自动隐藏，避免推飞标题栏与产生底部断层。媒体下载使用标准 Chrome User-Agent 与双向缓冲流规避 QoS 限速，转码启用多线程，歌曲入库后封面与歌词获取并发执行并增加 8 秒超时保护。

首轮原生视觉基线（2026-11-03，后续全应用覆盖与验证见本节补充核对）：按用户认可的 macOS 毛玻璃图片落地，原生设计规范见 [DESIGN.md](../DESIGN.md)，构建及未测试范围见[磨砂 UI 与 APK 记录](changes/2026-11-03-02-frosted-ui-and-release-apk.md)。`FrostedBackdrop` 复用封面缓存，将真实封面柔焦并覆盖受控明暗底色，播放器使用独立 Haze 采样源；无封面使用低饱和种子色。`resonanceGlass` 的 28dp 模糊、透色、细边缘和浅阴影用于主导航、迷你播放器、播放器控制台／歌词／队列、曲库工具栏及工具页容器；行和消息仅用透色底色。浅色画布 `#EFF3F6`、深色 `#182027`，保留原生系统字体和对话框语义色。手机播放器歌曲信息左对齐，封面正面展示；控制台收纳进度／播放／分栏切换，歌词预览高度减为正常字号 112dp。导航弹簧阻尼改为 1，无越位回弹；移除背景粒子、光束和封面倾斜，换歌背景短过渡；减少动效即时切换。助手手机顶栏收为一行，新建直接可用，历史／任务／设置进入更多菜单；工具按任务分组，去掉重复一级入口。首轮按当时用户要求未运行测试、未安装设备、未做帧率或视觉截图验收；后续全应用覆盖补修已执行定向回归与离屏截图，见本节补充核对，仍不能替代真机验收。

2026-11-04 布局交付核对：按[确认图](../design-system/resonance/mockups/2026-11-03-approved-macos-mobile.png)移除主内容整页玻璃外套；紧凑底座圆角 24dp、外留白 12dp，迷你播放器与四项导航共用采样。曲库为普通标题/圆形操作、48dp 分段选择、76dp 起的推荐横条、我的歌单标题与网格。手机播放器分段开关在顶部、歌词/队列不套面板、信息在正文上方，底部保留控制台。主页面固定尺寸（`using null`），220ms 短位移与淡入淡出；分段选中面 180ms 在布局阶段读位置，保留键盘/减少动效。真实封面背景饱和度 0.35，不修改原图。最终定向桌面 18 项通过；第一版布局 Release 三轮 first 超时率 34.01%→6.08%，warm 33.72%→5.74%，线程等待及层绘制耗时下降，不是稳定 120fps。最终细节包设备复测按用户要求延期，测试 APK 仅构建未执行。见[布局记录](changes/2026-11-03-11-macos-layout-and-navigation-cost.md)。

以下 2026-10-28 UI 与动效描述保留为历史，涉及色板、材质、粒子、透视和阻尼的内容已由上述 2026-11-03 基线替代。曲库标签使用 LibraryTabTransition：单棵 Lazy 树、32dp 定向入场，复用 `SelectionBounceSpec` 弹簧并附带最大约 6dp 的轻微跃起；透明度限制在 0.15～1，避免弹簧超调越界。减少动态效果或键盘输入时立即切换。列表/网格状态提升到切换外，进入页面不自动滚到当前歌曲；DestinationContent 的 SaveableStateHolder 保存离开主导航前的浏览位置。主页面转场在固定、不透明的 Canvas 视口内执行，各页面也绘制 Canvas；常规导航保留既有 `SizeTransform(clip = false)`，页面和详情横移改用共享 `PageSlideSpec` / `DetailSlideSpec`（`Spring.DampingRatioLowBouncy`、`Spring.StiffnessMedium`），恢复可见的越过与回弹；键盘快捷导航即时切换，减少动效使用短淡入淡出，两者均 `using null`。窗口背景随主题同步、系统栏仅在主题变化时更新；Android 维持 `#0B0E14` 窗口背景与透明系统栏。详情仍由 LibraryDetailTransition 处理，键盘输入时不播放详情过渡。完整播放器保持单一 Animatable / 固定尺寸 graphicsLayer 的 280ms drawer 过渡，减少动效时为 120ms 淡入淡出；播放器分栏、封面和迷你播放器切歌另外遵循减少动效偏好。

2026-10-28 UI 核对：参考用户指定的 Mineradio 音乐空间方向，`ResonanceTheme.colors` 使用墨蓝黑画布 `#0B0E14`、冷灰分层表面与高对比浅色适配，保留青绿 / 冰蓝强调色及原生 Sans Serif。`MusicStage.kt` 集中实现光场、64 个确定性环境粒子、静态封面透视和悬浮播放台；没有移植参考的 JS/CSS 或图片资源。`AlbumVisuals.kt` 从既有 ArtworkMemoryCache 加载封面，后台采样 8×8 网格、忽略透明/近黑/低饱和像素，生成左右双色氛围，切歌以 220ms 过渡；无可用颜色时使用确定性种子配色。缺失封面使用原生太阳/等高线插画 `GenerativeAlbumSleeve`。粒子和播放波浪共用 `rememberPlaybackVisualPhase`，只在绘制阶段读取相位，播放且前台且未减少动效时运动，暂停/后台/减少动效会取消动画并保留相位；不是音频频谱。`GallerySurfaces.kt` 当前管理 14dp 卡片圆角与缓存投影，无实体木架；播放器主封面为 10dp 圆角、静态 Y -5° / Z -1.2° 透视。播放主键为主题反差的单色盘面。曲库保留短下划线标签；播放器分栏使用图标和分段底座，选中底块按共享弹簧移动，键盘/减少动效即时定位。两者保留选中语义、48dp 高度及键盘焦点。窄屏曲库保留搜索、任务、更多菜单及教程新建按钮。空曲库使用封面叠层插画和“搜索歌曲 / 导入音乐 / 新建歌单”三级入口，短横屏隐藏插画以保证操作可达。

`NowPlayingOverlay` 在宽屏（>=720dp 或宽高比 >1.35）且非紧凑高度时使用左侧封面/歌曲信息、右侧大字歌词或队列、底部最多 820dp 悬浮控制台；封面页的当前歌词最大 36sp，歌词列表使用 24sp 舞台字阶，译文独立显示。手机继续纵向布局，正常字号时封面预览当前歌词为 22sp / 30sp 行高，邻行减弱；大字号紧凑布局隐藏邻行。短横屏保留紧凑分栏；窗口低于 560dp，或字号大于 1.2 且高度不足 840dp 时优先让主控制可达。歌曲信息入口为「播放选项 → 歌曲与来源」，所有布局的音量/变速/音效/音量平衡统一通过「播放选项 → 播放设置 · 音量与速度」可达。主播放键仍使用 120ms / 0.98 按压反馈，减少动效或键盘输入时不缩放/位移。Material Slider 保留至少 48dp 交互与手柄测量容器；播放进度波浪现在以 3600ms 相位缓慢流动，在手柄和两端收束为中心线，复用 Path 并只在绘制时更新。音量保持线性，拖动保留预览与真实回调，不修改音频处理。品味雷达仍使用 280ms 绘制阶段过渡，减少动效直接显示结果。

工具/设置公共行使用小台面图标，保留焦点/悬停背景与可换行说明。助手紧凑窗口将标题与操作分为两行，操作使用 FlowRow 随宽度换行；标题限定单行，模型信息可省略。空会话改为封面标识、三张示例卡和“今天想听点什么？”欢迎页，输入台合并为独立圆角表面；隐藏原 Token 用量横条，不改变内部统计。示例只填写草稿，不自动发送请求，消息和发送操作沿用原回调。桌面原生渲染与交互回归见 `DT/ui/UiVisualContractTest`：14 项包含封面取色、空曲库大字号操作、波浪停动与 seek 回调、主题对比、播放器布局以及截图/动效产物生成；60 张截图和 360 帧离屏动效不代表设备帧率。最新包真机 25 项核心回归及四组共 12 次播放器执行均通过，28 张新版内容截图在忽略的 `build/stage-refinement-2026-10-28/device-stage/`，见[最新真机记录](changes/2026-10-28-06-device-motion-diagnostics-and-regression.md)。`MusicStageFrameMetricsTest` 使用真实窗口帧指标，约 8 秒 player/navigation 场景，`metricsWarmup=true` 可先走一次导航再采集。两包三场景各一段，输出 JSON/CSV；按每帧 DEADLINE 判断超时，metrics 回调丢弃不等于掉帧。Debug 总耗时未显示新版更快，首次及预热路径仍有尖峰，需非 Debug 与调用栈证据继续定位。

2026-11-03 前轮材质（由下文最新布局核对替代）：当时所有 `DestinationContent` 页面共用磨砂外层，主壳背景降低遮罩，推荐／任务／歌源／存储／搜索等中性列表表面透色；智能管理／品味雷达移除整页实色。`LocalGlassState` 提升到 App 级并由 LibraryShell 绘制采样源，`FrostedAlertDialog` 保留 Material 弹窗行为；自定义队列／截图核对／分享弹窗同样接入材质。列表不逐行增加背景模糊。当前歌词与封面预览共用 `LyricFocus.kt`，Notice 文字、淡底与细边只影响绘制，不改变行高；返回当前播放按钮使用 onPrimary。见 [全应用材质](changes/2026-11-03-09-app-wide-frosted-material.md) 和 [歌词焦点](changes/2026-11-03-10-restore-lyric-focus.md)。

2026-11-05核对：`PlaylistGrid` 首个跨列入口为收藏；每日推荐卡仅在已开启推荐或教程步骤进行中显示，保留教程锚点。关闭且无教程步骤时不显示卡片；教程中的关闭卡进入设置，开启卡打开 RecommendationsScreen。不能继续按旧“未开启时始终显示首张卡”的测试假设验收。普通歌单保留原顺序、虚拟化与打开回调，封面增加静态透视。持久每日歌单按 DAILY_PLAYLIST_ID 去重。MusicTasksScreen 汇总最近100个音乐处理步骤，支持取消和媒体步骤重试；聊天/删除工具不自动重放。

专辑封面：AlbumCoverRepository 优先QQ音乐目录并回退MetadataEnricher的iTunes/酷狗公开目录源，严格验证歌名/歌手，再按专辑缓存；新 B 站音频自动匹配，未命中保留视频图。播放菜单单首强制匹配/自定义；任务页按 videoOrigins 批量处理既有下载，customCovers 标记保护手选封面。库覆盖值用于显示，既有音频不会因此重编码。

AlbumArtwork 通过 ArtworkMemoryCache：40 项且总像素约 800 万、3 并发、同路径 single-flight、不缓存失败；修订号触发现有图片重载并阻止清空前旧任务回写。两端解码约 768 像素。Android 缩略图异常/空继续从映射音频 URI 取内嵌封面，回退不能被外层异常短路。

长图区域解码到宽<=1600、每片高约1800、重叠120，最多40片/30 MB；原图像素有限制，超限明确分批，不静默丢末尾。Windows ImageReader、Android BitmapRegionDecoder 不先加载完整超长图。

Windows FloatingLyricsHost → 透明置顶 Compose Window；拖动、字号、自适应高度、锁定/关闭，JNA 点击穿透；主设置解锁。主窗隐藏仍托盘运行，完全退出停止。Android PlaybackService 拥有 WindowManager TYPE_APPLICATION_OVERLAY，250 ms 按原生毫秒位置选行，不依赖未准备好的元数据时长；后台切歌自己查本地/LRCLIB及已有译文，不自动付费翻译。锁定 NOT_TOUCHABLE，拖动限制屏内并保存位置。系统强停/进程终止后需恢复播放。

ResonanceTheme/WeatherAppearance/AppearanceStorage 管理主题、天气和减少动效；前台/动效偏好控制环境背景。既有定位、城市搜索和天气缓存链不由本轮新功能替换。

<a id="build"></a>

## 12. 构建、测试与发布

2026-12-18 0.7.1 / 71 发布核对：基于 `c4883f4` 构建三端产物并发布至 [GitHub v0.7.1](https://github.com/Leonard-china/Resonance/releases/tag/v0.7.1)（Android 沿用正式证书，Linux 生成便携包与 DEB，Windows 由 `release-windows.yml` 生成 EXE），未修改本机桌面安装，官网容器停机未推官网；详情与实际 SHA-256 见[本次发布记录](changes/2026-12-18-01-publish-0.7.1-github-release.md)。

2026-11-21 发布与本机安装核对。0.7.0 / 70 按用户确认的当前工作区功能集构建，Android 正式签名沿用旧证书，Windows 与 Linux 提供原生安装包。本机桌面入口已切换到 ~/.local/opt/resonance/0.7.0，原 0.6.12 安装保留。源码、产物校验与渠道验收见[本次发布记录](changes/2026-11-21-07-publish-0.7.0-and-update-desktop.md)。

### 12.1 环境与配置

推荐复用 CI 的 JDK 17；`scripts/build.ps1` 可选择 17–21。Gradle 使用 Wrapper，不要依赖全局 Gradle。Android SDK 需要 platform 36、Build Tools 36.0.0、platform-tools；设备测试还需要已连接的设备/模拟器。首次构建需要访问 Maven/Google/Gradle 仓库。

Windows 播放、转码、响度集成测试和打包需要可执行 FFmpeg。用 `RESONANCE_FFMPEG` 指向实际 `ffmpeg.exe`；打包任务复制到桌面应用资源，文件不存在时构建明确失败。2026-11-03 核对：桌面运行时与 Gradle 资源查找已移除作者 D 盘回退路径；Windows 打包可从 RESONANCE_FFMPEG 或 PATH 查找，Linux 使用系统 ffmpeg。GUI 桌面运行需要图形环境和音频设备；构建 EXE/MSI 还依赖本机 Java 打包工具链可用。

```powershell
# 示例路径必须换成开发机真实目录，不要提交本机配置或密钥。
$env:JAVA_HOME = 'D:\Tools\jdk-17'
$env:ANDROID_HOME = 'D:\Tools\AndroidSdk'
$env:GRADLE_USER_HOME = 'D:\Caches\Gradle'
$env:RESONANCE_FFMPEG = 'D:\Tools\ffmpeg\bin\ffmpeg.exe'
```

桌面隔离调试需同时设置 `RESONANCE_DATA` 和 `RESONANCE_LIBRARY`，指向项目下独立测试目录，再运行应用；勿用真实音乐库测试删除。FFmpeg 运行时定位顺序为系统属性 `resonance.ffmpeg`、环境变量、Compose/jpackage 资源、PATH；Windows 名为 `ffmpeg.exe`，Linux 名为 `ffmpeg`，播放／响度／转换共用定位器。Windows 打包复制 RESONANCE_FFMPEG 或 PATH 的二进制；Linux 包通过 jpackage --linux-package-deps 声明 ffmpeg，不复制发行版动态链接程序。

Android Release 配置读取未提交的 `keystore.properties`，示例在 [keystore.properties.example](../keystore.properties.example)。有配置时启用 v1 和 v2 签名；无配置时不能把 Release 输出当成可分发且已校验的正式签名 APK。Debug applicationId 为 `com.resonance.player.debug`，正式包为 `com.resonance.player`，可并存。

2026-11-22 签名核对。用同包名、不同证书签名的本机测试包和正式发布包，Android 会拒绝相互覆盖。给指定设备准备覆盖包时，先核对该设备已安装 APK 的包名、版本号与签名证书。本机 0.7.0 测试签名的覆盖包单独交付，见[手机覆盖包记录](changes/2026-11-22-01-android-phone-signature-update.md)。

2026-11-22 签名规则。凡用于覆盖 `com.resonance.player` 的开发包与发布包，均使用现有正式证书。Android Studio 调试与 CI 继续使用独立包名 `com.resonance.player.debug`。从正式配置构建后，使用 Python 3 与 SDK Build Tools 36.0.0 验证将要交付的实际 APK。设置 `ANDROID_HOME` 或通过 `--sdk` 指定 SDK，Windows 可用 `python`。

```bash
python3 scripts/verify-android-release.py <实际APK> --version <版本>
```

[脚本](../scripts/verify-android-release.py)要求唯一签名者、固定正式证书 SHA-256、正式包名、关闭调试及 16 KiB 对齐。发布清单生成前自动执行该检查，手动交付和上传时直接执行。缺少正式签名配置时只使用独立 Debug 包做本机测试。见[统一签名记录](changes/2026-11-22-02-enforce-android-release-signing.md)。

### 12.2 常用命令

从仓库根目录 PowerShell 执行，按本次任务选择必要命令；本轮实际结果见独立验证记录。

```powershell
# 桌面开发运行
.\gradlew.bat :composeApp:run --no-configuration-cache

# 桌面测试，包含可在 JVM 运行的 commonTest
.\gradlew.bat :composeApp:desktopTest --no-configuration-cache

# 定点回归示例（使用完整包名）
.\gradlew.bat :composeApp:desktopTest --tests 'com.resonance.player.playback.PlaybackStateStoreTest' --no-configuration-cache

# 两端单元测试、Release Lint、Debug APK；与当前 CI 对齐
.\gradlew.bat :composeApp:allTests :composeApp:lintRelease :composeApp:assembleDebug --no-configuration-cache --console=plain

# Android Release APK（正式发布另验签名）
.\gradlew.bat :composeApp:assembleRelease --no-configuration-cache

# Android 设备测试
.\gradlew.bat :composeApp:connectedDebugAndroidTest --no-configuration-cache

# Windows 完整运行目录、EXE、MSI
.\gradlew.bat :composeApp:createReleaseDistributable :composeApp:packageReleaseExe :composeApp:packageReleaseMsi --no-configuration-cache
```

UTP 依赖或设备发现失败时，不能将错误改写成设备测试通过。若已实际构建对应 debug 与 androidTest APK，可通过 ADB 手动安装并运行相同 runner，并记录具体 APK、设备、命令及输出：

```powershell
.\gradlew.bat :composeApp:assembleDebug :composeApp:assembleDebugAndroidTest --no-configuration-cache
# 将 <版本> 替换为 version.properties 中当前值
adb install -r composeApp/build/outputs/apk/debug/Resonance-<版本>-debug.apk
adb install -r composeApp/build/outputs/apk/androidTest/debug/composeApp-debug-androidTest.apk
adb shell am instrument -w -r com.resonance.player.debug.test/androidx.test.runner.AndroidJUnitRunner
```

`allTests` 不等同于连接设备的 instrumentation；成功构建不等同于设备播放、蓝牙、标签写回、真实大曲库或 UI 通过。部分 FFmpeg/KGG 测试有依赖文件/环境的条件返回，查看实现与报告确认关键场景是否实际运行，不能只看总任务绿色。

### 12.2.1 Linux 桌面版（2026-11-03 核对）

Linux 复用 desktopMain 与原生 Compose/JVM UI，首批构建 x86_64；安装、构建和差异见 [Linux 说明](LINUX.md)，实际验证见 [Linux 记录](changes/2026-11-03-04-linux-desktop-support.md)。现有能力表的 Windows 列所列共享桌面逻辑亦用于 Linux，系统差异以本段为准，不能把 Windows 历史验收当成 Linux 已通过。

- 构建：`scripts/build-linux.sh [deb|rpm|portable]`，默认桌面测试 + 便携 tar.gz + DEB；需要 JDK17–21、SDK36、FFmpeg，DEB 需 fakeroot/dpkg-deb，RPM 需 rpmbuild。Linux nativeDistributions 包含完整 Java 模块；不升版、不发布。打包任务必须在对应系统执行。
- 安装：可使用系统 DEB，或将完整 app image 安装在 `~/.local/opt/resonance/<版本>/` 并创建用户级启动／应用菜单入口；后者不需要管理员权限，也不进入 apt/dpkg。2026-11-03 实际安装及 11 月 4 日首轮浅色 UI 更新保留为历史记录。当前安装以[核心重构记录](changes/2026-11-05-07-application-core-and-desktop-audio-refactor.md)为准；早前 `0.6.6-20261105-am-ui/` 的正常切换见[历史记录](changes/2026-11-05-03-desktop-latest-running-instance.md)。本机本轮 Linux 发布产物为完整便携 tar.gz，不把旧 DEB 改名复用。
- 数据：默认 `${XDG_DATA_HOME:-~/.local/share}/resonance`（仅接受绝对 XDG 路径）；新目录不存在时兼容已有 `~/Resonance`；显式 RESONANCE_DATA 优先。音频仍由 RESONANCE_LIBRARY 或 `~/Music/Resonance` 管理，不迁移、不改同步格式。
- 凭据：DesktopCredentialVault 绑定 library.appDirectory；Windows DPAPI 原前缀兼容，Linux AES-256-GCM 的私有目录为 credentials（0700），key.bin 为 0600；跨进程锁与原子写入保护初建密钥，缺钥／损坏／篡改拒绝解密。它不是系统钥匙串；同用户可读密钥，备份需一并保存。旧明文仍兼容，跨系统凭据需重填。
- 系统能力：NetworkManager/nmcli 查询不计费状态，未知时等待；天气回退手动城市；托盘取决于桌面环境，无托盘时关闭即退出；透明置顶歌词取决于窗口管理器，Linux 锁定不提供鼠标穿透。KGG 需已有匹配数据库，可用 FLYINGMOUSE_KGG_DB_PATH 指定。
- 回归入口：DT/platform/LinuxDesktopSupportTest；保留转换不改源文件、持久化恢复与原生音频回归。

### 12.3 测试定位

2026-11-05测试契约核对：转场像素检查透明混合/裁剪及终态，推荐关闭时卡片隐藏但设置可达；教程先滚动到入口，房间固定顶栏直接点击。`MusicStageFrameMetricsTest` 明确驱动80次进度变化后采集窗口FrameMetrics，不把静止时长换算FPS；只作Debug诊断。`UiVisualContractTest` 保留70场景渲染/尺寸检查，PNG及360帧媒体导出需 `RESONANCE_UI_ARTIFACTS=1`；逐方法隔离避免累计类超时。新增归档回退、离线记录、实际删除失败、偏好写失败和本机确认回归。本次真实结果及边界见[修复验收](audit/2026-11-05/FIX-VALIDATION.md)。

2026-11-05 资源受限验证：在独立进程树上以同版本 Kotlin/Compose CLI 分别完整编译 C/J/D 和 C/J/A（含生成版本源码），随后完整编译/执行共享与桌面测试；打包仍通过 Gradle 资源/Manifest/D8/jpackage 任务，但由临时 init 接入上述完整 class 输出，避免同一服务内再次叠加 Kotlin 编译内存。不能只替换少数 class：能力接口拆分改变默认参数 helper 所属类，所有调用者必须重编译。该方法与普通默认 Gradle 编译区分记录，脚本/日志在本次忽略目录，准确命令及当前结果见[重构记录](changes/2026-11-05-07-application-core-and-desktop-audio-refactor.md)。常规开发命令不变。

| 范围 | 当前测试文件（相对包根） | 关注场景 |
| --- | --- | --- |
| CT / DT | `ApplicationSessionTest`、`ApplicationUseCaseTest`、`PlaybackSessionTest`、`LyricsSessionTest` | 任务清理先于写入关闭、导入屏障、捕获值顺序、最新队列、迟到查词隔离 |
| DT / AT | `audio/DesktopPcmPlayerSessionTest`、`audio/DesktopAudioOutputIntegrationTest`、`ui/DesktopWindowLifecycleTest`、`ApplicationLifecycleDeviceTest` | 零写入/暂停/native 清理、真实 FFmpeg/输出、主窗隐藏与歌词；设备生命周期测试必须显式启用且目标为独立验证包 |
| CT | `PlaybackQueueResolutionTest`、`SelectedPlaylistStateTest`、`PersistenceQueueTest` | 队列范围、失效歌单回退、顺序/合并落盘 |
| CT / DT / AT | `LyricScrollTest`、`ui/LyricsMotionTest`、`LyricsScrollDeviceTest`、`LyricsPreviewMotionDeviceTest` | 居中与双语换行；换句中间帧、稳定行身份／高度、快速反向定位、离屏 seek；手动浏览／返回／自动恢复、换歌与翻译、大字号／窗口及纯文本 |
| DT / AT | `ui/LyricsTranslationControllerTest`、`LyricsTranslationDeviceTest` | 翻译失败提示与重试、原文模式切双语、语言空格、迟到缓存/切歌/换原词/换语言隔离、时间轴与偏移；设备用例需另在连接设备上执行 |
| CT | `CatalogArtworkRematchTest`、`ImportReportMessageTest` | 匹配后的封面回退、实际转换报告 |
| CT | `LibrarySearchIndexTest`、`WeatherPaletteTest`、`conversion/KgmaCipherTest` | 搜索文本/首字母/万首复用、天气码、KGMA 原语 |
| DT | `playback/PlaybackStateStoreTest`、`PlaybackSnapshotTest`、`PlaybackModePersistenceTest` | 快速切歌、旧原生事件、手动设置优先、准备阶段取消、快照与模式 |
| DT | `platform/LibraryPersistenceTest` | 并发 merge/favorite、主文件损坏恢复、设置备份 |
| DT | `audio/PcmGainProcessorTest`、`LoudnessAnalysisTest`、`FfmpegLoudnessIntegrationTest` | 正增益/限幅/渐变/静音、真实整曲响度 |
| DT | `conversion/DesktopManagedMp3ConverterTest`、`KggCipherTest` | 保留输入的转码、KGMA 内 FLAC、KGG 算法/可用数据库 |
| DT | `conversion/KgmaFixtureEncoder`、`KgmaDeviceFixtureTest` | 生成 Android 转换检查用的小型夹具 |
| DT | `lyrics/LrclibLyricsRepositoryTest`、`KrcDecoderTest`、`ai/DeepSeekClientTest` | 多时间戳、LRCLIB 本地服务器/缓存、KRC、AI 文本解析 |
| DT | `enrich/MetadataEnricherTest`、`util/PinyinUtilsTest` | 缺失字段/清理、目录解析、首字母 |
| DT | `sync/PlainSyncPackageTest`、`features/PlaylistArchiveFormatTest` | ZIP 往返、hash/大小/路径、原格式、拒绝旧加密包 |
| DT | `features/MusicAssistantTest`、`MusicJsonStoreTest` | 推荐/拒绝/缓存/预算/工具、备份恢复 |
| DT | `sync/CrossDeviceSyncFixtureTest` | 明文包夹具 |
| AT | `AudioSessionIntegrationTest` | 自定义命令授权、无 Activity 切歌、PCM 单声道、FFmpegKit 整曲与 Android regex |
| AT | `MusicFeaturesIntegrationTest` | MP3标签/封面、缩略图回退、长图、密钥加密、删除 |
| AT | `LibraryNavigationTest` | 300首列表位置、助手/播放底座、卡片与反复开合；2026-11-05实机12项中11通过，未开启推荐卡旧显示断言1失败，详见Android续测 |
| AT | `LibraryDetailTransitionTest` | 浅/深色、推入/返回/快速返回、减少动态效果的中途像素检查 |

测试根目录：[commonTest](../composeApp/src/commonTest/kotlin/com/resonance/player)、[desktopTest](../composeApp/src/desktopTest/kotlin/com/resonance/player)、[androidInstrumentedTest](../composeApp/src/androidInstrumentedTest/kotlin/com/resonance/player)。测试覆盖不等于所有外部接口在线有效；改网络匹配后还需说明是否做了真实服务检查。

### 12.4 构建产物与脚本

2026-11-04 的 0.6.6 发布使用[独立发布说明](RELEASE_NOTES-0.6.6.md)；Android 正式签名、Linux 完整便携包在本机生成，Windows 由下节的手动工作流在 Windows 原生环境生成。交付目录和实际产物哈希、安装与发布结果见[发布记录](changes/2026-11-04-16-release-0.6.6-three-platforms.md)。以下 0.6.5 记录保留为历史结果。

2026-11-04 当前 Android Release 已从歌词／音效弹窗／收藏／新增歌源修复后的源码构建，保持 0.6.5 / 39。独立交付目录为 `build/release-lyrics-sources-2026-11-04/`，APK 159.65 MiB，附实际 SHA-256；签名与前轮 Release 一致，五个内置源资源逐字节匹配当前源码。没有安装手机、构建桌面包或公开发布，不更新旧双端发布校验，见[本次构建记录](changes/2026-11-04-13-lyrics-and-sources-release-apk.md)。

| 位置 | 用途 |
| --- | --- |
| `composeApp/build/outputs/apk/<variant>/Resonance-<版本>-<variant>.apk` | 按版本重命名的 APK |
| `composeApp/build/compose/binaries/main-release/app/` | 完整桌面运行目录；实际子目录以任务输出为准 |
| `composeApp/build/compose/binaries/main-release/exe/Resonance-<版本>.exe` | Windows 安装包 |
| `composeApp/build/compose/binaries/main-release/msi/` | MSI 任务输出 |
| `composeApp/build/compose/binaries/main-release/{deb,rpm,tar}/` | Linux 安装包与完整免安装运行目录压缩包 |
| `composeApp/build/reports/tests/`、`lint-results-release.*` | 自动化测试和 Lint 报告 |
| `release/<版本>/` | release-manifest 收集的 APK、可选 EXE 及 `SHA256SUMS.txt` |

`scripts/build.cmd` 调用 `build.ps1`。脚本默认**不升版**，执行 allTests、lintRelease、assembleRelease、packageReleaseExe 后调用 release-manifest。`-NoBump` 为保留的兼容参数；显式 `-BumpVersion` 或 `-SetVersion x.y.z` 才改版本。Gradle 也有显式 `:composeApp:bumpVersion`，不要把它附加到普通构建。

`generateAppVersion` 从 `version.properties` 生成 `composeApp/build/generated/version/commonMain/.../BuildVersion.kt` 中 `APP_VERSION`；不要编辑生成物或在 UI 另写版本常量。

`scripts/release-manifest.ps1` 先要求 Release APK，复制 APK 和已存在的对应 EXE、计算哈希，然后更新 `docs/RELEASE_NOTES-<版本>.md` 的 `GENERATED-CHECKSUMS` 区域。因此发布前必须先准备该文件；脚本不会核实 EXE 是否由本次源码重建，也不自动收集 MSI/Portable ZIP，需人工核对范围。

Windows 必须完整分发应用/runtime/resources；只复制运行目录中的 `Resonance.exe` 不能代替完整包。`scripts/generate_icons.py` 管理图标派生，改品牌图时同时核对 Android 资源、桌面 ICO/PNG 与打包设置。

### MuMu 原生宣传片（2026-10-29 核对）

`androidDebug/PromoCaptureActivity` 是不导出的 Debug 拍摄/测试宿主，固定竖屏、沉浸显示并接收模拟输入设备变化，Release 不包含。`PromoCaptureDeviceTest` 仅在 `capturePromo=true` 时录制生产 `NowPlayingOverlay` 的交互故事；测试状态、曲目、歌词和程序绘制的封面均为原创演示数据，无用户文件和收费请求。`scripts/promo/capture.py` 显式选择 MuMu 序列号，收集 screenrecord 原片和单调时钟剪辑标记；临时旋转设置结束后恢复。`produce.py` 生成独立原创配乐与横竖版排版，输出 40 秒 H.264/AAC；`verify.py` 全片解码并核对分辨率、帧率、声轨与截图联系表。产物在忽略目录 `output/promo/`，命令见 [制作说明](../scripts/promo/README.md)，验证边界见 [宣传片记录](changes/2026-10-29-03-native-mumu-promo-film.md)。录屏基于测试驱动的播放状态，不代表本次验证了音频解码或 Windows 实机。

### 12.5 CI 与发布顺序

2026-11-04 新增 [release-windows.yml](../.github/workflows/release-windows.yml)：手动传入 `source_ref`，在 Windows 2025 使用 JDK17／SDK36／WiX3，运行桌面回归并构建 EXE。FFmpeg 从实际包目录定位，不能复制 Chocolatey shim；打包后比较资源哈希、在隔离目录启动，上传 `windows-release-<版本>` 与测试／启动日志。该流程只产生产物，不直接创建公开 Release；必须核实运行成功、源码与最终产物校验后再发布，不上传 Android 私钥。

[verify.yml](../.github/workflows/verify.yml) 在 main push / PR 上用 Windows runner、JDK 17、SDK 36、Chocolatey FFmpeg，运行 allTests / lintRelease / assembleDebug；无论成功失败都尝试上传报告，保留 14 天。它不发布 Release、不替代真实设备回归，也不校验变更文档规则。

发布流程：确认任务范围和回归 → 显式设置版本 → 新增带日期/重点的版本说明及各项变更链接 → 构建两端产物 → 校验签名及完整运行目录 → 执行 `scripts/release-manifest.ps1` → 核对哈希/产物/说明一致 → 在用户授权的发布流程中上传。文档、代码和版本号存在不代表已经完成最后一步。

<a id="assistant"></a>

## 13. AI 工具、截图和每日推荐

### 连接与执行权限

2026-11-28 AI 助手可靠性与交互核对：`AiConnectionEditor` 改为「保存并启用」一步激活且支持 Key 清洗与显隐切换，测试连接成功后自动保存启用并内联反馈；`JvmMusicAssistant.resolveConnection` 及平台 `loadDeepSeekConfig` 在主服务商未配置时自动回退首个已配置连接；`MusicFeatureCodec` 单字段解密失败降级为空串；`MusicAiClient` 新增 SSE 流式输出 `streamComplete`、DashScope Qwen3 显式传 `enable_thinking: false` 与结构化错误提示；对话合并为单一首条 `system` 消息并兼容空工具参数与 `null` 内容；助手页支持流式气泡、停止生成、复制与失败一键重试，并新增 `set_play_mode`、`add_to_queue`、`set_sleep_timer`、`set_audio_effect` 工具。详见[2026-11-28 记录](changes/2026-11-28-01-headset-playback-mode-and-ai-fixes.md)。

设置支持千问、DeepSeek、豆包、自定义 HTTPS /chat/completions；文本与视觉独立 provider。千问默认视觉模型是建议值，豆包需用户填实际模型/接入点。账户可用模型以供应商为准；通用兼容客户端不等于实现每家专属 SDK。

DeepSeek 文本可配千问/豆包视觉；未配置视觉则提示，不把图传给纯文本。文本管理模型必须支持 tool_calls。Agent 权限为真实音乐工具，无任意 shell、电脑桌面或其他软件控制；截图/标题/歌词/工具结果只作数据，不能授权删除。

| 工具 | 行为 |
| --- | --- |
| search_library / list_playlists | 搜索真实歌曲 ID、读取歌单/成员；输出去除本地路径 |
| create_playlist / rename_playlist / delete_playlist | 自建歌单管理；删歌单保留音频 |
| add_to_playlist / remove_from_playlist | 成员关系 |
| favorite_tracks | 设置/取消收藏 |
| update_metadata | 曲库标题/歌手/专辑/封面；AI 封面只接受 B 站 HTTPS 图片 |
| delete_tracks | 仅明确执行意图可提出具体音频删除提案；awaiting_user_confirmation不代表已删。本机确认后才调用删除，逐项报告 |
| find_and_download / search_bilibili / import_bilibili | 本地优先、原版候选、指定视频下载与自定义信息 |

2026-11-05删除门禁核对：询问/解释/否定/只删歌单不授予音频删除。`AudioDeletionRequest` 仅保存在内存，含随机ID、最多300首曲目及sourceURI快照、会话、创建时间；`confirmAudioDeletion` 在10分钟内单次消费并复核当前会话与来源。新消息/新建/切换/清除对话使旧提案失效。本机弹窗展示具体歌名与文件名，确认不发模型请求，取消不删；不声称识别同一路径被外部替换的字节。见[助手删除确认](changes/2026-11-05-21-assistant-local-audio-delete-confirmation.md)。

工具调用已取消 16 轮/步骤限制，单轮最多 20 个工具。2026-11-05 核对：`AssistantToolSession` 保留最近四个完整调用组（约 24K 字符）和完成动作概要，同任务同参数复用结果，连续六轮无新成功操作本地暂停；持续推进的任务无总轮数上限。长结果保持有效 JSON，歌单成员分页查询，源搜索 ID 保留至本次任务结束。无效 ID/工具报错，不伪称完成；否定删除、只删歌单等有回归。音乐任务可取消，已完成入库保留。MusicTaskEntry 可带 parentId，任务页按操作分组并汇总截图导入逐首进度；免费失败媒体步骤可批量重试，收费歌词仍单独确认。

### B 站链路

手动：链接/BV/短链接/分 P → metadata → 编辑歌名/歌手/专辑/封面/目标歌单 → DASH音轨或单段 fallback → staging保留兼容音轨（默认）或转 MP3 → 原生入库/关系。自动按 SongRequest 完成相同链路。来源 bvid:cid 去重。

candidateScore 要求标题命中、偏好歌手/官方/原版；自动候选硬过滤 MV/现场/live/翻唱/cover/伴奏/混音/变速/合集等非目标版本，支持设置UID范围。无可信候选就报告失败，不随便替换；规则不保证真伪。B 站需要官方登录/验证时显示错误，支持扫码登录（全端通用）或 Android 网页快捷登录（WebView 自动捕获 CookieManager 凭据），亦可手动粘贴 Cookie。

### 截图流水线与缓存

2026-10-17：截图识别由 `screenshotRecognition` 独立选择，旧配置默认 `LocalOcr`，原 `visionProvider` 和 API 配置保留。`PaddleScreenshotOcr` 使用 ONNX Runtime（Android 1.23.2 / Windows 1.20.0） CPU、内置 PP-OCRv5 移动版检测/识别及字典，Android assets / Windows classpath 分别由 `androidScreenshotOcr` / `desktopScreenshotOcr` 接入；无 Python/外部模型服务。逐片解码、单行推理、2 个推理线程，任务结束/错误/取消均关闭会话与张量；不会自动退回云端。`ScreenshotPlaylistParser` 按坐标整理水平歌名/歌手行、过滤界面文字并跨片去重，复杂排版与旋转照片不保证识别。模型来源、校验和、Apache-2.0 许可和复现方式见 `composeApp/src/ocrModels/README.md`。

本地识别结果与云端识别结果共用后续导入。`ocr-v2` 缓存键包含后端版本/云端连接、用户备注与图片摘要；切换后端不会复用旧 API 结果。本地识图不要求 Key、不调用 `ask`、不占用云端 Token 预算；只有 `CloudApi` 才发送图片至所选视觉服务。截图图片仍受 40 片/30 MB 上限约束。

`SongIdentityResolver` 检测末尾省略号，结合本地完整曲名、QQ音乐/iTunes公开目录，必要时结合有歌手证据和书名号等明确边界的 B 站标题核对；多候选/无证据报告未完成，不生成缺失文字。确认结果进入 `VideoImportRequest`，两端新 MP3 标签与曲库使用同一完整信息。没有批量修改历史曲库；重新导入已存在同一视频时，仅修正原截断曲库覆盖值/歌单快照，不重编码旧音频。

图片选择 → 区域分片 → 后端/备注/内容 hash 查 OCR 缓存 → 本地 OCR 布局整理或视觉 API 返回歌单名/歌名/歌手 JSON → 重叠去重 → 确定 ID 截图歌单 → 本地匹配 → B 站搜索/下载 → 逐曲保存。单歌单最多300首，一次20歌单，错误列出具体歌曲。当前先生成 ScreenshotImportDraft，允许批量勾选并编辑歌单名、歌名、歌手与专辑，确认后才创建歌单和导入；取消不下载。草稿仅在内存，重启后重新识别，OCR 缓存仍可复用。

固定 SYSTEM/工具 schema、稳定排序库摘要在消息前缀，聊天在后；摘要按歌手/歌名去重并含最多120首、歌手统计和歌单，工具可搜索大库。支持多会话隔离管理（最多持久化 30 个会话），首条消息自动截取前 20 字生成会话标题，各会话聊天独立落盘；请求严格仅取当前会话最近 16 条上下文，切换或新建会话 0 Token 消耗，彻底避免跨话题 Prompt 膨胀。消息气泡清晰标注回复模型（如 `回复自 通义千问 (qwen3-vl-flash)`），API 设置页提供常用主流模型 Chip 预选与一键恢复默认地址/模型按钮。OCR/翻译持久缓存避免重复成本。

按 YearMonth 累计输入/缓存命中/输出 Token（用于助手底部用量统计参考）。已取消所有 Token 使用量与预算上限限制，请求不再因预算超出拦截。云端缓存时效由供应商控制，不承诺隔天命中，也不付费发心跳保活。

### 推荐生命周期

2026-11-03 推荐播放核对：`RecommendationsScreen` → `MusicFeatureController.playRecommendation` → `onPlay(track, queue)` → `App.startTrack`，按当前推荐批次的 ID 顺序传递队列，上一首／下一首只在该队列的有效音频中切换。恢复下载时直接使用返回的新 Track，不等待 Compose 重组后的曲库回传；较旧恢复请求取消或迟到时不抢播。历史推荐页仍显式传入曲库队列。

2026-11-05 核对：`recommendationLastAttemptAt` 在尝试前持久化，失败也按配置间隔冷却，手动刷新可立即重试。旧启用配置升级从当前时间进入冷却。月度 `usage.<month>.byOperation` 记录尝试／未返回用量失败及已知用量，字符诊断不是 token 估算；旧月度总量兼容。

默认关闭，1–168小时/1–30首；前台到期生成或允许后台。recommendationsUnmeteredOnly 缺省 false，可限制自动下载仅在系统判定的不计费网络；设置显示预计到期和等待状态，手动更新仍会立即联网。Android WorkManager 受节电/网络调度限制，下载有 dataSync 前台通知；Windows 托盘每分钟检查，完全退出后不运行。

2026-10-28工作区：每日推荐未听保护。自动推荐检查到期时，若当前批次推荐歌曲中存在未听过（播放时长与播放次数为 0、且无点赞/评论反馈）的歌曲，即使已达到设定的间隔时间，自动推荐亦不进行更换，完整保留上批推荐等待用户收听；设置中状态提示「本批推荐尚有歌曲未听过，保留不换」。手动点击「更新推荐」仍可强制换批。

2026-10-17工作区：默认使用歌源候选，可显式选AI；按已保存曲库/歌手分布/收藏/拒绝理由找真实候选，临时推荐不作为偏好，按歌曲身份去重并过滤已有/拒绝/冷却期内歌曲后下载。独立历史默认7天不重复；理由引用真实保存歌曲，不采用模型自由生成的数量/风格结论。至少一首成功才提交新批；总失败保留旧批/时间。每首音频入库立即写 recommendationPending（在封面/歌词后处理前），中断待提交音频在下次成功批统一处理。

新批成功时，未收藏且未在自建歌单的旧曲仅在托管音乐目录且无共享文件引用时物理删除；当前播放延后。保护按当前收藏/成员关系判断，取消收藏并移出歌单后不永久保护；retained 兼容记录不是清理依据。

推荐卡片的“踩”只记录偏好、不删文件；歌曲信息中的“不喜欢并删除”仍立即取消收藏、删音频、移出所有歌单，即使先前保存也执行；可选原因弹窗/跳过。删除失败显示实际错误。原因参与下次推荐，不自动封禁整位歌手。

<a id="gaps"></a>

## 14. 任务定位与已知限制

| 任务 | 先读 | 回归/检查 |
| --- | --- | --- |
| 应用退出/设置写入/统计页面等待 | ApplicationTasks、ApplicationLifetime、ApplicationPreferences、PersistenceQueue、ListeningStatsRepository、ListeningStatsState | ApplicationSessionTest、ApplicationUseCaseTest、PersistenceQueueTest、ListeningStatsRepositoryTest |
| 桌面音频高 CPU/暂停/设备卡住 | DesktopPcmPlayer、DesktopAudioBackend、DesktopAudioPlayer | DesktopPcmPlayerSessionTest、DesktopAudioOutputIntegrationTest，实际设备/CPU另验 |
| 音量、快速切歌竞争 | PlaybackSession、PlaybackStateStore、PlaybackService、平台响度 | PlaybackSessionTest、PlaybackStateStoreTest、AudioSessionIntegrationTest |
| 每日推荐播放错位／切歌跳出批次 | MusicTasksScreen.RecommendationsScreen、MusicFeatureController.playRecommendation、PlaybackSession / resolveTrackPlaybackQueue、PlaybackStateStore | RecommendationPlaybackTest、PlaybackQueueResolutionTest、PlaybackStateStoreTest；Android 真实播放需设备另验 |
| 双人一起听/邀请/临时音频/同步 | ListenTogetherService、TogetherScreen、TogetherRoomComponents、TogetherPlaybackBinding、JvmListenTogetherService、TogetherTransport、两端 PlatformServices | ListenTogetherTest、TogetherConnectionDeviceTest、TogetherDeviceBridgeTest、TogetherUiDeviceTest；先读第 7.1 节与 2026-10-30 规划 |
| 桌面选文件/拖入导入 | Main、DesktopMusicDrop、DesktopPlatformServices.importSelectedMusic、DesktopMusicScanner、LibraryImportUseCase | DesktopMusicImportTest、DesktopManagedMp3ConverterTest；Linux/Windows 原生文件管理器分别验收，Copy 语义/中文路径/重复目录/取消/源文件保留 |
| 转换慢/取消 | ImportControl、Scanner/scanDocumentTree、两端 FFmpeg | DesktopManagedMp3ConverterTest，源文件/staging/阶段 |
| 列表封面 | DynamicArtwork、audioArtwork、ArtworkMemoryCache、SyncArtwork | MusicFeaturesIntegrationTest、CatalogArtworkRematchTest |
| 切标签/播放器掉帧 | LibraryShell、NowPlayingOverlay、MusicStage、AlbumVisuals、LibraryTabTransition、LibraryDetailTransition、FluidAmbientCanvas | UiVisualContractTest / LibraryNavigationTest / LibraryDetailTransitionTest；MusicStageFrameMetricsTest 支持 player/navigation 和 metricsWarmup 诊断，已取得两包配对样本，尚无 Release 性能结论 |
| 首次教程/学习进度/操作定位 | TutorialCatalog、TutorialController、TutorialScreens、TutorialProgressCodec、App | TutorialProgressTest / TutorialNavigationTest；首次跳过、跨启动继续、透空点击与滚动目标 |
| 包格式/FLAC | PlainSyncPackage、平台导入 | PlainSyncPackageTest、PlaylistArchiveFormatTest |
| 打开导出选项卡死／大歌单选择 | SyncScreen、App.syncAction、SyncPackageDialog、FrostedAlertDialog | SyncPackageDialogTest、SyncPackageDialogDeviceTest；原生窗口 Haze 隔离、末尾歌单可达、打开／取消不导出；实际 ZIP 使用上一行回归 |
| 导出命名／保存位置提示／打开目录 | App.syncInProgress/syncResult、SyncPackageNaming、SyncPackageFeedback、SyncReport.exportedPackage、AndroidExportLocation、平台 openExportLocation | SyncPackageNamingTest、SyncPackageFeedbackTest、SyncPackageFeedbackDeviceTest、AndroidExportLocationTest；命名／重名、处理状态、失败回退、目录 URI 及窗口隔离 |
| B 站412/匹配错误 | BilibiliClient.json/inspect/search/candidateScore | 官方验证/网络/Cookie，MusicAssistantTest |
| AI工具/截图/预算 | JvmMusicAssistant、MusicAiClient、AssistantImages、Codec、ocr/*、SongIdentityResolver | MusicAssistantTest、ScreenshotOcrTest、LocalScreenshotOcrTest、MusicFeaturesIntegrationTest |
| 推荐误删/清理失败 | recommendInternal/pending、原生 delete/activeMusicId | rollover/failure/current-playing/dislike 回归 |
| 翻译/时间轴/音频识别 | ParaformerLyricsClient、AudioLyricAlignment、GeneratedLyricsStore、原生positionMs | AudioLyricAlignmentTest / MusicAssistantTest / FloatingLyricsTest |
| 任务重试/中断 | MusicTaskJournal、JvmMusicAssistant.step/retryTask | 持久恢复、封面重试、推荐pending取消回归 |
| 后台歌词/桌面黑框 | PlaybackService/AndroidLyricsOverlay、App(mainWindow)、DesktopFloatingLyrics/Main | FloatingLyricsTest、DesktopWindowLifecycleTest（真实图形会话显式开启）；主窗隐藏/更新/锁定/关闭/重开、持久化与实屏分开验收 |
| 数据恢复/旧值覆盖 | PersistenceQueue、Store锁、AtomicPropertiesFile、MusicJsonStore | PersistenceQueueTest、LibraryPersistenceTest、MusicJsonStoreTest |
| 补全未命中 | MetadataEnricher、当前模型/公共源 | MetadataEnricherTest；未命中无常驻横幅 |
| 构建/签名/FFmpeg/Linux | Gradle、version.properties、scripts/build-linux.sh、DesktopPaths、DesktopCredentialVault、FfmpegExecutable、CI | SDK/JDK/实际二进制/LinuxDesktopSupportTest/不自动升版 |
| 官网/论坛/下载发布/订阅 | website/README.md、app.py、releases.py、mailing.py | website/tests/test_site.py；桌面/手机浏览器；Ubuntu/SMTP 部署单独验证 |

当前网络 B 站公共 metadata 探测 HTTP 412；真实账号下载链未验通，没有用户 Key，未做付费 AI 服务实测。可注入音源/AI测试不等于服务商在线验证。

Android API32为历史测试环境；2026-11-05修复后在HONOR Android16/API36独立包执行84项，77通过/0失败/7跳过；原失败项已按新契约与尺寸修复复验，详见[本次验收](audit/2026-11-05/FIX-VALIDATION.md)。未完成所有ROM、锁屏节电或长时验收，不能把单设备结果外推；系统周期不是精确闹钟。后台歌词使用现有译文缓存不自动付费；纯文本无可靠同步轴。桌面悬浮需要实际图形会话/进程存活。

AI 元数据工具改曲库覆盖值，不宣称所有平台均写回原文件；新下载 MP3 转码时真实写标签。旧明文配置可能残留。睡眠定时已接入双端原生播放层；歌词偏移在本机缓存持久化，完整原文件写回 UI 仍有限。公开来源、OCR、AI事实准确性和B站源匹配仍需用户实际环境核对。

<a id="navigation"></a>

本节就是“任务到代码定位表”；先定点读实现/测试，文档不足再扩大范围，不必每轮全库分析。新增字段、平台能力、存储/权限或删除语义时同步更新上述章节。

<a id="maintenance"></a>

## 15. 维护要求

独立任务新增 docs/changes/YYYY-MM-DD-NN-主题.md，标题含日期和主要修改；写具体原因、文件/符号、前后行为、平台/数据、实际验证及限制；更新索引与当前说明，历史记录不覆盖。发布说明另外维护。

不读/输出真实签名私钥、API Key。普通构建不升版，不手改生成 BuildVersion。删除/导入测试隔离数据和音乐目录；临时夹具/截图/日志放忽略的 build，不能提交用户音频或本机工具。

### 本地 UI 设计技能（2026-11-04 核对）

2026-11-04：新增 `design-taste-frontend`、`onetake` 和 Emil 的 `remove-animations`、`animation-performance`、`mobile-native`、`break-ui`；来源、固定提交及完整目录哈希见 `skills-lock.json`，安装及验证见[本次记录](changes/2026-11-04-01-install-design-motion-video-skills.md)。原有 Emil 目录的未提交改动未覆盖。`design-taste-frontend` 面向网页，原生 Compose 验收仍需真实平台；`animation-performance` 和 `mobile-native` 面向 Web。`onetake` 为 PolyForm Noncommercial 1.0.0，商业用途先确认授权；当前 Python 环境缺少其部分渲染依赖，尚未验证成片。

2026-11-02 补入 `.agents/skills/impeccable/` 4.8.0，固定来源 `pbakaus/impeccable` 提交 `e89e3ada3e875a89ac2c5d33d11e65ebef6fe285`，路径与哈希记录于 `skills-lock.json`，未启用自动 hook。根目录 `PRODUCT.md` 记录本轮原生产品事实和用户设计约束；该时点 UI 处图片探索阶段；当前双端浅色原生实现见第 11 节。该 skill 的网页检测器不用于证明 Compose 质量，实际验收仍需原生截图、交互与性能测试，见[设计探索记录](changes/2026-11-02-10-ui-redesign-skills-and-frosted-material.md)。

当前工作区已在 `.agents/skills/material-design-3-ui/` 安装社区 [Material Design 3 UI Skill](https://github.com/skydashnet/material-design-3-ui-skill)，技能名为 `material-design-3-ui`，版本 1.1.1，来源提交为 `82783f76de4a5b08a60421cae935cf8de7ca1ee8`。入口为 `SKILL.md`，通过 `references/` 中的 13 份资料按需提供语义配色、排版、间距、组件、状态、自适应、无障碍和 M3 Expressive 指引，可与现有 `frontend-design` 及 Google Android 技能配合使用。

下一轮请求可显式指定 `$material-design-3-ui`。播放器仍按本项目原生 Compose Multiplatform 边界实现；Android 专属 API 与 Windows 共享 UI 的可用性需分别核对。本次只安装协作技能，没有改动页面或升级 Compose/Material 依赖。

技能目录沿用 `.gitignore` 的 `.agents/` 忽略规则，不随仓库提交；根目录 `skills-lock.json` 记录来源、固定 `ref`、上游 `SKILL.md` 路径和内容哈希，安装步骤与验证见 [本次记录](changes/2026-10-27-01-install-material-design-3-ui-skill.md)。新检出仓库仍需安装技能，锁文件本身不提供自动安装能力。

### Media3 音频控制与播放统计技能（2026-10-27 核对）

工作区已在 .agents/skills/media3-analytics-telemetry/ 与 .agents/skills/media3-audio-playback/ 分别安装来自 [sunnat629/android-media-pack](https://github.com/sunnat629/android-media-pack) 的专项技能，版本对齐 Media3 1.10.1。
- media3-analytics-telemetry：规范播放周期事件监听、PlaybackStats 会话度量与播放时长追踪，指导听歌时长采样与原子持久化，防止度量逻辑干扰播放核心。
- media3-audio-playback：规范 Media3 音频属性、音频焦点、生命周期及跨平台（KMP）分层，要求平台专用 API 留在 Android 源集，将状态与控制上浮至共享层。

<a id="website"></a>

## 16. 独立官网与匿名论坛（发布能力核对 2026-11-05）

2026-11-05生产核对：0.6.6四份正式产物已公开GitHub，官网受控发布三端并保留数据与私有备份；候选副本45项回归通过后HUP网站，公网三端Range/ETag/首字节及CSS/JS/五图SHA通过。容器默认临时盘不足100MiB，服务器回归需把TMPDIR/TEMP/TMP设到网站文件系统的独立测试目录，保持低空间保护测试。普通首页和下载页仍可能命中Cloudflare旧缓存，用户选择自然更新，立即验证链接为`/?v=0.6.6`及`/downloads?v=0.6.6`；未完成全网清缓存。详见[正式发布记录](changes/2026-11-05-29-publish-three-platform-release.md)。

2026-11-05页面核对：首页使用五张当前原生回归截图、三端介绍及清楚的下载入口；预览绑定在同一section查找按钮，图/选中状态一致，点击、键盘、缩放及无JS回退经过浏览器验证。下载页Linux仍通过原三端资产模型提供便携包，DEB直达本次GitHub同版本资产并提示t64依赖，不新增数据库平台类型。论坛、后台、订阅和用户运行数据保持原服务。见[页面记录](changes/2026-11-05-30-refresh-website-release-pages.md)。

2026-11-05导航核对：`site.js` 每次navigate（含缓存/popstate）递增navigationGeneration，异步响应和ViewTransition提交前核对代次，只有当前导航能改DOM/history或触发原生回退；前进后退不pushState。执行 `node --test website/tests/test_navigation.cjs` 覆盖六种乱序/缓存/过渡/失败/点击当前页面场景，已随本次0.6.6官网更新部署。见[导航修复](changes/2026-11-05-26-website-latest-navigation-wins.md)。

2026-11-03：用户指定迁往新购阿里云 Ubuntu 24.04 主机，目标 Nginx 直接 HTTPS＋官网／邮件／一起听三项 systemd；不再依赖翼龙启动器或 Cloudflare Tunnel。配置、源码白名单打包及保留真实数据的切换入口见 [阿里云部署](../services/deploy/aliyun/README.md)。新机已安装并恢复网站迁移副本，官网／中继 systemd 运行与重启、回环四页 200／两端 Range 206／WebSocket 配对验证通过；邮件 worker 未启动。公开切换尚未完成，原部署仍为公开入口；北京区续费备案、受信证书、最终数据同步及公网切换须后续完成。

2026-11-03 短时性能验证：五个只读路径共 230 次零错误，12 并发回环 HTTPS 的 p95 157.133 ms；混合两个限速安装包下载时另 80 次页面零错误、p99 1952.476 ms。官网 cgroup 采样峰值 91.19 MiB，主机最低可用 387.48 MiB，无新 OOM；生产服务状态、重启计数与中继预算未改变。复测工具为 `services/deploy/aliyun/benchmark.py`，只开放临时回环监听，记录见 [部署性能验证](changes/2026-11-03-07-aliyun-deployment-performance-validation.md)。这是约 16 秒首轮观测，不代表公网下载速度、浏览器渲染帧率或长期稳定性。

实现与部署入口：[website/README.md](../website/README.md)，实现见 [官网记录](changes/2026-10-16-11-responsive-website-and-community.md)。现网 [leonard.asia](https://leonard.asia) 使用翼龙 Ubuntu 容器、Java 启动器守护 Gunicorn 26.2.0（1 进程/4 线程）与独立邮件 worker，Cloudflare Tunnel 转发到 `127.0.0.1:50034`；路径和重启方式先读 [现网运维](../website/OPERATIONS.md) 与 [核对记录](changes/2026-10-16-20-production-site-handoff.md)。仓库 Nginx/systemd 配置保留为其他主机部署方案。依赖仍为 Flask 3.1.3、Pillow 12.3.0、Python 标准库 SQLite/SMTP，没有常驻 Node 服务。

- 公共页面：`/`、`/downloads`、`/forum`、`/forum/topic/<slug>`、帖子/回复、话题申请和 `/support`。小屏使用 2×2 首页入口、电脑/手机截图切换、可展开话题列表、单列下载和表单；320/390/768/1440px 浏览器检查见本次记录。
- 页面使用纯 CSS 与合成器属性（opacity、transform）实现错峰入场、图标浮动循环、原生同源跨文档淡入淡出与视口滚动显现；提供卡片微浮动、主按钮弹性按压、讨论行指示箭头滑动与吸顶毛玻璃导航微交互；引入停留空闲预加载（Idle Prefetching）、触碰悬停即时抢跑与 Speculation Rules API，并配合客户端内存级无缝切页控制器，在可用缓存命中时减少重复加载等待；本次未验证公网零延迟或实际浏览器帧率；严格遵守 prefers-reduced-motion 减弱动态，不支持时平稳回退，不拦截普通导航或下载。展示图使用 WebP；静态 URL 带内容摘要，匹配时公共缓存一年且不写会话 Cookie，动态页仍 no-store。见 [预加载与即时切页记录](changes/2026-10-16-29-website-idle-prefetch-and-instant-navigation.md)、[动效记录](changes/2026-10-16-27-website-dynamic-motion-effects.md) 与 [渐变与缓存记录](changes/2026-10-16-21-site-fades-and-static-cache.md)。
- 作者登录后保持同一会话即可发帖、回复；身份只由服务端认证判定。`replies` 按 `is_author DESC,id` 返回，作者回复显示作者/置顶标签；同组保持时间顺序，旧数据无迁移。见 [论坛作者记录](changes/2026-10-16-22-author-forum-pinned-replies.md)。
- 版本发布：`releases.publish` 先把 Windows EXE、Android APK 和可选 Linux TAR.GZ 流式写入独立暂存目录，检查格式/版本/空间并计算 SHA-256；SQLite 事务切换本次全部平台版本后清理旧包。历史说明保留，旧安装包只链接 GitHub。失败/低磁盘/降版保留当前版本；下载支持 Range，安装包支持 CDN 边缘缓存（`Cache-Control: public, max-age=86400`）且不注入会话 Cookie，下载页提供国内加速下载镜像通道（实测 5 MB/s+）。见 [下载加速与镜像记录](changes/2026-10-16-28-website-download-speed-and-mirror.md)。Unix 下已打开下载不受旧文件 unlink 影响。
- `manage.py import-release` 从应用 `version.properties`、同版说明与实际产物导入，不改变应用版本；正式网站可由作者上传与真实版本一致的 Windows／Android 安装包并可选提供 Linux 便携包；CLI 的 `--linux` 同样可选，三端校验成功后一起切换。官网不会自动升级或重建播放器。
- `data/site.sqlite3` 保存话题、匿名帖子/回复、订阅偏好、邮件草稿/队列和发布记录，WAL + 写事务；截图压缩并去 EXIF，收款码无损编码。真实 `.env`、`secret.key`、`owner.json`、运行数据库及上传文件忽略，不进入部署源码 ZIP 或 Git。
- 作者地址由 `manage.py setup` 在服务器本地生成，只在终端显示；公共页面无入口，服务端密码散列验证、8 小时会话、CSRF、登录限速。初始没有默认密码。作者可查看数据看板（帖子/回复/话题/申请/订阅/版本）、直接新建话题、设置排序和分类、删除空话题（有帖保护）、审批用户申请、按 ID/URL 精准删帖与回复、关键词搜索帖子、置顶/取消置顶帖子、发布版本、预览/测试/群发邮件、上传收款码。
- 邮件：确认页面的 POST 才生效，版本更新与推广独立选择；推广默认不勾选，邮件独立投递、支持退订，发送前重新检查偏好。未配置 SMTP 明确关闭订阅/发送。发布安装包不会自动群发。worker 重启保留队列，但 SMTP 成功后进程中断可能少量重复送达。

2026-10-17：官网新增 `announcements.publish_announcement` 与 `manage.py publish-announcement content/0.4.6.json`，校验已发布版本及公开内容，在单一事务更新公告标题/正文，不新建邮件任务；源码打包白名单包含公告模块与公开内容。直连安装包链接带 `v=release.version`，避免新版本沿用旧缓存 URL。生产发布及实际校验见 [v0.4.6 发布记录](changes/2026-10-17-03-release-0.4.6.md)。生产站 Cloudflare Cache Rules 开启公开展示页面（`/`、`/downloads`、`/support`）边缘强缓存（2小时），跳过跨洋隧道直连就近 Anycast 节点（`cf-cache-status: HIT`），动态论坛保持 `no-store`，见 [边缘缓存优化记录](changes/2026-10-17-10-cloudflare-edge-cache-for-public-pages.md)。针对 163MB（APK）和 317MB（EXE）安装包因国际出口限速导致下载与浏览抢占卡顿，下载页集成 123 云盘国内 BGP 直链（Windows 与 Android 分别映射），辅以 GitHub 镜像与官网直连备用，实现国内数十 MB/s 免占用国际带宽下载，见 [123云盘国内高速下载记录](changes/2026-10-17-16-integrate-123pan-high-speed-downloads.md)。生产容器配置 QQ 邮箱 SMTP（465 SSL/TLS）并已完成握手与发信校验，网站论坛区域邮件订阅正式对公网开放（双重确认 double opt-in），见 [SMTP配置与订阅开放记录](changes/2026-10-17-22-configure-production-smtp-and-enable-email-subscription.md)。

验证边界：已通过生产 HTTPS 核对首页、下载、论坛、邮件订阅激活状态与两端 Range，通过现有面板客户端读取资源状态和指定源码；不等同于服务器故障恢复。首页图片仍是已有测试样本截图。网站任务不重新构建 Kotlin 应用；数据库备份使用 `manage.py backup`，同时保护密钥和上传目录。后台私有入口、密码、面板 Key 与 tunnel token 不写入文档。


<a id="music-source-update"></a>

## 17. 歌源、推荐、存储与助手增量（2026-10-17 核对，已全链路验证与Release构建）

本节描述当前代码，已完成全量单元与桌面端测试、Lint 与双端 Release 构建；具体验证与产物记录见 [验证记录](changes/2026-10-17-14-verification-gestures-feedback-and-dual-build.md)。本节记录 0.4.6 起的增量，当前工作区版本与本轮验证以本文开头和第 18 节为准。历史构建结果不代表本轮真机 UI 验证。

### 17.1 定位与协议

2026-11-04 核对：内置五源为网易云音乐、酷我音乐、酷狗音乐、QQ 音乐、Internet Archive Netlabels。QQ 公开搜索和歌词可用不等于所有曲目可播放；媒体只使用匿名接口实际提供的可用地址，付费／缺失地址明确失败。Archive 查询公开独立音乐条目后列出真实单曲，过滤受限／私有／超限文件及同曲多编码。搜索最多同时查询 3 源，稳定交错排列结果。共享运行时在 Linux 本轮测试；最终 Android／Windows 设备未验收，见[新增歌源记录](changes/2026-11-04-12-more-builtin-sources-and-vpn-dns.md)。

`PublicSourceDns` 保留原公网地址验证，仅当系统结果全为 VPN 的 198.18/15 Fake-IP 且主机为域名时，向固定 Cloudflare HTTPS DNS 独立解析 A 记录，再对所有 IP 应用同一公网规则；不放行 Fake-IP、私网、混合地址或直接 IP。普通公网解析不额外请求 DNS。结果最多缓存 128 域名／60 秒，响应 64KB、请求期限 8 秒；网络服务接收边界见第三方说明。

| 任务 | 入口 | 回归入口 |
| --- | --- | --- |
| 歌源导入/网络/JS | J/sources/MusicSourceRegistry.kt、SourceNetwork.kt；C/ui/MusicSourcesScreen.kt | DT/features/MusicSourceRegistryTest.kt |
| 音源与封面溯源 | C/model/MusicSourceModels.kt、C/ui/TrackSourceDetails.kt；J/features/MediaOriginStore.kt、JvmMusicAssistant.recordOrigin | DT/features/MusicAssistantTest.kt及端到端回归 |
| 推荐数量/理由/冷却/保存 | J/features/RecommendationPolicy.kt、JvmMusicAssistant.recommendInternal/saveToPlaylist；C/ui/MusicFeatureScreens.kt | DT/features/RecommendationPolicyTest.kt、MusicAssistantTest.kt |
| 下载与空间 | J/features/ManagedMusicStorage.kt；两端MusicAccess.adoptRestoredAudio；C/ui/MusicSourcesScreen.kt | MusicAssistantTest.cleanup/restore系列、StorageAndAssistantExtraTest |
| 歌词时间校准/布局 | J/lyrics/LyricOffsetStore.kt、LrclibLyricsRepository；C/App.kt、ui/NowPlayingOverlay.kt | StorageAndAssistantExtraTest（双向调节与范围边界持久化） |
| 本地帮助与UI动作 | C/tutorial/AssistantHelp.kt、App.kt、ui/MusicFeatureController.kt；J/features/JvmMusicAssistant.kt | MusicAssistantTest、StorageAndAssistantExtraTest（播放与导航动作） |

新增导航 Sources、Storage，入口在工具/设置；在线搜索下载主入口已统一到曲库搜索，Sources 专注歌源管理。内置网易云音乐、酷我音乐、酷狗音乐、QQ 音乐及 Internet Archive Netlabels 公网歌源，双端启动自动预置，支持界面一键“恢复内置歌源”。歌源支持本地JS、公网JS/订阅JSON、启停、卸载、搜索、下载到目标歌单。MusicFree核心方法 search/getMediaSource/getMusicInfo/getLyric，及部分歌单/榜单接口；仅基础axios/fetch/qs与crypto-js，不能宣称兼容全部插件/Node。依赖QuickJS Kotlin1.0.10（jvmMain，Android/Windows原生组件），CryptoJS4.2.0从JVM resources两端打包，许可见THIRD_PARTY。脚本不持有宿主反射/文件/模型凭据；安装检查禁止联网，单次32MiB内存、512KiB栈、5秒执行限制/25秒协程期限。仅公网HTTP/HTTPS（支持80/443及常用8080/8443端口），检查实际DNS解析地址，拒绝内网/用户信息；接口2MB、下载音频512MiB、封面传输10MiB（写入前另限10000000字节），最多5次安全跳转重验且跨主机不传原请求头。无自动绕过登录/付费限制。

下载优先本地→启用歌源轮询（试听片段与异常时长自动回退）→可选B站。源详情与目录时长是证据，非真伪鉴定；试听标记/明显非录音室关键词拒绝，时长异常不进推荐并尝试下一源。B站不再给MV加分，可按UID限制自动候选。兼容时复制原音轨，保留m4a/flac/ogg等扩展与MIME；关闭保留时转MP3。平台读取实际码率/采样率/声道，界面不显示固定320K、不据此认证母带。未内置未经核验的“保音质”账号。

每首歌优先自身图片，再读取音频内嵌图；同ID歌单快照可复用图片，有目录证据且无歧义的同歌手/同专辑图可复用。歌单头图不意味着成员都有图。支持批量为缺图曲目匹配目录封面；来源区分目录、歌源标注、视频缩略图、自选、未知。目录匹配未保证具体再版/合辑版本一致。

### 17.2 数据、旧数据与清理

2026-11-04 歌源迁移：`music-assistant/music-assistant.json` 新增 `builtinSourcesVersion=2`，启动仅增补 QQ／Archive 两源一次；旧源脚本、停用状态及旧三源的移除选择保留。卸载 ID 存 `removedBuiltinSources`，后续增量不自动补回；用户主动“恢复内置歌源”仍恢复并启用五源。仍有最多 20 源限制，满额时需先手动移除来源再恢复，不静默覆盖用户源。

新增JSON根字段 musicSources、sourceOrigins、sourceSongs、mediaOrigins、ownedAudio、recommendationHistory。脚本存在music-assistant/sources/，以平台名hash为文件名；源条目原始JSON用于重新取音频/歌词。卸载不删下载。ownedAudio只正向登记应用下载（旧videoOrigins需落在安全目录才迁入），包含文件/Track快照/永久保存意图/时间/evicted。手动下载默认永久保留；推荐默认临时，收藏/自建歌单/当前播放/共享文件另行保护。临时预算超限停止，不自动清理已保存曲目；预算在源文件下载后检查，磁盘不足场景仍需完善验证。

“下载与空间”统计托管音频、可选SHA精确重复、清理预览；显式释放已保存音频只清文件，曲目与收藏/歌单留下并置空sourceUri。恢复按原来源重下载，沿用旧ID/关系；需原源仍可用。两端更新歌单快照sourceUri；桌面加载空source必须有有效旧ID。路径规范化/真实根检查拒绝外部文件、逃逸符号链接。普通曲库主动删除仍沿用原语义。曲库/歌单/物理删除不是跨文件事务，写失败、取消、崩溃中断恢复为交接重点；未验证前不得宣称文件安全已通过。

设置新增 recommendationMode=Source（可选Ai）、recommendationCooldownDays=7（1–365）、temporaryStorageMb=512（64–8192）、preserveOriginalAudio=true、bilibiliFallback=true、preferredBilibiliUids=""。Codec缺省兼容旧配置。推荐身份为NFKC歌手+歌名，保留版本限定文字，8份重复文件只计1首；真实元数据不足仍可能误合并/漏合并。历史独立于文件保存365天，默认滚动7天不重推；批次createdDate按Asia/Shanghai显示。普通推荐/歌源搜索/帮助不用模型；AI模式仍走预算。推荐支持单/多/全选保存已有/新建自建歌单。

歌词偏移独立保存在 lyrics-cache/offsets/<TrackID hash>.json，原子写、±600000ms，读取本地/在线/生成歌词都应用，不修改原文件/音频标签，不改变歌单文件格式。整体偏移无法修正不同版本剪辑或渐进漂移。

### 17.3 助手和播放器交互

2026-11-04 核对：工具 `publicTrack` 剔除本地 source/artwork 后提供 `playLink`（`resonance://track/` 加 UTF-8 编码 ID）。模型原样以 Markdown 引用；`resolveAssistantMusic` 只从当前曲库解析明确链接，按出现顺序去重、最多 20 首；未知/删除 ID 保留可读标签，纯歌名及外部 URL 不猜配。`AssistantMusicAttachment` 点击复用 `playRecommendation`；`onAppendQueue` 保序去重追加且不自动开播，一起听中提示用房间队列。缺音源条目不追加，点播沿用恢复入口。消息/存储格式不变、不增加外部 Intent。解析4项、模拟工具1项、原生按钮1项通过，无真实付费请求。见[歌曲链接记录](changes/2026-11-03-12-assistant-playable-music-links.md)。

新增read_help、open_page、start_tutorial、play_tracks、set_playing、seek、next、previous、track_sources、inspect_storage、search_sources、download_source。下载只用先前实际源搜索返回的条目ID。帮助关键词检索复用TutorialCatalog和新功能说明，无模型请求。摘要按歌曲去重最多120首，带当前页面/播放状态，工具仍可查询大库。

UI动作通过MusicAssistantState.actions内存队列顺序交App执行并确认，不持久化、不重启重放；工具返回“请求”，不伪称播放完成。没有shell、任意文件或系统控制；原删除授权要求保留。前台可根据来源恢复离线曲目再播放，失败与切后台场景需端到端测试。

手机播放器优先稳定标题、歌词/翻译层级、前奏状态、明确校准方向。歌词/队列页将音量/变速等次要设置放入弹窗，封面页保留操作；去除歌词行缩放与元数据整块滑动。尚未做设备或截图验证。


### 17.4 页面左右滑动（2026-11-29 核对）

`HorizontalPageSwipe` 判定方向、距离和速度，归一化拖动距离交给 `ContinuousPageTransition`。子控件先消费，明显竖向、多指和视口左右 20dp 边缘退出。曲库正文先切歌曲、歌单、专辑、歌手，到边界则交给外层主导航。开启详情或设置分组后，向右滑可回到上级。教程禁用页面手势，曲库多选禁用内部栏目和详情手势。相邻真实页面在拖动中同时可见，松手从当前位移补间，可撤回或继续到底，首末页禁止循环。位置和测试范围见[切页记录](changes/2026-11-29-01-continuous-page-slides.md)。

### 17.5 点赞、踩与评论（2026-10-17，已回归验证）

C/model/RecommendationFeedback.kt新增互斥RecommendationVote.Neutral/Like/Dislike与个人评论；C/platform/MusicAssistantServices新增feedbackFor/setRecommendationVote/saveRecommendationComment，J/features/JvmMusicAssistant唯一实现，双端共用。推荐卡片提供可撤销点赞/踩和500字符评论编辑/清空删除；点赞独立于收藏，普通踩也不删除文件。界面将收藏、反馈、歌曲信息中的“不喜欢并删除”分别标注。未保存的点赞曲仍遵从临时清理，偏好记录保留。

JSON根字段recommendationFeedback按RecommendationPolicy的NFKC歌手+歌名存title/artist/album/vote/comment/updatedAt；旧数据空兼容，同曲多文件共享。只改变一个字段时保留另一个，两者清空才移除。音频清理不删反馈，歌单文件不携带这些个人偏好；本轮已有独立推荐历史与个人反馈页；推荐详情从本次更新开始积累，旧反馈直接可读，旧哈希冷却记录无法凭空还原名称。点赞可以撤销旧同曲拒绝，原删除操作也写入踩及原因。

J/features/RecommendationFeedbackPolicy.kt负责本地种子与排序：收藏种子8、自建歌单4、点赞3，负反馈降低同歌手/专辑权重，不整位封禁；踩过的原曲过滤。评论采用有限的显式风格词/否定识别与歌手/专辑/标题元数据匹配，最多四个源搜索种子中给正向评论词留一位，不调用模型；不承诺理解任意评论或推断未提供的流派。AI精选与助手上下文仅附最近24条、每条评论160字符摘要，评论作数据而非指令。点赞同歌手可生成有证据的推荐理由；原历史冷却和保存保护仍执行。

新增DT/features/RecommendationFeedbackPolicyTest与MusicAssistantTest反馈回归（去重、撤销/评论独立、上限、不改收藏/文件、不调用模型、换批后保留及下次AI输入），均已全量运行通过。见[反馈记录](changes/2026-10-17-12-recommendation-votes-and-comments.md)。

### 17.6 关于页当前版本更新（2026-10-17，已生成并构建验证）

composeApp/build.gradle.kts的generateAppVersion继续只从version.properties取版本，并以docs/RELEASE_NOTES-<版本>.md为输入，提取标题日期与“## 主要更新”下单行“- ”条目，生成APP_RELEASE_DATE/APP_RELEASE_HIGHLIGHTS。C/ui/ToolsScreens.AboutScreen在应用信息后离线显示当前版本日期/更新列表，提供对应GitHub版本链接；无对应条目时明确提示，不拿其他版本或未发布工作区改动填充。不要手改BuildVersion.kt；当前0.4.6对应5项既有发布更新，未来正式发布时维护其版本发布文档。

已执行DT/HorizontalPageSwipeUnitTest与generateAppVersion任务，确认5项既有版本更新特性已正确注入生成类并在Release构建中打包。见[关于更新记录](changes/2026-10-17-13-about-version-highlights.md)。


<a id="user-experience-update"></a>

## 18. 用户体验与页面顶边覆盖（2026-10-17 核对，已正式发布至 0.5.0 / 33）

本节记录 0.5.0 / 33 发布时的体验基线及当时的 Android Release 签名 APK、Windows EXE 与官网部署；当前工作区版本见文首，2026-10-27 的 UI 与动效增量见第 11 节。历史执行命令、测试数量及设备边界见 [0.5.0 发布记录](changes/2026-10-17-33-release-0.5.0.md) 与 [Antigravity 交接](HANDOFF-2026-10-17-UX-ANTIGRAVITY.md)。

| 使用流程 | 实现与数据 | 测试／限制 |
| --- | --- | --- |
| 统一搜索与试听 | C/ui/OnlineSongSearch、LibraryShell.DiscoverScreen；J/JvmMusicAssistant.prepareSourcePreview；两端独立预览播放器。保留查询，本地／在线切换；临时音频最多 64 MiB，试听最多 30 秒，离页释放 | MusicSourceRegistryTest、MusicAssistantTest；真实歌源与解码待设备核对，暂停主播放后不自动恢复 |
| 截图核对 | C/ui/ScreenshotImportDialog；ScreenshotImportDraft 只在内存。识别后可改歌单／歌曲、全选／勾选；confirmScreenshotImport 校验 ID 并消费一次，确认后逐首落盘 | 缓存、取消、编辑、过期与重复确认回归；进程终止后需重开预览 |
| 任务汇总 | MusicTaskEntry.parentId 可选；MusicTaskJournal 保留最近 100 条及当前父链；协程 asContextElement 管理并发步骤；groupMusicTasks 兼容旧／孤立／循环记录 | MusicTaskGroupsTest、封面重试回归；免费失败媒体批量重试，收费同步歌词仅单独确认，聊天／删除不重放 |
| 离线恢复 | MusicAssistantState.releasedDownloadIds 来自 ownedAudio.evicted；TrackRow 核实文件可读性。App.startTrack 可取消检查，保留 PlaybackStateStore 的代次；两端原生选择器重新定位 URI／MIME，saveReplacementAudio 经 AndroidMusicAccess.update／DesktopLibraryStore.replaceAudio 显式持久化旧 ID 的新来源 | 不删原文件、不写标签；收藏、ID、歌单保留；真实授权撤销与选择器待点击测试 |
| 历史反馈 | RecommendationHistory 导航、RecommendationHistoryScreen；JSON recommendationHistoryDetails 保存名称、专辑和最近时间，365 天裁剪；旧反馈仍可查看 | 旧哈希历史不伪造歌名；点赞不保留文件，临时／已保存单独提示，撤销踩同时解除旧拒绝 |
| 睡眠定时 | J/playback/PlaybackSleepTimer；Android PlaybackService 经 SLEEP_TIMER 命令持有，ExoPlayer.pauseAtEndOfMediaItems 与曲终事件抑制；Desktop 原生结束回调先消费定时 | 单调时钟，后台／托盘继续，暂停仍计时，完全退出不恢复；PlaybackSleepTimerTest，后台和循环实测待完成 |
| Windows 键盘 | App Ctrl+F、空格、Ctrl+←／→、Esc；焦点控件先处理文字和光标；KeyboardBackNavigation 分发有效页面返回；键盘导航不播放转场 | 设置／本地帮助可查快捷键；GUI、输入法与焦点细节待实际验证 |
| 自动推荐网络 | recommendationsUnmeteredOnly 默认 false；Android WorkManager.UNMETERED，前台／共享下载前再查；Windows 只读 NetworkCostType，缓存 30 秒、超时 3 秒 | 无新权限；自动等待，手动更新按显式动作联网；Windows 系统查询读通，计费切换与 ROM 调度待实测 |
| 顶边闪烁 | App 根 Surface、DestinationContent 固定 Canvas 视口和每页背景；using null；WeatherAppearance 主题键控系统栏更新；Android 主题窗口底色与对比度遮罩 | 新增真实 LibraryShell 浅／深色快速切页像素检查，测试源码已编译，未在设备执行，不宣称所有黑边已消失 |

两端共享 MusicAssistantServices 新增草稿确认／丢弃、失败批量重试和试听准备／清理；唯一 JVM 实现已接通。PlatformServices 增加原生试听、音频可读检查、替换文件选择、睡眠状态和网络条件接口，并检查 Android／Windows 实现。除新网络偏好、可选任务父级和可回看历史详情外，不改变现有同步包、音频转换、凭据保护、删除与清理所有权规则。

### 2026-10-31 AI 官方接口核对

当前 DeepSeek 默认模型为 deepseek-flash；仅对 api.deepseek.com 上白名单 Flash/V4 模型显式传 thinking disabled，避免短任务依赖默认 high 思考在有限输出内返回最终 content。2026-11-05 核对：仅官方域名的退役 deepseek-chat／deepseek-reasoner 在请求时映射 deepseek-flash，分别保留 disabled／enabled 思考语义，第三方地址不改。定长请求体避免隐式付费 POST 重放，断线不自动重试且明确用量未知。实际凭据与宣传录制状态见独立记录，不将请求替身测试当作真实模型回答。


## 2026-11-01 第一批质量优化核对

核对日期：2026-11-01。以下当前状态替代历史记录中的相应限制；最终验证以 [优化报告](OPTIMIZATION_REPORT.md) 为准。

- 统计：`ListeningStatsStore` 保持旧 JSON，增加有效备份、损坏原文留存/拒绝覆盖、失败向上传播；两端 `recordListeningDuration`/`flushListeningStats` 为 suspend IO。正常每 10 秒落盘，暂停/切歌/原生会话结束 flush；强杀可能损失未落盘批次，慢盘/失败时窗口可能更长。第二批改由原生会话负责计时并去重完播，设备后台验证仍待完成。
- 播放 UI：拖动时只预览、释放后一次 seek；track.id 更换清除旧手势。错误在完整播放器上弹出，本机可重试，一起听仍遵守房间控制。
- 视觉：浅色雾白/深灰与深色石墨/银灰，保留系统主题及 IceBlue；一起听创建/加入优先，房间选项、连接设置折叠，原功能保留。
- 中继：WSS 字节 Socket 复用现有 OkHttp；房间内层 TLS/邀请/身份不变。生产默认值由两端入口传入存储，普通 JVM 测试存储默认空地址，避免外网副作用。旧 HTTPS 表示 raw TLS，必须保留兼容，不能让 HTTP 代理转发旧服务。连续连接失败 5 次后停止当前邀请的自动尝试；刷新邀请重试。
- 独立服务：`services/relay/websocket_server.py` + websockets 17.1，仅回环 45902；预算文件放私有运行目录，每日 2 GiB 双向负载预留，重启不清零。2026-11-02 已部署并通过公网传输验收；独立网络原生播放/容量仍待验收。现有 Tunnel 为本地管理，专用路径通过 .cloudflared/config.yml 配置，官网 50034 兜底保留；生产方案与回滚见上述部署文件。
- 新验证入口：`ListeningStatsStoreTest`、`UiVisualContractTest`、`TogetherWebSocketTest`、`python -m unittest discover -s services/relay -p 'test_*.py'`。运行 JVM/Python TLS 联测时设置 `RESONANCE_RELAY_TEST_PYTHON` 为本机兼容 Python 可执行文件，未设置时该项明确跳过；不要把路径提交。


### 2026-11-01 质量收尾交接

用户已要求准备 Antigravity 接手提示词，当前入口为 [质量收尾交接](HANDOFF-2026-11-01-ANTIGRAVITY-QUALITY-FINISH.md)。先补齐设备/原生播放验收与本地候选包；公共服务部署、真实跨网、完整加载/缓冲状态仍需另行完成；第二批统计/偏好/错误归属已实现并有定向回归。该文档未修改现有构建命令，也不授予生产配置变更权限。上一轮实测结果继续见优化报告，不能作为接手后的新执行结果。

### 2026-11-01 第二批稳定性核对

- 计时所有权：Android PlaybackService 的原生事件和 1 秒 tick；Windows DesktopAudioPlayer 的解码会话快照。App 不再计时。共享 ListeningSessionTracker 排除暂停、seek、缓冲无进度及远端/试听，按单调时间和真实进度累计；95% 完播同一轮去重，自动循环重置。
- IO 所有权：ListeningStatsRepository 按规范化数据目录共享 Store/IO 写队列与错误流。原 JSON/备份兼容；失败增量不重放；Windows 正常退出最多等 3 秒。首读锁成本和强杀丢失窗口仍需实测。
- 偏好：PlatformServices.setPlaybackMode **只影响实时播放**；App 的 PlaybackModeWriter 捕获完整对，经 PersistenceQueue.submitLatest 保存。其他新调用者需要显式排队 savePlaybackMode，不能依赖 setter 隐式落盘。Android commit 失败必须报告。
- 错误：PlaybackIssue 区分 Playback/Preview/Statistics/Preferences；只有当前主播放错误可以改变主状态和提供重试。Windows decoder 请求号跨 A→B→A 保留；Android 校验控制器身份和显式请求时间。迟到的曲目回调不推进错误时间截止点。完整 Preparing/Buffering 状态尚未增加。
- 定点测试：ListeningSessionTrackerTest、ListeningStatsRepositoryTest、PlaybackModeWriterTest、PlaybackIssueTest、DesktopPlaybackFailureTest；保留并更新 PlaybackModePersistenceTest 的显式保存契约。36 项定向测试全部通过；Android 最终编译另留日志。设备验收不能由这些测试代替。
- 原因、文件和命令：[统计会话](changes/2026-11-01-17-native-listening-session-accounting.md)、[偏好顺序](changes/2026-11-01-18-ordered-playback-preferences.md)、[错误归属](changes/2026-11-01-19-scoped-playback-failures.md)。代码校验值与本次测试计数见 audit/2026-11-01/stability-verification.json。


## 2026-11-02 最新原生验收

新增原生测试、转场验证坐标修正、本次完整检查和候选包见 [独立记录](changes/2026-11-02-01-native-validation-and-local-candidates.md) 与 [机器台账](audit/2026-11-02/verification.json)。生产代码与版本未改变；完整加载/缓冲状态和生产部署仍未完成。设备验证现已执行，历史“未执行”不代表本次结果。


## 2026-11-02 转场同步与中继上线准备

转场最后的背景断言已修复：测试等待 Compose 真实空闲，保持生产弹簧与像素断言；4 项定点设备测试全部通过；随后联合计时/控制器/音频/转场的 10 项设备测试全部通过（63.804s）。原因、截图与联合设备复查见 [变更 02](changes/2026-11-02-02-wait-for-detail-transition-idle.md)。新增 relay 独立守护、单写者锁与精确启动补丁，9 项 Python 测试通过；该准备阶段尚未部署，见 [变更 03](changes/2026-11-02-03-public-relay-supervision-preparation.md)。原候选包不受这次测试/服务准备改动影响。


## 2026-11-02 公共一起听上线核对

用户批准后已安装独立中继、私有预算目录与启动守护。现场确认 Tunnel 为本地管理；新增 `services/relay/cloudflared-ingress.yml` 对应 `/home/container/.cloudflared/config.yml`，精确路径优先于原网站兜底，无需改 DNS、Token 或 Java 启动器。生产 Linux 9 项隔离测试、路由 5 项校验、重启后单实例/预算保留、公网字节往返、Kotlin 内层 TLS 均通过；`TogetherWebSocketTest` 共 4 项通过。公网验收仅在显式设置 `RESONANCE_RELAY_ACCEPTANCE_URL` 时执行，重复验收用 desktopTest 的 `--rerun`，普通 CI 不访问生产。

官网首页/下载/论坛 HTTP 200。真实独立网络 Android ↔ Windows 原生播放、长时/多人、容量和 Cloudflare 边缘限速仍未验收；没有发布新客户端。备份、源文件摘要、精确回滚与局限见 [上线记录](changes/2026-11-02-04-public-relay-deployment.md)。


## 2026-11-02 强制公网中继原生验收

TogetherNativeBridgeTest 新增显式 RESONANCE_NATIVE_RELAY_ACCEPTANCE 模式：隔离 store 指定已上线 WSS，邀请仅带 Android loopback:1，没有可成功的直连候选。Android TogetherNativePlaybackDeviceTest 的 nativeRelayAcceptance 模式要求隔离 validation 包，保留真实后台/暂停/seek/恢复/聊天断言，全部通过后发送完成标记并等回执再离开。Windows 根据明确完成标记接受正常退出，失败也保存 CSV；解决旧夹具不同起点/时长导致尾部正常退出被判断线。

约 90 秒公网中继测试不等于独立移动网络、多人或长时间验收，未改应用业务源码。实际最终结果见 [变更 05](changes/2026-11-02-05-native-public-relay-acceptance.md)；完整加载/缓冲仍待实现，下一步按 [最新交接](HANDOFF-2026-11-02-REMAINING-QUALITY.md) 定点继续。

本批最终原生公网联合复测：Windows 1 项、Android 1 项全部通过，无跳过；原始失败记录保留。记录与源码摘要见 [原生中继台账](audit/2026-11-02/native-relay-verification.json)。

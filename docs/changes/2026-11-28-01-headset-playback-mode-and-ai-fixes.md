# 2026-11-28 — 合并播放模式按钮、修复耳机切歌自动暂停与随机上一首，并修复 AI 助手配置与接口失败

- 修改日期：2026-11-28（Asia/Shanghai）
- 类型：功能优化 / Bug 修复
- 适用版本：`0.7.0 / 70`（读取自 `version.properties`，本轮未升版）
- 影响平台：共享 / Android（本轮优先交付 Android，桌面共享逻辑同步受益）
- 关联记录或需求：[统一 Android 正式签名](2026-11-22-02-enforce-android-release-signing.md)

## 需求或问题

用户反馈了 4 个实际使用痛点，要求先交付同签名的 Android 版本：

1. **播放模式拆分过多**：随机播放与单曲循环/列表循环被分成两个独立按钮，组合逻辑不直观。
2. **随机模式切歌不统一**：在随机播放模式下，无论切上一首还是下一首（包括界面按钮与耳机按键），都应当随机跳到另一首不同歌曲。
3. **耳机切歌会自动暂停**：使用蓝牙或线控耳机切歌后，播放会自动暂停，必须再手动点一次继续播放。
4. **AI 助手填了 API Key 仍频繁失败且难用**：用户在设置页填写 API Key 后，助手对话仍然报配置缺失或接口请求失败，等待期间也没有流式反馈与错误重试。

## 原因与依据

1. **耳机切歌自动暂停根因**：
   - 耳机切歌由 Android `PlaybackService` 内 ExoPlayer 直接切换 `MediaItem`，切换瞬间 `ExoPlayer` 进入 `STATE_BUFFERING`，`isPlaying` 短暂变为 `false` 并通过 `AndroidPlatformServices` 发出 `isPlayingChanges(false)`。
   - 同时 `onMediaItemTransition` 发出 `activeTrackChanges(trackId)`，[`App.kt`](../../composeApp/src/commonMain/kotlin/com/resonance/player/App.kt) 原先调用 `playback.activate(track, activePlaylistId, resetGain = false)`（默认 `expectNativeTrack = false`、`onReady = {}`）。
   - `activate` 在挂起读取音量/响度期间收到 `setPlaying(false)`，由于 `pendingStart.startsNativePlayback == false` 未被忽略，将 `userPlayIntent` 置为 `false`，IO 完成后进入 `else` 分支调用 `services.setPlaying(false)`，直接把正在切歌的 ExoPlayer 暂停。
2. **耳机切歌与随机上一首不一致**：
   - `PlaybackService` 直接把裸 `ExoPlayer` 交给 `MediaSession`，其 `seekToPrevious()` 在超过 3 秒时会回到本曲开头，随机模式下使用固定 `ShuffleOrder` 而非每次随机；且 UI 侧 `playNext` / 排序 / 移除 / 助手追加队列未同步到原生 `MediaController`。
   - manifest 缺少 `androidx.media3.session.MediaButtonReceiver`，`PlaybackService` 未实现 `onPlaybackResumption`，服务回收后蓝牙耳机无法续播。
3. **AI 填了 API Key 仍失败的多重根因**：
   - **配置陷阱**：`AiConnectionEditor` 的「保存」按钮只写入 `connections`，不更新 `assistantProvider`（默认 `Qwen`），导致配置了 DeepSeek/豆包/自定义接口的用户对话仍因默认 `Qwen` 未配置而报错；「测试连接」不会保存已通过的配置；错误提示渲染在设置页底部视口外。
   - **DashScope Qwen3 非流式 400**：默认模型 `qwen3-vl-flash` 在阿里云 DashScope 兼容接口上未显式传 `"enable_thinking": false`，非流式请求会触发 HTTP 400。
   - **协议与解析兼容**：`JvmMusicAssistant.chat` 和 `AssistantToolSession` 原先发送多条 `role: "system"` 消息（含会话中途插入 `system`）；0 参数工具返回 `arguments: ""` 时 `JSONObject("")` 抛异常；Android `org.json` 在 `content: null` 时返回字面量 `"null"`；单个 AndroidKeyStore 字段解密异常会令整份 `settings()` 读取失败。

## 具体修改

| 文件 | 关键类/函数/配置 | 具体修改与目的 |
| --- | --- | --- |
| [LibraryModels.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/model/LibraryModels.kt) | `PlaybackPlayMode`、`currentPlaybackPlayMode`、`nextPlaybackMode`、`resolveSkipTrackIndex` | 定义三态循环（列表循环→随机播放→单曲循环）与共享切歌算法：随机模式下上一首/下一首均随机选择非当前曲目；顺序模式下首尾自然回绕。 |
| [PlaybackServices.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/platform/PlaybackServices.kt) | `isNativePlaying`、`syncQueue` | 增加原生播放状态只读属性与不打断当前音频的队列同步契约。 |
| [PlaybackStateStore.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/playback/PlaybackStateStore.kt) | `followNativeTrack` | 原生切歌（耳机/通知栏/自动连播）专用同步路径：保留当前播放态、仅刷新曲目与响度，绝不调用 `services.setPlaying(false)`。 |
| [PlaybackSession.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/application/PlaybackSession.kt) | `moveInQueue`、`startShufflePlayback`、`playNext`、`removeFromQueue`、`clearQueue`、`moveTrackInQueue` | 切歌复用 `resolveSkipTrackIndex`；队列编辑后调用 `services.syncQueue` 同步到 Android 原生队列。 |
| [PlaybackService.kt](../../composeApp/src/androidMain/kotlin/com/resonance/player/PlaybackService.kt) | `ResonanceSessionPlayer`、`onPlaybackResumption`、`onCreate` | 用 `ForwardingPlayer` 包装 ExoPlayer：始终声明上下首命令、随机模式下上下首均随机、切歌保持 `playWhenReady = true`、一起听访客转发房间切歌；启动时即恢复持久化的随机/循环模式；实现 `onPlaybackResumption` 从 `playback.snapshot` 恢复队列。 |
| [AndroidPlatformServices.kt](../../composeApp/src/androidMain/kotlin/com/resonance/player/platform/AndroidPlatformServices.kt) | `isNativePlaying`、`syncQueue`、`loadDeepSeekConfig` | 实现不中断当前曲目的 `MediaController` 队列对账；`loadDeepSeekConfig` 在主服务商未配置时回退首个已配置连接。 |
| [AndroidManifest.xml](../../composeApp/src/androidMain/AndroidManifest.xml) | `androidx.media3.session.MediaButtonReceiver` | 注册 `MEDIA_BUTTON` 广播接收器，支持蓝牙/线控耳机在后台唤起续播。 |
| [NowPlayingOverlay.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/NowPlayingOverlay.kt)、[LibraryShell.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/LibraryShell.kt)、[App.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/App.kt) | `PlaybackControls`、`MiniPlayer`、`onCyclePlaybackMode`、`activeTrackChanges` | 合并随机/循环为单个三态模式按钮（播放器右侧对称放置播放队列快捷按钮）；`activeTrackChanges` 改为调用 `followNativeTrack`；接入 `play_mode` / `queue_next` / `queue_end` / `sleep_timer` / `audio_effect` 助手动作。 |
| [MusicFeatureModels.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/model/MusicFeatureModels.kt)、[MusicFeatureCodec.kt](../../composeApp/src/jvmMain/kotlin/com/resonance/player/features/MusicFeatureCodec.kt) | `sanitizeApiKey`、`MusicAssistantState.streamingReply`、`safeDecrypt` | 清洗 API Key 前导 `Bearer ` 与换行；增加瞬态流式输出字段；单字段解密异常降级为空串，避免锁死整份设置。 |
| [MusicAiClient.kt](../../composeApp/src/jvmMain/kotlin/com/resonance/player/ai/MusicAiClient.kt) | `streamComplete`、`buildRequestBody`、`formatApiError` | 实现 SSE 流式输出（支持内容增量、工具调用分片拼接、保留 `reasoning_content` 与 `usage`，仅在 400/422 明确拒绝流式时回退非流式，断线不自动重发）；DashScope Qwen3 显式传 `enable_thinking: false`；完善 HTTP 401/402/403/404/429/3xx 错误中文提示并脱敏 Key。 |
| [AssistantToolSession.kt](../../composeApp/src/jvmMain/kotlin/com/resonance/player/features/AssistantToolSession.kt)、[JvmMusicAssistant.kt](../../composeApp/src/jvmMain/kotlin/com/resonance/player/features/JvmMusicAssistant.kt) | `resolveConnection`、`chat`、`updateUiContext`、`execute`、`tools` | 合并为单一首条 `system` 消息并将工具回执折叠进首条；默认服务商未配置时自动回退已配置服务商；安全解析空工具参数与 `null` 内容；流式推送回复并将工具进度改为中文；补充当前曲目/播放模式/音效上下文及 4 个控制工具。 |
| [MusicFeatureScreens.kt](../../composeApp/src/commonMain/kotlin/com/resonance/player/ui/MusicFeatureScreens.kt) | `AiConnectionEditor`、`AssistantScreen` | 「保存并启用」一步激活；「测试连接」内联反馈并在成功后自动保存启用；Key 输入支持显隐切换；助手页顶部展示当前启用模型或未配置提示，支持流式气泡、停止生成、轻度加粗渲染、复制、失败一键重试与跳转设置。 |
| [DesktopPlatformServices.kt](../../composeApp/src/desktopMain/kotlin/com/resonance/player/platform/DesktopPlatformServices.kt) | `loadDeepSeekConfig` | 同步补充主服务商未配置时的首个已配置连接回退。 |

## 修改前后行为

| 场景 | 修改前 | 修改后 |
| --- | --- | --- |
| 播放页切换播放模式 | 左随机、右循环两个独立按钮 | 单个按钮在「列表循环 → 随机播放 → 单曲循环」间循环，右侧为队列快捷开关 |
| 随机模式下切上一首/下一首 | 耳机上一首常回到本曲 0:00 或走固定乱序，与界面不一致 | 界面与耳机上下首均随机切到另一首不同歌曲 |
| 使用耳机切歌 | 切歌缓冲触发 `PlaybackStateStore.activate` 调用 `setPlaying(false)`，导致自动暂停 | 走 `followNativeTrack` 且原生保持 `playWhenReady = true`，切歌连续播放不暂停 |
| 填写 DeepSeek/豆包/千问 Key 后使用助手 | 保存未激活默认服务商、Qwen3 缺 `enable_thinking: false` 或多条 system 报 400、空参数崩溃、报错原因不明确 | 一键保存并启用、自动回退已配置服务商、修复 Qwen3/协议/解析问题、支持流式输出与失败一键重试 |

## 平台与数据影响

- **偏好与存储兼容**：继续沿用既有 `playback.shuffleEnabled` / `playback.repeatMode`、`playback.snapshot` 和 `music-assistant.json` 结构，无破坏性字段变更；`streamingReply` 仅在内存，不落盘。
- **权限与安全边界**：新增 Android `MediaButtonReceiver`（无新增危险权限）；保留 `instanceFollowRedirects = false`、断线不自动重发付费请求、音频删除本机确认门禁、不输出或提交真实密钥与签名配置。
- **桌面端**：共享模型、状态与助手代码已同步更新并编译通过，本轮未单独打包桌面安装包。

## 验证

| 命令或操作 | 环境 | 结果 |
| --- | --- | --- |
| `:composeApp:desktopTest`（6 组共 77 项：`PlaybackStateStoreTest` 16、`PlaybackSessionTest` 6、`MusicAiWireTest` 5、`AssistantResilienceTest` 3、`AssistantToolSessionTest` 3、`MusicAssistantTest` 44） | Linux（`systemd-run --user` `MemoryMax=2G`/`MemoryHigh=1536M`/`MemorySwapMax=0`，`--max-workers=1 --no-daemon`） | **通过**（77/77 通过，0 失败，0 跳过，16s） |
| `:composeApp:desktopTest --tests UiVisualContractTest` | 同上无头 systemd 单元 | **环境受阻**（无 `DISPLAY` 导致 Swing `invokeAndWait` 阻塞，已中止） |
| `:composeApp:assembleRelease -x lintVitalAnalyzeRelease -x lintVitalReportRelease`（挂载 `/mnt/data` 后） | 同上 2 GiB 限额（`-XX:+UseSerialGC -Xmx896m`） | **通过**（18s），产出正式签名 `composeApp/build/outputs/apk/release/Resonance-0.7.0-release.apk`（167,579,865 字节，SHA-256 `8bc33d8969eadafbeaae5794e6d065fa0ca51997f45e8b36160029fbef40920d`） |
| `python3 scripts/verify-android-release.py composeApp/build/outputs/apk/release/Resonance-0.7.0-release.apk --version 0.7.0 --sdk $ANDROID_HOME` | Linux SDK Build Tools 36.0.0 | **通过**：`Verified com.resonance.player 0.7.0 with official certificate b2b4ad35b8c7136569d219103448eaee75d4bbd30f3872c601373df43b303fe5`（含 16 KiB 对齐、包名版本与非调试标记核验） |
| `adb devices -l` / Android 真机耳机实测 | Linux 本机 | **未执行**（当前无已连接手机设备） |
| 真实付费 AI 服务商在线请求 | Linux 本机 | **未执行**（无用户真实 API Key，已通过 `MusicAiWireTest` 与 `AssistantResilienceTest` 替身回归覆盖协议与流式解析） |

## 限制与后续

1. **真机与在线验收**：将 `Resonance-0.7.0-release.apk` 覆盖安装到手机后，需实测蓝牙/线控耳机单双击与上下首、锁屏/通知栏切歌、服务回收后续播，以及真实千问/DeepSeek/豆包 API Key 的流式对话与工具调用（若手机当前装的是早期测试签名包，覆盖前请先核对手机已安装包证书）。
2. **桌面端媒体键**：Linux MPRIS 与 Windows 媒体键按用户安排留待后续轮次实施。

## 同步更新的文档

- [docs/README.md](../README.md)（更新顶部摘要与变更索引）
- [docs/DEVELOPMENT.md](../DEVELOPMENT.md)（更新第 7、13、14 节核对记录）

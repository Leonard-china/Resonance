package com.resonance.player.ui

import com.resonance.player.design.FrostedAlertDialog as AlertDialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import com.resonance.player.design.glassControlSurface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import com.resonance.player.design.GenerativeAlbumSleeve
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import com.resonance.player.design.ResonanceShapes
import com.resonance.player.design.atelierCard
import com.resonance.player.design.resonanceGlass
import com.resonance.player.design.ResonanceColors
import com.resonance.player.model.*
import com.resonance.player.tutorial.TutorialTarget
import com.resonance.player.tutorial.TutorialCompletion

@Composable
fun MusicTaskProgress(progress: ImportProgress, onCancel: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(progress.stage, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            if (progress.total > 0) Text("${progress.completed} / ${progress.total}", style = MaterialTheme.typography.labelMedium)
            onCancel?.let { TextButton(onClick = it) { Text("取消") } }
        }
        progress.fraction?.let { LinearProgressIndicator(progress = { it.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth()) }
            ?: LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (progress.fileName.isNotBlank()) Text(progress.fileName, style = MaterialTheme.typography.bodySmall, maxLines = 2)
        if (progress.detail.isNotBlank()) Text(progress.detail, style = MaterialTheme.typography.labelSmall, color = ResonanceColors.Muted)
    }
}

@Composable
private fun ToggleSetting(title: String, checked: Boolean, modifier: Modifier = Modifier, change: (Boolean) -> Unit) {
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = change)
    }
}

@Composable
internal fun MusicFeatureSettingsSection(section: SettingsSection) {
    val feature = LocalMusicFeatures.current ?: return
    val settings = feature.settings
    var configureAi by rememberSaveable { mutableStateOf(section == SettingsSection.Ai) }
    val tutorial = LocalTutorial.current
    LaunchedEffect(tutorial?.step?.target) {
        if (tutorial?.step?.target in setOf(TutorialTarget.AiConfig, TutorialTarget.AiTest)) configureAi = true
    }
    if (section == SettingsSection.Playback) {
    SectionHeader("播放")
    ToggleSetting("统一播放音量", feature.player.autoLoudnessEnabled) { feature.onToggleBalance() }
    SettingRow(Icons.Default.HelpOutline, "音量平衡使用说明", "了解自动分析、音量与原始文件", { feature.onNavigate(LibraryDestination.AudioHelp) })
    }
    if (section == SettingsSection.Lyrics) {
    ToggleSetting("桌面悬浮歌词", settings.floatingLyrics, Modifier.tutorialTarget(TutorialTarget.FloatingLyrics)) { feature.toggleFloatingLyrics() }
    if (settings.floatingLyrics) {
        ToggleSetting("锁定歌词位置（点击穿透取决于系统支持）", settings.floatingLyricsLocked) { feature.save(settings.copy(floatingLyricsLocked = it)) }
        Text("歌词字号 ${settings.floatingLyricsSize}", style = MaterialTheme.typography.labelMedium)
        Slider(settings.floatingLyricsSize.toFloat(), { feature.settings = feature.settings.copy(floatingLyricsSize = it.toInt()) }, onValueChangeFinished = { feature.save(feature.settings) }, valueRange = 14f..56f)
    }
    SectionHeader("歌词翻译")
    OutlinedTextField(settings.translationLanguage, { feature.save(settings.copy(translationLanguage = it.take(40))) }, label = { Text("目标语言，例如中文 / English / 日本語") }, modifier = Modifier.fillMaxWidth().tutorialTarget(TutorialTarget.TranslationSettings), singleLine = true)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(LyricDisplay.Original to "原文", LyricDisplay.Translation to "译文", LyricDisplay.Bilingual to "双语").forEach { (mode, label) ->
            FilterChip(settings.lyricDisplay == mode, { feature.save(settings.copy(lyricDisplay = mode)) }, label = { Text(label) })
        }
    }
    }
    if (section == SettingsSection.Ai) {
    SectionHeader("音乐来源与助手")
    SettingRow(Icons.Default.LibraryMusic, "歌源", "导入源 · 搜索专辑单曲 · 音轨与封面来源", { feature.onNavigate(LibraryDestination.Sources) })
    SettingRow(Icons.Default.FolderOpen, "下载与空间", "临时空间上限 · 释放下载 · 检查重复文件", { feature.onNavigate(LibraryDestination.Storage) })
    SettingRow(Icons.Default.AutoAwesome, "打开音乐助手", "聊天管理、截图导入与每日推荐", { feature.onNavigate(LibraryDestination.Assistant) })
    Text("歌单截图识别", style = MaterialTheme.typography.labelLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ScreenshotRecognition.entries.forEach { mode ->
            FilterChip(settings.screenshotRecognition == mode, { feature.save(settings.copy(screenshotRecognition = mode)) }, label = { Text(mode.label) })
        }
    }
    Text(if (settings.screenshotRecognition == ScreenshotRecognition.LocalOcr) "图片在本机识别，无需 API Key；查找完整歌名和下载歌曲仍需联网。" else "图片发送给所选视觉 API，按服务商规则计费。", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
    TextButton(onClick = { configureAi = !configureAi }) { Text(if (configureAi) "收起模型设置" else "配置模型与 API Key") }
    if (configureAi) AiConnectionEditor(feature)
    }
    if (section == SettingsSection.Recommendations) {
    SectionHeader("每日推荐")
    ToggleSetting("自动推荐并下载", settings.recommendationsEnabled, Modifier.tutorialTarget(TutorialTarget.RecommendationSettings)) { feature.save(settings.copy(recommendationsEnabled = it)) }
    if (settings.recommendationsEnabled) {
        Column {
            RecommendationMode.entries.forEach { mode ->
                FilterChip(settings.recommendationMode == mode, { feature.save(settings.copy(recommendationMode = mode)) }, label = { Text(mode.label) })
            }
        }
        Text("歌源推荐直接查询目录并在本地过滤；AI 精选会调用当前模型。两种方式都排除近期重复和 MV。", style = MaterialTheme.typography.bodySmall)
        var cooldown by remember(settings.recommendationCooldownDays) { mutableStateOf(settings.recommendationCooldownDays.toString()) }
        OutlinedTextField(cooldown, { cooldown = it.filter(Char::isDigit).take(3) }, label = { Text("同首歌曲不重复天数（1–365）") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        TextButton(onClick = { feature.save(settings.copy(recommendationCooldownDays = cooldown.toIntOrNull()?.coerceIn(1, 365) ?: 7)); feature.message = "推荐冷却期已保存" }) { Text("保存冷却期") }
        ToggleSetting("允许后台定时生成", settings.backgroundRecommendations) { feature.save(settings.copy(backgroundRecommendations = it)) }
        ToggleSetting("仅在不计费网络自动下载", settings.recommendationsUnmeteredOnly) { feature.save(settings.copy(recommendationsUnmeteredOnly = it)) }
        Text("Android／Windows 按系统计费状态判断；Linux 使用 NetworkManager，无法确认时等待。手动更新推荐会立即联网。", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
        RecommendationScheduleStatus(feature)
        if (!settings.backgroundRecommendations) Text("打开应用时检查是否到期", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
        else Text("桌面端需保持运行（支持时可收至托盘）；Android 按系统后台调度执行，错过时间后补生成。", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
        var hours by remember(settings.intervalHours) { mutableStateOf(settings.intervalHours.toString()) }
        var count by remember(settings.recommendationCount) { mutableStateOf(settings.recommendationCount.toString()) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(hours, { hours = it.filter(Char::isDigit).take(3) }, label = { Text("间隔小时（1–168）") }, modifier = Modifier.weight(1f), singleLine = true)
            OutlinedTextField(count, { count = it.filter(Char::isDigit).take(2) }, label = { Text("每次首数（1–30）") }, modifier = Modifier.weight(1f), singleLine = true)
        }
        TextButton(onClick = { feature.save(settings.copy(intervalHours = hours.toIntOrNull()?.coerceIn(1, 168) ?: 24, recommendationCount = count.toIntOrNull()?.coerceIn(1, 30) ?: 5)); feature.message = "推荐计划已保存" }) { Text("保存推荐计划") }
    }
    }
    if (section == SettingsSection.Playback && feature.services.supportsKeyboardShortcuts) {
        SectionHeader("键盘操作")
        Text("Ctrl+F 搜索 · 空格播放／暂停 · Ctrl+←／→ 切歌 · Esc 返回。输入文字时保留空格输入。", style = MaterialTheme.typography.bodySmall)
    }
    if (section == SettingsSection.Ai) {
    SectionHeader("AI Token 使用")
    Text("已取消所有 Token 使用量限制，请求不设上限（仅在助手底部统计当月消耗）。", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
    }
    if (section == SettingsSection.Speech) {
    SectionHeader("同步歌词生成")
    Text("根据实际音频识别人声并生成时间轴。使用阿里云百炼 Paraformer，独立按音频时长计费，不计入聊天 Token。仅点击生成时上传音频，结果保存在本机。", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted, modifier = Modifier.tutorialTarget(TutorialTarget.SpeechSettings))
    var speechKey by remember(settings.speechApiKey) { mutableStateOf(settings.speechApiKey) }
    var speechUrl by remember(settings.speechUrl) { mutableStateOf(settings.speechUrl) }
    var speechMinutes by remember(settings.monthlySpeechSeconds) { mutableStateOf((settings.monthlySpeechSeconds / 60).toString()) }
    OutlinedTextField(speechKey, { speechKey = it }, label = { Text("百炼语音 API Key（留空复用千问 Key）") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(speechUrl, { speechUrl = it }, label = { Text("语音 WebSocket 地址（北京地域）") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(speechMinutes, { speechMinutes = it.filter(Char::isDigit).take(5) }, label = { Text("每月语音处理上限（分钟）") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    TextButton(onClick = { feature.save(feature.settings.copy(speechApiKey = speechKey.trim(), speechUrl = speechUrl.trim(), monthlySpeechSeconds = (speechMinutes.toIntOrNull() ?: 60).coerceIn(1, 6000) * 60)); feature.message = "语音配置已保存" }) { Text("保存语音配置") }
    }
    if (section == SettingsSection.Bilibili) {
    var cookie by remember(settings.bilibiliCookie) { mutableStateOf(settings.bilibiliCookie) }
    var showQrLogin by remember { mutableStateOf(false) }
    var showWebLogin by remember { mutableStateOf(false) }

    if (showQrLogin) {
        BilibiliQrLoginDialog(
            services = feature.services,
            onDismiss = { showQrLogin = false },
            onSuccess = { newCookie ->
                cookie = newCookie
                feature.save(settings.copy(bilibiliCookie = newCookie))
                feature.message = "B 站登录成功，Cookie 已自动保存"
                showQrLogin = false
            }
        )
    }

    if (showWebLogin) {
        BilibiliWebLoginDialog(
            onDismiss = { showWebLogin = false },
            onSuccess = { newCookie ->
                cookie = newCookie
                feature.save(settings.copy(bilibiliCookie = newCookie))
                feature.message = "B 站登录成功，Cookie 已自动保存"
                showWebLogin = false
            }
        )
    }

    SectionHeader("B 站账号（可选）")
    Text("用于解析和导入 B 站音频。可使用扫码登录或网页快捷登录自动获取 Cookie，免去手动抓包复制。", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().tutorialTarget(TutorialTarget.BiliLogin)) {
        OutlinedButton(onClick = { showQrLogin = true }) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("扫码登录")
        }
        if (feature.services.supportsWebLogin) {
            OutlinedButton(onClick = { showWebLogin = true }) {
                Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("网页快捷登录")
            }
        }
    }
    OutlinedTextField(
        value = cookie,
        onValueChange = { cookie = it },
        label = { Text(if (cookie.isNotBlank()) "已配置 Cookie（可手动修改）" else "自己的登录 Cookie（可手动粘贴）") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = { feature.save(settings.copy(bilibiliCookie = cookie.trim())); feature.message = "B 站账号配置已保存" }) { Text("保存账号配置") }
        if (cookie.isNotBlank()) {
            TextButton(onClick = {
                cookie = ""
                feature.save(settings.copy(bilibiliCookie = ""))
                feature.message = "已清除 B 站 Cookie"
            }) {
                Text("清除 Cookie", color = MaterialTheme.colorScheme.error)
            }
        }
    }
    }
    if (feature.message.isNotBlank()) Text(feature.message, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
}


@Composable
private fun AiConnectionEditor(feature: MusicFeatureController) {
    val settings = feature.settings
    val configuredFallback = settings.connections.firstOrNull { it.provider == settings.assistantProvider && it.configured }
        ?: settings.connections.firstOrNull { it.configured }
    var provider by rememberSaveable { mutableStateOf((configuredFallback?.provider ?: settings.assistantProvider).name) }
    val selected = AiProvider.entries.first { it.name == provider }
    val initial = settings.connections.firstOrNull { it.provider == selected } ?: AiConnection(selected)
    val existingDraft = AiDraftStore.get(selected)
    var url by remember(selected, initial.baseUrl) { mutableStateOf(existingDraft?.baseUrl ?: initial.baseUrl) }
    var model by remember(selected, initial.model) { mutableStateOf(existingDraft?.model ?: initial.model) }
    var key by remember(selected, initial.apiKey) { mutableStateOf(existingDraft?.apiKey ?: initial.apiKey) }
    var vision by remember(selected, initial.vision) { mutableStateOf(existingDraft?.vision ?: initial.vision) }
    var showKey by remember(selected) { mutableStateOf(false) }
    var testing by remember(selected) { mutableStateOf(false) }
    var inlineStatus by remember(selected) { mutableStateOf<Pair<Boolean, String>?>(null) }
    fun syncDraft(newUrl: String = url, newModel: String = model, newKey: String = key, newVision: Boolean = vision) {
        AiDraftStore.save(selected, AiConnectionDraft(newUrl, newModel, newKey, newVision))
    }
    fun buildConnection(): AiConnection = AiConnection(
        provider = selected,
        baseUrl = url.trim(),
        model = model.trim(),
        apiKey = sanitizeApiKey(key),
        vision = vision,
    )
    fun saveAndActivate(connection: AiConnection, setAsVision: Boolean = false) {
        val current = feature.settings
        val updatedConnections = current.connections.filterNot { it.provider == selected } + connection
        val currentVisionConfigured = current.connections.any { it.provider == current.visionProvider && it.configured && it.vision }
        val nextSettings = current.copy(
            connections = updatedConnections,
            assistantProvider = if (connection.configured) selected else current.assistantProvider,
            visionProvider = when {
                setAsVision && connection.vision -> selected
                connection.configured && connection.vision && !currentVisionConfigured -> selected
                else -> current.visionProvider
            },
            screenshotRecognition = if (setAsVision && connection.vision) ScreenshotRecognition.CloudApi else current.screenshotRecognition,
        )
        feature.save(nextSettings)
        AiDraftStore.clear(selected)
    }

    val defaultConnection = remember(selected) { AiConnection(selected) }
    val candidateModels = when (selected) {
        AiProvider.Qwen -> listOf("qwen-plus", "qwen-turbo", "qwen-max", "qwen3-vl-flash")
        AiProvider.DeepSeek -> listOf("deepseek-flash", "deepseek-chat", "deepseek-reasoner")
        AiProvider.Doubao -> listOf("doubao-pro-32k", "doubao-lite-32k", "doubao-vision-pro-32k")
        AiProvider.Custom -> emptyList()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val activeAssistant = settings.connections.firstOrNull { it.provider == settings.assistantProvider && it.configured }
            ?: settings.connections.firstOrNull { it.configured }
        Text(
            text = if (activeAssistant != null) {
                "当前助手：${activeAssistant.provider.label}（${activeAssistant.model}） · 截图识别：${if (settings.screenshotRecognition == ScreenshotRecognition.LocalOcr) "本地 OCR" else settings.visionProvider.label}"
            } else {
                "当前尚未启用任何模型，请填写 API Key 后点击「保存并启用」"
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (activeAssistant != null) ResonanceColors.Primary else MaterialTheme.colorScheme.error,
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).tutorialTarget(TutorialTarget.AiConfig),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AiProvider.entries.forEach { p ->
                val pConfigured = settings.connections.any { it.provider == p && it.configured }
                val isCurrent = activeAssistant?.provider == p
                val chipLabel = buildString {
                    append(p.label)
                    if (isCurrent) append(" · 当前")
                    else if (pConfigured) append(" ✓")
                }
                FilterChip(selected == p, { provider = p.name }, label = { Text(chipLabel) })
            }
        }
        OutlinedTextField(url, { url = it; syncDraft(newUrl = it) }, label = { Text("HTTPS API 地址") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(model, { model = it; syncDraft(newModel = it) }, label = { Text(if (selected == AiProvider.Doubao) "模型名称或推理接入点 ID" else "模型名称") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (candidateModels.isNotEmpty()) {
            Text("常用推荐模型（点击填入）：", style = MaterialTheme.typography.labelSmall, color = ResonanceColors.Muted)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                candidateModels.forEach { candidate ->
                    FilterChip(
                        selected = model == candidate,
                        onClick = {
                            model = candidate
                            val nextVision = if (candidate.contains("vl", ignoreCase = true) || candidate.contains("vision", ignoreCase = true)) true else vision
                            vision = nextVision
                            syncDraft(newModel = candidate, newVision = nextVision)
                        },
                        label = { Text(candidate, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = {
                url = defaultConnection.baseUrl
                model = defaultConnection.model
                vision = defaultConnection.vision
                syncDraft(defaultConnection.baseUrl, defaultConnection.model, key, defaultConnection.vision)
            }) {
                Text("恢复默认地址与模型")
            }
        }
        OutlinedTextField(
            value = key,
            onValueChange = { key = it; syncDraft(newKey = it) },
            label = { Text("API Key（支持直接粘贴）") },
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showKey = !showKey }) {
                    Icon(if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility, if (showKey) "隐藏 Key" else "显示 Key")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        ToggleSetting("该模型支持图片输入", vision) { vision = it; syncDraft(newVision = it) }
        val draftConnection = buildConnection()
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    val c = buildConnection()
                    key = c.apiKey
                    url = c.baseUrl
                    model = c.model
                    saveAndActivate(c)
                    val msg = if (c.configured) "已保存并启用 ${selected.label}（${c.model}）"
                        else "已保存草稿（请确认地址以 https:// 开头并填写模型和 API Key）"
                    inlineStatus = c.configured to msg
                    feature.message = msg
                },
            ) { Text("保存并启用") }
            OutlinedButton(
                onClick = {
                    val c = buildConnection()
                    key = c.apiKey
                    url = c.baseUrl
                    model = c.model
                    testing = true
                    inlineStatus = null
                    feature.launch {
                        try {
                            val result = feature.assistant?.testConnection(c).orEmpty().ifBlank { "连接成功" }
                            saveAndActivate(c)
                            val okMsg = "$result · 已自动保存并启用"
                            inlineStatus = true to okMsg
                            feature.message = okMsg
                        } catch (error: Exception) {
                            val errMsg = error.message ?: "连接测试失败"
                            inlineStatus = false to errMsg
                            feature.message = errMsg
                        } finally {
                            testing = false
                        }
                    }
                },
                enabled = !testing && draftConnection.configured,
                modifier = Modifier.tutorialTarget(TutorialTarget.AiTest),
            ) {
                if (testing) {
                    CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("测试中…")
                } else {
                    Text("测试连接")
                }
            }
        }
        inlineStatus?.let { (ok, text) ->
            Surface(
                color = if (ok) ResonanceColors.PrimarySoft else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ok) ResonanceColors.Primary else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
        }
        if (vision) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        val c = buildConnection()
                        saveAndActivate(c, setAsVision = true)
                        inlineStatus = true to "已设为云端截图识别模型：${selected.label}"
                        feature.message = "已设为云端截图识别模型"
                    },
                    enabled = draftConnection.configured,
                ) { Text("同时用于云端截图识别") }
            }
        }
    }
}

@Composable
internal fun AudioBalanceHelpScreen(compact: Boolean, onBack: () -> Unit) {
    ToolPage("音量平衡使用说明", onBack, compact) {
        val sections = listOf(
            "只需要一个开关" to "在设置或播放器中开启“统一播放音量”。应用会自动减小不同歌曲之间忽大忽小的差异，无需逐曲校准，也不用调整增益数值。关闭后按原始响度播放。",
            "第一次播放时发生什么" to "应用在本机分析整首音频。首次分析需要一些时间，播放会先开始，完成后平滑调整，不需要等待分析才能听歌。同一首歌的结果会缓存，后续直接使用。",
            "音量仍由你决定" to "手机或电脑的系统音量决定设备输出大小，播放器音量控制整个应用。自动平衡只是补偿歌曲之间的差异，不会自动修改系统音量，也不再记忆每首歌不同的主音量。",
            "会不会修改音频文件" to "不会。分析和播放增益只在播放时使用，原文件及其标签保持原样。为保护峰值，一些很安静的歌曲不会被强行放大到完全一样响。",
            "为何开启后仍有差异" to "录音动态、乐器和人声的分布不同，感受也会不同。目标是减少切歌时明显的音量跳变，而非压平音乐的所有强弱。静音、损坏或不支持的文件不会写入成功分析缓存。",
            "遇到异常怎么办" to "先关闭音量平衡比较。检查源文件是否完整、是否仍可访问；Windows／Linux 需要可用的 FFmpeg。分析失败时保留正常播放，并显示错误信息，不会改写音频。",
        )
        sections.forEach { (title, body) -> SectionHeader(title); Text(body, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 8.dp)) }
    }
}

@Composable
private fun AssistantWelcome(onPrompt: (String) -> Unit) {
    Column(
        Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(bottom = 8.dp),
        ) {
            ResonanceBrandMark(size = 48.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "今天想听点什么？",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ResonanceColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text("点击示例会填入输入框", style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
            }
        }
        listOf(
            "找一些适合夜晚散步的歌" to Icons.Default.NightsStay,
            "看看我的音乐品味" to Icons.Default.FavoriteBorder,
            "如何导入歌单截图？" to Icons.Default.PhotoLibrary,
        ).forEach { (prompt, icon) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .atelierCard(shape = ResonanceShapes.Artwork)
                    .clickable(onClick = { onPrompt(prompt) })
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(ResonanceColors.PrimarySoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, null, tint = ResonanceColors.Primary, modifier = Modifier.size(18.dp))
                }
                Text(prompt, style = MaterialTheme.typography.bodyLarge, color = ResonanceColors.TextPrimary, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, null, tint = ResonanceColors.Dim, modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun formatAssistantText(raw: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < raw.length) {
        if (i + 1 < raw.length && raw[i] == '*' && raw[i + 1] == '*') {
            val end = raw.indexOf("**", i + 2)
            if (end > i + 2) {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                    append(raw.substring(i + 2, end))
                }
                i = end + 2
                continue
            }
        }
        append(raw[i])
        i++
    }
}

@Composable
internal fun AssistantScreen(compact: Boolean, onBack: () -> Unit) {
    val feature = LocalMusicFeatures.current ?: return
    val assistant = feature.assistant ?: return
    val tutorial = LocalTutorial.current
    val clipboard = LocalClipboardManager.current
    val state by assistant.state.collectAsState()
    var input by rememberSaveable { mutableStateOf("") }
    var images by remember { mutableStateOf(emptyList<AiImage>()) }
    var showSessionsDialog by remember { mutableStateOf(false) }
    var showActions by remember { mutableStateOf(false) }
    val inputInteraction = remember { MutableInteractionSource() }

    val activeConnection = feature.settings.connections.firstOrNull { it.provider == feature.settings.assistantProvider && it.configured }
        ?: feature.settings.connections.firstOrNull { it.configured }
    val activeModelName = activeConnection?.let { "${it.provider.label} (${it.model.ifBlank { it.provider.defaultModel }})" } ?: "未配置模型"

    val byId = remember(feature.library) { feature.library.associateBy(Track::id) }
    val listState = rememberLazyListState()
    LaunchedEffect(state.messages.size, state.streamingReply.length / 40) {
        val total = state.messages.size + if (state.streamingReply.isNotBlank()) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    LaunchedEffect(imeBottom > 0.dp) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        Modifier.widthIn(max = 960.dp).fillMaxSize().padding(
            start = if (compact) 20.dp else 40.dp,
            end = if (compact) 20.dp else 40.dp,
            top = if (compact) 12.dp else 24.dp,
            bottom = if (compact) (if (imeBottom > 0.dp) 8.dp else 16.dp) else 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val headerActions: @Composable () -> Unit = {
            TextButton(onClick = { feature.launch { assistant.createSession() } }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Text("新对话")
            }
            TextButton(onClick = { showSessionsDialog = true }) {
                Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Text("历史")
            }
            TextButton(onClick = { feature.onNavigate(LibraryDestination.Tasks) }) { Text("任务") }
            TextButton(onClick = { feature.onNavigate(LibraryDestination.Settings) }) { Text("设置") }
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("音乐助手", style = MaterialTheme.typography.headlineSmall, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.testTag("assistant-title"))
                Text(
                    text = if (activeConnection != null) activeModelName else "未配置 API Key · 点右上角设置填写",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activeConnection != null) ResonanceColors.Muted else MaterialTheme.colorScheme.error,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { feature.onNavigate(LibraryDestination.Settings) },
                )
            }
            if (!compact) headerActions() else {
                IconButton(onClick = { feature.launch { assistant.createSession() } }, modifier = Modifier.glassControlSurface()) {
                    Icon(Icons.Default.Add, "新对话")
                }
                Box {
                    IconButton(onClick = { showActions = true }, modifier = Modifier.glassControlSurface()) { Icon(Icons.Default.MoreVert, "助手选项") }
                    DropdownMenu(showActions, onDismissRequest = { showActions = false }) {
                        DropdownMenuItem(text = { Text("对话历史") }, onClick = { showActions = false; showSessionsDialog = true })
                        DropdownMenuItem(text = { Text("音乐任务") }, onClick = { showActions = false; feature.onNavigate(LibraryDestination.Tasks) })
                        DropdownMenuItem(text = { Text("助手设置") }, onClick = { showActions = false; feature.onNavigate(LibraryDestination.Settings) })
                    }
                }
            }
        }
        if (activeConnection == null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().clickable { feature.onNavigate(LibraryDestination.Settings) },
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Default.Key, null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                    Text(
                        "尚未启用 AI 模型，点此前往设置填写 API Key 并点击「保存并启用」",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                }
            }
        }
        if (state.task.running) MusicTaskProgress(state.task.progress, assistant::cancel)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.messages.isEmpty() && !state.task.running) item(key = "assistant-welcome") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { AssistantWelcome { input = it } }
            }
            items(state.messages.withIndex().toList(), key = { "chat-${it.index}" }, contentType = { it.value.role }) { (index, item) ->
                val user = item.role == "user"
                val music = remember(item.content, byId, user) {
                    if (user) AssistantMusicContent(item.content, emptyList()) else resolveAssistantMusic(item.content, byId)
                }
                val isFailedReply = !user && item.content.startsWith("处理未完成：")
                val isLastMessage = index == state.messages.lastIndex
                val lastUserPrompt = remember(state.messages, index) {
                    if (isFailedReply && isLastMessage) state.messages.take(index).lastOrNull { it.role == "user" }?.content else null
                }
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (user) Alignment.End else Alignment.Start) {
                    Surface(
                        color = when {
                            user -> MaterialTheme.colorScheme.primaryContainer
                            isFailedReply -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                            else -> Color.Transparent
                        },
                        shape = if (user) RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 6.dp) else RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            if (user) AnnotatedString(music.text) else formatAssistantText(music.text),
                            Modifier.padding(horizontal = if (user || isFailedReply) 14.dp else 0.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = when {
                                user -> MaterialTheme.colorScheme.onPrimaryContainer
                                isFailedReply -> MaterialTheme.colorScheme.onErrorContainer
                                else -> ResonanceColors.TextPrimary
                            },
                        )
                    }
                    if (music.tracks.isNotEmpty()) AssistantMusicAttachment(music.tracks,
                        onPlay = { feature.playRecommendation(it, music.tracks) }, onAppend = feature.onAppendQueue)
                    if (!user) {
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "回复自 ${item.model?.takeIf(String::isNotBlank) ?: activeModelName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ResonanceColors.Dim,
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "复制",
                                style = MaterialTheme.typography.labelSmall,
                                color = ResonanceColors.Muted,
                                modifier = Modifier.clickable {
                                    clipboard.setText(AnnotatedString(music.text))
                                    feature.message = "已复制回复内容"
                                }.padding(horizontal = 4.dp, vertical = 2.dp),
                            )
                            if (isFailedReply && !state.task.running) {
                                if (!lastUserPrompt.isNullOrBlank()) {
                                    Text(
                                        "重试",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ResonanceColors.Primary,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.clickable {
                                            feature.launch { assistant.chat(lastUserPrompt); feature.onReload() }
                                        }.padding(horizontal = 4.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    "检查模型设置",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ResonanceColors.Primary,
                                    modifier = Modifier.clickable {
                                        feature.onNavigate(LibraryDestination.Settings)
                                    }.padding(horizontal = 4.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (state.streamingReply.isNotBlank()) {
                item(key = "chat-streaming") {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                        Text(
                            formatAssistantText(state.streamingReply),
                            Modifier.padding(vertical = 8.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = ResonanceColors.TextPrimary,
                        )
                        Text(
                            "正在生成 · $activeModelName",
                            style = MaterialTheme.typography.labelSmall,
                            color = ResonanceColors.Primary,
                        )
                    }
                }
            }
            items(state.actions.filter { it.kind.startsWith("suggest_") }, key = AssistantAction::id) { action ->
                FilledTonalButton(onClick = { feature.launch { feature.onAction(action); assistant.acknowledgeAction(action.id) } }, enabled = !state.task.running) { Text(action.label) }
            }
            if (feature.message.isNotBlank()) item { Text(feature.message, color = MaterialTheme.colorScheme.primary) }
            if (!state.task.running && state.task.message.isNotBlank() && state.task.message != "处理完成") item { Text(state.task.message, style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted) }
        }
        if (images.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
            Text("已选择 ${images.size} 个截图片段 · ${feature.settings.screenshotRecognition.label}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { images = emptyList() }) { Text("移除图片") }
        }
        val canSend = !state.task.running && (input.isNotBlank() || images.isNotEmpty())
        Box(Modifier.fillMaxWidth().atelierCard(shape = RoundedCornerShape(22.dp), shadowElevation = 2.dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { feature.launch { images = feature.services.chooseAssistantImages() } },
                    enabled = !state.task.running, modifier = Modifier.tutorialTarget(TutorialTarget.Screenshot)) {
                    Icon(Icons.Default.AddPhotoAlternate, "歌单截图", tint = ResonanceColors.Muted)
                }
                TextField(value = input, onValueChange = { input = it },
                    modifier = Modifier.weight(1f).testTag("assistant-input"), interactionSource = inputInteraction,
                    placeholder = { Text("聊聊音乐，或整理歌单", style = MaterialTheme.typography.bodyMedium, color = ResonanceColors.Dim) },
                    minLines = 1, maxLines = 4,
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent))
                if (state.task.running) {
                    IconButton(onClick = { assistant.cancel() }) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.errorContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Stop,
                                "停止生成",
                                Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                } else {
                    IconButton(
                        onClick = {
                            val text = input; val attachments = images; input = ""; images = emptyList()
                            feature.launch { assistant.chat(text, attachments); feature.onReload(); tutorial?.event(TutorialCompletion.ChatSent) }
                        },
                        enabled = canSend,
                        modifier = Modifier.tutorialTarget(TutorialTarget.AssistantSend),
                    ) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (canSend) ResonanceColors.Primary else ResonanceColors.Soft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                "发送",
                                Modifier.size(18.dp),
                                tint = if (canSend) MaterialTheme.colorScheme.onPrimary else ResonanceColors.Dim,
                            )
                        }
                    }
                }
            }
        }
    }
    }

    if (showSessionsDialog) {
        AlertDialog(
            onDismissRequest = { showSessionsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("对话历史", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { feature.launch { assistant.createSession() }; showSessionsDialog = false }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("新对话")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "会话完全独立存储，切换不消耗额外 Token；每次请求仅携带当前会话最近 16 条上下文。",
                        style = MaterialTheme.typography.bodySmall,
                        color = ResonanceColors.Muted,
                    )
                    if (state.sessions.isEmpty()) {
                        Text("暂无历史对话", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 12.dp))
                    } else {
                        state.sessions.sortedByDescending { it.updatedAt }.forEach { session ->
                            val isCurrent = session.id == state.currentSessionId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        feature.launch { assistant.switchSession(session.id) }
                                        showSessionsDialog = false
                                    },
                                shape = MaterialTheme.shapes.small,
                                color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isCurrent) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            session.title.ifBlank { "新对话" },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            "${session.messages.size} 条消息",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ResonanceColors.Muted,
                                        )
                                    }
                                    if (state.sessions.size > 1) {
                                        IconButton(
                                            onClick = { feature.launch { assistant.deleteSession(session.id) } },
                                            modifier = Modifier.size(28.dp),
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "删除会话",
                                                modifier = Modifier.size(18.dp),
                                                tint = ResonanceColors.Muted,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSessionsDialog = false }) { Text("关闭") }
            },
        )
    }
}

@Composable
internal fun MusicFeatureDialogs() {
    val feature = LocalMusicFeatures.current ?: return
    val assistantState = feature.assistant?.state?.collectAsState()?.value
    assistantState?.screenshotDraft?.let { ScreenshotImportDialog(it) }
    if (feature.showVideoImport) VideoImportDialog(feature)
    if (feature.showOverlayPermissionPrompt) {
        AlertDialog(
            onDismissRequest = { feature.showOverlayPermissionPrompt = false },
            icon = { Icon(Icons.Default.PictureInPicture, contentDescription = null) },
            title = { Text("开启桌面悬浮歌词") },
            text = { Text("在 Android 上显示桌面悬浮歌词需要「显示在其他应用上层」的系统权限。请前往系统设置允许权限。") },
            confirmButton = {
                Button(onClick = {
                    feature.showOverlayPermissionPrompt = false
                    feature.services.requestOverlayPermission()
                }) { Text("前往设置") }
            },
            dismissButton = {
                TextButton(onClick = { feature.showOverlayPermissionPrompt = false }) { Text("取消") }
            },
        )
    }
    if (feature.showGenerateLyrics) {
        val track = feature.player.currentTrack
        AlertDialog(onDismissRequest = { feature.showGenerateLyrics = false }, title = { Text("根据音频生成同步歌词") }, text = {
            Text("将把「${track?.title.orEmpty()}」的音频发送给阿里云百炼语音识别，根据人声时间戳生成歌词。服务按音频时长收费，与聊天 Token 预算分开；本月已处理 ${feature.assistant?.state?.value?.speechSeconds ?: 0} 秒，上限 ${feature.settings.monthlySpeechSeconds} 秒。歌曲可能存在识别错误，原歌词会保留，结果缓存后无需重复付费。")
        }, confirmButton = { TextButton(onClick = { feature.showGenerateLyrics = false; feature.generateLyrics() }) { Text("开始生成") } }, dismissButton = { TextButton(onClick = { feature.showGenerateLyrics = false }) { Text("取消") } })
    }
    feature.reasonTrack?.let { track ->
        var reason by remember(track.id) { mutableStateOf("") }
        AlertDialog(onDismissRequest = { feature.reasonTrack = null }, title = { Text("不喜欢的原因（可选）") }, text = {
            Column { Text("已开始删除「${track.title}」。原因只用于改善后续推荐。"); OutlinedTextField(reason, { reason = it.take(1000) }, label = { Text("原因") }, modifier = Modifier.fillMaxWidth()) }
        }, confirmButton = { TextButton(onClick = { feature.reasonTrack = null; feature.launch { feature.assistant?.recordDislikeReason(track, reason) } }) { Text("提交") } }, dismissButton = { TextButton(onClick = { feature.reasonTrack = null }) { Text("跳过") } })
    }
}

@Composable
private fun VideoImportDialog(feature: MusicFeatureController) {
    var link by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var artist by rememberSaveable { mutableStateOf("") }
    var album by rememberSaveable { mutableStateOf("B 站音乐") }
    var cover by rememberSaveable { mutableStateOf("") }
    var inspected by remember { mutableStateOf(false) }
    var playlistId by remember { mutableStateOf<String?>(null) }
    val state = feature.assistant?.state?.collectAsState()?.value ?: MusicAssistantState()
    AlertDialog(onDismissRequest = { if (!state.task.running) feature.showVideoImport = false }, title = { Text("从 B 站导入音频") }, text = {
        Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(link, { link = it; inspected = false }, label = { Text("视频链接 / BV 号（支持分 P）") }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = { feature.launch { feature.assistant?.inspectVideo(link)?.let { title = it.title; cover = it.coverUrl; inspected = true } } }, enabled = link.isNotBlank() && !state.task.running) { Text("读取视频信息") }
            if (inspected) {
                OutlinedTextField(title, { title = it }, label = { Text("歌名") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(artist, { artist = it }, label = { Text("歌手") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(album, { album = it }, label = { Text("专辑") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AlbumArtwork(0, Modifier.size(80.dp), artworkPath = cover.takeIf(String::isNotBlank))
                    TextButton(onClick = { feature.launch { feature.services.chooseCoverImage()?.let { cover = it } } }) { Text("自定义封面") }
                }
                Text("加入歌单", style = MaterialTheme.typography.labelMedium)
                FilterChip(playlistId == null, { playlistId = null }, label = { Text("仅加入曲库") })
                feature.playlists.forEach { list -> FilterChip(playlistId == list.id, { playlistId = list.id }, label = { Text(list.name) }) }
            }
            if (state.task.running) MusicTaskProgress(state.task.progress, feature.assistant?.let { it::cancel })
            if (feature.message.isNotBlank()) Text(feature.message, color = MaterialTheme.colorScheme.primary)
        }
    }, confirmButton = { Button(onClick = { feature.launch { feature.assistant?.importVideo(VideoImportRequest(link, title.trim(), artist.trim(), album.trim(), cover, playlistId)); feature.onReload(); feature.showVideoImport = false } }, enabled = inspected && title.isNotBlank() && artist.isNotBlank() && !state.task.running) { Text("下载并入库") } }, dismissButton = { TextButton(onClick = { feature.assistant?.cancel(); feature.showVideoImport = false }) { Text(if (state.task.running) "取消任务" else "关闭") } })
}

@Composable
internal fun TranslationControls(onOpenAnotherScreen: () -> Unit = {}) {
    val feature = LocalMusicFeatures.current ?: return
    Column {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val localTrack = feature.player.currentTrack?.takeUnless { it.id.startsWith("together:") }
            TextButton(onClick = feature::generateTextLyrics, enabled = localTrack != null && !feature.generatingTextLyrics && !feature.generatingLyrics) {
                Text(if (feature.generatingTextLyrics) "AI 正在生成文本…" else "AI 生成歌词文本")
            }
            TextButton(onClick = { onOpenAnotherScreen(); feature.showGenerateLyrics = true }, enabled = localTrack != null && !feature.generatingLyrics && !feature.generatingTextLyrics) {
                Text(if (feature.generatingLyrics) "正在识别音频…" else "音频识别同步歌词")
            }
            TextButton(onClick = { feature.translate() }, enabled = !feature.translating && !feature.generatingTextLyrics && !feature.generatingLyrics && feature.lyrics is LyricsUiState.Ready) { Text(if (feature.translating) "正在翻译…" else "翻译为${feature.settings.translationLanguage.trim()}") }
            if (feature.translated?.trackId == feature.player.currentTrack?.id) TextButton(onClick = { feature.translate(true) }, enabled = !feature.translating && !feature.generatingTextLyrics && !feature.generatingLyrics) { Text("重译") }
            TextButton(onClick = { onOpenAnotherScreen(); feature.onNavigate(LibraryDestination.Settings) }) { Text("语言与显示") }
        }
        Text("AI 文本可能缺失或不准确，会使用模型额度；音频识别需另行确认上传与计费。",
            style = MaterialTheme.typography.bodySmall, color = ResonanceColors.Muted)
        if (feature.textLyricsError.isNotBlank()) Text(feature.textLyricsError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        if (feature.translationError.isNotBlank()) Text(feature.translationError, modifier = Modifier.testTag("lyrics-translation-error"),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
}

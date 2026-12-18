package com.resonance.player.ai

import com.resonance.player.model.*
import com.resonance.player.io.readUpTo
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.nio.charset.StandardCharsets.UTF_8

data class AiReply(val message: JSONObject, val usage: AssistantUsage)
interface MusicAiTransport {
    suspend fun complete(connection: AiConnection, messages: JSONArray, tools: JSONArray? = null, maxTokens: Int = 3000): AiReply
    suspend fun streamComplete(
        connection: AiConnection,
        messages: JSONArray,
        tools: JSONArray? = null,
        maxTokens: Int = 3000,
        onDelta: (String) -> Unit = {},
    ): AiReply = complete(connection, messages, tools, maxTokens)
}

/** Provider-neutral wire client. Native music tools execute locally, never model-provided shell code. */
class MusicAiClient(private val openConnection: (URI) -> HttpURLConnection = { it.toURL().openConnection() as HttpURLConnection }) : MusicAiTransport {

    private fun buildEndpoint(connection: AiConnection): Pair<AiConnection, URI> {
        val cleaned = connection.copy(
            baseUrl = connection.baseUrl.trim(),
            model = connection.model.trim(),
            apiKey = sanitizeApiKey(connection.apiKey),
        )
        require(cleaned.configured) { "请在设置中填写 ${cleaned.provider.label} 的 HTTPS 接口、模型和 API Key" }
        val resolved = effectiveConnection(cleaned)
        val base = resolved.baseUrl.trim().trimEnd('/')
        val endpoint = URI(if (base.endsWith("/chat/completions")) base else "$base/chat/completions")
        require(endpoint.scheme == "https" && endpoint.userInfo == null && !endpoint.host.isNullOrBlank()) { "AI 接口必须是有效 HTTPS 地址" }
        return resolved to endpoint
    }

    private fun buildRequestBody(
        original: AiConnection,
        resolved: AiConnection,
        endpoint: URI,
        messages: JSONArray,
        tools: JSONArray?,
        maxTokens: Int,
        stream: Boolean,
    ): JSONObject {
        val isReasoner = original.model.contains("reasoner", ignoreCase = true)
        val effectiveTokens = if (isReasoner && maxTokens < 1024) 1024 else maxTokens
        val request = JSONObject().put("model", resolved.model.trim()).put("messages", messages)
            .put("max_tokens", effectiveTokens).put("stream", stream)
        if (stream) {
            request.put("stream_options", JSONObject().put("include_usage", true))
        }
        if (!isReasoner) request.put("temperature", 0.3)
        // The official Flash/V4 endpoints now default to high-effort thinking. These short
        // music/tool requests expect final content; keep legacy reasoner selections unchanged.
        if (endpoint.host.equals("api.deepseek.com", ignoreCase = true) && original.model.trim().lowercase() in
            setOf("deepseek-flash", "deepseek-v4-flash", "deepseek-v4-flash-vision-exp", "deepseek-v4-pro")) {
            request.put("thinking", JSONObject().put("type", "disabled"))
        }
        if (resolved.model != original.model.trim()) {
            request.put("thinking", JSONObject().put("type", if (isReasoner) "enabled" else "disabled"))
        }
        // Alibaba DashScope Qwen3 / Qwen3-VL models reject non-streaming calls unless enable_thinking=false
        // is set explicitly; disabling thinking also keeps tool-calling turns fast and deterministic.
        val hostLower = endpoint.host.orEmpty().lowercase()
        val isDashScope = hostLower == "dashscope.aliyuncs.com" || hostLower == "dashscope-intl.aliyuncs.com"
        val modelLower = resolved.model.trim().lowercase()
        if (isDashScope && modelLower.contains("qwen3") && !modelLower.contains("thinking")) {
            request.put("enable_thinking", false)
        }
        if (tools != null) request.put("tools", tools).put("tool_choice", "auto")
        return request
    }

    private fun extractUsage(usage: JSONObject?): AssistantUsage {
        if (usage == null) return AssistantUsage()
        val input = usage.optLong("prompt_tokens", usage.optLong("input_tokens", 0))
        val cached = usage.optLong(
            "prompt_cache_hit_tokens",
            usage.optJSONObject("prompt_tokens_details")?.optLong("cached_tokens")
                ?: usage.optJSONObject("input_tokens_details")?.optLong("cached_tokens")
                ?: 0,
        )
        val output = usage.optLong("completion_tokens", usage.optLong("output_tokens", 0))
        return AssistantUsage(input, cached, output)
    }

    private fun formatApiError(connection: AiConnection, code: Int, rawText: String): String {
        val redactedKey = sanitizeApiKey(connection.apiKey)
        val detail = runCatching {
            val json = JSONObject(rawText)
            val errObj = json.optJSONObject("error")
            val fromErrObj = errObj?.let { obj ->
                listOf("message", "msg", "detail").firstNotNullOfOrNull { k ->
                    if (!obj.isNull(k)) obj.optString(k).takeIf(String::isNotBlank) else null
                }
            }
            val fromTop = listOf("error", "message", "msg", "detail").firstNotNullOfOrNull { k ->
                val v = json.opt(k)
                if (v is String && v.isNotBlank()) v else null
            }
            fromErrObj ?: fromTop ?: rawText
        }.getOrElse { rawText }
            .let { if (redactedKey.isNotEmpty()) it.replace(redactedKey, "[已隐藏]") else it }
            .trim()
            .take(260)
        val hint = when (code) {
            301, 302, 307, 308 -> "（接口发生重定向，请填写最终 HTTPS 地址）"
            401 -> "（API Key 无效、已过期或格式有误）"
            402 -> "（账户余额不足，请检查服务商额度）"
            403 -> "（无权访问该模型，请检查模型名称或账号权限）"
            404 -> "（接口地址或模型名称不存在，请核对后重试）"
            429 -> "（请求过于频繁或额度不足，请稍后重试）"
            in 500..599 -> "（服务商接口暂时异常，请稍后重试）"
            else -> ""
        }
        return "${connection.provider.label} 请求失败（HTTP $code）$hint${if (detail.isNotBlank()) "：$detail" else ""}"
    }

    override suspend fun complete(connection: AiConnection, messages: JSONArray, tools: JSONArray?, maxTokens: Int): AiReply = withContext(Dispatchers.IO) {
        val (resolved, endpoint) = buildEndpoint(connection)
        val request = buildRequestBody(connection, resolved, endpoint, messages, tools, maxTokens, stream = false)
        val http = openConnection(endpoint)
        val cancellation = CoroutineScope(currentCoroutineContext()).launch(Dispatchers.Default) { try { awaitCancellation() } finally { http.disconnect() } }
        try {
            http.requestMethod = "POST"
            http.instanceFollowRedirects = false
            http.connectTimeout = 15_000
            http.readTimeout = 90_000
            http.doOutput = true
            http.setRequestProperty("Authorization", "Bearer ${resolved.apiKey}")
            http.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            val payload = request.toString().toByteArray(UTF_8)
            // A non-replayable POST: a broken connection must not silently send a paid request twice.
            http.setFixedLengthStreamingMode(payload.size)
            http.outputStream.use { it.write(payload) }
            coroutineContext.ensureActive()
            val code = http.responseCode
            val stream = if (code in 200..299) http.inputStream else http.errorStream
            val raw = stream?.use { it.readUpTo(4_000_001) } ?: byteArrayOf()
            require(raw.size <= 4_000_000) { "AI 返回内容过大" }
            val rawText = String(raw, UTF_8)
            check(code in 200..299) { formatApiError(resolved, code, rawText) }
            val json = runCatching { JSONObject(rawText) }.getOrElse { error("AI 接口返回了无法解析的内容（HTTP $code）") }
            val message = json.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message") ?: error("AI 没有返回消息")
            AiReply(message, extractUsage(json.optJSONObject("usage")))
        } catch (error: java.io.IOException) {
            coroutineContext.ensureActive()
            throw java.io.IOException("AI 连接中断，未自动重发；请检查网络后手动重试（未取得本次用量）", error)
        } finally { cancellation.cancel(); http.disconnect() }
    }

    override suspend fun streamComplete(
        connection: AiConnection,
        messages: JSONArray,
        tools: JSONArray?,
        maxTokens: Int,
        onDelta: (String) -> Unit,
    ): AiReply = withContext(Dispatchers.IO) {
        val (resolved, endpoint) = buildEndpoint(connection)
        val request = buildRequestBody(connection, resolved, endpoint, messages, tools, maxTokens, stream = true)
        val http = openConnection(endpoint)
        val cancellation = CoroutineScope(currentCoroutineContext()).launch(Dispatchers.Default) { try { awaitCancellation() } finally { http.disconnect() } }
        var fallbackToSync = false
        try {
            http.requestMethod = "POST"
            http.instanceFollowRedirects = false
            http.connectTimeout = 15_000
            http.readTimeout = 90_000
            http.doOutput = true
            http.setRequestProperty("Authorization", "Bearer ${resolved.apiKey}")
            http.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            http.setRequestProperty("Accept", "text/event-stream, application/json")
            val payload = request.toString().toByteArray(UTF_8)
            http.setFixedLengthStreamingMode(payload.size)
            http.outputStream.use { it.write(payload) }
            coroutineContext.ensureActive()
            val code = http.responseCode
            if (code !in 200..299) {
                val raw = http.errorStream?.use { it.readUpTo(500_000) } ?: byteArrayOf()
                val rawText = String(raw, UTF_8)
                // Only fall back when the server explicitly rejects streaming/stream_options with 400/422 (no billing).
                if ((code == 400 || code == 422) &&
                    (rawText.contains("stream", ignoreCase = true) || rawText.contains("include_usage", ignoreCase = true))
                ) {
                    fallbackToSync = true
                } else {
                    error(formatApiError(resolved, code, rawText))
                }
            }
            if (!fallbackToSync) {
                val contentType = http.contentType.orEmpty().lowercase()
                if (contentType.contains("application/json")) {
                    val raw = http.inputStream.use { it.readUpTo(4_000_001) }
                    require(raw.size <= 4_000_000) { "AI 返回内容过大" }
                    val json = runCatching { JSONObject(String(raw, UTF_8)) }.getOrElse { error("AI 接口返回了无法解析的内容（HTTP $code）") }
                    val message = json.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message") ?: error("AI 没有返回消息")
                    val text = if (message.isNull("content")) "" else message.optString("content", "")
                    if (text.isNotEmpty()) onDelta(text)
                    return@withContext AiReply(message, extractUsage(json.optJSONObject("usage")))
                }
                val contentBuilder = StringBuilder()
                val reasoningBuilder = StringBuilder()
                data class ToolBuilder(var id: String = "", var name: String = "", val args: StringBuilder = StringBuilder())
                val toolBuilders = sortedMapOf<Int, ToolBuilder>()
                var usage = AssistantUsage()
                var totalBytes = 0
                BufferedReader(InputStreamReader(http.inputStream, UTF_8)).use { reader ->
                    while (true) {
                        coroutineContext.ensureActive()
                        val line = reader.readLine() ?: break
                        totalBytes += line.length + 1
                        require(totalBytes <= 4_000_000) { "AI 返回内容过大" }
                        val trimmed = line.trim()
                        if (trimmed.isEmpty() || trimmed.startsWith(":")) continue
                        // Handle proxies that return raw JSON without SSE prefix despite omitting Content-Type.
                        if (trimmed.startsWith("{") && contentBuilder.isEmpty() && toolBuilders.isEmpty()) {
                            val rest = buildString {
                                append(trimmed)
                                while (true) {
                                    val next = reader.readLine() ?: break
                                    append('\n').append(next)
                                    require(length <= 4_000_000) { "AI 返回内容过大" }
                                }
                            }
                            val json = runCatching { JSONObject(rest) }.getOrNull()
                            val msg = json?.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")
                            if (msg != null) {
                                val text = if (msg.isNull("content")) "" else msg.optString("content", "")
                                if (text.isNotEmpty()) onDelta(text)
                                return@withContext AiReply(msg, extractUsage(json.optJSONObject("usage")))
                            }
                        }
                        if (!trimmed.startsWith("data:")) continue
                        val data = trimmed.removePrefix("data:").trim()
                        if (data == "[DONE]") break
                        val chunk = runCatching { JSONObject(data) }.getOrNull() ?: continue
                        chunk.optJSONObject("usage")?.let { usage = extractUsage(it) }
                        val choice = chunk.optJSONArray("choices")?.optJSONObject(0) ?: continue
                        val delta = choice.optJSONObject("delta") ?: choice.optJSONObject("message") ?: continue
                        if (!delta.isNull("content")) {
                            val piece = delta.optString("content", "")
                            if (piece.isNotEmpty()) {
                                contentBuilder.append(piece)
                                onDelta(piece)
                            }
                        }
                        if (!delta.isNull("reasoning_content")) {
                            val piece = delta.optString("reasoning_content", "")
                            if (piece.isNotEmpty()) reasoningBuilder.append(piece)
                        }
                        val tcArray = delta.optJSONArray("tool_calls")
                        if (tcArray != null) {
                            for (i in 0 until tcArray.length()) {
                                val tc = tcArray.optJSONObject(i) ?: continue
                                val idx = tc.optInt("index", i)
                                val builder = toolBuilders.getOrPut(idx) { ToolBuilder() }
                                if (!tc.isNull("id")) {
                                    val id = tc.optString("id", "")
                                    if (id.isNotEmpty()) builder.id = id
                                }
                                val fn = tc.optJSONObject("function")
                                if (fn != null) {
                                    if (!fn.isNull("name")) {
                                        val n = fn.optString("name", "")
                                        if (n.isNotEmpty()) builder.name += n
                                    }
                                    if (!fn.isNull("arguments")) {
                                        val a = fn.optString("arguments", "")
                                        if (a.isNotEmpty()) builder.args.append(a)
                                    }
                                }
                            }
                        }
                    }
                }
                val assembled = JSONObject().put("role", "assistant")
                if (contentBuilder.isNotEmpty()) assembled.put("content", contentBuilder.toString())
                else assembled.put("content", JSONObject.NULL)
                if (reasoningBuilder.isNotEmpty()) assembled.put("reasoning_content", reasoningBuilder.toString())
                if (toolBuilders.isNotEmpty()) {
                    val calls = JSONArray()
                    toolBuilders.values.forEachIndexed { idx, tb ->
                        calls.put(
                            JSONObject()
                                .put("id", tb.id.ifBlank { "call_$idx" })
                                .put("type", "function")
                                .put("function", JSONObject().put("name", tb.name).put("arguments", tb.args.toString().ifBlank { "{}" })),
                        )
                    }
                    assembled.put("tool_calls", calls)
                }
                return@withContext AiReply(assembled, usage)
            }
        } catch (error: java.io.IOException) {
            coroutineContext.ensureActive()
            throw java.io.IOException("AI 连接中断，未自动重发；请检查网络后手动重试（未取得本次用量）", error)
        } finally { cancellation.cancel(); http.disconnect() }
        complete(connection, messages, tools, maxTokens).also { reply ->
            val text = if (reply.message.isNull("content")) "" else reply.message.optString("content", "")
            if (text.isNotEmpty()) onDelta(text)
        }
    }

    companion object {
        /** Retired official aliases keep their original thinking intent; custom endpoints stay intact. */
        fun effectiveConnection(connection: AiConnection): AiConnection {
            val official = runCatching { URI(connection.baseUrl.trim()).host.equals("api.deepseek.com", true) }.getOrDefault(false)
            return if (official && connection.model.trim().lowercase() in setOf("deepseek-chat", "deepseek-reasoner")) connection.copy(model = "deepseek-flash") else connection
        }
        fun cleanJson(text: String): String = text.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        fun objects(text: String): JSONArray {
            val cleaned = cleanJson(text)
            val start = cleaned.indexOf('['); val end = cleaned.lastIndexOf(']')
            require(start >= 0 && end > start) { "AI 未返回可解析的歌曲列表" }
            return JSONArray(cleaned.substring(start, end + 1))
        }
    }
}

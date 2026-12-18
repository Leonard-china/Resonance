package com.resonance.player.features

import com.resonance.player.ai.MusicAiClient
import com.resonance.player.model.AiConnection
import com.resonance.player.model.AiProvider
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Test
import kotlin.test.*

class MusicAiWireTest {
    private open class Connection : HttpURLConnection(URL("https://example.invalid/chat/completions")) {
        val written = ByteArrayOutputStream()
        val payloadLength get() = fixedContentLength
        override fun connect() {}
        override fun disconnect() {}
        override fun usingProxy() = false
        override fun getOutputStream() = written
        override fun getResponseCode() = 200
        override fun getInputStream(): java.io.InputStream = ByteArrayInputStream("""{"choices":[{"message":{"role":"assistant","content":"1,2"}}],"usage":{"prompt_tokens":10,"completion_tokens":2}}""".toByteArray())
    }
    @Test fun officialFlashRequestsFinalContentWhileGenericEndpointsAndReasonersKeepTheirContract() = runBlocking {
        for ((host, model, thinking) in listOf(
            Triple("api.deepseek.com", "deepseek-flash", "disabled"),
            Triple("api.deepseek.com", "deepseek-v4-pro", "disabled"),
            Triple("api.deepseek.com", "deepseek-chat", "disabled"),
            Triple("api.deepseek.com", "deepseek-reasoner", "enabled"),
            Triple("example.invalid", "deepseek-flash", null),
            Triple("example.invalid", "deepseek-chat", null),
        )) {
            val connection = Connection()
            val client = MusicAiClient { connection }
            val reply = client.complete(AiConnection(AiProvider.DeepSeek, "https://$host/v1", model, "fixture-only"),
                JSONArray().put(JSONObject().put("role", "user").put("content", "请选择编号")), maxTokens = 128)
            val body = JSONObject(connection.written.toString("UTF-8"))
            assertEquals(thinking != null, body.has("thinking"))
            if (thinking != null) assertEquals(thinking, body.getJSONObject("thinking").getString("type"))
            assertEquals(if (host == "api.deepseek.com" && model in setOf("deepseek-chat", "deepseek-reasoner")) "deepseek-flash" else model, body.getString("model"))
            assertEquals(if (model.contains("reasoner")) 1024 else 128, body.getInt("max_tokens"))
            assertEquals(!model.contains("reasoner"), body.has("temperature"))
            assertEquals("1,2", reply.message.getString("content"))
            assertEquals(2L, reply.usage.outputTokens)
            assertFalse(connection.instanceFollowRedirects)
            assertEquals(connection.written.size(), connection.payloadLength)
        }
    }

    @Test fun brokenConnectionIsNotReplayedAndReportsUnknownUsage() = runBlocking {
        var opened = 0
        val client = MusicAiClient {
            opened++
            object : Connection() {
                override fun getInputStream(): java.io.InputStream = throw java.io.IOException("connection closed")
            }
        }
        val error = assertFailsWith<java.io.IOException> {
            client.complete(AiConnection(AiProvider.DeepSeek, "https://example.invalid/v1", "fixture", "fixture-only"),
                JSONArray().put(JSONObject().put("role", "user").put("content", "fixture")))
        }
        assertEquals(1, opened)
        assertContains(error.message.orEmpty(), "未自动重发")
        assertContains(error.message.orEmpty(), "未取得本次用量")
    }

    @Test fun dashScopeQwen3DisablesThinkingAndSanitizesBearerPrefix() = runBlocking {
        val connection = object : Connection() {
            val headers = mutableMapOf<String, String>()
            override fun setRequestProperty(key: String?, value: String?) {
                if (key != null && value != null) headers[key] = value
            }
        }
        val client = MusicAiClient { connection }
        client.complete(
            AiConnection(AiProvider.Qwen, "https://dashscope.aliyuncs.com/compatible-mode/v1", "qwen3-vl-flash", "Bearer sk-test-123 \n"),
            JSONArray().put(JSONObject().put("role", "user").put("content", "你好")),
            maxTokens = 64,
        )
        val body = JSONObject(connection.written.toString("UTF-8"))
        assertEquals(false, body.getBoolean("enable_thinking"))
        assertEquals("Bearer sk-test-123", connection.headers["Authorization"])
    }

    @Test fun streamingSseAssemblesContentReasoningToolCallsAndUsage() = runBlocking {
        val sse = listOf(
            """data: {"choices":[{"delta":{"role":"assistant","reasoning_content":"先查曲库","content":"好的，"}}]}""",
            """data: {"choices":[{"delta":{"content":"正在处理"}}]}""",
            """data: {"choices":[{"delta":{"tool_calls":[{"index":0,"id":"call_1","type":"function","function":{"name":"search_","arguments":"{\"query\":"}}]}}]}""",
            """data: {"choices":[{"delta":{"tool_calls":[{"index":0,"function":{"name":"library","arguments":"\"晴天\"}"}}]}}]}""",
            """data: {"choices":[],"usage":{"prompt_tokens":20,"completion_tokens":8}}""",
            """data: [DONE]""",
        ).joinToString("\n\n")
        val connection = object : Connection() {
            override fun getContentType() = "text/event-stream; charset=utf-8"
            override fun getInputStream() = ByteArrayInputStream(sse.toByteArray())
        }
        val client = MusicAiClient { connection }
        val deltas = mutableListOf<String>()
        val reply = client.streamComplete(
            AiConnection(AiProvider.DeepSeek, "https://api.deepseek.com/v1", "deepseek-flash", "sk-fixture"),
            JSONArray().put(JSONObject().put("role", "user").put("content", "帮我找晴天")),
            onDelta = { deltas += it },
        )
        assertEquals(listOf("好的，", "正在处理"), deltas)
        assertEquals("好的，正在处理", reply.message.getString("content"))
        assertEquals("先查曲库", reply.message.getString("reasoning_content"))
        val call = reply.message.getJSONArray("tool_calls").getJSONObject(0)
        assertEquals("call_1", call.getString("id"))
        assertEquals("search_library", call.getJSONObject("function").getString("name"))
        assertEquals("""{"query":"晴天"}""", call.getJSONObject("function").getString("arguments"))
        assertEquals(20L, reply.usage.inputTokens)
        assertEquals(8L, reply.usage.outputTokens)
    }

    @Test fun apiErrorFormattingAddsHintAndRedactsSecretKey() = runBlocking {
        val secret = "sk-secret-key-999"
        val connection = object : Connection() {
            override fun getResponseCode() = 401
            override fun getErrorStream() = ByteArrayInputStream("""{"message":"invalid key $secret"}""".toByteArray())
        }
        val client = MusicAiClient { connection }
        val err = assertFailsWith<IllegalStateException> {
            client.complete(
                AiConnection(AiProvider.Custom, "https://example.invalid/v1", "test-model", secret),
                JSONArray().put(JSONObject().put("role", "user").put("content", "hi")),
            )
        }
        val msg = err.message.orEmpty()
        assertContains(msg, "HTTP 401")
        assertContains(msg, "API Key 无效")
        assertFalse(secret in msg, "API key must be redacted from error messages")
    }
}

package com.resonance.player.features

import com.resonance.player.ai.AiReply
import com.resonance.player.ai.MusicAiTransport
import com.resonance.player.model.*
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.*

class AssistantResilienceTest {
    private class SimpleLibrary : MusicLibraryAccess {
        val songs = mutableListOf(
            Track("t1", "晴天", "周杰伦", "叶惠美", "4:29", 1, isFavorite = true, sourceUri = "file:///t1.mp3"),
            Track("t2", "稻香", "周杰伦", "魔杰座", "3:43", 2, isFavorite = false, sourceUri = "file:///t2.mp3"),
        )
        val lists = mutableListOf<Playlist>()
        override suspend fun tracks() = songs.toList()
        override suspend fun playlists() = lists.toList()
        override suspend fun savePlaylists(playlists: List<Playlist>) { lists.clear(); lists.addAll(playlists) }
        override suspend fun update(track: Track) {}
        override suspend fun favorite(track: Track, value: Boolean) {}
        override suspend fun delete(track: Track) = DeleteTrackReport(true, true, "ok", setOf(track.id))
        override suspend fun importAudio(path: Path, request: VideoImportRequest, cover: Path?) = songs.first()
        override suspend fun transcode(input: Path, output: Path, request: VideoImportRequest, cover: Path?) {}
    }

    @Test fun fallsBackToConfiguredProviderWhenDefaultQwenIsUnconfigured() = runBlocking {
        val root = Files.createTempDirectory("resonance-ai-fallback-")
        try {
            val usedProviders = mutableListOf<AiProvider>()
            val transport = object : MusicAiTransport {
                override suspend fun complete(connection: AiConnection, messages: JSONArray, tools: JSONArray?, maxTokens: Int): AiReply {
                    usedProviders += connection.provider
                    // Verify single leading system message (no multi-system HTTP 400).
                    val systemIndices = (0 until messages.length()).filter { messages.getJSONObject(it).optString("role") == "system" }
                    assertEquals(listOf(0), systemIndices, "Only a single leading system message is allowed")
                    return AiReply(JSONObject().put("role", "assistant").put("content", "你好，我是 DeepSeek"), AssistantUsage(10, 0, 5))
                }
            }
            val runtime = JvmMusicAssistant(MusicJsonStore(root.resolve("state")), root, SimpleLibrary(), client = transport)
            // User configured DeepSeek but assistantProvider is still the default Qwen!
            runtime.saveSettings(
                MusicFeatureSettings(
                    connections = listOf(
                        AiConnection(AiProvider.Qwen, apiKey = ""),
                        AiConnection(AiProvider.DeepSeek, apiKey = "sk-deepseek-fixture"),
                    ),
                    assistantProvider = AiProvider.Qwen,
                ),
            )
            runtime.chat("你好")
            assertEquals(listOf(AiProvider.DeepSeek), usedProviders)
            assertEquals("你好，我是 DeepSeek", runtime.state.value.messages.last().content)
            assertContains(runtime.state.value.messages.last().model.orEmpty(), "DeepSeek")
        } finally {
            Files.walk(root).use { it.sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists) }
        }
    }

    @Test fun emptyToolArgumentsAndPlayModeToolWorkWithoutCrashing() = runBlocking {
        val root = Files.createTempDirectory("resonance-ai-tools-")
        try {
            var turn = 0
            val transport = object : MusicAiTransport {
                override suspend fun complete(connection: AiConnection, messages: JSONArray, tools: JSONArray?, maxTokens: Int): AiReply {
                    val systemIndices = (0 until messages.length()).filter { messages.getJSONObject(it).optString("role") == "system" }
                    assertEquals(listOf(0), systemIndices, "Tool receipts must fold into leading system message")
                    turn++
                    return if (turn == 1) {
                        val calls = JSONArray()
                            .put(
                                JSONObject().put("id", "c1").put("type", "function")
                                    .put("function", JSONObject().put("name", "next_track").put("arguments", "")),
                            )
                            .put(
                                JSONObject().put("id", "c2").put("type", "function")
                                    .put("function", JSONObject().put("name", "set_play_mode").put("arguments", """{"mode":"shuffle"}""")),
                            )
                        AiReply(JSONObject().put("role", "assistant").put("content", JSONObject.NULL).put("tool_calls", calls), AssistantUsage(10, 0, 5))
                    } else {
                        AiReply(JSONObject().put("role", "assistant").put("content", "已切换随机播放并跳到下一首"), AssistantUsage(12, 0, 6))
                    }
                }
            }
            val runtime = JvmMusicAssistant(MusicJsonStore(root.resolve("state")), root, SimpleLibrary(), client = transport)
            runtime.saveSettings(MusicFeatureSettings(connections = listOf(AiConnection(AiProvider.Qwen, apiKey = "sk-fixture"))))
            runtime.chat("开启随机播放并切下一首")
            assertEquals("已切换随机播放并跳到下一首", runtime.state.value.messages.last().content)
            assertTrue(runtime.state.value.actions.any { it.kind == "next" })
            assertTrue(runtime.state.value.actions.any { it.kind == "play_mode" && it.target == "shuffle" })
        } finally {
            Files.walk(root).use { it.sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists) }
        }
    }

    @Test fun corruptEncryptedCredentialDoesNotBrickSettingsLoad() {
        val encoded = MusicFeatureCodec.encode(
            MusicFeatureSettings(
                connections = listOf(AiConnection(AiProvider.DeepSeek, apiKey = "ok-key")),
                assistantProvider = AiProvider.DeepSeek,
                bilibiliCookie = "bad-cookie",
            ),
            encrypt = { "keystore:$it" },
        )
        val decoded = MusicFeatureCodec.settings(encoded) { raw ->
            if (raw.contains("bad-cookie")) throw javax.crypto.AEADBadTagException("simulated invalidated keystore")
            raw.removePrefix("keystore:")
        }
        assertEquals("ok-key", decoded.connections.first { it.provider == AiProvider.DeepSeek }.apiKey)
        assertEquals("", decoded.bilibiliCookie)
    }
}

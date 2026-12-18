package com.resonance.player.features

import com.resonance.player.model.*
import org.json.JSONArray
import org.json.JSONObject

object MusicFeatureCodec {
    private fun safeDecrypt(raw: String, decrypt: (String) -> String): String =
        if (raw.isBlank()) "" else runCatching { decrypt(raw) }.getOrDefault("")

    fun settings(json: JSONObject?, decrypt: (String) -> String = { it }): MusicFeatureSettings {
        if (json == null) return MusicFeatureSettings()
        val connections = json.optJSONArray("connections")?.let { a -> (0 until a.length()).mapNotNull { i ->
            val c = a.optJSONObject(i) ?: return@mapNotNull null
            val provider = AiProvider.entries.firstOrNull { it.name == c.optString("provider") } ?: return@mapNotNull null
            AiConnection(provider, c.optString("baseUrl", provider.url), c.optString("model", provider.defaultModel), safeDecrypt(c.optString("key"), decrypt), c.optBoolean("vision", provider != AiProvider.DeepSeek))
        } }?.takeIf { it.isNotEmpty() } ?: MusicFeatureSettings().connections
        return MusicFeatureSettings(connections,
            AiProvider.entries.firstOrNull { it.name == json.optString("assistant") } ?: AiProvider.Qwen,
            AiProvider.entries.firstOrNull { it.name == json.optString("vision") } ?: AiProvider.Qwen,
            json.optBoolean("recommendationsEnabled"), json.optBoolean("backgroundRecommendations"),
            json.optInt("intervalHours", 24).coerceIn(1, 168), json.optInt("recommendationCount", 5).coerceIn(1, 30),
            json.optLong("monthlyTokenLimit", 1_000_000).coerceIn(10_000, 100_000_000),
            json.optBoolean("floatingLyrics"), json.optBoolean("floatingLyricsLocked"), json.optInt("floatingLyricsSize", 24).coerceIn(14, 56),
            json.optString("translationLanguage", "中文").take(40),
            LyricDisplay.entries.firstOrNull { it.name == json.optString("lyricDisplay") } ?: LyricDisplay.Bilingual,
            safeDecrypt(json.optString("bilibiliCookie"), decrypt), safeDecrypt(json.optString("speechApiKey"), decrypt),
            json.optString("speechUrl", "wss://dashscope.aliyuncs.com/api-ws/v1/inference"), json.optInt("monthlySpeechSeconds", 3600).coerceIn(60, 360000),
            ScreenshotRecognition.entries.firstOrNull { it.name == json.optString("screenshotRecognition") } ?: ScreenshotRecognition.LocalOcr,
            RecommendationMode.entries.firstOrNull { it.name == json.optString("recommendationMode") } ?: RecommendationMode.Source,
            json.optInt("recommendationCooldownDays", 7).coerceIn(1, 365),
            json.optInt("temporaryStorageMb", 512).coerceIn(64, 8192),
            json.optBoolean("preserveOriginalAudio", true), json.optBoolean("bilibiliFallback", true),
            json.optString("preferredBilibiliUids").take(500), json.optBoolean("recommendationsUnmeteredOnly"))
    }
    fun encode(s: MusicFeatureSettings, encrypt: (String) -> String = { it }): JSONObject = JSONObject()
        .put("connections", JSONArray(s.connections.map { c -> JSONObject().put("provider", c.provider.name).put("baseUrl", c.baseUrl.trim()).put("model", c.model.trim()).put("key", encrypt(c.apiKey.trim())).put("vision", c.vision) }))
        .put("assistant", s.assistantProvider.name).put("vision", s.visionProvider.name)
        .put("recommendationsEnabled", s.recommendationsEnabled).put("backgroundRecommendations", s.backgroundRecommendations)
        .put("intervalHours", s.intervalHours.coerceIn(1, 168)).put("recommendationCount", s.recommendationCount.coerceIn(1, 30)).put("monthlyTokenLimit", s.monthlyTokenLimit)
        .put("floatingLyrics", s.floatingLyrics).put("floatingLyricsLocked", s.floatingLyricsLocked).put("floatingLyricsSize", s.floatingLyricsSize.coerceIn(14, 56))
        .put("translationLanguage", s.translationLanguage.take(40)).put("lyricDisplay", s.lyricDisplay.name).put("bilibiliCookie", encrypt(s.bilibiliCookie))
        .put("speechApiKey", encrypt(s.speechApiKey)).put("speechUrl", s.speechUrl).put("monthlySpeechSeconds", s.monthlySpeechSeconds)
        .put("screenshotRecognition", s.screenshotRecognition.name)
        .put("recommendationMode", s.recommendationMode.name).put("recommendationCooldownDays", s.recommendationCooldownDays.coerceIn(1, 365))
        .put("temporaryStorageMb", s.temporaryStorageMb.coerceIn(64, 8192)).put("preserveOriginalAudio", s.preserveOriginalAudio)
        .put("bilibiliFallback", s.bilibiliFallback).put("preferredBilibiliUids", s.preferredBilibiliUids.take(500))
        .put("recommendationsUnmeteredOnly", s.recommendationsUnmeteredOnly)
    fun track(t: Track): JSONObject = JSONObject().put("id", t.id).put("title", t.title).put("artist", t.artist).put("album", t.album)
        .put("duration", t.durationText).put("seed", t.artworkSeed).put("favorite", t.isFavorite).put("source", t.sourceUri).put("artwork", t.artworkPath).put("mime", t.mimeType)
    fun track(j: JSONObject): Track = Track(j.getString("id"), j.getString("title"), j.optString("artist", "未知歌手"), j.optString("album", "本地音乐"), j.optString("duration", "0:00"), j.optInt("seed"), j.optBoolean("favorite"), j.optString("source").takeIf { it.isNotBlank() && it != "null" }, j.optString("artwork").takeIf { it.isNotBlank() && it != "null" }, j.optString("mime", "audio/mpeg"))
    fun tracks(a: JSONArray?): List<Track> = if (a == null) emptyList() else (0 until a.length()).mapNotNull { runCatching { track(a.getJSONObject(it)) }.getOrNull() }
}

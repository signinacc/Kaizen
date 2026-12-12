package com.animexdevil.kaizen.domain.youtube

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/** A locally stored allowlist for explicit study videos and playlists. */
data class YouTubeWhitelistRules(
    val videoIds: Set<String> = emptySet(),
    val playlistIds: Set<String> = emptySet()
) {
    fun allows(url: String?): Boolean {
        val target = YouTubeUrl.parse(url) ?: return false
        return target.videoId?.let(videoIds::contains) == true ||
            target.playlistId?.let(playlistIds::contains) == true
    }
}

data class YouTubeUrlTarget(val videoId: String?, val playlistId: String?)

/**
 * Strict URL parsing shared by entry validation and browser accessibility enforcement.
 * Only YouTube's canonical web hosts are accepted; arbitrary URLs containing `v=` or `list=`
 * cannot accidentally become allowlist entries.
 */
object YouTubeUrl {
    private val validVideoId = Regex("^[A-Za-z0-9_-]{11}$")
    private val validPlaylistId = Regex("^[A-Za-z0-9_-]{6,64}$")
    private val acceptedHosts = setOf("youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com")

    fun parse(input: String?): YouTubeUrlTarget? {
        val value = input?.trim()?.takeIf(String::isNotEmpty) ?: return null
        val withScheme = if (value.startsWith("https://", true) || value.startsWith("http://", true)) {
            value
        } else {
            "https://$value"
        }
        val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
        val host = uri.host?.lowercase()?.removeSuffix(".") ?: return null
        if (host !in acceptedHosts && host != "youtu.be") return null
        if (uri.userInfo != null) return null

        val params = queryParams(uri.rawQuery)
        val pathParts = uri.path.orEmpty().split('/').filter(String::isNotBlank)
        val videoId = when {
            host == "youtu.be" -> pathParts.firstOrNull()
            pathParts.firstOrNull() == "watch" -> params["v"]
            pathParts.firstOrNull() == "shorts" -> pathParts.getOrNull(1)
            pathParts.firstOrNull() == "live" -> pathParts.getOrNull(1)
            else -> null
        }?.takeIf(validVideoId::matches)
        val playlistId = params["list"]?.takeIf(validPlaylistId::matches)

        if (videoId == null && playlistId == null) return null
        return YouTubeUrlTarget(videoId, playlistId)
    }

    private fun queryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        return rawQuery.split('&').mapNotNull { pair ->
            val pieces = pair.split('=', limit = 2)
            val key = decode(pieces[0]) ?: return@mapNotNull null
            val value = decode(pieces.getOrElse(1) { "" }) ?: return@mapNotNull null
            key to value
        }.toMap()
    }

    private fun decode(value: String): String? = runCatching {
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())
    }.getOrNull()
}

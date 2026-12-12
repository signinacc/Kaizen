package com.animexdevil.kaizen.domain.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeWhitelistTest {
    @Test fun parsesSupportedVideoAndPlaylistUrlForms() {
        assertEquals(
            YouTubeUrlTarget("dQw4w9WgXcQ", null),
            YouTubeUrl.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        )
        assertEquals(
            YouTubeUrlTarget("dQw4w9WgXcQ", null),
            YouTubeUrl.parse("youtu.be/dQw4w9WgXcQ?t=30")
        )
        assertEquals(
            YouTubeUrlTarget("dQw4w9WgXcQ", null),
            YouTubeUrl.parse("https://m.youtube.com/shorts/dQw4w9WgXcQ")
        )
        assertEquals(
            YouTubeUrlTarget(null, "PL1234567890abcd"),
            YouTubeUrl.parse("youtube.com/playlist?list=PL1234567890abcd")
        )
        assertEquals(
            YouTubeUrlTarget("dQw4w9WgXcQ", "PL1234567890abcd"),
            YouTubeUrl.parse("youtube.com/watch?v=dQw4w9WgXcQ&list=PL1234567890abcd")
        )
    }

    @Test fun rejectsLookalikeHostsAndMalformedIds() {
        assertEquals(null, YouTubeUrl.parse("https://youtube.com.example.org/watch?v=dQw4w9WgXcQ"))
        assertEquals(null, YouTubeUrl.parse("https://example.org/watch?v=dQw4w9WgXcQ"))
        assertEquals(null, YouTubeUrl.parse("https://youtube.com/watch?v=too-short"))
        assertEquals(null, YouTubeUrl.parse("https://youtube.com/"))
        assertEquals(null, YouTubeUrl.parse("https://user@youtube.com/watch?v=dQw4w9WgXcQ"))
    }

    @Test fun allowsOnlyMatchingVideoOrPlaylistMembership() {
        val rules = YouTubeWhitelistRules(
            videoIds = setOf("dQw4w9WgXcQ"),
            playlistIds = setOf("PL1234567890abcd")
        )
        assertTrue(rules.allows("youtube.com/watch?v=dQw4w9WgXcQ"))
        assertTrue(rules.allows("youtube.com/watch?v=anotherID123&list=PL1234567890abcd"))
        assertFalse(rules.allows("youtube.com/watch?v=anotherID123"))
        assertFalse(rules.allows("https://example.com/watch?v=dQw4w9WgXcQ"))
        assertFalse(rules.allows(null))
    }
}

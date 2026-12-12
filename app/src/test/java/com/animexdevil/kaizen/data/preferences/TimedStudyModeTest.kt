package com.animexdevil.kaizen.data.preferences

import com.animexdevil.kaizen.testing.FakeNudgePreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimedStudyModeTest {
    @Test
    fun `timed study mode enables the saved list for the focus deadline`() = runTest {
        val preferences = FakeNudgePreferences()
        val start = System.currentTimeMillis()
        val end = start + 25 * 60_000L

        preferences.startTimedStudySession(start, end, setOf("com.example.social"))

        assertTrue(preferences.isYouTubeStudyModeEnabled.first())
        assertEquals(end, preferences.youtubeStudyModeUntilMillis.first())
        assertEquals(setOf("com.example.social"), preferences.focusSession.first()?.packages)
    }

    @Test
    fun `ending a study timer closes its matching YouTube exception`() = runTest {
        val preferences = FakeNudgePreferences()
        val start = System.currentTimeMillis()
        preferences.startTimedStudySession(start, start + 25 * 60_000L, setOf("com.example.social"))

        preferences.endFocusSession()

        assertFalse(preferences.isYouTubeStudyModeEnabled.first())
        assertNull(preferences.youtubeStudyModeUntilMillis.first())
        assertNull(preferences.focusSession.first())
    }

    @Test
    fun `a manual YouTube list toggle clears the timer but preserves the chosen state`() = runTest {
        val preferences = FakeNudgePreferences()
        val start = System.currentTimeMillis()
        preferences.startTimedStudySession(start, start + 25 * 60_000L, setOf("com.example.social"))

        preferences.setYouTubeStudyModeEnabled(true)

        assertTrue(preferences.isYouTubeStudyModeEnabled.first())
        assertNull(preferences.youtubeStudyModeUntilMillis.first())
    }
}

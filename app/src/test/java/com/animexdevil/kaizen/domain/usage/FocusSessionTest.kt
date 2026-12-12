package com.animexdevil.kaizen.domain.usage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusSessionTest {
    @Test fun acceptsFiveMinutesThroughTwentyFourHoursOnly() {
        assertEquals(400_000L, FocusSession.endTime(100_000L, 5))
        assertEquals(86_500_000L, FocusSession.endTime(100_000L, 1440))
        assertNull(FocusSession.endTime(0L, 4))
        assertNull(FocusSession.endTime(0L, 1441))
    }

    @Test fun expiresAtWallClockEndAndOnlyBlocksSelectedPackages() {
        val session = FocusSession(1L, 10_000L, setOf("social.app"))
        assertTrue(session.blocks("social.app", 9_999L))
        assertFalse(session.blocks("reader.app", 9_999L))
        assertFalse(session.blocks("social.app", 10_000L))
        assertEquals(0L, session.remainingMillis(10_001L))
    }
}

package com.animexdevil.kaizen.domain.usage

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageComparisonTest {
    @Test
    fun `reports percentage up from the preceding week`() {
        assertEquals("25% up from last week", weeklyChangeText(500L, 400L))
    }

    @Test
    fun `reports percentage down from the preceding week`() {
        assertEquals("25% down from last week", weeklyChangeText(300L, 400L))
    }

    @Test
    fun `does not invent a percentage when the preceding week has zero usage`() {
        assertEquals("No previous-week baseline", weeklyChangeText(100L, 0L))
    }

    @Test
    fun `rounds sub-percent differences to a no-change label`() {
        assertEquals("No change from last week", weeklyChangeText(1_000L, 1_001L))
    }
}

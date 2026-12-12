package com.animexdevil.kaizen.domain.usage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUsageCategoryTest {
    @Test fun sumsAndNormalizesThreeCategories() {
        val totals = categoryUsageTotals(
            mapOf("reader" to 60_000L, "social" to 30_000L, "browser" to 10_000L),
            mapOf("reader" to AppUsageCategory.PRODUCTIVE, "social" to AppUsageCategory.DISTRACTION)
        )
        assertEquals(listOf(60_000L, 30_000L, 10_000L), totals.map { it.durationMs })
        assertEquals(.6f, totals[0].share, .001f)
        assertEquals(.3f, totals[1].share, .001f)
        assertEquals(.1f, totals[2].share, .001f)
    }

    @Test fun zeroAndNegativeDurationsNeverProduceInvalidShares() {
        val totals = categoryUsageTotals(mapOf("app" to -10L), emptyMap())
        assertTrue(totals.all { it.durationMs == 0L && it.share == 0f })
        assertEquals(AppUsageCategory.OTHER, AppUsageCategory.parse("not-a-category"))
    }
}

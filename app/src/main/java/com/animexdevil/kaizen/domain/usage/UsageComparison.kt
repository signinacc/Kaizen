package com.animexdevil.kaizen.domain.usage

import kotlin.math.roundToInt

/** Copy for comparing two seven-day screen-time windows without implying a baseline that is zero. */
fun weeklyChangeText(currentWeekMs: Long, previousWeekMs: Long): String {
    if (previousWeekMs <= 0L) return "No previous-week baseline"
    val percent = (((currentWeekMs - previousWeekMs).toDouble() / previousWeekMs) * 100.0).roundToInt()
    return when {
        percent > 0 -> "$percent% up from last week"
        percent < 0 -> "${-percent}% down from last week"
        else -> "No change from last week"
    }
}

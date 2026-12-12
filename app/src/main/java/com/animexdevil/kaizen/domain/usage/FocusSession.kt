package com.animexdevil.kaizen.domain.usage

/** A wall-clock focus session; it is independent of the permanent master/content-filter toggles. */
data class FocusSession(
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val packages: Set<String>
) {
    fun isActive(nowMillis: Long): Boolean = endTimeMillis > nowMillis && packages.isNotEmpty()
    fun remainingMillis(nowMillis: Long): Long = (endTimeMillis - nowMillis).coerceAtLeast(0L)
    fun blocks(packageName: String, nowMillis: Long): Boolean =
        isActive(nowMillis) && packageName in packages

    companion object {
        const val MIN_MINUTES = 5
        const val MAX_MINUTES = 24 * 60

        fun endTime(nowMillis: Long, durationMinutes: Int): Long? {
            if (durationMinutes !in MIN_MINUTES..MAX_MINUTES) return null
            return nowMillis + durationMinutes.toLong() * 60_000L
        }

        fun restored(startTimeMillis: Long?, endTimeMillis: Long?, packages: Set<String>): FocusSession? {
            val end = endTimeMillis?.takeIf { it > 0L } ?: return null
            val start = startTimeMillis?.takeIf { it in 1 until end } ?: return null
            return FocusSession(start, end, packages)
        }
    }
}

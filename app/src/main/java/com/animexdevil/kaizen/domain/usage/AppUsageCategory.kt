package com.animexdevil.kaizen.domain.usage

/** User-assigned, local-only class for daily app-usage reporting. */
enum class AppUsageCategory {
    PRODUCTIVE, DISTRACTION, OTHER;

    companion object {
        fun parse(value: String?): AppUsageCategory =
            entries.firstOrNull { it.name == value } ?: OTHER
    }
}

data class CategoryUsageTotal(
    val category: AppUsageCategory,
    val durationMs: Long,
    val share: Float
)

/** Pure proportional summary. Zero-use days produce zero shares, never NaN or infinity. */
fun categoryUsageTotals(
    durationsByPackage: Map<String, Long>,
    categoriesByPackage: Map<String, AppUsageCategory>
): List<CategoryUsageTotal> {
    val grouped = AppUsageCategory.entries.associateWith { 0L }.toMutableMap()
    durationsByPackage.forEach { (packageName, duration) ->
        val category = categoriesByPackage[packageName] ?: AppUsageCategory.OTHER
        grouped[category] = (grouped[category] ?: 0L) + duration.coerceAtLeast(0L)
    }
    val total = grouped.values.sum()
    return AppUsageCategory.entries.map { category ->
        val duration = grouped[category] ?: 0L
        CategoryUsageTotal(category, duration, if (total == 0L) 0f else duration.toFloat() / total)
    }
}

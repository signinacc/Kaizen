package com.animexdevil.kaizen.ui.screens.stats

import com.animexdevil.kaizen.testing.SourceScan
import org.junit.Test

/**
 * The SHAPE residue of the day-selection contract, after the behaviour moved to
 * [ChartSelectionTest] (through `StatsDaySelection`).
 *
 * The bug: `WeeklyBarChart` and `BlockedTrendChart` each held
 * `var selectedIndex by remember { mutableStateOf<Int?>(null) }`. Tapping a bar mutated that
 * private state and no number on the screen moved. Compose UI is not JVM-testable here, and
 * `selectedIndex` / `onSelectDay` default to null, so omitting the wiring still compiles; these
 * scans pin the things the compiler and the holder test cannot see.
 */
class ChartSelectionContractTest {

    private val statsDir = "com/animexdevil/kaizen/ui/screens/stats"
    private val charts = listOf("charts/WeeklyBarChart.kt", "charts/BlockedTrendChart.kt")
    private val screens = listOf("StatsScreen.kt", "AppDetailScreen.kt")

    @Test
    fun `a day-scoped chart owns no selection state of its own`() {
        charts.forEach {
            SourceScan.assertNoCall(
                SourceScan.kotlinFile("$statsDir/$it"),
                "mutableStateOf",
                "A tapped bar highlights itself and no number on the screen moves. Take " +
                    "selectedIndex from the caller (StatsDaySelection) instead."
            )
        }
    }

    @Test
    fun `every day-scoped screen wires its charts and its way back to the shared selection`() {
        screens.forEach {
            val file = SourceScan.kotlinFile("$statsDir/$it")
            val why = "Chart parameters default to null, so a dropped argument compiles and the " +
                "chart silently stops following the screen's day."
            SourceScan.assertCall(file, "selectedIndex = state.selectedDayIndex", why)
            SourceScan.assertCall(file, "onSelectDay = viewModel::selectDay", why)
            SourceScan.assertCall(file, "onJumpToToday = viewModel::jumpToToday", why)
        }
    }

    /** Home chart taps open Stats; they must not select a day in a screen with no day drill-down. */
    @Test
    fun `the home dashboard routes chart taps to stats without selecting a day`() {
        val home = SourceScan.kotlinFile("com/animexdevil/kaizen/ui/screens/home/HomeScreen.kt")
        SourceScan.assertNoCall(
            home,
            "onSelectDay = viewModel::selectDay",
            "Home has no selected-day state; chart taps must not start a hidden day-selection interaction."
        )
        SourceScan.assertCall(
            home,
            "onSelectDay = { onClick() }",
            "A chart tap in the home card must use the card's navigation callback."
        )
        SourceScan.assertCall(
            home,
            "onClick = onNavigateToStats",
            "The home charts card must navigate to the full stats screen."
        )
    }
}

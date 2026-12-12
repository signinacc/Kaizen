package com.animexdevil.kaizen.ui.screens.stats.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** App-time buckets that form one day's stacked screen-time bar. */
data class CategoryDayData(
    val label: String,
    val productiveMs: Long,
    val distractionMs: Long,
    val otherMs: Long
) {
    val totalMs: Long get() = productiveMs + distractionMs + otherMs
}

/** Seven selectable bars with the user's three local usage categories stacked inside each day. */
@Composable
fun WeeklyCategoryBarChart(
    days: List<CategoryDayData>,
    selectedIndex: Int,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 132.dp
) {
    val productive = MaterialTheme.colorScheme.primary
    val distractions = MaterialTheme.colorScheme.secondary
    val others = MaterialTheme.colorScheme.tertiary
    val rail = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val activeIndex = selectedIndex.takeIf { it in days.indices }
    val count = days.size
    val currentOnSelect by rememberUpdatedState(onSelectDay)

    if (days.isEmpty() || days.all { it.totalMs <= 0L }) {
        Column(
            modifier.fillMaxWidth().height(chartHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("No screen-time data this week", color = onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        return
    }

    val maxMs = days.maxOf { it.totalMs }.coerceAtLeast(1L)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .semantics {
                    contentDescription = days.joinToString("; ") { day ->
                        "${day.label}: ${formatShortDuration(day.totalMs)} total, " +
                            "${formatShortDuration(day.productiveMs)} productive, " +
                            "${formatShortDuration(day.distractionMs)} distractions, " +
                            "${formatShortDuration(day.otherMs)} others"
                    }
                }
                .pointerInput(count) {
                    detectTapGestures { offset ->
                        val index = ChartGeometry.barIndexAt(
                            x = offset.x,
                            totalWidth = size.width.toFloat(),
                            barCount = count,
                            spacing = BAR_SPACING.toPx()
                        )
                        if (index >= 0) currentOnSelect(index)
                    }
                }
        ) {
            val spacing = BAR_SPACING.toPx()
            val barWidth = ChartGeometry.barWidth(size.width, count, spacing)
            val h = size.height
            days.forEachIndexed { index, day ->
                val x = ChartGeometry.barLeft(index, size.width, count, spacing)
                drawRoundRect(
                    color = rail,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                var bottom = h
                val dim = activeIndex != null && activeIndex != index
                listOf(
                    day.productiveMs to productive,
                    day.distractionMs to distractions,
                    day.otherMs to others
                ).forEach { (duration, color) ->
                    if (duration > 0L) {
                        val segmentHeight = h * (duration.toDouble() / maxMs.toDouble()).toFloat()
                        drawRect(
                            color = color.copy(alpha = if (dim) 0.38f else 1f),
                            topLeft = Offset(x, bottom - segmentHeight),
                            size = Size(barWidth, segmentHeight)
                        )
                        bottom -= segmentHeight
                    }
                }
            }
        }

        DayAxisLabels(days.map { it.label }, activeIndex)

        Row(
            Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CategoryLegend("Productive", productive)
            CategoryLegend("Distractions", distractions)
            CategoryLegend("Others", others)
        }

        activeIndex?.let { index ->
            val day = days[index]
            Text(
                "${day.label}: ${formatShortDuration(day.productiveMs)} productive · " +
                    "${formatShortDuration(day.distractionMs)} distractions · " +
                    "${formatShortDuration(day.otherMs)} others",
                modifier = Modifier.fillMaxWidth(),
                color = onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun CategoryLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Surface(Modifier.size(8.dp), shape = CircleShape, color = color) {}
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
    }
}

package com.animexdevil.kaizen.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date

/** Timed app blocking and temporary YouTube study-list access, shown directly above Nuke. */
@Composable
fun StudyModeCard(
    enabled: Boolean,
    untilMillis: Long?,
    linksCount: Int,
    needsApps: Boolean,
    onStartTimer: (Int) -> Unit,
    onEndTimer: () -> Unit,
    onChooseApps: () -> Unit,
    onEditStudyList: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var durationMenuOpen by remember { mutableStateOf(false) }
    val running = untilMillis != null && untilMillis > System.currentTimeMillis()
    val subtitle = when {
        running -> "Focus apps blocked · ends ${DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(untilMillis!!))}"
        enabled -> "Study list is on · no timer running"
        linksCount == 0 -> "Timed app blocking · add study links in Settings"
        else -> "Timed app blocking · $linksCount saved study links"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.School,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Study Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                "Timer-block your Focus list. During the session, saved YouTube videos and playlists can pass supported browser rules.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (running) {
                OutlinedButton(onClick = onEndTimer, modifier = Modifier.fillMaxWidth()) {
                    Text("End study timer")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.layout.Box {
                        OutlinedButton(onClick = { durationMenuOpen = true }) {
                            Text(durationLabel(selectedMinutes))
                        }
                        DropdownMenu(
                            expanded = durationMenuOpen,
                            onDismissRequest = { durationMenuOpen = false }
                        ) {
                            listOf(25, 50, 90, 120).forEach { minutes ->
                                DropdownMenuItem(
                                    text = { Text(durationLabel(minutes)) },
                                    onClick = {
                                        selectedMinutes = minutes
                                        durationMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { onStartTimer(selectedMinutes) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Start timer")
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onChooseApps) { Text("Choose blocked apps") }
                    TextButton(onClick = onEditStudyList) { Text("Edit YouTube list") }
                }
                if (needsApps) {
                    Text(
                        "Choose at least one app in the Focus list before starting a timer.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

private fun durationLabel(minutes: Int): String = when {
    minutes < 60 -> "$minutes min"
    minutes % 60 == 0 -> "${minutes / 60} hr"
    else -> "${minutes / 60} hr ${minutes % 60} min"
}

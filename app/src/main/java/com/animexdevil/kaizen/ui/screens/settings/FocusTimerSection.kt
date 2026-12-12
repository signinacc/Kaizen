package com.animexdevil.kaizen.ui.screens.settings

import android.content.Context
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.animexdevil.kaizen.data.preferences.NudgePreferences
import com.animexdevil.kaizen.domain.usage.FocusSession
import com.animexdevil.kaizen.domain.nuke.NukeState
import com.animexdevil.kaizen.service.FocusTimerService
import kotlinx.coroutines.launch

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun FocusTimerSection(
    context: Context,
    preferences: NudgePreferences,
    strictModeEnabled: Boolean,
    onManageApps: () -> Unit,
    requestUnlock: (String, () -> Unit) -> Unit
) {
    val session by preferences.focusSession.collectAsState(initial = null)
    val nukeState by preferences.nukeState.collectAsState(initial = null as NukeState?)
    val scope = rememberCoroutineScope()
    var selectedMinutes by rememberSaveable { mutableIntStateOf(25) }
    var customMinutes by rememberSaveable { mutableStateOf("") }
    var noApps by remember { mutableStateOf(false) }
    val active = session?.isActive(System.currentTimeMillis()) == true
    val customValue = customMinutes.toIntOrNull()
    val customInvalid = customMinutes.isNotBlank() &&
        (customValue == null || customValue !in FocusSession.MIN_MINUTES..FocusSession.MAX_MINUTES)

    Text(
        "Focus timer",
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.primary
    )
    ListItem(
        headlineContent = { Text(if (active) "Focus session is on" else "Timed app blocking") },
        supportingContent = {
            Text("Blocks the apps in your Focus list until the timer ends. Permanent rules stay untouched. Requires Kaizen Accessibility to remain enabled; Android can still force-stop or uninstall apps. Configure the list in Nuke → Apps.")
        },
        leadingContent = { Icon(Icons.Outlined.Timer, contentDescription = null) }
    )
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (active) {
            Text("Session active · ends at ${java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(session!!.endTimeMillis)}")
            OutlinedButton(onClick = {
                val stop = { scope.launch {
                    preferences.endFocusSession()
                    FocusTimerService.cancelExpiry(context)
                    FocusTimerService.stop(context)
                } }
                if (strictModeEnabled) requestUnlock("Ending the active focus timer weakens its block") { stop() }
                else stop()
            }) { Text("End focus session") }
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
            ) {
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:${context.packageName}")
                    })
                }) { Text("Allow exact timer end alarm") }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(5, 15, 25, 45, 60, 120, 240, 480, 720, 1440).forEach { minutes ->
                    FilterChip(
                        selected = selectedMinutes == minutes,
                        onClick = { selectedMinutes = minutes; customMinutes = "" },
                        label = { Text(durationLabel(minutes)) }
                    )
                }
            }
            OutlinedTextField(
                value = customMinutes,
                onValueChange = { raw ->
                    customMinutes = raw.filter(Char::isDigit).take(4)
                    customMinutes.toIntOrNull()?.takeIf { it in FocusSession.MIN_MINUTES..FocusSession.MAX_MINUTES }
                        ?.let { selectedMinutes = it }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Custom minutes (5–1440)") },
                isError = customInvalid,
                supportingText = { if (customInvalid) Text("Choose 5 to 1440 minutes.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            OutlinedButton(onClick = onManageApps) { Text("Choose apps for Focus list") }
            if (noApps) Text("Choose at least one app in the Focus list before starting.", color = MaterialTheme.colorScheme.error)
            Button(enabled = !customInvalid, onClick = {
                val packages = nukeState?.packages.orEmpty()
                val startTime = System.currentTimeMillis()
                val endTime = FocusSession.endTime(startTime, selectedMinutes)
                if (packages.isEmpty() || endTime == null) {
                    noApps = packages.isEmpty()
                } else {
                    noApps = false
                    scope.launch {
                        preferences.startFocusSession(startTime, endTime, packages)
                        FocusTimerService.start(context, startTime, endTime)
                    }
                }
            }) { Text("Start ${durationLabel(selectedMinutes)} focus") }
        }
        Row(Modifier.fillMaxWidth()) {
            Text("5 minutes to 24 hours · saved on this device", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun durationLabel(minutes: Int): String = when {
    minutes < 60 -> "${minutes}m"
    minutes % 60 == 0 -> "${minutes / 60}h"
    else -> "${minutes / 60}h ${minutes % 60}m"
}

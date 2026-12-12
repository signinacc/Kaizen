package com.animexdevil.kaizen.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.animexdevil.kaizen.data.preferences.NudgePreferences
import kotlinx.coroutines.launch

/** Explicit user-managed video/playlist exceptions. This is not a channel-wide or recommendations allowlist. */
@Composable
internal fun YouTubeStudyWhitelistSection(
    preferences: NudgePreferences,
    strictModeEnabled: Boolean,
    requestUnlock: (String, () -> Unit) -> Unit
) {
    val enabled by preferences.isYouTubeStudyModeEnabled.collectAsState(initial = false)
    val videoIds by preferences.youtubeStudyVideoIds.collectAsState(initial = emptySet())
    val playlistIds by preferences.youtubeStudyPlaylistIds.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    var entry by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Text(
        "Study Mode · YouTube list",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.primary
    )
    ListItem(
        headlineContent = { Text("Allow saved study videos") },
        supportingContent = { Text("Saved videos and playlists can pass matching browser rules while this is on. The timed Study Mode card switches it off when the session ends.") },
        leadingContent = { Icon(Icons.Outlined.School, contentDescription = null) },
        trailingContent = {
            Switch(checked = enabled, onCheckedChange = { turnOn ->
                val apply = { scope.launch { preferences.setYouTubeStudyModeEnabled(turnOn) } }
                if (turnOn && strictModeEnabled) {
                    requestUnlock("Enabling YouTube study exceptions weakens web blocks") { apply() }
                } else apply()
            })
        }
    )
    ListItem(
        headlineContent = { Text("Allow selected study videos") },
        supportingContent = {
            Text("Add a video or playlist URL. Browser URL detection can match these IDs; the native YouTube app may not expose reliable video context to Android.")
        },
        leadingContent = { Icon(Icons.Outlined.School, contentDescription = null) }
    )
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = entry,
            onValueChange = { entry = it; error = false },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("YouTube video or playlist URL") },
            placeholder = { Text("youtube.com/watch?v=…") },
            singleLine = true,
            isError = error,
            supportingText = {
                Text(if (error) "Enter a valid YouTube video, Shorts, or playlist URL." else "Stored only on this device.")
            },
            trailingIcon = {
                TextButton(onClick = {
                    val save: () -> Unit = {
                        scope.launch {
                            val added = preferences.addYouTubeStudyUrl(entry)
                            error = !added
                            if (added) entry = ""
                        }
                    }
                    if (strictModeEnabled) {
                        requestUnlock("Adding a study exception weakens a web block") { save() }
                    } else save()
                }) { Text("Add") }
            }
        )
        videoIds.sorted().forEach { id ->
            AssistChip(
                onClick = { scope.launch { preferences.removeYouTubeStudyVideo(id) } },
                label = { Text("Video · $id") },
                leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) }
            )
        }
        playlistIds.sorted().forEach { id ->
            AssistChip(
                onClick = { scope.launch { preferences.removeYouTubeStudyPlaylist(id) } },
                label = { Text("Playlist · $id") },
                leadingIcon = { Icon(Icons.Outlined.PlaylistPlay, contentDescription = null) }
            )
        }
    }
}

package com.pulsetv.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulsetv.app.data.UserPrefs

private val presets = listOf(
    "All channels" to UserPrefs.DEFAULT_PLAYLIST,
    "English" to "https://iptv-org.github.io/iptv/languages/eng.m3u",
    "India" to "https://iptv-org.github.io/iptv/countries/in.m3u",
    "USA" to "https://iptv-org.github.io/iptv/countries/us.m3u",
    "UK" to "https://iptv-org.github.io/iptv/countries/uk.m3u",
    "News only" to "https://iptv-org.github.io/iptv/categories/news.m3u",
    "Sports only" to "https://iptv-org.github.io/iptv/categories/sports.m3u",
)

@Composable
fun SettingsScreen(
    playlistUrl: String,
    channelCount: Int,
    refreshing: Boolean,
    onBack: () -> Unit,
    onSetPlaylist: (String) -> Unit,
    onRefresh: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenSupport: () -> Unit,
) {
    var url by rememberSaveable(playlistUrl) { mutableStateOf(playlistUrl) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Settings", style = MaterialTheme.typography.titleLarge)
        }
        Card(Modifier.padding(16.dp).fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Playlist source", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Any M3U playlist works. iptv-org also publishes smaller lists by country, language and category.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("M3U URL") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { (label, u) -> AssistChip(onClick = { url = u }, label = { Text(label) }) }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { onSetPlaylist(url) }, enabled = url.isNotBlank() && url != playlistUrl) { Text("Use this playlist") }
            }
        }
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Data", style = MaterialTheme.typography.titleMedium)
                Text("$channelCount channels loaded. The list refreshes automatically every 6 hours.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = onRefresh, enabled = !refreshing) { Text(if (refreshing) "Refreshing…" else "Refresh channels now") }
                OutlinedButton(onClick = onClearHistory) { Text("Clear watch history") }
            }
        }
        Card(Modifier.padding(16.dp).fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Support the app 💜", style = MaterialTheme.typography.titleMedium)
                Text("Pulse TV is free and ad-free. Donations (USDT) help keep it going.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onOpenSupport) { Text("Donate") }
            }
        }
        Text(
            "Channels come from the community-maintained iptv-org project (github.com/iptv-org/iptv). " +
                "Pulse TV doesn't host any streams. Some channels may be geo-blocked or offline.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp),
        )
    }
}
